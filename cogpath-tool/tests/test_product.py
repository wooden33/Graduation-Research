import json
import os
import subprocess
import sys
from dataclasses import replace
from pathlib import Path
from types import SimpleNamespace

import pytest

from cogpath_cli.build import BuildAdapter
from cogpath_cli.cli import main
from cogpath_cli.contracts import BudgetExceeded, RunRequest, RunResult, ToolError
from cogpath_cli.project import discover
from cogpath_cli.runtime import Budget, RunContext, apply_run, fingerprint
from cogpath_cli.tools import ToolRuntime
from cogpath_cli.workflow import WorkflowRunner

SOURCE = Path("src/main/java/com/example/Calculator.java")


def request(root, **kwargs):
    return RunRequest(root, SOURCE, "scripted", api_key_env="", **kwargs)


@pytest.mark.parametrize("kind,junit", [("maven", 4), ("maven", 5), ("gradle", 4), ("gradle", 5)])
def test_discovery_and_wrapper_precedence(project, kind, junit):
    root = project(kind, junit)
    discovered = discover(root, SOURCE)
    wrapper = root / ("mvnw" if kind == "maven" else "gradlew")
    wrapper.write_text("#!/bin/sh\nexit 0\n")
    assert discovered.junit_version == junit
    assert discovered.executable() == ["sh", str(wrapper)]
    adapter = BuildAdapter(discovered, root / ".cogpath/logs")
    adapter.prepare()
    command = adapter.command(coverage=True)
    assert command[:2] == ["sh", str(wrapper)]
    assert adapter.report_dir == root / "target/jacoco"
    assert "test" in command


def test_invalid_project_and_paths(project, tmp_path):
    root = project()
    with pytest.raises(ToolError, match="inside"):
        discover(root, tmp_path / "Outside.java")
    pom = root / "pom.xml"
    pom.write_text(pom.read_text().replace("</project>", "<modules><module>child</module></modules></project>"))
    with pytest.raises(ToolError, match="Multi-module"):
        discover(root, SOURCE)


def test_dry_run_and_agent_failure_have_no_side_effects(project, capsys, monkeypatch):
    root = project()
    (root / "mvnw").write_text("exit 99\n")
    original = fingerprint(root)
    monkeypatch.delenv("OPENAI_API_KEY", raising=False)
    assert main(["generate", str(SOURCE), "--project", str(root), "--model", "scripted", "--dry-run"]) == 0
    assert "baseline_command" in capsys.readouterr().out
    assert not (root / ".cogpath").exists()
    assert main(["generate", str(SOURCE), "--project", str(root), "--model", "scripted", "--mode", "agent"]) == 2
    assert "not implemented" in capsys.readouterr().err
    assert fingerprint(root) == original


def test_config_precedence_and_unknown_options(project, capsys):
    root = project()
    (root / "mvnw").write_text("exit 99\n")
    assert main(["init", "--project", str(root)]) == 0
    config = root / ".cogpath.toml"
    config.write_text(config.read_text().replace('model = ""', 'model = "configured"'))
    assert main(["generate", str(SOURCE), "--project", str(root), "--model", "override", "--dry-run"]) == 0
    assert '"model": "override"' in capsys.readouterr().out
    config.write_text(config.read_text() + "mdoel = 'typo'\n")
    assert main(["generate", str(SOURCE), "--project", str(root), "--dry-run"]) == 2
    assert "Unknown" in capsys.readouterr().err


def test_budget_counts_attempts_and_cannot_be_bypassed():
    budget = Budget(2)
    budget.consume()
    budget.consume()
    with pytest.raises(BudgetExceeded):
        budget.consume()
    assert budget.calls == 2
    with pytest.raises(BudgetExceeded):
        budget.check()


def test_workspace_preserves_source_packages_named_build(project):
    root = project()
    source = root / "src/main/java/com/build/Build.java"
    source.parent.mkdir(parents=True)
    source.write_text("package com.build; public class Build {}")
    context = RunContext(request(root), discover(root, SOURCE))
    assert (context.workspace / source.relative_to(root)).read_text() == source.read_text()


def test_apply_rejects_modified_artifacts(project):
    root = project()
    context = RunContext(request(root), discover(root, SOURCE))
    test = context.workspace / context.project.test
    test.parent.mkdir(parents=True, exist_ok=True)
    test.write_text("// validated fixture")
    context.result.status, context.result.validated = "completed", True
    artifacts = context.export()
    context.finish()
    (context.run_dir / artifacts["test"]).write_text("// changed artifact")
    with pytest.raises(ToolError, match="Artifact changed"):
        apply_run(root, context.run_id)


def test_apply_integrity_conflicts_and_idempotence(project):
    root = project()
    context = RunContext(request(root), discover(root, SOURCE))
    target = context.workspace / context.project.test
    target.parent.mkdir(parents=True, exist_ok=True)
    target.write_text("// validated test fixture\n")
    context.result.status = "completed"
    context.result.validated = True
    context.result.artifacts = context.export()
    context.finish()
    applied = apply_run(root, context.run_id)
    assert applied.read_text() == target.read_text()
    assert apply_run(root, context.run_id) == applied
    applied.write_text("// user test\n")
    with pytest.raises(ToolError, match="overwrite"):
        apply_run(root, context.run_id)
    applied.unlink()
    (root / SOURCE).write_text("// changed\n")
    with pytest.raises(ToolError, match="changed"):
        apply_run(root, context.run_id)
    with pytest.raises(ToolError, match="run ID"):
        apply_run(root, "../escape")


def test_agent_scheduler_uses_catalog_outside_workflow_order(project):
    root = project()
    context = RunContext(request(root), discover(root, SOURCE))
    tools = ToolRuntime(context)
    # This sequence deliberately does not initialize the workflow or Java engine.
    assert tools.invoke("search_source", {"text": "value < 0"}).data[0]["line"] > 0
    assert "Calculator" in tools.invoke("read_source", {"path": str(SOURCE)}).data["content"]
    assert not tools.invoke("read_source", {"path": "../escape"}).ok
    assert not tools.invoke("read_source", {"path": "pom.xml", "extra": True}).ok
    assert not tools.invoke("execute_arbitrary_shell", {}).ok
    assert not tools.invoke("export_artifacts").ok
    assert all("parameters" in spec for spec in tools.catalog())


def test_analysis_tools_can_be_scheduled_before_generation(project, monkeypatch):
    root = project()
    context = RunContext(request(root), discover(root, SOURCE))
    monkeypatch.setattr(context.adapter, "execute", lambda **kwargs: SimpleNamespace(exit_code=0))
    class AnalysisEngine:
        constraint_solver = SimpleNamespace(generate_constraints=lambda source, path: "value < 0")
        backward_slicer = SimpleNamespace(slice=lambda code, source: {"prerequisites": "negative input"})
        def _init_prompt_builder(self):
            self.prompt_builder = SimpleNamespace(cfa_guided_methods_under_test=[("abs", 2)])
    tools = ToolRuntime(context, engine_factory=lambda ctx: AnalysisEngine())
    assert tools.invoke("backward_slice", {"code": "return -value;"}).data["prerequisites"] == "negative input"
    assert tools.invoke("branch_guidance", {"path": "true branch"}).data == "value < 0"
    assert tools.invoke("analyze_cfg").data == [["abs", 2]]
    assert tools.accepted == 0


def test_swallowed_analysis_exception_still_stops_at_budget(project):
    root = project()
    context = RunContext(request(root, max_calls=1), discover(root, SOURCE))
    context.budget.consume()
    def swallowed(source, path):
        try:
            context.budget.consume()
        except BudgetExceeded:
            return ""
    tools = ToolRuntime(context)
    tools._engine = SimpleNamespace(constraint_solver=SimpleNamespace(generate_constraints=swallowed))
    response = tools.invoke("branch_guidance", {"path": "uncovered branch"})
    assert not response.ok
    assert response.error_type == "BudgetExceeded"


def test_generation_can_use_separately_scheduled_analysis(project):
    root = project()
    context = RunContext(request(root), discover(root, SOURCE))
    tools = ToolRuntime(context)
    class Engine:
        prompt_type = "control"
        additional_instructions = "original"
        def generate_tests(self, label):
            assert self.prompt_type == "baseline"
            assert self.additional_instructions == "value < 0"
            return {"new_tests": [{"test_code": "fixture"}]}, 0
    tools._engine = Engine()
    response = tools.invoke("generate_tests", {"prompt_type": "baseline", "instructions": "value < 0"})
    assert response.ok
    assert tools._engine.prompt_type == "control"
    assert tools._engine.additional_instructions == "original"


@pytest.mark.parametrize("event,status", [(BudgetExceeded("limit"), "budget_exhausted"),
                                          (KeyboardInterrupt(), "cancelled"),
                                          (ToolError("baseline failed"), "failed")])
def test_workflow_persists_terminal_failures(project, event, status):
    root = project()
    context = RunContext(request(root), discover(root, SOURCE))
    class FailingTools:
        def call(self, *args, **kwargs):
            raise event
    context.tools = FailingTools()
    result = WorkflowRunner().run(context.request, context)
    assert result.status == status
    assert not result.validated
    assert json.loads((context.run_dir / "summary.json").read_text())["status"] == status
    with pytest.raises(ToolError, match="validated"):
        apply_run(root, context.run_id)


def test_build_timeout_and_fake_success(project):
    root = project()
    (root / "mvnw").write_text("#!/bin/sh\nsleep 10\n")
    adapter = BuildAdapter(discover(root, SOURCE), root / ".cogpath/logs", timeout=1)
    result = adapter.execute()
    assert result.exit_code == -1
    assert "timed out" in result.stderr
    with pytest.raises(ToolError, match="did not execute"):
        adapter.require_test_execution()
    with pytest.raises(ToolError, match="Missing fresh"):
        adapter.require_reports()


def test_light_import_does_not_load_model_or_cfg():
    code = "import sys; import cogpath_cli.cli; assert 'litellm' not in sys.modules; assert 'tree_sitter' not in sys.modules"
    subprocess.run([sys.executable, "-c", code], check=True,
                   env=dict(os.environ, PYTHONPATH=os.pathsep.join(sys.path)))

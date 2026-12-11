"""Real Java tests and JaCoCo with a deterministic, unpaid scripted model."""

from pathlib import Path
import shutil

import pytest

from cogpath_cli.contracts import RunRequest
from cogpath_cli.engine import load_engine
from cogpath_cli.project import discover
from cogpath_cli.runtime import RunContext, apply_run, fingerprint
from cogpath_cli.tools import ToolRuntime
from cogpath_cli.workflow import WorkflowRunner

SOURCE = Path("src/main/java/com/example/Calculator.java")


class ScriptedInvocation:
    def __init__(self, context, component):
        self.context, self.component = context, component
        self.model = "unpaid-fixture"
        self.generations = 0

    def call_model(self, prompt, **kwargs):
        self.context.budget.consume()
        if self.component == "branch_guidance":
            return "Use a negative value to reach the true branch.", 0, 0
        if self.component == "backward_slice":
            return '{"backward_slice_code": ["if (value < 0)"], "test_hint": "Use -2"}', 0, 0
        self.generations += 1
        # First proposal deliberately fails at runtime; repair must replace it.
        expected = 99 if self.generations == 1 else 2
        method = "abs"
        if self.generations == 1 and self.context.project.junit_version == 4:
            method = "misspelledAbs"  # exercise compiler-error repair as well
        return ("new_tests:\n  - test_name: coversNegative\n    test_behavior: negative branch\n"
                "    new_imports_code: ''\n    test_code: |\n"
                "      @Test\n      public void coversNegative() {\n"
                "          assertEquals(%s, Calculator.%s(-2));\n      }\n" % (expected, method)), 0, 0


@pytest.mark.integration
@pytest.mark.parametrize("kind,junit", [("maven", 4), ("maven", 5), ("gradle", 4), ("gradle", 5)])
def test_real_workflow_repairs_validates_and_applies(project, kind, junit):
    if not shutil.which("mvn" if kind == "maven" else "gradle"):
        pytest.skip("{} executable is unavailable".format(kind))
    root = project(kind, junit)
    original = fingerprint(root)
    req = RunRequest(root, SOURCE, "scripted", api_key_env="", maximum_iterations=1)
    context = RunContext(req, discover(root, SOURCE))
    context.tools = ToolRuntime(context, engine_factory=lambda ctx: load_engine(
        ctx, invocation_factory=lambda component: ScriptedInvocation(ctx, component)))
    result = WorkflowRunner().run(req, context)
    assert result.status == "completed", (result.reason, str(context.run_dir))
    assert result.validated
    assert result.coverage["branch"]["percent"] == 100
    assert result.calls >= 2
    assert fingerprint(root) == original
    test = apply_run(root, result.run_id)
    assert "cogpathBootstrap" not in test.read_text()
    assert "assertEquals(2" in test.read_text()
    assert (root / "src/test/java/com/example/ExistingTest.java").exists()

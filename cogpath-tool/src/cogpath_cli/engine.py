"""Lazy bridge to research generation/BRG/BS without vendored-code edits."""

from __future__ import annotations

import functools
import tempfile
import xml.etree.ElementTree as ET
from pathlib import Path

from .contracts import ToolError

BOOTSTRAP = "    @Test\n    public void cogpathBootstrap() {}\n"


def load_engine(context, invocation_factory=None):
    """Heavy imports happen only after project and environment validation."""
    import fcntl
    from cogpath.cfg.src.comex import get_language_map
    from cogpath.cfg.src.comex.tree_parser import custom_parser

    # COMEX rebuilds its grammar library on each construction. Cache and lock at
    # the adapter boundary while leaving the vendored implementation untouched.
    if not getattr(custom_parser.get_language_map, "_cogpath_cached", False):
        @functools.lru_cache(maxsize=1)
        def languages():
            with (Path(tempfile.gettempdir()) / "cogpath-comex.lock").open("a") as lock:
                fcntl.flock(lock, fcntl.LOCK_EX)
                return get_language_map()
        languages._cogpath_cached = True
        custom_parser.get_language_map = languages

    from cogpath.logger import cogpathLogger
    cogpathLogger.log_directory = str(context.run_dir / "logs")
    cogpathLogger.log_file = str(context.run_dir / "logs/engine.log")
    from cogpath.unit_test_generator import UnitTestGenerator
    from .model import ModelClient

    class ProductGenerator(UnitTestGenerator):
        def execute_test(self):
            result = context.adapter.execute(coverage=True)
            if result.exit_code == 0:
                context.adapter.require_test_execution()
            return result.legacy()

        def run_coverage(self):
            result = context.adapter.execute(coverage=True)
            if result.exit_code != 0:
                raise ToolError("Test/coverage build failed; see {}".format(context.run_dir / "logs"))
            context.adapter.require_test_execution()
            context.adapter.require_reports()
            tree = ET.parse(context.adapter.report_dir / "jacoco.xml")
            package = tree.find("package[@name='{}']".format(context.project.package.replace(".", "/")))
            source = package.find("sourcefile[@name='{}']".format(context.project.source.name)) if package is not None else None
            if source is None:
                raise ToolError("Target source is absent from JaCoCo XML; check debug symbols and coverage exclusions.")
            self.lines_missed = [int(line.get("nr")) for line in source.findall("line") if int(line.get("mi", "0"))]
            self.branch_missed = [int(line.get("nr")) for line in source.findall("line") if int(line.get("mb", "0"))]
            counters = {}
            for name in ("LINE", "BRANCH"):
                counter = source.find("counter[@type='{}']".format(name))
                missed = int(counter.get("missed")) if counter is not None else 0
                covered = int(counter.get("covered")) if counter is not None else 0
                counters[name.lower()] = dict(missed=missed, covered=covered,
                    percent=100 * covered / (missed + covered) if missed + covered else None)
            self.current_coverage = tuple((counters[n]["percent"] or 0) / 100 for n in ("line", "branch"))
            self.code_coverage_report = str(counters) + "\nMissed lines: " + str(self.lines_missed) + "\nMissed branches: " + str(self.branch_missed)
            context.result.coverage = counters
            return counters

        def validate_test(self, generated_test):
            # The owned suite has a known bootstrap anchor. Recalculate after
            # every edit rather than ask an LLM to locate insertion positions.
            code = Path(self.test_code_file).read_text()
            if BOOTSTRAP not in code:
                raise ToolError("Generated suite lost its bootstrap insertion anchor.")
            self.relevant_line_number_to_insert_tests_before = code[:code.index(BOOTSTRAP)].count("\n") + 1
            self.relevant_line_number_to_insert_imports_after = max(
                (i + 1 for i, line in enumerate(code.splitlines()) if line.startswith("import ")), default=1)
            self.test_headers_indentation = 4
            original = code
            accepted = False
            try:
                processed, imports_line, tests_line = self.add_new_test_to_test_file(generated_test, original)
                if not processed:
                    raise ToolError("Candidate could not be inserted into the owned suite.")
                Path(self.test_code_file).write_text(processed)
                result = context.adapter.execute(coverage=True)
                if result.exit_code == 0:
                    context.adapter.require_test_execution()
                    self.relevant_line_number_to_insert_tests_before = tests_line
                    self.relevant_line_number_to_insert_imports_after = imports_line
                    accepted = True
                else:
                    from cogpath.failure_classification import failure_evidence
                    evidence = failure_evidence(stdout=result.stdout, stderr=result.stderr,
                        exit_code=result.exit_code, timed_out=result.exit_code == -1,
                        workspace=str(context.workspace), test_class=context.project.test.stem,
                        started_ms=result.started_ms)
                    self.failed_test_runs.append(dict(code=generated_test,
                        error_message=result.stdout + "\n" + result.stderr, evidence=evidence,
                        classification=self.failure_classifier.classify(evidence)))
                return dict(status="PASS" if accepted else "FAIL", test=generated_test,
                            exit_code=result.exit_code, stdout=result.stdout, stderr=result.stderr)
            finally:
                if not accepted:
                    Path(self.test_code_file).write_text(original)

    path = context.workspace / context.project.test
    path.parent.mkdir(parents=True, exist_ok=True)
    junit = context.project.junit_version
    imports = ("import org.junit.Test;\nimport static org.junit.Assert.*;\n" if junit == 4 else
               "import org.junit.jupiter.api.Test;\nimport static org.junit.jupiter.api.Assertions.*;\n")
    package = "package {};\n\n".format(context.project.package) if context.project.package else ""
    path.write_text(package + imports + "\npublic class " + path.stem + " {\n" + BOOTSTRAP + "}\n")
    engine = ProductGenerator(
        project_dir=str(context.workspace), source_code_file=str(context.workspace / context.project.source),
        test_code_file=str(path), code_coverage_report_path=str(context.adapter.report_dir / "jacoco.csv"),
        test_execution_command="adapter", llm_model=context.request.model, solver_model=context.request.model,
        test_code_command_dir=str(context.workspace), test_dependencies="JUnit " + str(junit),
        target_coverage=context.request.target_coverage, prompt_type="control",
        use_constraints=True, use_backward_slice=True, fix_type="")
    factory = invocation_factory or (lambda component: ModelClient(context, component))
    engine.llm_invoker = factory("test_generator")
    engine.constraint_solver.llm_invoker = factory("branch_guidance")
    engine.backward_slicer.llm_invoker = factory("backward_slice")
    return engine

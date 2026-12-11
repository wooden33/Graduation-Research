"""Structured, runner-independent tool catalog for workflow and future agents."""

from __future__ import annotations

from dataclasses import asdict, dataclass
import json
from pathlib import Path
from typing import Any, Dict

from .contracts import BudgetExceeded, ToolError
from .project import inside


@dataclass
class ToolResponse:
    ok: bool
    data: Any = None
    error: str = ""
    error_type: str = ""


class ToolRuntime:
    # JSON-compatible descriptions are also suitable for function-calling agents.
    specs = {
        "read_source": ("Read a UTF-8 project file", {"path": {"type": "string"}}),
        "search_source": ("Search literal text in Java sources", {"text": {"type": "string"}}),
        "analyze_cfg": ("Analyze target control-flow paths", {}),
        "branch_guidance": ("Derive reachability conditions for a target path", {"path": {"type": "string"}}),
        "backward_slice": ("Analyze prerequisites of uncovered code", {"code": {"type": "string"}}),
        "generate_tests": ("Generate candidates, optionally using separately obtained analysis", {
            "prompt_type": {"type": "string", "enum": ["control", "baseline", "coverage"], "default": "control"},
            "instructions": {"type": "string", "default": ""}}),
        "generate_slice_tests": ("Generate candidates from backward slices", {}),
        "validate_test": ("Compile and execute a candidate; rollback failures", {"candidate": {"type": "object"}}),
        "repair_tests": ("Repair pending failed candidates, at most two attempts", {}),
        "execute_tests": ("Execute the whole suite with JaCoCo", {}),
        "read_coverage": ("Read current target coverage and missed lines", {}),
        "final_validate": ("Remove bootstrap and validate accepted tests with existing suite", {}),
        "export_artifacts": ("Export only finally validated tests", {}),
    }

    def __init__(self, context, engine_factory=None):
        self.context = context
        self._engine = None
        self.engine_factory = engine_factory
        self.accepted = 0

    def catalog(self):
        return [dict(name=name, description=description, parameters=dict(
            type="object", properties=properties,
            required=[key for key, spec in properties.items() if "default" not in spec], additionalProperties=False))
            for name, (description, properties) in self.specs.items()]

    def invoke(self, name: str, arguments: Dict[str, Any] = None) -> ToolResponse:
        arguments = arguments or {}
        try:
            if name not in self.specs:
                raise ToolError("Unknown tool: " + name)
            expected = self.specs[name][1]
            required = {key for key, spec in expected.items() if "default" not in spec}
            if not required.issubset(arguments) or set(arguments) - set(expected):
                raise ToolError("Tool arguments must be: " + ", ".join(expected))
            for key in arguments:
                spec = expected[key]
                if not isinstance(arguments[key], str if spec["type"] == "string" else dict):
                    raise ToolError("Invalid type for tool argument: " + key)
                if "enum" in spec and arguments[key] not in spec["enum"]:
                    raise ToolError("Unsupported tool argument value: " + key)
            self.context.budget.check()
            self.context.event("tool_start", tool=name)
            data = getattr(self, name)(**arguments)
            self.context.budget.check()
            self.context.event("tool_complete", tool=name)
            return ToolResponse(True, json.loads(json.dumps(data, default=str)))
        except Exception as exc:
            self.context.event("tool_error", tool=name, error_type=type(exc).__name__)
            return ToolResponse(False, error=str(exc), error_type=type(exc).__name__)

    def call(self, name: str, **arguments):
        response = self.invoke(name, arguments)
        if not response.ok:
            if response.error_type == "BudgetExceeded":
                raise BudgetExceeded(response.error)
            raise ToolError(response.error)
        return response.data

    @property
    def engine(self):
        if self._engine is None:
            baseline = self.context.adapter.execute()
            if baseline.exit_code:
                raise ToolError("Existing project tests/build fail before generation; see run logs.")
            self.context.event("baseline_passed")
            self.context.adapter.prepare()
            from .runtime import fingerprint
            self.context.workspace_inputs = fingerprint(self.context.workspace)
            if self.engine_factory is None:
                from .engine import load_engine
                self.engine_factory = load_engine
            self._engine = self.engine_factory(self.context)
            self.context.event("baseline_coverage", coverage=self.context.result.coverage)
        return self._engine

    def read_source(self, path: str):
        relative = inside(self.context.workspace, self.context.workspace / path)
        if relative.parts[0] not in ("src",) and relative not in (self.context.project.build_file,):
            raise ToolError("Source tools read only src/ and the build file.")
        file = self.context.workspace / relative
        if file.stat().st_size > 1_000_000:
            raise ToolError("Source file exceeds 1 MB limit.")
        return dict(path=str(relative), content=file.read_text(encoding="utf-8"))

    def search_source(self, text: str):
        matches = []
        for file in sorted((self.context.workspace / "src").rglob("*.java")):
            for number, line in enumerate(file.read_text(encoding="utf-8").splitlines(), 1):
                if text in line:
                    matches.append(dict(path=str(file.relative_to(self.context.workspace)), line=number, text=line))
                    if len(matches) == 100:
                        return matches
        return matches

    def analyze_cfg(self):
        self.engine._init_prompt_builder()
        return self.engine.prompt_builder.cfa_guided_methods_under_test

    def branch_guidance(self, path: str):
        return self.engine.constraint_solver.generate_constraints(
            (self.context.workspace / self.context.project.source).read_text(), path)

    def backward_slice(self, code: str):
        return self.engine.backward_slicer.slice(
            code, (self.context.workspace / self.context.project.source).read_text())

    def generate_tests(self, prompt_type: str = "control", instructions: str = ""):
        self.context.result.validated = False
        engine = self.engine
        previous = engine.prompt_type, engine.additional_instructions
        try:
            engine.prompt_type = prompt_type
            engine.additional_instructions = instructions
            tests, _ = engine.generate_tests("product")
        finally:
            engine.prompt_type, engine.additional_instructions = previous
        return tests.get("new_tests") or []

    def generate_slice_tests(self):
        self.context.result.validated = False
        results = self.engine.generate_tests_by_slice(method_threshold=3)
        return [candidate for batch in results for candidate in batch.get("generated_tests", [])]

    def validate_test(self, candidate: dict):
        if not candidate.get("test_code"):
            raise ToolError("Candidate requires nonempty test_code.")
        self.context.result.validated = False
        result = self.engine.validate_test(candidate)
        self.accepted += result["status"] == "PASS"
        return result

    def repair_tests(self):
        self.context.result.validated = False
        results, _ = self.engine.fix_failed_tests("repair", 2)
        self.accepted += sum(result["status"] == "PASS" for result in results)
        return results

    def execute_tests(self):
        return self.engine.run_coverage()

    def read_coverage(self):
        engine = self.engine
        return dict(coverage=self.context.result.coverage, missed_lines=engine.lines_missed,
                    missed_branches=engine.branch_missed)

    def final_validate(self):
        if not self.accepted:
            raise ToolError("No generated tests passed validation.")
        from .engine import BOOTSTRAP
        path = Path(self.engine.test_code_file)
        path.write_text(path.read_text().replace(BOOTSTRAP, ""))
        self.engine.run_coverage()
        from .runtime import fingerprint
        if fingerprint(self.context.workspace, excluded=str(self.context.project.test)) != self.context.workspace_inputs:
            raise ToolError("Build/test execution changed workspace source or build inputs; refusing export.")
        self.context.result.validated = True
        return dict(validated=True, accepted=self.accepted)

    def export_artifacts(self):
        if not self.context.result.validated:
            raise ToolError("Run final_validate before exporting artifacts.")
        self.context.result.artifacts = self.context.export()
        return self.context.result.artifacts

"""OpenHands ABWS tool: measured state -> Jev gate -> original CogPath slicer.

The caller chooses a target; only this executor decides whether to run BS.
The tool does not edit files or generate tests. The main agent uses its result.
"""

from __future__ import annotations

import csv
import json
import time
import tomllib
import xml.etree.ElementTree as ET
from pathlib import Path

from pydantic import Field
from openhands.sdk.llm import Message, TextContent
from openhands.sdk.tool import Action, Observation, ToolAnnotations, ToolDefinition, ToolExecutor
from cogpath.adaptive_slicing import ABWSController
from cogpath.llm_backward_slicer import LLMBackwardSlicer


def build_slicing_llm(llm):
    """Fresh SDK client: shallow model_copy shares private metrics with the agent."""
    return type(llm)(**dict(llm.model_dump(mode="python"), usage_id="abws-backward-slicer"))


class ABWSAction(Action):
    target_start_line: int = Field(ge=1, description="First source line of the uncovered target")
    target_end_line: int = Field(ge=1, description="Last source line of the uncovered target")
    dependency_files: list[str] = Field(default_factory=list, max_length=3,
        description="Up to three relevant project-relative Java files")


class ABWSObservation(Observation):
    """Concrete SDK observation discriminator for persistence and dispatch."""


class SDKSliceInvoker:
    """Use SDK transport/metrics with the original slicer's call_model contract."""

    def __init__(self, llm):
        self.llm = llm
        self.tokens = 0

    def call_model(self, prompt, max_tokens=4096, temperature=0.2):
        response = self.llm.completion(messages=[
            Message(role="system", content=[TextContent(text=prompt["system"])]),
            Message(role="user", content=[TextContent(text=prompt["user"])]),
        ], max_tokens=max_tokens, temperature=temperature)
        usage = response.raw_response.usage
        prompt_tokens = int(usage.prompt_tokens or 0)
        completion_tokens = int(usage.completion_tokens or 0)
        self.tokens += prompt_tokens + completion_tokens
        text = "".join(item.text for item in response.message.content if isinstance(item, TextContent))
        return text, prompt_tokens, completion_tokens


class ABWSExecutor(ToolExecutor):
    def __init__(self, *, workspace, source, class_name, llm, endpoint, model,
                 threshold_percent, timeout_seconds, log_path, template_dir, test_class=None):
        self.workspace = Path(workspace).resolve()
        self.source = self._safe_path(source)
        self.class_name = class_name
        self.test_class = test_class or class_name + "Test"
        templates = Path(template_dir)
        instructions = tomllib.loads((templates / "adaptive_slicing.toml").read_text())["adaptive_slicing_prompt"]["instructions"]
        slice_template = tomllib.loads((templates / "backward_slice.toml").read_text())["backward_slice_prompt"]
        self.controller = ABWSController(policy="jev", endpoint=endpoint,
            model=model, threshold_percent=threshold_percent, timeout_seconds=timeout_seconds,
            instructions=instructions, log_path=log_path)
        self.invoker = SDKSliceInvoker(llm)
        self.slicer = LLMBackwardSlicer(self.invoker, template=slice_template)
        self.previous = None
        self.stagnant = 0
        self.calls = 0
        self.cache = {}

    def _safe_path(self, relative):
        path = (self.workspace / relative).resolve()
        if not path.is_relative_to(self.workspace) or not path.is_file():
            raise ValueError("ABWS input must be an existing file within the workspace")
        if path.suffix != ".java":
            raise ValueError("ABWS accepts Java source context only")
        return path

    def _measure(self):
        report = self.workspace / "target/jacoco/jacoco.csv"
        with report.open(newline="", encoding="utf-8-sig") as handle:
            rows = [row for row in csv.DictReader(handle) if row["CLASS"] == self.class_name]
        if not rows:
            raise ValueError("Run Maven first: target class absent from JaCoCo")
        counts = {k: sum(int(row[k]) for row in rows) for k in
                  ("LINE_COVERED", "LINE_MISSED", "BRANCH_COVERED", "BRANCH_MISSED")}
        def coverage(kind):
            total = counts[kind + "_COVERED"] + counts[kind + "_MISSED"]
            return 100 * counts[kind + "_COVERED"] / total if total else 0.0
        state = dict(line_coverage=coverage("LINE"), branch_coverage=coverage("BRANCH"),
                     missed_line_count=counts["LINE_MISSED"],
                     missed_branch_count=counts["BRANCH_MISSED"])
        reports = list((self.workspace / "target/surefire-reports").glob("TEST-*.xml"))
        tests = failures = errors = 0
        for path in reports:
            root = ET.parse(path).getroot()
            if root.get("name", "").split(".")[-1] == self.test_class:
                tests += int(root.get("tests", 0))
                failures += int(root.get("failures", 0))
                errors += int(root.get("errors", 0))
        if not tests:
            raise ValueError("Run Maven first: no focal test execution evidence")
        state.update(recent_validation_passes=tests - failures - errors,
                     recent_validation_failures=failures + errors,
                     report_mtime_ns=report.stat().st_mtime_ns)
        return state

    def __call__(self, action, conversation=None):
        try:
            state = self._measure()
            source = self.source.read_text(encoding="utf-8")
            lines = source.splitlines()
            if not 1 <= action.target_start_line <= action.target_end_line <= len(lines):
                raise ValueError("Target line range is outside the focal source")
            if action.target_end_line - action.target_start_line > 100:
                raise ValueError("Target context is limited to 101 lines")
            dependencies = {name: self._safe_path(name).read_text(encoding="utf-8")
                            for name in action.dependency_files}
            if len(source) + sum(map(len, dependencies.values())) > 100000:
                raise ValueError("ABWS source context exceeds 100000 characters")
            # Same artifacts + target + context cannot incur another decision/slice.
            key = (state["report_mtime_ns"], source, action.target_start_line,
                   action.target_end_line, tuple(sorted(dependencies.items())))
            if key in self.cache:
                return ABWSObservation.from_text(json.dumps(dict(self.cache[key], cached=True)))
            if self.previous is not None and state["report_mtime_ns"] != self.previous["report_mtime_ns"]:
                progressed = (state["line_coverage"] > self.previous["line_coverage"]
                              or state["branch_coverage"] > self.previous["branch_coverage"])
                self.stagnant = 0 if progressed else self.stagnant + 1
                self.controller.observe({"iteration": self.calls - 1,
                    "slice_invoked": self.previous.get("slice_invoked", False),
                    "line_delta_pp": state["line_coverage"] - self.previous["line_coverage"],
                    "branch_delta_pp": state["branch_coverage"] - self.previous["branch_coverage"],
                    "measurement_scope": "between tool calls; not causal slicing gain"})
            state.update(iteration=self.calls, consecutive_stagnant_iterations=self.stagnant,
                         target_start_line=action.target_start_line, target_end_line=action.target_end_line,
                         target_code="\n".join(lines[action.target_start_line-1:action.target_end_line]),
                         iteration_budget=conversation.max_iteration_per_run if conversation is not None else None,
                         remaining_iterations=None)
            decision = self.controller.decide(state, fixed_would_slice=self.stagnant >= 2)
            self.calls += 1
            result = dict(should_slice=decision["should_slice"], probability=decision["probability"],
                          threshold=decision["threshold"], decision_latency_ms=decision["latency_ms"])
            if decision["should_slice"]:
                self.controller.slicing_started(self.calls - 1)
                started = time.monotonic()
                before = self.invoker.tokens
                result["slice"] = self.slicer.slice(state["target_code"], source, dependencies)
                result["slice_tokens"] = self.invoker.tokens - before
                result["slice_elapsed_seconds"] = time.monotonic() - started
                if not result["slice"] or "error" in result["slice"]:
                    raise RuntimeError("Backward slicer failed or returned invalid JSON")
            self.previous = dict(state, slice_invoked=decision["should_slice"])
            self.cache[key] = result
            self.controller._write(dict(result, event="agent_tool_result", iteration=self.calls - 1))
            return ABWSObservation.from_text(json.dumps(result))
        except Exception as exc:
            self.controller._write(dict(event="agent_tool_error", iteration=self.calls, error=str(exc)))
            return ABWSObservation.from_text("ABWS failed: {}".format(exc), is_error=True)


class ABWSTool(ToolDefinition):
    name = "adaptive_backward_slice"

    @classmethod
    def create(cls, conv_state=None, **params):
        return [cls(description="Measure current test/coverage state, ask Jev whether backward slicing is useful, and run CogPath's backward slicer only if approved. Run Maven first. Use the returned slice to generate tests; a denied decision means continue ordinary generation/repair.",
                    action_type=ABWSAction, observation_type=ABWSObservation,
                    annotations=ToolAnnotations(readOnlyHint=True, destructiveHint=False),
                    executor=ABWSExecutor(**params))]

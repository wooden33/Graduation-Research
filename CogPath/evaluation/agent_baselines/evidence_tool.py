"""Constrained OpenHands interface to executor-owned evidence and test edits."""
from __future__ import annotations

import json
from typing import Literal, Optional

from pydantic import Field
from openhands.sdk.tool import Action, Observation, ToolAnnotations, ToolDefinition, ToolExecutor


class EvidenceAction(Action):
    operation: Literal["state", "list_files", "read_source", "hypothesize", "relate", "retract", "assess", "edit_test", "finish"]
    path: str = ""
    start_line: int = Field(default=1, ge=1)
    end_line: int = Field(default=100, ge=1)
    statement: str = Field(default="", max_length=8000)
    prediction: str = Field(default="", max_length=8000)
    evidence_ids: list[str] = Field(default_factory=list, max_length=30)
    hypothesis_id: Optional[str] = None
    source_id: str = ""
    target_id: str = ""
    relation: str = "supports"
    rationale: str = Field(default="", max_length=8000)
    old_text: str = Field(default="", max_length=100000)
    new_text: str = Field(default="", max_length=100000)


class EvidenceObservation(Observation):
    """Evidence, policy feedback or a recorded edit; no caller-provided observations."""


class EvidenceExecutor(ToolExecutor):
    def __init__(self, graph):
        self.graph = graph

    def __call__(self, action: EvidenceAction, conversation=None) -> EvidenceObservation:
        try:
            op = action.operation
            if op == "state":
                result = self.graph.state()
            elif op == "list_files":
                files = sorted(self.graph.snapshot()["files"])
                if action.path and action.path != ".":
                    prefix = self.graph._relative(action.path)
                    files = [p for p in files if p == prefix or p.startswith(prefix.rstrip("/") + "/")]
                result = dict(files=files[:200], truncated=len(files) > 200,
                              note="Narrow path to a directory when truncated")
            elif op == "read_source":
                result = self.graph.inspect_source(action.path, action.start_line, action.end_line)
            elif op == "hypothesize":
                result = self.graph.propose(statement=action.statement, prediction=action.prediction,
                    evidence_ids=action.evidence_ids, candidate_path=action.path)
            elif op == "relate":
                result = self.graph.relate(action.source_id, action.relation, action.target_id, action.rationale)
            elif op == "retract":
                result = self.graph.retract(action.hypothesis_id, action.rationale)
            elif op in ("assess", "finish"):
                result = self.graph.assess("finish" if op == "finish" else "repair", action.hypothesis_id)
            else:
                result = self.graph.edit_test(old_text=action.old_text, new_text=action.new_text,
                                             hypothesis_id=action.hypothesis_id)
            return EvidenceObservation.from_text(json.dumps(result))
        except (ValueError, OSError, UnicodeError) as exc:
            return EvidenceObservation.from_text(json.dumps(dict(error=str(exc))), is_error=True)


class EvidenceTool(ToolDefinition):
    name = "evidence_graph"

    @classmethod
    def create(cls, conv_state=None, *, graph):
        return [cls(description=(
            "Inspect source, maintain a versioned evidence graph, and edit only the configured test. "
            "Use list_files/read_source to analyze, then edit_test to create tests. Validate every edit "
            "with validate_and_classify_tests. For failures, hypothesize with the latest validation ID, "
            "a source evidence ID matching candidate path, and a concrete prediction explaining why "
            "the proposed repair should make the focal suite pass. Assess before repair. Use relate "
            "to record supporting or contradicting evidence; dependency relations are model inferences. "
            "Retract contradicted hypotheses explicitly. Finish only after fresh executed passing tests. "
            "Graph sufficiency checks operational obligations, not semantic correctness. "
            "Do not remove tests, weaken assertions, or change their intended behavior."),
            action_type=EvidenceAction, observation_type=EvidenceObservation,
            annotations=ToolAnnotations(readOnlyHint=False, destructiveHint=False),
            executor=EvidenceExecutor(graph))]

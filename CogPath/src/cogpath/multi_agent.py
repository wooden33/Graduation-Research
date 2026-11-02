"""Deterministic collaboration state over a versioned EvidenceGraph.

Agents submit proposals. Executors own observations; a passing review is not a
proof of a contract. Additional schema lives in an opt-in graph extension so
legacy single-agent graphs and summaries remain readable.
"""
from __future__ import annotations

import hashlib
import json
import re
import time
import uuid
from pathlib import Path

from .assertion_analysis import assertion_catalog


ROLES = ("analyst", "implementer", "challenger")


class BudgetExceeded(RuntimeError):
    """A logical model-call, execution or wall-clock allowance was exhausted."""


class Collaboration:
    def __init__(self, graph, *, max_calls: int = 24, max_validations: int = 12,
                 max_challenges: int = 3, timeout_seconds: int = 600):
        if any(type(n) is not int or n <= 0 for n in (max_calls, max_validations, max_challenges, timeout_seconds)):
            raise ValueError("Collaboration budgets must be positive integers")
        self.graph = graph
        self.state = graph.data.setdefault("collaboration", dict(schema_version=1, obligations=[], reviews=[],
            challenges=[], tasks=[], runs=[]))
        if self.state["schema_version"] != 1:
            raise ValueError("Unsupported collaboration extension")
        self.started = time.monotonic()
        self.timeout = timeout_seconds
        self.run = dict(id=uuid.uuid4().hex, max_calls=max_calls, calls=0, max_validations=max_validations,
            validations=0, max_challenges=max_challenges, challenges=0, status="running", role_calls={r: 0 for r in ROLES})
        self.state["runs"].append(self.run)
        self.active_task = None
        self.graph.save()

    def remaining_seconds(self) -> float:
        return max(0.0, self.timeout - (time.monotonic() - self.started))

    def charge(self, kind: str, role: str = "") -> None:
        if self.remaining_seconds() <= 0 or self.run[kind] >= self.run["max_" + kind]:
            raise BudgetExceeded(kind + " or wall-clock budget exhausted")
        self.run[kind] += 1
        if kind == "calls":
            self.run["role_calls"][role] += 1
        self.graph.save()

    def event(self, kind: str, **fields) -> dict:
        node = self.graph._node(kind, "controller", run_id=self.run["id"], **fields)
        self.graph.save()
        return node

    def latest_validation(self) -> dict | None:
        revision = self.graph.snapshot()["revision"]
        nodes = [n for n in self.graph.data["nodes"] if n["kind"] == "validation" and
                 n["revision"] == revision and n["stable_workspace"]]
        return nodes[-1] if nodes else None

    def catalog(self) -> list[dict]:
        target = self.graph.workspace / self.graph.test_file
        return assertion_catalog(target.read_text()) if target.is_file() else []

    def add_plan(self, items: list[dict]) -> list[dict]:
        if self.state["obligations"]:
            raise ValueError("The accepted obligation set is frozen; it cannot be weakened or replaced")
        if not isinstance(items, list) or not 1 <= len(items) <= 8:
            raise ValueError("Submit 1..8 critical obligations")
        accepted = []
        for item in items:
            required = {"statement", "precondition", "action", "expected_relation", "basis_ids", "basis_quote", "basis_kind"}
            if not isinstance(item, dict) or set(item) != required:
                raise ValueError("Each obligation needs exactly: " + ", ".join(sorted(required)))
            if any(not isinstance(item[k], str) or not item[k].strip() for k in required - {"basis_ids"}):
                raise ValueError("Obligation text must be nonempty")
            if item["basis_kind"] not in ("documented", "source_inference"):
                raise ValueError("basis_kind is documented or source_inference")
            if not isinstance(item["basis_ids"], list) or not item["basis_ids"]:
                raise ValueError("Cite actual source-read IDs")
            sources = [self.graph.node(e) for e in item["basis_ids"]]
            current = self.graph.snapshot()["files"]
            if any(s["kind"] != "source" or current.get(s["path"]) != s["content_sha256"] for s in sources):
                raise ValueError("Every basis ID must be current source evidence")
            matching = [s for s in sources if s["kind"] == "source" and
                current.get(s["path"]) == s["content_sha256"] and item["basis_quote"] in s["text"]]
            if not matching:
                raise ValueError("Basis quote must occur in current cited source evidence")
            if item["basis_kind"] == "documented":
                documented = False
                for source in matching:
                    raw = (self.graph.workspace / source["path"]).read_text()
                    documented |= Path(source["path"]).suffix in (".md", ".txt", ".rst") or any(
                        item["basis_quote"] in comment for comment in re.findall(r"/\*\*.*?\*/", raw, re.S))
                if not documented:
                    raise ValueError("Documented basis must quote documentation or a JavaDoc comment")
            accepted.append(item)
        for item in accepted:
            node = self.graph._node("assertion_obligation", "model_inference", **item, critical=True,
                                    origin_agent="analyst")
            self.state["obligations"].append(node["id"])
            for evidence in item["basis_ids"]:
                self.graph._edge(node["id"], "grounded_in", evidence, origin="model_inference")
        self.graph.save()
        return [self.graph.node(i) for i in self.state["obligations"]]

    def review(self, mappings: list[dict]) -> dict:
        if not isinstance(mappings, list):
            raise ValueError("mappings must be a list")
        catalog = {a["id"]: a for a in self.catalog()}
        seen = set()
        for mapping in mappings:
            if not isinstance(mapping, dict) or set(mapping) != {"obligation_id", "assertion_id", "rationale"}:
                raise ValueError("Map obligation_id, assertion_id and rationale")
            if mapping["obligation_id"] not in self.state["obligations"] or mapping["obligation_id"] in seen:
                raise ValueError("Unknown or duplicate obligation")
            if mapping["assertion_id"] not in catalog or not isinstance(mapping["rationale"], str) or not mapping["rationale"].strip():
                raise ValueError("Cite an actual current AST assertion and rationale")
            if catalog[mapping["assertion_id"]]["vacuous"]:
                raise ValueError("Trivial constant/self-comparison assertion is not acceptable")
            if catalog[mapping["assertion_id"]]["ambiguous_trace"]:
                raise ValueError("Stack trace cannot distinguish overlapping assertion lines; leave this mapping missing and request reformatting")
            seen.add(mapping["obligation_id"])
        revision = self.graph.snapshot()["revision"]
        node = self.graph._node("assertion_review", "model_inference", revision=revision,
            origin_agent="analyst", mappings=mappings, assertions=list(catalog.values()),
            missing=[i for i in self.state["obligations"] if i not in seen])
        self.state["reviews"].append(node["id"])
        for mapping in mappings:
            self.graph._edge(mapping["obligation_id"], "reviewed_by", node["id"], origin="model_inference")
        self.graph.save()
        return node

    def current_review(self) -> dict | None:
        revision = self.graph.snapshot()["revision"]
        reviews = [self.graph.node(i) for i in self.state["reviews"] if self.graph.node(i)["revision"] == revision]
        return reviews[-1] if reviews else None

    def mapping(self, obligation_id: str) -> dict:
        review = self.current_review()
        if not review:
            raise ValueError("Current assertion review is missing")
        matches = [m for m in review["mappings"] if m["obligation_id"] == obligation_id]
        if not matches:
            raise ValueError("Obligation has no assertion mapping")
        return next(a for a in review["assertions"] if a["id"] == matches[-1]["assertion_id"])

    def task(self, role: str, phase: str, **fields) -> dict:
        if role not in ROLES:
            raise ValueError("Unknown role")
        task = dict(id=uuid.uuid4().hex, role=role, phase=phase, status="pending",
            revision=self.graph.snapshot()["revision"], **fields)
        self.active_task = task
        self.state["tasks"].append(task)
        self.event("collaboration_task", task_id=task["id"], role=role, phase=phase,
                   revision=task["revision"], details=fields)
        return task

    def require(self, role: str, phases: tuple[str, ...]) -> dict:
        task = self.active_task
        if not task or task["status"] != "pending" or task["role"] != role or task["phase"] not in phases:
            raise ValueError("Operation is not allowed for the active role/task")
        if task["revision"] != self.graph.snapshot()["revision"]:
            raise ValueError("Task revision is stale")
        return task

    def complete_task(self, result: dict) -> None:
        self.active_task.update(status="submitted", result=result)
        self.graph.save()

    def assessment(self) -> dict:
        finish = self.graph.assess("finish", record=False)
        gaps = list(finish["missing_obligations"])
        if not self.state["obligations"]:
            gaps.append("behavior_obligations")
        review = self.current_review()
        if not review:
            gaps.append("current_assertion_review")
        elif review["missing"]:
            gaps.append("missing_assertion_mappings")
        revision = self.graph.snapshot()["revision"]
        for oid in self.state["obligations"]:
            obligation = self.graph.node(oid)
            if obligation["basis_kind"] != "documented":
                gaps.append("unverified_basis:" + oid)
            snapshot = self.graph.snapshot()["files"]
            if not all(self.graph.node(e)["content_sha256"] == snapshot.get(self.graph.node(e)["path"])
                       for e in obligation["basis_ids"]):
                gaps.append("stale_basis:" + oid)
            checks = [self.graph.node(i) for i in self.state["challenges"] if
                      self.graph.node(i)["obligation_id"] == oid and self.graph.node(i)["revision"] == revision]
            if not checks or checks[-1]["outcome"] != "detected":
                gaps.append("challenge_required:" + oid)
            elif not self._artifacts_intact(checks[-1]):
                gaps.append("challenge_artifact_integrity:" + oid)
        return dict(sufficient=not gaps, missing_obligations=gaps, revision=revision,
                    qualification="Documented/mapped/challenged under declared scope; not semantic proof")

    def _artifacts_intact(self, challenge):
        try:
            if not challenge["artifacts"]:
                return False
            for artifact in challenge["artifacts"]:
                path = (self.graph.path.parent / artifact["path"]).resolve()
                path.relative_to(self.graph.path.parent.resolve())
                if hashlib.sha256(path.read_bytes()).hexdigest() != artifact["sha256"]:
                    return False
            return True
        except (OSError, KeyError, ValueError):
            return False

    @classmethod
    def inspect(cls, graph) -> dict:
        """Read-only assessment in the host; no new run or budget is created."""
        if "collaboration" not in graph.data:
            return dict(sufficient=False, missing_obligations=["collaboration_state"])
        view = cls.__new__(cls)
        view.graph, view.state = graph, graph.data["collaboration"]
        return view.assessment()

    def finish(self, status: str) -> dict:
        self.run.update(status=status, elapsed_seconds=round(time.monotonic() - self.started, 3))
        self.graph.save()
        summary = dict(schema_version=1, **self.run, assessment=self.assessment(),
            obligations=len(self.state["obligations"]), tasks=len(self.state["tasks"]))
        (self.graph.path.parent / "multi-agent-summary.json").write_text(json.dumps(summary, indent=2) + "\n")
        (self.graph.path.parent / "tasks.jsonl").write_text("".join(json.dumps(task) + "\n" for task in self.state["tasks"]))
        (self.graph.path.parent / "assertions.json").write_text(json.dumps(dict(
            obligations=[self.graph.node(i) for i in self.state["obligations"]],
            reviews=[self.graph.node(i) for i in self.state["reviews"]]), indent=2) + "\n")
        return summary

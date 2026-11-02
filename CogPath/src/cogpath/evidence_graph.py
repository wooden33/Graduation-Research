"""Versioned evidence and explicit action obligations for isolated agent runs.

This is an operational policy, not a proof of root cause or patch correctness.
Only executors create observations; model-proposed relations remain inferences.
The module uses the standard library and never invokes a model or build tool.
"""
from __future__ import annotations

import difflib
import hashlib
import json
import os
import time
import uuid
import xml.etree.ElementTree as ET
from pathlib import Path
from typing import Optional, Union


IGNORED_DIRS = {".git", "target", ".m2", ".openhands-home", "__pycache__", ".gradle"}
RELATIONS = {"supports", "contradicts", "data_depends_on", "control_depends_on", "calls"}


def _digest(value):
    return hashlib.sha256(json.dumps(value, sort_keys=True).encode()).hexdigest()


class EvidenceGraph:
    """Persist a graph and enforce bounded, inspectable repair obligations."""

    def __init__(self, *, workspace: Union[str, Path], test_file: str,
                 graph_path: Union[str, Path], mode: str = "gate"):
        if mode not in ("observe", "gate"):
            raise ValueError("Evidence mode must be observe or gate")
        self.workspace = Path(workspace).resolve()
        self.path = Path(graph_path)
        self.mode = mode
        self.test_file = self._relative(test_file)
        self.path.parent.mkdir(parents=True, exist_ok=True)
        if self.path.exists():
            self.data = json.loads(self.path.read_text(encoding="utf-8"))
            if self.data.get("schema_version") != 1 or self.data.get("test_file") != self.test_file:
                raise ValueError("Incompatible evidence graph or target test")
            if self.data["mode"] != mode:
                raise ValueError("Evidence policy cannot change during continuation")
        else:
            files = self.snapshot()["files"]
            self.data = dict(schema_version=1, mode=mode, test_file=self.test_file,
                baseline_protected={p: h for p, h in files.items() if p != self.test_file},
                nodes=[], edges=[], decisions=[])
            self.save()

    def _relative(self, name):
        path = Path(name)
        if path.is_absolute() or ".." in path.parts:
            raise ValueError("Use a workspace-relative path without traversal")
        resolved = (self.workspace / path).resolve()
        resolved.relative_to(self.workspace)
        if any(part in IGNORED_DIRS for part in path.parts):
            raise ValueError("Generated, cache and repository metadata are not source evidence")
        return path.as_posix()

    def snapshot(self) -> dict:
        """Content identity excludes generated builds, credentials and agent caches."""
        files = {}
        for root, directories, names in os.walk(self.workspace, followlinks=False):
            directories[:] = sorted(d for d in directories if d not in IGNORED_DIRS)
            for directory in list(directories):
                link = Path(root) / directory
                if link.is_symlink():
                    files[link.relative_to(self.workspace).as_posix()] = _digest(os.readlink(link))
                    directories.remove(directory)
            for name in sorted(names):
                path = Path(root) / name
                rel = path.relative_to(self.workspace).as_posix()
                if name == ".git":
                    continue
                content = os.readlink(path).encode() if path.is_symlink() else path.read_bytes()
                files[rel] = hashlib.sha256(content).hexdigest()
        return dict(revision=_digest(files), files=files)

    def save(self) -> None:
        temporary = self.path.with_suffix(".tmp")
        temporary.write_text(json.dumps(self.data, indent=2, sort_keys=True, allow_nan=False) + "\n",
                             encoding="utf-8")
        temporary.replace(self.path)

    def _node(self, kind, origin, **fields):
        node = dict(id=uuid.uuid4().hex, kind=kind, origin=origin,
                    created_ms=int(time.time() * 1000), **fields)
        self.data["nodes"].append(node)
        return node

    def node(self, node_id: str) -> dict:
        for node in self.data["nodes"]:
            if node["id"] == node_id:
                return node
        raise ValueError("Unknown evidence/hypothesis ID: " + str(node_id))

    def _edge(self, source, relation, target, origin="executor", **fields):
        self.node(source)
        self.node(target)
        edge = dict(source=source, relation=relation, target=target, origin=origin, **fields)
        if edge not in self.data["edges"]:
            self.data["edges"].append(edge)

    def inspect_source(self, path: str, start_line: int = 1, end_line: int = 100) -> dict:
        rel = self._relative(path)
        if not 1 <= start_line <= end_line or end_line - start_line >= 200:
            raise ValueError("Read between 1 and 200 source lines per call")
        source = self.workspace / rel
        if source.stat().st_size > 2 * 1024 * 1024:
            raise ValueError("Source file exceeds 2 MiB")
        raw = source.read_bytes()
        lines = raw.decode("utf-8").splitlines()
        if start_line > len(lines):
            raise ValueError("Start line exceeds source length")
        text = "\n".join(lines[start_line - 1:end_line])
        if len(text) > 24000:
            raise ValueError("Source excerpt exceeds 24000 characters; narrow the range")
        node = self._node("source", "file_read", path=rel, start_line=start_line,
            end_line=min(end_line, len(lines)), text=text,
            content_sha256=hashlib.sha256(raw).hexdigest(), revision=self.snapshot()["revision"])
        self.save()
        return node

    def record_validation(self, *, payload: dict, command: list[str], started_ms: int,
                          before: dict, stdout: str = "", stderr: str = "", test_class: str,
                          test_summary: Optional[dict] = None, authority: str = "agent_tool") -> dict:
        """Called by trusted validation executors, never by agent action parameters."""
        after = self.snapshot()
        summary = test_summary or self._fresh_tests(test_class, started_ms)
        artifact_dir = self.path.parent / "evidence-artifacts"
        artifact_dir.mkdir(exist_ok=True)
        artifact_name = uuid.uuid4().hex + ".json"
        artifact = dict(command=list(command), started_ms=started_ms, payload=payload,
                        stdout=stdout, stderr=stderr, tests=summary)
        artifact_text = json.dumps(artifact, indent=2, sort_keys=True) + "\n"
        (artifact_dir / artifact_name).write_text(artifact_text, encoding="utf-8")
        node = self._node("validation", "execution", revision=before["revision"],
            started_ms=started_ms,
            stable_workspace=before == after, command=list(command), authority=authority,
            artifact="evidence-artifacts/" + artifact_name,
            artifact_sha256=hashlib.sha256(artifact_text.encode()).hexdigest(),
            exit_code=payload["exit_code"], timed_out=payload["evidence"].get("timed_out", False),
            tests=summary, classification=payload.get("classification"),
            classification_error=payload.get("classification_error"))
        for report in payload["evidence"].get("report_failures", []):
            details = dict(report)
            details["failure_kind"] = details.pop("kind", "unknown")
            failure = self._node("test_failure", "execution", revision=before["revision"], **details)
            self._edge(failure["id"], "observed_in", node["id"])
        for patch in self.data["nodes"]:
            if patch["kind"] == "patch" and patch["after_revision"] == node["revision"]:
                self._edge(patch["id"], "validated_by", node["id"])
                if patch["hypothesis_id"] and node["stable_workspace"] and node["exit_code"] not in (0, None):
                    self._edge(node["id"], "contradicts", patch["hypothesis_id"],
                               rationale="The repair did not achieve the required focal-suite-pass prediction")
        self.save()
        return node

    def _fresh_tests(self, test_class, started_ms):
        totals = dict(report_found=False, tests=0, failures=0, errors=0, skipped=0, cases=[])
        for path in sorted((self.workspace / "target/surefire-reports").glob("TEST-*.xml")):
            if path.stat().st_mtime_ns // 1_000_000 < started_ms:
                continue
            try:
                root = ET.parse(path).getroot()
                suites = list(root.iter("testsuite"))
                for suite in suites:
                    if suite.get("name", "").split(".")[-1] != test_class:
                        continue
                    counts = {key: int(suite.get(key, "0")) for key in ("tests", "failures", "errors", "skipped")}
                    if any(value < 0 for value in counts.values()):
                        continue
                    totals["report_found"] = True
                    for key, count in counts.items():
                        totals[key] += count
                    totals["cases"].extend(dict(name=case.get("name", ""),
                        skipped=case.find("skipped") is not None,
                        failed=case.find("failure") is not None or case.find("error") is not None)
                        for case in suite.findall("testcase"))
            except (ET.ParseError, ValueError, OSError):
                continue
        return totals

    def propose(self, *, statement: str, prediction: str, evidence_ids: list[str],
                candidate_path: str) -> dict:
        if not statement.strip() or not prediction.strip() or not evidence_ids:
            raise ValueError("A hypothesis needs a statement, testable prediction and evidence IDs")
        candidate = self._relative(candidate_path)
        for evidence_id in evidence_ids:
            if self.node(evidence_id)["kind"] not in ("source", "validation", "test_failure"):
                raise ValueError("Hypotheses must cite tool observations, not other hypotheses")
        hypothesis = self._node("hypothesis", "model_inference", statement=statement,
            prediction=prediction, candidate_path=candidate, evidence_ids=list(dict.fromkeys(evidence_ids)),
            revision=self.snapshot()["revision"], status="active")
        for evidence_id in hypothesis["evidence_ids"]:
            self._edge(evidence_id, "supports", hypothesis["id"], origin="model_inference")
        self.save()
        return hypothesis

    def relate(self, source_id: str, relation: str, target_id: str, rationale: str) -> dict:
        if relation not in RELATIONS or not rationale.strip():
            raise ValueError("A supported relation and explicit rationale are required")
        self._edge(source_id, relation, target_id, origin="model_inference", rationale=rationale)
        self.save()
        return dict(relation=relation, status="inferred; not a verified dependency or causal proof")

    def retract(self, hypothesis_id: str, reason: str) -> dict:
        hypothesis = self.node(hypothesis_id)
        if hypothesis["kind"] != "hypothesis" or not reason.strip():
            raise ValueError("Retract a hypothesis with a reason")
        hypothesis.update(status="retracted", retraction_reason=reason)
        self.save()
        return hypothesis

    def _validation_intact(self, node):
        try:
            artifact = (self.path.parent / node["artifact"]).resolve()
            artifact.relative_to((self.path.parent / "evidence-artifacts").resolve())
            return hashlib.sha256(artifact.read_bytes()).hexdigest() == node["artifact_sha256"]
        except (OSError, ValueError):
            return False

    def assess(self, phase: str = "repair", hypothesis_id: Optional[str] = None,
               record: bool = True) -> dict:
        if phase not in ("repair", "finish"):
            raise ValueError("Phase must be repair or finish")
        snapshot = self.snapshot()
        current = snapshot["revision"]
        protected = {p: h for p, h in snapshot["files"].items() if p != self.test_file}
        missing = []
        if protected != self.data["baseline_protected"]:
            missing.append("protected_workspace_changed")
        validations = [n for n in self.data["nodes"] if n["kind"] == "validation"
                       and n["revision"] == current and n["stable_workspace"]]
        latest = validations[-1] if validations else None
        if latest is None:
            missing.append("current_revision_validation")
        elif not self._validation_intact(latest):
            missing.append("validation_artifact_integrity")
        if phase == "finish":
            tests = latest["tests"] if latest else {}
            if (not latest or latest["exit_code"] != 0 or latest["timed_out"]
                    or not tests.get("report_found") or tests.get("tests", 0) <= tests.get("skipped", 0)
                    or tests.get("failures", 0) or tests.get("errors", 0)):
                missing.append("fresh_executed_passing_tests")
            decision = "finish" if not missing else "validate"
        else:
            if latest and (latest["exit_code"] in (0, None) or latest["timed_out"]):
                missing.append("reproduced_code_failure")
            category = (latest.get("classification") or {}).get("category") if latest else None
            if category in ("environment", "timeout"):
                missing.append("environment_or_timeout_requires_analysis")
            if latest and latest.get("classification_error"):
                missing.append("failure_classification_unavailable")
            hypothesis = self.node(hypothesis_id) if hypothesis_id else None
            if not hypothesis or hypothesis["kind"] != "hypothesis" or hypothesis.get("status") != "active":
                missing.append("active_hypothesis")
            else:
                if hypothesis["revision"] != current:
                    missing.append("current_revision_hypothesis")
                evidence = [self.node(e) for e in hypothesis["evidence_ids"]]
                if not latest or latest["id"] not in hypothesis["evidence_ids"]:
                    missing.append("latest_failure_citation")
                if not any(n["kind"] == "source" and n["path"] == hypothesis["candidate_path"]
                           and snapshot["files"].get(n["path"]) == n["content_sha256"] for n in evidence):
                    missing.append("current_candidate_source_citation")
                if any(e["target"] == hypothesis["id"] and e["relation"] == "contradicts"
                       for e in self.data["edges"]):
                    missing.append("unresolved_counterevidence")
            decision = "repair" if not missing else "analyze"
        result = dict(phase=phase, hypothesis_id=hypothesis_id, revision=current,
            sufficient=not missing, decision=decision, missing_obligations=missing,
            policy="operational obligations; not a correctness probability", mode=self.mode,
            created_ms=int(time.time() * 1000))
        if record:
            self.data["decisions"].append(result)
            self.save()
        return result

    def edit_test(self, *, old_text: str, new_text: str,
                  hypothesis_id: Optional[str] = None) -> dict:
        """The evidence-mode agent has no other editor or arbitrary shell tool."""
        target = self.workspace / self.test_file
        if target.resolve() != target.absolute():
            raise ValueError("The editable test path must not contain symlinks")
        if hypothesis_id and self.node(hypothesis_id)["kind"] != "hypothesis":
            raise ValueError("hypothesis_id must refer to a hypothesis")
        before = self.snapshot()
        if ({p: h for p, h in before["files"].items() if p != self.test_file}
                != self.data["baseline_protected"]):
            raise ValueError("Protected workspace changed; refusing an edit")
        content = target.read_text(encoding="utf-8") if target.exists() else ""
        if not new_text or new_text == old_text:
            raise ValueError("An edit must add nonempty content and change the file")
        if old_text and content.count(old_text) != 1:
            raise ValueError("old_text must match exactly once")
        if not old_text and content:
            raise ValueError("Empty old_text is only allowed when creating an empty/missing test")
        validations = [n for n in self.data["nodes"] if n["kind"] == "validation"]
        latest = validations[-1] if validations else None
        assessment = None
        if content:
            # One edit batch must be validated before another; failures require a hypothesis.
            if not latest or latest["revision"] != before["revision"] or not latest["stable_workspace"]:
                assessment = dict(sufficient=False, decision="validate",
                    missing_obligations=["current_revision_validation"], mode=self.mode)
            elif not self._validation_intact(latest):
                assessment = dict(sufficient=False, decision="validate",
                    missing_obligations=["validation_artifact_integrity"], mode=self.mode)
            elif latest["exit_code"] != 0:
                assessment = self.assess("repair", hypothesis_id)
            if assessment and not assessment["sufficient"] and self.mode == "gate":
                self.data["decisions"].append(dict(action="edit_test", blocked=True, **assessment))
                self.save()
                return dict(applied=False, assessment=assessment)
        updated = content.replace(old_text, new_text, 1) if old_text else new_text
        target.parent.mkdir(parents=True, exist_ok=True)
        target.write_text(updated, encoding="utf-8")
        after = self.snapshot()
        patch = self._node("patch", "editor", path=self.test_file,
            before_revision=before["revision"], after_revision=after["revision"],
            hypothesis_id=hypothesis_id, assessment=assessment,
            diff="".join(difflib.unified_diff(content.splitlines(True), updated.splitlines(True),
                                            fromfile=self.test_file, tofile=self.test_file)))
        if hypothesis_id:
            self._edge(hypothesis_id, "modified_by", patch["id"])
        self.save()
        return dict(applied=True, patch=patch, next_action="validate_and_classify_tests")

    def state(self) -> dict:
        return dict(mode=self.mode, test_file=self.test_file, revision=self.snapshot()["revision"],
            nodes=self.data["nodes"], edges=self.data["edges"], finish=self.assess("finish", record=False))

    def summary(self) -> dict:
        return dict(mode=self.mode, graph_file=self.path.name, nodes=len(self.data["nodes"]),
            edges=len(self.data["edges"]), decisions=len(self.data["decisions"]),
            blocked_edits=sum(d.get("blocked", False) for d in self.data["decisions"]),
            validations=sum(n["kind"] == "validation" for n in self.data["nodes"]),
            retracted_hypotheses=sum(n.get("status") == "retracted" for n in self.data["nodes"]),
            finish=self.assess("finish", record=False))

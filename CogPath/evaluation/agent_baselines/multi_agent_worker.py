"""Three real OpenHands conversations, global budget, AST review and isolated challenges."""
from __future__ import annotations

import hashlib
import csv
import json
import re
import shutil
import time
import xml.etree.ElementTree as ET
from pathlib import Path

from pydantic import Field, PrivateAttr
from openhands.sdk import Agent, Conversation, LLM, Tool
from openhands.sdk.context import AgentContext
from openhands.sdk.tool import Action, Observation, ToolDefinition, ToolExecutor, register_tool
from cogpath.assertion_analysis import instrument_assertion
from cogpath.evidence_graph import EvidenceGraph
from cogpath.multi_agent import BudgetExceeded, Collaboration, ROLES
from failure_tool import ValidateTestsAction, ValidateTestsTool
from multi_agent_prompts import ROLE_PROMPTS


class ControlledLLM(LLM):
    _collaboration = PrivateAttr(default=None)
    _role = PrivateAttr(default="")

    def completion(self, *args, **kwargs):
        self._collaboration.charge("calls", self._role)
        return super().completion(*args, **kwargs)


class CollaborationAction(Action):
    operation: str
    path: str = ""
    start_line: int = Field(default=1, ge=1)
    end_line: int = Field(default=100, ge=1)
    payload: dict = Field(default_factory=dict)


class CollaborationObservation(Observation):
    """Role-constrained controller feedback."""


class RoleExecutor(ToolExecutor):
    def __init__(self, worker, role):
        self.worker, self.role = worker, role

    def __call__(self, action, conversation=None):
        worker, graph, state = self.worker, self.worker.graph, self.worker.state
        try:
            task = state.require(self.role, ("plan", "diagnose", "review", "implement", "challenge"))
            if state.remaining_seconds() <= 0:
                raise BudgetExceeded("Wall-clock budget exhausted")
            op, data, submitted = action.operation, action.payload, False
            if op == "state":
                result = worker.context()
            elif op == "list_files":
                files = sorted(graph.snapshot()["files"])
                if action.path and action.path != ".":
                    prefix = graph._relative(action.path)
                    files = [p for p in files if p == prefix or p.startswith(prefix + "/")]
                result = dict(files=files[:200], truncated=len(files) > 200)
            elif op == "read_source":
                result = graph.inspect_source(action.path, action.start_line, action.end_line)
                result["origin_agent"] = self.role
                graph.save()
            elif op == "submit_plan":
                state.require(self.role, ("plan",))
                result = dict(obligations=state.add_plan(data["obligations"]))
                submitted = True
            elif op == "submit_review":
                state.require(self.role, ("review",))
                result = state.review(data["mappings"])
                submitted = True
            elif op == "submit_diagnosis":
                state.require(self.role, ("diagnose",))
                result = graph.propose(**data)
                if not graph.assess("repair", result["id"])["sufficient"]:
                    raise ValueError("Diagnosis must satisfy current repair obligations")
                worker.diagnosis = result["id"]
                submitted = True
            elif op == "edit_test":
                state.require(self.role, ("implement",))
                result = graph.edit_test(**data)
                submitted = result["applied"]
                if submitted:
                    result["patch"]["origin_agent"] = self.role
            elif op == "submit_challenge":
                state.require(self.role, ("challenge",))
                if set(data) != {"obligation_id", "old_text", "new_text", "rationale"}:
                    raise ValueError("Challenge needs obligation_id, old_text, new_text and rationale")
                if data["obligation_id"] != task["obligation_id"]:
                    raise ValueError("Challenge must target the assigned obligation")
                source = (graph.workspace / worker.source).read_text()
                if (not all(isinstance(v, str) and v.strip() for v in data.values()) or
                        len(data["new_text"]) > 4096 or data["old_text"] == data["new_text"] or
                        source.count(data["old_text"]) != 1):
                    raise ValueError("Submit one nonempty, distinct, unambiguous source replacement")
                from javalang.tokenizer import tokenize
                changed = source.replace(data["old_text"], data["new_text"], 1)
                if [t.value for t in tokenize(source)] == [t.value for t in tokenize(changed)]:
                    raise ValueError("Comment/whitespace-only changes are not behavior challenges")
                result = dict(proposal=data)
                submitted = True
            elif op == "report_unresolved":
                reason = data.get("reason")
                if not isinstance(reason, str) or not reason.strip():
                    raise ValueError("Provide an explicit unresolved reason")
                result = dict(unresolved=reason)
                submitted = True
            else:
                raise ValueError("Unknown collaboration operation")
            if submitted:
                state.complete_task(result)
                if conversation is not None:
                    conversation.pause()
            return CollaborationObservation.from_text(json.dumps(result))
        except (ValueError, KeyError, TypeError, OSError) as exc:
            state.event("collaboration_rejection", role=self.role, operation=action.operation, error=str(exc))
            return CollaborationObservation.from_text(json.dumps(dict(error=str(exc))), is_error=True)


class RoleTool(ToolDefinition):
    name = "collaboration"

    @classmethod
    def create(cls, conv_state=None, *, worker, role):
        return [cls(description="Read state/source and submit only the operation allowed by your active role/task. "
            "Use payload for obligation lists, mappings, diagnoses, edit arguments or challenge proposals. "
            "An accepted submission pauses this task. Never submit invented observations.",
            action_type=CollaborationAction, observation_type=CollaborationObservation,
            executor=RoleExecutor(worker, role))]


class MultiAgentWorker:
    def __init__(self, *, llm, graph: EvidenceGraph, failure_config: dict, source: str,
                 run_dir: Path, max_calls: int, timeout_seconds: int,
                 max_validations: int = 12, max_challenges: int = 3, task_text: str = ""):
        self.graph, self.root = graph, Path(run_dir)
        self.source = graph._relative(source)
        if self.source == graph.test_file or not self.source.endswith(".java"):
            raise ValueError("Challenge target must be focal production Java source")
        if graph.mode != "gate":
            raise ValueError("Multi-agent collaboration requires evidence gate mode")
        self.config = dict(failure_config)
        self.task_text = task_text
        if self.config.get("policy") != "rules":
            raise ValueError("First collaboration version uses local rules classification")
        self.state = Collaboration(graph, max_calls=max_calls, timeout_seconds=timeout_seconds,
                                   max_validations=max_validations, max_challenges=max_challenges)
        self.diagnosis = None
        self.conversations, self.models, self.event_files = {}, {}, []
        self.prompt_hashes = {r: hashlib.sha256(ROLE_PROMPTS[r].encode()).hexdigest() for r in ROLES}
        for role in ROLES:
            model = ControlledLLM(**dict(llm.model_dump(mode="python"), usage_id="multi-" + role, num_retries=0))
            model._collaboration, model._role = self.state, role
            self.models[role] = model
            tool = RoleTool.create(worker=self, role=role)[0]
            # Separate registry specs prevent the last registration from replacing other roles.
            tool_name = "collaboration_" + role
            register_tool(tool_name, tool)
            agent = Agent(llm=model, tools=[Tool(name=tool_name)], tool_concurrency_limit=1,
                include_default_tools=["ThinkTool"], agent_context=AgentContext(system_message_suffix=ROLE_PROMPTS[role]))
            role_dir = self.root / "agents" / role
            role_dir.mkdir(parents=True, exist_ok=True)
            handle = (role_dir / "events.jsonl").open("a", encoding="utf-8")
            self.event_files.append(handle)
            def callback(event, file=handle, origin=role):
                serialized = json.dumps(dict(role=origin, event=event.model_dump(mode="json", exclude_none=True))) + "\n"
                file.write(serialized)
                file.flush()
                with (self.root / "openhands.jsonl").open("a", encoding="utf-8") as combined:
                    combined.write(serialized)
            self.conversations[role] = Conversation(agent=agent, workspace=str(graph.workspace),
                persistence_dir=str(role_dir / "state"), callbacks=[callback],
                max_iteration_per_run=max_calls + 1, visualizer=None)

    def context(self) -> dict:
        revision = self.graph.snapshot()["revision"]
        coverage = [n for n in self.graph.data["nodes"] if n["kind"] == "coverage" and n["revision"] == revision]
        return dict(task=self.state.active_task, source=self.source, test_file=self.graph.test_file,
            graph=self.graph.state(), assertions=self.state.catalog(),
            obligations=[self.graph.node(i) for i in self.state.state["obligations"]],
            latest_validation=self.state.latest_validation(), diagnosis_id=self.diagnosis,
            review=self.state.current_review(), coverage=coverage[-1] if coverage else None, budget=self.state.run)

    def dispatch(self, role: str, phase: str, **fields) -> dict:
        if self.state.run["calls"] >= self.state.run["max_calls"]:
            raise BudgetExceeded("Global model budget exhausted")
        task = self.state.task(role, phase, **fields)
        conversation = self.conversations[role]
        conversation.send_message(json.dumps(dict(task=task, source=self.source,
            test_file=self.graph.test_file, original_task=self.task_text, context=self.context())))
        conversation.run()
        if task["status"] != "submitted":
            self.state.event("task_incomplete", task_id=task["id"], role=role)
            return {}
        return task["result"]

    def validate(self) -> dict:
        self.state.charge("validations")
        config = dict(self.config, evidence_graph=self.graph)
        config["maven_timeout_seconds"] = min(config["maven_timeout_seconds"], max(0.1, self.state.remaining_seconds()))
        tool = ValidateTestsTool.create(**config)[0]
        observation = tool.executor(ValidateTestsAction())
        payload = json.loads(observation.content[0].text)
        self.state.event("controller_validation", validation_id=payload["evidence_graph"]["validation_id"])
        self.record_coverage(payload["evidence_graph"]["validation_id"])
        return payload

    def record_coverage(self, validation_id: str) -> None:
        """Only current, unambiguous execution reports become measured coverage."""
        validation = self.graph.node(validation_id)
        report = self.graph.workspace / "target/jacoco/jacoco.csv"
        result = dict(status="missing", validation_id=validation_id, revision=validation["revision"])
        if report.is_file():
            if report.stat().st_mtime_ns // 1_000_000 < validation["started_ms"]:
                result["status"] = "stale"
            elif validation["exit_code"] != 0 or not validation["stable_workspace"]:
                result["status"] = "invalid_execution"
            else:
                try:
                    with report.open(encoding="utf-8-sig", newline="") as handle:
                        rows = [r for r in csv.DictReader(handle) if r.get("CLASS") == Path(self.source).stem]
                    if len(rows) != 1:
                        result["status"] = "missing_or_ambiguous_class"
                    else:
                        row = rows[0]
                        counts = {key.lower(): int(row[key]) for key in
                                  ("LINE_COVERED", "LINE_MISSED", "BRANCH_COVERED", "BRANCH_MISSED")}
                        if any(v < 0 for v in counts.values()):
                            raise ValueError("Negative coverage count")
                        artifact = self.root / "evidence-artifacts" / (validation_id + "-jacoco.csv")
                        artifact.parent.mkdir(exist_ok=True)
                        shutil.copyfile(report, artifact)
                        result.update(status="measured", package=row["PACKAGE"], **counts,
                            artifact=artifact.relative_to(self.root).as_posix(),
                            artifact_sha256=hashlib.sha256(artifact.read_bytes()).hexdigest())
                except (KeyError, ValueError, OSError) as exc:
                    result.update(status="invalid_report", error=str(exc))
        self.graph._node("coverage", "execution", **result)
        self.graph.save()

    def _sandbox_validation(self, workspace, graph_path):
        self.state.charge("validations")
        sandbox = EvidenceGraph(workspace=workspace, test_file=self.graph.test_file, graph_path=graph_path)
        config = dict(self.config, workspace=str(workspace), policy="rules", evidence_graph=sandbox,
            log_path=str(graph_path.parent / "classification.jsonl"))
        config["maven_timeout_seconds"] = min(config["maven_timeout_seconds"], max(0.1, self.state.remaining_seconds()))
        payload = json.loads(ValidateTestsTool.create(**config)[0].executor(ValidateTestsAction()).content[0].text)
        node = sandbox.node(payload["evidence_graph"]["validation_id"])
        raw_path = graph_path.parent / node["artifact"]
        raw = json.loads(raw_path.read_text())
        output = raw["stdout"] + "\n" + raw["stderr"]
        artifacts = [raw_path]
        # Surefire may capture probe output instead of forwarding it to Maven stdout.
        for report in (Path(workspace) / "target/surefire-reports").glob("TEST-*.xml"):
            try:
                if report.stat().st_mtime_ns // 1_000_000 < raw["started_ms"]:
                    continue
                root = ET.parse(report).getroot()
                if root.get("name", "").split(".")[-1] == self.config["test_class"]:
                    report_dir = graph_path.parent / "reports"
                    report_dir.mkdir(exist_ok=True)
                    preserved = report_dir / report.name
                    shutil.copyfile(report, preserved)
                    artifacts.append(preserved)
                    output += "\n" + "\n".join(n.text or "" for tag in ("system-out", "system-err") for n in root.iter(tag))
            except (ET.ParseError, OSError):
                continue
        return dict(payload=payload, node=node, output=output, finish=sandbox.assess("finish", record=False)), artifacts

    def challenge(self, proposal: dict) -> dict:
        self.state.charge("challenges")
        if not self.graph.assess("finish", record=False)["sufficient"]:
            raise ValueError("A challenge requires a passing canonical baseline")
        revision = self.graph.snapshot()["revision"]
        assertion = self.state.mapping(proposal["obligation_id"])
        cid = "Q-" + str(self.state.run["challenges"]) + "-" + self.state.run["id"][:8]
        directory = self.root / "challenges" / cid
        directory.mkdir(parents=True, exist_ok=False)
        workspace = directory / "workspace"
        shutil.copytree(self.graph.workspace, workspace, ignore=shutil.ignore_patterns(
            ".git", "target", ".m2", ".openhands-home", "__pycache__", ".gradle"))
        test = workspace / self.graph.test_file
        marker = "COGPATH_ASSERTION:" + cid
        test.write_text(instrument_assertion(test.read_text(), assertion, marker))
        baseline, artifacts = self._sandbox_validation(workspace, directory / "baseline" / "graph.json")
        outcome, mutant = "inconclusive", None
        reached = marker in baseline["output"]
        if baseline["finish"]["sufficient"] and reached:
            source = workspace / self.source
            raw = source.read_text()
            if raw.count(proposal["old_text"]) != 1:
                raise ValueError("Mutation recipe no longer matches focal source")
            source.write_text(raw.replace(proposal["old_text"], proposal["new_text"], 1))
            mutant, mutant_artifacts = self._sandbox_validation(workspace, directory / "mutant" / "graph.json")
            artifacts.extend(mutant_artifacts)
            if marker in mutant["output"]:
                if mutant["finish"]["sufficient"]:
                    outcome = "blind_spot"
                elif mutant["node"]["exit_code"] != 0 and not mutant["node"]["timed_out"]:
                    failures = mutant["payload"]["evidence"]["report_failures"]
                    expected = re.escape(Path(self.graph.test_file).name) + r":(" + "|".join(
                        str(n) for n in range(assertion["line"], assertion["end_line"] + 1)) + r")\)"
                    if any(f["test_name"] == assertion["test_method"] and
                           "assert" in f["exception_type"].lower() and re.search(expected, f["trace"]) for f in failures):
                        outcome = "detected"
        if revision != self.graph.snapshot()["revision"]:
            outcome = "inconclusive"
        evidence = [dict(path=p.relative_to(self.root).as_posix(), sha256=hashlib.sha256(p.read_bytes()).hexdigest())
                    for p in artifacts]
        node = self.graph._node("challenge", "execution", revision=revision,
            obligation_id=proposal["obligation_id"], assertion_id=assertion["id"], recipe=proposal,
            outcome=outcome, probe_reached=reached, artifacts=evidence, origin_agent="challenger",
            mutation_validity="Code-token change; behavioral interpretation is inferred, equivalence is not proved",
            qualification="Targeted mutation sensitivity; oracle semantics remain a model interpretation")
        self.graph._edge(proposal["obligation_id"], "challenged_by", node["id"])
        self.state.state["challenges"].append(node["id"])
        self.graph.save()
        return node

    def run(self) -> dict:
        status = "insufficient_evidence"
        try:
            while self.state.remaining_seconds() > 0:
                obligations = self.state.state["obligations"]
                if not obligations:
                    result = self.dispatch("analyst", "plan")
                elif not (self.graph.workspace / self.graph.test_file).is_file() or not (self.graph.workspace / self.graph.test_file).read_text().strip():
                    result = self.dispatch("implementer", "implement", reason="initial test suite")
                elif not self.state.latest_validation():
                    self.validate(); continue
                elif not self.graph.assess("finish", record=False)["sufficient"]:
                    latest = self.state.latest_validation()
                    category = (latest.get("classification") or {}).get("category")
                    if category in ("environment", "timeout") or latest.get("timed_out"):
                        status = "environment_blocked"; break
                    if latest["exit_code"] == 0:
                        if self.graph.assess("finish", record=False)["missing_obligations"] == ["fresh_executed_passing_tests"]:
                            result = self.dispatch("implementer", "implement", reason="No actual non-skipped focal tests executed")
                            if result.get("unresolved"):
                                status = "insufficient_evidence"; break
                            continue
                        status = "insufficient_evidence"; break
                    diagnosis = self.graph.node(self.diagnosis) if self.diagnosis else None
                    if not diagnosis or diagnosis["revision"] != latest["revision"]:
                        result = self.dispatch("analyst", "diagnose")
                    else:
                        result = self.dispatch("implementer", "implement", reason="repair actual failure")
                elif not self.state.current_review():
                    result = self.dispatch("analyst", "review")
                elif self.state.current_review()["missing"]:
                    result = self.dispatch("implementer", "implement", reason="missing assertion obligations",
                                           missing=self.state.current_review()["missing"])
                else:
                    assessment = self.state.assessment()
                    semantic_gaps = [g for g in assessment["missing_obligations"] if
                                     g.startswith(("unverified_basis:", "stale_basis:"))]
                    if semantic_gaps:
                        status = "specification_unresolved"; break
                    if assessment["sufficient"]:
                        status = "completed"; break
                    missing = [g.split(":", 1)[1] for g in assessment["missing_obligations"] if g.startswith("challenge_required:")]
                    if not missing:
                        break
                    oid = missing[0]
                    history = [self.graph.node(i) for i in self.state.state["challenges"] if self.graph.node(i)["obligation_id"] == oid]
                    if history and history[-1]["revision"] == assessment["revision"]:
                        if history[-1]["outcome"] != "blind_spot":
                            status = "insufficient_evidence"; break
                        result = self.dispatch("implementer", "implement", reason="observed assertion blind spot",
                                               challenge_id=history[-1]["id"], obligation_id=oid)
                    elif history and history[-1]["outcome"] == "blind_spot":
                        self.challenge(history[-1]["recipe"]); continue
                    else:
                        result = self.dispatch("challenger", "challenge", obligation_id=oid)
                        if "proposal" in result:
                            self.challenge(result["proposal"]); continue
                if result.get("unresolved"):
                    status = "specification_unresolved"; break
            else:
                status = "budget_exhausted"
        except BudgetExceeded as exc:
            status = "budget_exhausted"
            self.state.event("budget_exhausted", error=str(exc))
        except Exception as exc:
            if type(exc).__module__.startswith("javalang"):
                status = "insufficient_evidence"
            elif isinstance(exc, ImportError):
                status = "environment_blocked"
            else:
                status = "error"
            self.state.event("collaboration_error", error=type(exc).__name__ + ": " + str(exc))
        finally:
            for conversation in self.conversations.values():
                conversation.close()
            for handle in self.event_files:
                handle.close()
        summary = self.state.finish(status)
        summary["prompt_sha256"] = self.prompt_hashes
        summary["roles"] = {r: dict(conversation_id=str(self.conversations[r].id),
            metrics=self.models[r].metrics.model_dump(mode="json")) for r in ROLES}
        (self.root / "multi-agent-summary.json").write_text(json.dumps(summary, indent=2) + "\n")
        return summary

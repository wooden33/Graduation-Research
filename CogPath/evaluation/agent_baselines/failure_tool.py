"""Agent validation tool: fixed Maven command -> fresh evidence -> classification."""
from __future__ import annotations

import json
import os
import signal
import subprocess
import time
from pathlib import Path

from openhands.sdk.tool import Action, Observation, ToolAnnotations, ToolDefinition, ToolExecutor
from cogpath.failure_classification import FailureClassifier, failure_evidence


class ValidateTestsAction(Action):
    """No caller-supplied command, path, status or diagnostics."""


class ValidateTestsObservation(Observation):
    """Persistable validation and classification result."""


class ValidateTestsExecutor(ToolExecutor):
    def __init__(self, *, workspace, test_class, policy, endpoint, model,
                 timeout_seconds, maven_timeout_seconds, log_path, maven_command=None,
                 evidence_graph=None):
        self.workspace = Path(workspace).resolve()
        if not self.workspace.is_dir() or not test_class.replace("_", "").isalnum():
            raise ValueError("Invalid validation workspace or test class")
        self.test_class = test_class
        self.maven_timeout = maven_timeout_seconds
        self.classifier = FailureClassifier(policy=policy, endpoint=endpoint, model=model,
            timeout_seconds=timeout_seconds, log_path=log_path)
        self.calls = 0
        self.evidence_graph = evidence_graph
        self.maven_command = maven_command or ["mvn", "clean", "package", "-Dtest=" + test_class]

    def __call__(self, action, conversation=None):
        self.calls += 1
        before = self.evidence_graph.snapshot() if self.evidence_graph else None
        started = int(time.time() * 1000)
        timed_out = False
        process = None
        try:
            process = subprocess.Popen(self.maven_command,
                cwd=self.workspace, stdout=subprocess.PIPE, stderr=subprocess.PIPE,
                text=True, start_new_session=True)
            stdout, stderr = process.communicate(timeout=self.maven_timeout)
            exit_code = process.returncode
        except subprocess.TimeoutExpired:
            os.killpg(process.pid, signal.SIGKILL)
            stdout, stderr = process.communicate()
            exit_code, timed_out = -1, True
        except OSError as exc:
            stdout, stderr, exit_code = "", "Build tool could not start: " + str(exc), -1
        evidence = failure_evidence(stdout=stdout, stderr=stderr, exit_code=exit_code,
            timed_out=timed_out, workspace=self.workspace, test_class=self.test_class,
            started_ms=started)
        payload = dict(exit_code=exit_code, evidence=evidence, classification=None,
                       measurement="actual Maven invocation", tool_call=self.calls)
        try:
            if exit_code != 0:
                payload["classification"] = self.classifier.classify(evidence)
            self.classifier.record(dict(event="agent_validation", **payload))
        except Exception as exc:
            payload["classification_error"] = str(exc)
            self.classifier.record(dict(event="agent_validation_error", **payload))
        if self.evidence_graph is not None:
            node = self.evidence_graph.record_validation(payload=payload,
                command=self.maven_command, started_ms=started, before=before,
                stdout=stdout, stderr=stderr, test_class=self.test_class)
            payload["evidence_graph"] = dict(validation_id=node["id"], revision=node["revision"],
                tests=node["tests"], finish=self.evidence_graph.assess("finish", record=False))
        return ValidateTestsObservation.from_text(json.dumps(payload),
                                                   is_error="classification_error" in payload)


class ValidateTestsTool(ToolDefinition):
    name = "validate_and_classify_tests"

    @classmethod
    def create(cls, conv_state=None, **params):
        return [cls(description="Run the configured focal Maven test suite and classify actual failures. Use this after creating or editing tests and before repair. Follow returned repair guidance; do not delete tests, weaken assertions, or change production/build files to make tests pass. A classification error is not a diagnosis.",
            action_type=ValidateTestsAction, observation_type=ValidateTestsObservation,
            annotations=ToolAnnotations(readOnlyHint=False, destructiveHint=False),
            executor=ValidateTestsExecutor(**params))]

"""Run actual SDK conversations with scripted LLM responses, without network calls."""
import json
import os
import tempfile
import time
import unittest
from pathlib import Path
from unittest.mock import Mock, patch

from litellm import ModelResponse
from openhands.sdk import LLM
from openhands.sdk.llm import LLMResponse, Message
from openhands.sdk.llm.message import MessageToolCall
from openhands.sdk.llm.utils.metrics import MetricsSnapshot
import openhands_sdk_worker as worker


def response(index, tool, arguments):
    return LLMResponse(message=Message(role="assistant", content=[], tool_calls=[
        MessageToolCall(id="call-" + str(index), name=tool, arguments=json.dumps(arguments), origin="completion")]),
        metrics=MetricsSnapshot(), raw_response=ModelResponse(id="response-" + str(index)))


class Checks(unittest.TestCase):
    def run_worker(self, root, scripted):
        workspace = root / "workspace"; workspace.mkdir()
        (workspace / "Example.java").write_text("class Example {}")
        (root / "profile.json").write_text(json.dumps(dict(model="openai/test")))
        (root / "task.md").write_text("Create and validate the focal test using evidence_graph.")
        (root / "evidence-config.json").write_text(json.dumps(dict(workspace=str(workspace),
            test_file="ExampleTest.java", graph_path=str(root / "evidence-graph.json"), mode="gate")))
        (root / "failure-config.json").write_text(json.dumps(dict(workspace=str(workspace),
            test_class="ExampleTest", policy="rules", endpoint="unused", model="unused", timeout_seconds=30,
            maven_timeout_seconds=60, log_path=str(root / "repair-decisions.jsonl"))))
        def build(*args, **kwargs):
            reports = workspace / "target/surefire-reports"; reports.mkdir(parents=True)
            report = reports / "TEST-ExampleTest.xml"
            report.write_text('<testsuite name="ExampleTest" tests="1" failures="0" errors="0" skipped="0"/>')
            os.utime(report, ns=(time.time_ns() + 1000000000,) * 2)
            process = Mock(returncode=0); process.communicate.return_value = ("BUILD SUCCESS", "")
            return process
        argv = ["worker", "--workspace", str(workspace), "--task", str(root / "task.md"),
            "--profile", str(root / "profile.json"), "--event-log", str(root / "openhands.jsonl"),
            "--persistence", str(root / "state"), "--evidence-config", str(root / "evidence-config.json"),
            "--failure-config", str(root / "failure-config.json"), "--max-iterations", "8"]
        with patch("sys.argv", argv), patch.dict(os.environ, {"LLM_API_KEY": "dummy", "HOME": str(root / "home")}), \
             patch.object(LLM, "completion", side_effect=scripted), \
             patch("openhands.sdk.conversation.impl.local_conversation.LLMProfileStore"), \
             patch("failure_tool.subprocess.Popen", side_effect=build), patch("builtins.print"):
            return worker.main()

    def test_real_sdk_loop_records_tool_events_and_finishes_after_validation(self):
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            scripted = [response(1, "evidence_graph", dict(operation="edit_test", new_text="class ExampleTest {}")),
                response(2, "validate_and_classify_tests", {}), response(3, "evidence_graph", dict(operation="finish")),
                response(4, "finish", dict(message="Validated the focal suite"))]
            self.assertEqual(self.run_worker(root, scripted), 0)
            summary = json.loads((root / "openhands-summary.json").read_text())
            self.assertTrue(summary["evidence_graph"]["finish"]["sufficient"])
            events = [json.loads(line) for line in (root / "openhands.jsonl").read_text().splitlines()]
            self.assertTrue(any(e.get("tool_name") == "evidence_graph" for e in events))
            self.assertTrue(any(e.get("tool_name") == "validate_and_classify_tests" for e in events))

    def test_builtin_finish_cannot_report_gate_success_without_tests(self):
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            self.assertEqual(self.run_worker(root, [response(1, "finish", dict(message="done"))]), 1)
            summary = json.loads((root / "openhands-summary.json").read_text())
            self.assertFalse(summary["evidence_graph"]["finish"]["sufficient"])


if __name__ == "__main__":
    unittest.main(verbosity=2)

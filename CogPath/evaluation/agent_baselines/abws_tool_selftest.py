"""SDK/tool integration checks using synthetic coverage and a stubbed slice LLM.

PYTHONPATH=src /tmp/cogpath-uv-tools/openhands/bin/python evaluation/agent_baselines/abws_tool_selftest.py
"""

import json
import tempfile
import unittest
from pathlib import Path
from types import SimpleNamespace
from unittest.mock import Mock, patch

from openhands.sdk import Agent, Conversation, LLM, Tool
from openhands.sdk.llm import Message, TextContent
from openhands.sdk.tool import register_tool
from abws_tool import ABWSAction, ABWSTool, build_slicing_llm

ROOT = Path(__file__).resolve().parents[2]


def make_tool(workspace, llm):
    (workspace / "Example.java").write_text("class Example {\n int f(boolean b) { return b ? 1 : 0; }\n}\n")
    (workspace / "target/jacoco").mkdir(parents=True)
    (workspace / "target/jacoco/jacoco.csv").write_text(
        "CLASS,LINE_COVERED,LINE_MISSED,BRANCH_COVERED,BRANCH_MISSED\nExample,1,2,1,1\n")
    (workspace / "target/surefire-reports").mkdir()
    (workspace / "target/surefire-reports/TEST-ExampleTest.xml").write_text(
        '<testsuite name="ExampleTest" tests="2" failures="0" errors="0"/>')
    return ABWSTool.create(workspace=str(workspace), source="Example.java", class_name="Example",
        llm=llm, endpoint="http://127.0.0.1:8008", model="kev-latest",
        threshold_percent=50, timeout_seconds=30, log_path=str(workspace / "events.jsonl"),
        template_dir=ROOT / "src/cogpath/prompt_templates/slicer_templates")[0]


class ToolChecks(unittest.TestCase):
    def test_slice_metrics_are_independent(self):
        llm = LLM(model="openai/test", api_key="dummy")
        sliced = build_slicing_llm(llm)
        self.assertIsNot(llm.metrics, sliced.metrics)
        self.assertEqual(sliced.usage_id, "abws-backward-slicer")

    def test_gate_runs_original_slicer_only_when_approved_and_caches(self):
        for allowed in (False, True):
            with tempfile.TemporaryDirectory() as tmp:
                workspace = Path(tmp)
                llm = Mock()
                slice_result = dict(backward_slice_code=["return b ? 1 : 0;"], prerequisites={}, test_hint="Use true")
                llm.completion.return_value = SimpleNamespace(
                    raw_response=SimpleNamespace(usage=SimpleNamespace(prompt_tokens=10, completion_tokens=5)),
                    message=Message(role="assistant", content=[TextContent(text=json.dumps(slice_result))]))
                tool = make_tool(workspace, llm)
                executor = tool.executor
                with patch.object(executor.controller, "decide", return_value=dict(
                    should_slice=allowed, probability=.9 if allowed else .1, threshold=.5, latency_ms=1)) as decision:
                    result = executor(ABWSAction(target_start_line=2, target_end_line=2))
                    self.assertFalse(result.is_error, result.text)
                    body = json.loads(result.text)
                    self.assertEqual(body["should_slice"], allowed)
                    self.assertEqual(llm.completion.call_count, int(allowed))
                    self.assertEqual(executor.controller.slice_calls, int(allowed))
                    self.assertEqual(executor.invoker.tokens, 15 if allowed else 0)
                    if allowed:
                        self.assertEqual(body["slice"], slice_result)
                    cached = json.loads(executor(ABWSAction(target_start_line=2, target_end_line=2)).text)
                    self.assertTrue(cached["cached"])
                    self.assertEqual(decision.call_count, 1)

    def test_evidence_and_path_guards(self):
        with tempfile.TemporaryDirectory() as tmp:
            workspace = Path(tmp)
            tool = make_tool(workspace, Mock())
            for action in (ABWSAction(target_start_line=9, target_end_line=9),
                           ABWSAction(target_start_line=2, target_end_line=2, dependency_files=["../escape.java"])):
                self.assertTrue(tool.executor(action).is_error)
            (workspace / "target/jacoco/jacoco.csv").unlink()
            self.assertTrue(tool.executor(ABWSAction(target_start_line=2, target_end_line=2)).is_error)

    def test_installed_sdk_registers_and_initializes_tool(self):
        with tempfile.TemporaryDirectory() as tmp:
            workspace = Path(tmp)
            llm = LLM(model="openai/test", api_key="dummy")
            tool = make_tool(workspace, llm)
            register_tool(ABWSTool.name, tool)
            with patch("openhands.sdk.conversation.impl.local_conversation.LLMProfileStore"):
                conversation = Conversation(agent=Agent(llm=llm, tools=[Tool(name=ABWSTool.name)]),
                    workspace=str(workspace), visualizer=None)
            try:
                conversation.agent._initialize(conversation.state)
                self.assertIn(ABWSTool.name, conversation.agent.tools_map)
                schema = tool.action_type.model_json_schema()
                self.assertIn("target_start_line", schema["properties"])
            finally:
                conversation.close()


if __name__ == "__main__":
    unittest.main(verbosity=2)

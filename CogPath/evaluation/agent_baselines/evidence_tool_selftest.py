"""Real SDK tools and fixed-command execution with offline build/model stubs."""
import json
import os
import tempfile
import time
import unittest
from pathlib import Path
from unittest.mock import Mock, patch

from openhands.sdk import Agent, Conversation, LLM, Tool
from openhands.sdk.tool import register_tool
from cogpath.evidence_graph import EvidenceGraph
from evidence_tool import EvidenceAction, EvidenceTool
from failure_tool import ValidateTestsAction, ValidateTestsTool


class Checks(unittest.TestCase):
    def test_real_sdk_failure_hypothesis_edit_and_validation(self):
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp); workspace = root / "workspace"; workspace.mkdir()
            (workspace / "Example.java").write_text("class Example { int value() { return 1; } }")
            graph = EvidenceGraph(workspace=workspace, test_file="ExampleTest.java", graph_path=root / "evidence-graph.json")
            evidence = EvidenceTool.create(graph=graph)[0]
            validate = ValidateTestsTool.create(workspace=workspace, test_class="ExampleTest", policy="rules",
                endpoint="unused", model="unused", timeout_seconds=30, maven_timeout_seconds=60,
                log_path=root / "repair-decisions.jsonl", evidence_graph=graph)[0]
            for tool in (evidence, validate):
                register_tool(tool.name, tool)
            with patch("openhands.sdk.conversation.impl.local_conversation.LLMProfileStore"):
                conversation = Conversation(agent=Agent(llm=LLM(model="openai/test", api_key="dummy"),
                    tools=[Tool(name=EvidenceTool.name), Tool(name=ValidateTestsTool.name)]),
                    workspace=str(workspace), persistence_dir=str(root / "state"), visualizer=None)
            self.addCleanup(conversation.close)
            conversation.agent._initialize(conversation.state)
            self.assertEqual(set(conversation.agent.tools_map),
                             {EvidenceTool.name, ValidateTestsTool.name, "finish", "think"})
            def call(**kwargs):
                observation = evidence.executor(EvidenceAction(**kwargs))
                self.assertFalse(observation.is_error, observation)
                return json.loads(observation.content[0].text)
            self.assertIn("Example.java", call(operation="list_files", path=".")["files"])
            call(operation="edit_test", new_text="class ExampleTest { int x = broken(); }")
            process = Mock(returncode=1); process.communicate.return_value = ("COMPILATION ERROR cannot find symbol", "")
            with patch("failure_tool.subprocess.Popen", return_value=process):
                failure = json.loads(validate.executor(ValidateTestsAction()).content[0].text)
            self.assertFalse(call(operation="edit_test", old_text="broken()", new_text="1")["applied"])
            source = call(operation="read_source", path="Example.java", start_line=1, end_line=1)
            hypothesis = call(operation="hypothesize", path="Example.java", statement="Use the actual API",
                prediction="The focal suite should pass when the fixture uses the supported value",
                evidence_ids=[source["id"], failure["evidence_graph"]["validation_id"]])
            self.assertTrue(call(operation="assess", hypothesis_id=hypothesis["id"])["sufficient"])
            call(operation="edit_test", old_text="broken()", new_text="1", hypothesis_id=hypothesis["id"])
            def build(*args, **kwargs):
                reports = workspace / "target/surefire-reports"; reports.mkdir(parents=True)
                (reports / "TEST-ExampleTest.xml").write_text('<testsuite name="ExampleTest" tests="1" failures="0" errors="0" skipped="0"/>')
                os.utime(reports / "TEST-ExampleTest.xml", ns=(time.time_ns() + 1000000000,) * 2)
                success = Mock(returncode=0); success.communicate.return_value = ("BUILD SUCCESS", "")
                return success
            with patch("failure_tool.subprocess.Popen", side_effect=build):
                passed = json.loads(validate.executor(ValidateTestsAction()).content[0].text)
            self.assertTrue(passed["evidence_graph"]["finish"]["sufficient"], passed)
            self.assertTrue(call(operation="finish")["sufficient"])
            error = evidence.executor(EvidenceAction(operation="read_source", path="../../escape"))
            self.assertTrue(error.is_error)


if __name__ == "__main__":
    unittest.main(verbosity=2)

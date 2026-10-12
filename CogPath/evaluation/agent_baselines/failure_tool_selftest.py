"""Real OpenHands SDK registration; subprocess and decision services are stubs."""
import json
import subprocess
import tempfile
import unittest
from pathlib import Path
from types import SimpleNamespace
from unittest.mock import Mock, patch

from openhands.sdk import Agent, Conversation, LLM, Tool
from openhands.sdk.tool import register_tool
from failure_tool import ValidateTestsAction, ValidateTestsTool


def make_tool(workspace, policy='rules'):
    return ValidateTestsTool.create(workspace=workspace, test_class='ExampleTest', policy=policy,
        endpoint='http://127.0.0.1:8008', model='kev-latest', timeout_seconds=30,
        maven_timeout_seconds=60, log_path=str(Path(workspace)/'events.jsonl'))[0]


class Checks(unittest.TestCase):
    def test_sdk_registration_and_execution(self):
        with tempfile.TemporaryDirectory() as tmp:
            tool=make_tool(tmp); register_tool(ValidateTestsTool.name, tool)
            llm=LLM(model='openai/test',api_key='dummy')
            with patch('openhands.sdk.conversation.impl.local_conversation.LLMProfileStore'):
                conversation=Conversation(agent=Agent(llm=llm,tools=[Tool(name=ValidateTestsTool.name)]),
                    workspace=tmp,visualizer=None)
            try:
                conversation.agent._initialize(conversation.state)
                self.assertIn(ValidateTestsTool.name,conversation.agent.tools_map)
                process=Mock(returncode=1); process.communicate.return_value=('COMPILATION ERROR','')
                with patch('failure_tool.subprocess.Popen',return_value=process) as run:
                    result=tool.executor(ValidateTestsAction())
                body=json.loads(result.content[0].text)
                self.assertFalse(result.is_error)
                self.assertEqual(body['classification']['category'],'compile')
                self.assertEqual(run.call_args.args[0],['mvn','clean','package','-Dtest=ExampleTest'])
                self.assertEqual(run.call_args.kwargs['cwd'],Path(tmp).resolve())
            finally: conversation.close()

    def test_timeout_kills_group_and_service_failure_is_not_a_diagnosis(self):
        with tempfile.TemporaryDirectory() as tmp:
            tool=make_tool(tmp)
            process=Mock(pid=123,returncode=-9)
            process.communicate.side_effect=[subprocess.TimeoutExpired('mvn',60),('partial','')]
            with patch('failure_tool.subprocess.Popen',return_value=process), patch('failure_tool.os.killpg') as kill:
                result=tool.executor(ValidateTestsAction())
            self.assertEqual(json.loads(result.content[0].text)['classification']['category'],'timeout')
            kill.assert_called_once()
            tool=make_tool(tmp,'jev')
            process=Mock(returncode=1); process.communicate.return_value=('AssertionError','')
            with patch('failure_tool.subprocess.Popen',return_value=process), \
                 patch.object(tool.executor.classifier,'classify',side_effect=RuntimeError('unavailable')):
                result=tool.executor(ValidateTestsAction())
            self.assertTrue(result.is_error)
            body=json.loads(result.content[0].text)
            self.assertIsNone(body['classification']); self.assertIn('classification_error',body)

    def test_success_and_environment(self):
        with tempfile.TemporaryDirectory() as tmp:
            tool=make_tool(tmp)
            process=Mock(returncode=0); process.communicate.return_value=('BUILD SUCCESS','')
            with patch('failure_tool.subprocess.Popen',return_value=process), \
                 patch.object(tool.executor.classifier,'classify') as classify:
                result=tool.executor(ValidateTestsAction())
            classify.assert_not_called()
            self.assertIsNone(json.loads(result.content[0].text)['classification'])
            with patch('failure_tool.subprocess.Popen',side_effect=FileNotFoundError('mvn')):
                result=tool.executor(ValidateTestsAction())
            self.assertEqual(json.loads(result.content[0].text)['classification']['action'],'defer')


if __name__=='__main__':unittest.main(verbosity=2)

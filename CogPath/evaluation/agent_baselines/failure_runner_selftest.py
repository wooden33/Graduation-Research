"""Run the actual adapter orchestration with stubbed Docker/Maven and temp subjects."""
import json
import sys
import tempfile
import unittest
from pathlib import Path
from types import SimpleNamespace
from unittest.mock import patch

import openhands_runner as runner


class Checks(unittest.TestCase):
    def test_initial_and_repair_keep_classifier_config_and_mount_tool(self):
        with tempfile.TemporaryDirectory() as tmp:
            root=Path(tmp); subject=root/'subject'; source=subject/'src/main/java/x/Example.java'
            test=subject/'src/test/java/x/ExampleTest.java'; source.parent.mkdir(parents=True)
            source.write_text('class Example {}'); test.parent.mkdir(parents=True); test.write_text('class ExampleTest {}')
            run_dir=root/'run'
            profile=dict(model='openai/test',base_url='http://127.0.0.1:4000',api_key='dummy',litellm_params={})
            commands=[]
            def execute(command,**kwargs):
                commands.append(command)
                if command[0]=='mvn': kwargs['stdout'].write('COMPILATION ERROR\n')
                return SimpleNamespace(returncode=0 if command[0]=='docker' else 1)
            common=['runner','--project','Dummy','--class','Example','--workflow','cogpath',
                '--openhands-python','/tmp/cogpath-uv-tools/openhands/bin/python']
            with patch.object(runner,'_find_class',return_value={}), \
                 patch.object(runner,'_subject_paths',return_value=(subject,source,test)), \
                 patch.object(runner,'_model_profile',return_value=profile), \
                 patch.object(runner.subprocess,'run',side_effect=execute), \
                 patch.object(runner.FailureClassifier,'classify',return_value={'category':'compile','action':'repair_api'}) as classify, \
                 patch('builtins.print'):
                with patch.object(sys,'argv',common+['--run-dir',str(run_dir),'--failure-classification-policy','jev']):
                    self.assertEqual(runner.main(),1)
                self.assertEqual(classify.call_count,1)
                task=(run_dir/'task.md').read_text()
                self.assertIn('validate_and_classify_tests',task)
                config=json.loads((run_dir/'failure-config.json').read_text())
                self.assertEqual(config['policy'],'jev')
                command=commands[0]
                self.assertEqual(command[command.index('--network')+1],'host')
                self.assertIn('--failure-config',command)
                self.assertTrue(any('dst=/cogpath-src,readonly' in item for item in command))
                self.assertTrue((run_dir/'failure_tool.py').is_file())
                metadata=json.loads((run_dir/'run.json').read_text())
                self.assertEqual(metadata['final_failure_classification']['category'],'compile')
                with patch.object(sys,'argv',common+['--repair-run-dir',str(run_dir)]):
                    self.assertEqual(runner.main(),1)
                metadata=json.loads((run_dir/'run.json').read_text())
                repair=Path(metadata['latest_repair_run'])
                self.assertEqual(json.loads((repair/'failure-config.json').read_text())['policy'],'jev')
                self.assertIn('validate_and_classify_tests',(repair/'task.md').read_text())
                self.assertNotIn('Remove only the listed',(repair/'task.md').read_text())


if __name__=='__main__':unittest.main(verbosity=2)

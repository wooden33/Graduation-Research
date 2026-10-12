"""Failure protocol and actual workflow methods with temporary files/stub execution.

Run from CogPath: PYTHONPATH=src python3 evaluation/failure_classification_selftest.py
No Maven or paid model calls.
"""
import ast
import json
import os
import tempfile
import threading
import time
import unittest
from http.server import BaseHTTPRequestHandler, HTTPServer
from pathlib import Path
from types import SimpleNamespace
from unittest.mock import Mock

from cogpath.failure_classification import FailureClassifier, CATEGORIES, failure_evidence, rule_category
from cogpath.config_validation import normalise_and_validate, ConfigError
from cogpath.run_label import report_label

ROOT = Path(__file__).resolve().parents[1]


def workflow_class():
    tree = ast.parse((ROOT / 'src/cogpath/unit_test_generator.py').read_text())
    cls = next(n for n in tree.body if isinstance(n, ast.ClassDef) and n.name == 'UnitTestGenerator')
    wanted = {'validate_test', 'fix_failed_tests', 'build_prompt_for_fixing', 'build_prompt'}
    methods = [n for n in cls.body if isinstance(n, ast.FunctionDef) and n.name in wanted]
    ns = dict(os=os, failure_evidence=failure_evidence, CommandExecutor=Mock(), PromptBuilder=Mock(),
              failed_test_to_string=lambda entry: json.dumps(entry))
    exec(compile(ast.fix_missing_locations(ast.Module(body=[ast.ClassDef(name='Workflow', bases=[], keywords=[], body=methods,
         decorator_list=[])], type_ignores=[])), 'actual-workflow-methods', 'exec'), ns)
    return ns['Workflow'], ns


class Checks(unittest.TestCase):
    def test_rules_and_fresh_reports(self):
        for text, category in [('COMPILATION ERROR', 'compile'), ('AssertionError', 'assertion'),
            ('NullPointerException', 'runtime'), ('Could not resolve dependencies', 'environment'),
            ('unrecognized output', 'unknown')]:
            self.assertEqual(rule_category(failure_evidence(stderr=text)), category)
        self.assertEqual(rule_category(failure_evidence(timed_out=True)), 'timeout')
        with tempfile.TemporaryDirectory() as tmp:
            path = Path(tmp) / 'target/surefire-reports/TEST-ExampleTest.xml'
            path.parent.mkdir(parents=True)
            path.write_text('<testsuite name="x.ExampleTest"><testcase name="bad"><error type="X">trace</error></testcase></testsuite>')
            start = int(time.time() * 1000) - 2000
            evidence = failure_evidence(workspace=tmp, test_class='ExampleTest', started_ms=start)
            self.assertEqual(rule_category(evidence), 'runtime')
            os.utime(path, (1, 1))
            self.assertEqual(failure_evidence(workspace=tmp, test_class='ExampleTest', started_ms=start)['report_failures'], [])

    def test_jev_protocol_errors_and_override(self):
        class Handler(BaseHTTPRequestHandler):
            answer = None
            def log_message(self, *args): pass
            def do_POST(self):
                payload = json.loads(self.rfile.read(int(self.headers['Content-Length'])))
                self.server.payload = payload
                self.send_response(200); self.end_headers()
                self.wfile.write(json.dumps({'answers': {'failure_type': self.answer}}).encode())
        server = HTTPServer(('127.0.0.1', 0), Handler)
        thread = threading.Thread(target=server.serve_forever, daemon=True); thread.start()
        try:
            with tempfile.TemporaryDirectory() as tmp:
                ctl = FailureClassifier(policy='jev', endpoint='http://127.0.0.1:'+str(server.server_port), log_path=Path(tmp)/'events.jsonl')
                Handler.answer = dict(type='choice', choice='assertion', probabilities={k: float(k=='assertion') for k in CATEGORIES})
                result = ctl.classify(failure_evidence(stdout='expected 2 but 3'))
                self.assertEqual(result['action'], 'inspect_oracle')
                self.assertEqual(set(server.payload['questions']['failure_type']['criteria']), set(CATEGORIES))
                result = ctl.classify(failure_evidence(stdout='Could not resolve dependencies'))
                self.assertFalse(result['automatic_repair']); self.assertTrue(result['rule_override'])
                for invalid in (dict(type='choice', choice='invented', probabilities={}),
                    dict(type='choice', choice='assertion', probabilities={k: True for k in CATEGORIES})):
                    Handler.answer = invalid
                    with self.assertRaises(RuntimeError): ctl.classify(failure_evidence())
                events = [json.loads(line) for line in (Path(tmp)/'events.jsonl').read_text().splitlines()]
                self.assertIn('error', events[-1])
        finally:
            server.shutdown(); server.server_close(); thread.join()

    def test_actual_validate_rolls_back_and_injects_classification(self):
        cls, ns = workflow_class()
        with tempfile.TemporaryDirectory() as tmp:
            test = Path(tmp)/'ExampleTest.java'; test.write_text('original')
            gen = cls(); gen.test_code_file = str(test); gen.test_code_command_dir = tmp
            gen.test_execution_command = 'stub'; gen.current_coverage = (.2, .1)
            gen.failed_test_runs = []; gen.failure_classifier = FailureClassifier()
            gen.add_new_test_to_test_file = Mock(return_value=('candidate', 1, 2))
            ns['CommandExecutor'].run_command.return_value = ('COMPILATION ERROR', '', 1, int(time.time()*1000), 10)
            result = gen.validate_test({'test_name':'bad','test_code':'bad'})
            self.assertEqual(result['classification']['category'], 'compile')
            self.assertEqual(test.read_text(), 'original')
            gen.source_code_file='Source.java'; gen.project_dir=tmp; gen.language='java'; gen.fix_type=''
            gen.build_prompt_for_fixing()
            kwargs=ns['PromptBuilder'].call_args.kwargs
            self.assertIn('repair_api', kwargs['failed_test_runs'])
            self.assertEqual(len(gen.failed_test_runs), 1)
            gen.failure_classifier.classify=Mock(side_effect=RuntimeError('service failed'))
            with self.assertRaises(RuntimeError): gen.validate_test({'test_name':'next'})
            self.assertEqual(test.read_text(), 'original')
            self.assertEqual(len(gen.failed_test_runs), 2)
            self.assertIn('classification_error',gen.failed_test_runs[-1])

    def test_actual_repair_preserves_queue_and_defers_environment(self):
        cls, ns = workflow_class(); gen=cls()
        blocked=dict(code={},classification={'automatic_repair':False})
        pending=dict(code={'test_name':'bad'},classification={'automatic_repair':True})
        gen.failed_test_runs=[blocked,pending]; gen.deferred_test_runs=[]
        gen.failure_classifier=FailureClassifier(); gen.build_prompt_for_fixing=Mock(return_value={})
        gen.generate_test_by_prompt_llm=Mock(side_effect=RuntimeError('generator unavailable'))
        with self.assertRaises(RuntimeError): gen.fix_failed_tests('f',1)
        self.assertEqual(gen.failed_test_runs,[pending]); self.assertEqual(gen.deferred_test_runs,[blocked])
        gen.generate_test_by_prompt_llm=Mock(return_value=({},10)); gen._extract_tests_from_response=Mock(return_value=[])
        self.assertEqual(gen.fix_failed_tests('f',1),([],10)); self.assertEqual(gen.failed_test_runs,[pending])
        gen._extract_tests_from_response=Mock(return_value=[{'test_name':'fixed'}]); gen.validate_test=Mock(return_value={'status':'PASS'})
        self.assertEqual(gen.fix_failed_tests('f',1)[0][0]['status'],'PASS'); self.assertFalse(gen.failed_test_runs)

    def test_prompt_scope_and_generation_preserve_pending_failures(self):
        cls, ns = workflow_class(); gen=cls()
        first=dict(code={'test_name':'first'},classification={'category':'compile'})
        second=dict(code={'test_name':'second'},classification={'category':'runtime'})
        gen.failed_test_runs=[first,second]
        for name in ('project_dir','source_code_file','test_code_file','language'):
            setattr(gen,name,'stub')
        gen.fix_type=''
        gen.build_prompt_for_fixing([first])
        text=ns['PromptBuilder'].call_args.kwargs['failed_test_runs']
        self.assertIn('first',text); self.assertNotIn('second',text)
        for name in ('code_coverage_report','included_files','additional_instructions','lines_missed',
                     'branch_missed','path_history','test_dependencies','constraint_solver','backward_slicer'):
            setattr(gen,name,None)
        gen.logger=Mock()
        gen.build_prompt('baseline')
        text=ns['PromptBuilder'].call_args.kwargs['failed_test_runs']
        self.assertIn('first',text); self.assertIn('second',text)
        self.assertEqual(gen.failed_test_runs,[first,second]); gen.logger.error.assert_not_called()

    def test_config_and_labels(self):
        self.assertTrue(report_label({'model':'test','failure_classification_policy':'jev'}).endswith('jevrepair'))
        raw=dict(project_directory='.',source_code_file='X.java',test_code_file='XTest.java',
            code_coverage_report_path='coverage.csv',test_execution_command='mvn test',model='test',
            use_constraints=False,use_backward_slice=False,fix_type="")
        cfg, _=normalise_and_validate(dict(raw,failure_classification_policy='jev'))
        self.assertEqual(cfg['failure_classification_model'],'kev-latest')
        for override in ({'failure_classification_policy':'bad'}, {'failure_classification_policy':'jev','failure_classification_endpoint':'bad'},
                         {'failure_classification_timeout_seconds':0}):
            with self.assertRaises(ConfigError): normalise_and_validate(dict(raw,**override))


if __name__=='__main__': unittest.main(verbosity=2)

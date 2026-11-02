"""Targeted stdlib checks for mutation evaluation; no LLM, Java or Maven calls."""

from contextlib import redirect_stdout, redirect_stderr
import ast
import io
import json
import logging
from pathlib import Path
import sys
import tempfile
from types import SimpleNamespace
import unittest
from unittest.mock import patch

sys.path.insert(0, str(Path(__file__).resolve().parents[1] / "src"))

from cogpath import mutation  # noqa: E402


def report_text(statuses, target="example.Focal"):
    return '<mutations>' + ''.join(
        '<mutation status="{}" detected="{}"><mutatedClass>{}</mutatedClass></mutation>'.format(
            status, str(status in {"KILLED", "TIMED_OUT", "NON_VIABLE", "MEMORY_ERROR", "RUN_ERROR"}).lower(), target,
        ) for status in statuses
    ) + '</mutations>'


class MutationChecks(unittest.TestCase):
    def setUp(self):
        self.temp = tempfile.TemporaryDirectory()
        self.root = Path(self.temp.name)
        self.project = self.root / "project"
        self.project.mkdir()
        self.pom = self.project / "pom.xml"
        self.pom.write_text('<project xmlns="http://maven.apache.org/POM/4.0.0"><modelVersion>4.0.0</modelVersion>'
                            '<groupId>example</groupId><artifactId>fixture</artifactId><version>1</version></project>')
        self.source = self.project / "src/main/java/example/Focal.java"
        self.source.parent.mkdir(parents=True)
        self.source.write_text('package example; public class Focal {}')
        self.test = self.project / "src/test/java/example/FocalTest.java"
        self.test.parent.mkdir(parents=True)
        self.test.write_text('package example; public class FocalTest {}')
        self.xml = self.root / "mutations.xml"
        self.output = self.root / "evaluation"

    def tearDown(self):
        self.temp.cleanup()

    def parse(self, statuses, target="example.Focal"):
        self.xml.write_text(report_text(statuses, target))
        return mutation.parse_pit_report(self.xml, "example.Focal")

    def args(self, *extra):
        return mutation.build_parser().parse_args([
            'run', '--project-dir', str(self.project), '--source-file', str(self.source),
            '--test-file', str(self.test), '--output-dir', str(self.output), *extra,
        ])

    def evaluate(self, args=None, runner=None):
        with redirect_stdout(io.StringIO()), patch('cogpath.mutation.shutil.which', return_value='/usr/bin/mvn'):
            with patch('cogpath.mutation.run_command', side_effect=runner or self.success):
                return mutation.evaluate(args or self.args())

    def success(self, command, cwd, env, log, timeout):
        if command[-1] == 'test':
            reports = cwd / 'target/surefire-reports'
            reports.mkdir(parents=True)
            (reports / 'TEST-example.FocalTest.xml').write_text(
                '<testsuite tests="2" failures="0" errors="0" skipped="0"/>')
        else:
            reports = self.output / 'pit-reports'
            reports.mkdir()
            (reports / 'mutations.xml').write_text(report_text(['KILLED', 'NO_COVERAGE']))
        return 0

    def test_uncovered_and_timeouts_are_not_test_kills(self):
        result = self.parse(['KILLED', 'SURVIVED', 'NO_COVERAGE', 'NO_COVERAGE', 'TIMED_OUT'])
        self.assertEqual(result['mutation_score'], 20.0)
        self.assertEqual(result['pit_mutation_score'], 40.0)
        self.assertEqual(result['counts']['NO_COVERAGE'], 2)

    def test_no_mutations_is_not_zero_score(self):
        result = self.parse([])
        self.assertEqual(result['status'], 'no_mutations')
        self.assertIsNone(result['mutation_score'])

    def test_error_and_unfinished_results_have_no_scores(self):
        for status in mutation.ERROR_STATUSES:
            with self.subTest(status=status):
                result = self.parse(['KILLED', status])
                self.assertEqual(result['status'], 'incomplete')
                self.assertIsNone(result['mutation_score'])
                self.assertIsNone(result['pit_mutation_score'])

    def test_scope_accepts_inner_classes_but_rejects_name_prefixes(self):
        self.assertEqual(self.parse(['KILLED'], 'example.Focal$Inner')['total_mutants'], 1)
        with self.assertRaises(ValueError):
            self.parse(['KILLED'], 'example.FocalOther')

    def test_corrupt_or_inconsistent_report_is_rejected(self):
        for xml in ('<notpit/>', '<mutations><mutation status="UNKNOWN" detected="false"/></mutations>',
                    '<mutations><mutation status="KILLED" detected="false"/></mutations>', '<mutations>'):
            self.xml.write_text(xml)
            with self.assertRaises((ValueError, mutation.ET.ParseError)):
                mutation.parse_pit_report(self.xml)

    def test_report_missing_class_is_rejected(self):
        self.xml.write_text('<mutations><mutation status="KILLED" detected="true"/></mutations>')
        with self.assertRaises(ValueError):
            mutation.parse_pit_report(self.xml)

    def test_snapshot_survives_original_test_cleanup(self):
        folder = self.root / 'artifacts'
        original = self.test.read_bytes()
        manifest = mutation.save_test_artifact(folder, 'Focal_control', {
            'project_directory': str(self.project), 'source_code_file': str(self.source),
            'test_code_file': str(self.test),
        })
        self.test.unlink()
        args = mutation.build_parser().parse_args([
            'run', '--artifact', str(manifest), '--output-dir', str(self.output),
        ])
        settings = mutation.resolve_inputs(args)
        self.assertEqual(Path(settings['test_file']).read_bytes(), original)
        self.assertEqual(settings['test_relative_path'], 'src/test/java/example/FocalTest.java')

    def test_orchestrator_preserves_suite_before_cleanup_without_loading_llm(self):
        source = Path(mutation.__file__).with_name('cogpath.py')
        tree = ast.parse(source.read_text())
        cls = next(node for node in tree.body if isinstance(node, ast.ClassDef) and node.name == 'Cogpath')
        methods = [node for node in cls.body if isinstance(node, ast.FunctionDef)
                   and node.name in {'write_provenance', 'cleanup_test_file'}]
        summary_arguments = {}
        def summary(**kwargs):
            summary_arguments.update(kwargs)
            return {}
        namespace = {
            '__package__': 'cogpath', 'os': mutation.os,
            'provenance': SimpleNamespace(write_run_provenance=lambda **kwargs: {}, write_run_summary=summary),
        }
        exec(compile(ast.Module(body=methods, type_ignores=[]), str(source), 'exec'), namespace)
        original = self.test.read_bytes()
        instance = SimpleNamespace(
            args=SimpleNamespace(project_directory=str(self.project), source_code_file=str(self.source),
                                 test_code_file=str(self.test), test_file_output_path=str(self.test)),
            test_gen=SimpleNamespace(current_coverage=(0.5, 0.25)),
            logger=logging.getLogger('mutation-selftest'), _test_file_snapshots={str(self.test): None},
        )
        namespace['write_provenance'](instance, str(self.root / 'artifacts'), report_file='Focal_control_test_results.html')
        namespace['cleanup_test_file'](instance)
        self.assertFalse(self.test.exists())
        manifest = Path(summary_arguments['extra']['generated_test_manifest'])
        data = json.loads(manifest.read_text())
        self.assertEqual((manifest.parent / data['test_file']).read_bytes(), original)

    def test_artifact_rejects_changed_source_or_test(self):
        manifest = mutation.save_test_artifact(self.root / 'artifacts', 'Focal_control', {
            'project_directory': str(self.project), 'source_code_file': str(self.source),
            'test_code_file': str(self.test),
        })
        self.source.write_text('package example; public class Focal { int changed; }')
        args = mutation.build_parser().parse_args([
            'run', '--artifact', str(manifest), '--output-dir', str(self.output),
        ])
        with self.assertRaises(ValueError):
            mutation.resolve_inputs(args)

    def test_external_snapshot_is_installed_at_original_test_path(self):
        external = self.root / 'external' / 'temporary-test.txt'
        external.parent.mkdir()
        external.write_text('package example; public class FocalTest { int generated; }')
        manifest = mutation.save_test_artifact(self.root / 'artifacts', 'Focal_control', {
            'project_directory': str(self.project), 'source_code_file': str(self.source),
            'test_code_file': str(self.test), 'test_file_output_path': str(external),
        })
        data = json.loads(manifest.read_text())
        self.assertEqual(data['test_relative_path'], 'src/test/java/example/FocalTest.java')
        self.assertEqual(data['test_class'], 'example.FocalTest')
        self.assertEqual((manifest.parent / data['test_file']).read_bytes(), external.read_bytes())
        self.assertNotIn('generated', self.test.read_text())

    def test_path_escape_is_rejected(self):
        with self.assertRaises(ValueError):
            mutation.resolve_inputs(self.args('--test-destination', '../../outside.java'))

    def test_dry_run_has_no_side_effects(self):
        self.assertEqual(self.evaluate(self.args('--dry-run')), 0)
        self.assertFalse(self.output.exists())

    def test_success_preserves_original_project_and_targets_only_selected_classes(self):
        before = {str(p.relative_to(self.project)): p.read_bytes() for p in self.project.rglob('*') if p.is_file()}
        self.assertEqual(self.evaluate(), 0)
        after = {str(p.relative_to(self.project)): p.read_bytes() for p in self.project.rglob('*') if p.is_file()}
        self.assertEqual(before, after)
        result = json.loads((self.output / 'mutation_summary.json').read_text())
        self.assertEqual(result['mutation_score'], 50.0)
        self.assertIn('50.0', (self.output / 'mutation_summary.csv').read_text())
        pom = mutation.ET.parse(self.output / 'workspace/pom.xml')
        ns = {'m': mutation.MAVEN_NS}
        config = pom.find('.//m:plugin/m:configuration', ns)
        self.assertEqual([x.text for x in config.find('m:targetClasses', ns)],
                         ['example.Focal', 'example.Focal$*'])
        self.assertEqual([x.text for x in config.find('m:targetTests', ns)],
                         ['example.FocalTest', 'example.FocalTest$*'])

    def test_baseline_failure_does_not_run_pit_or_emit_zero_score(self):
        calls = []
        def failure(*args):
            calls.append(args)
            return 1
        self.assertEqual(self.evaluate(runner=failure), 1)
        self.assertEqual(len(calls), 1)
        result = json.loads((self.output / 'mutation_summary.json').read_text())
        self.assertEqual(result['status'], 'failed')
        self.assertIsNone(result['mutation_score'])

    def test_zero_executed_tests_rejected(self):
        self.assertEqual(self.evaluate(runner=lambda *args: 0), 1)
        result = json.loads((self.output / 'mutation_summary.json').read_text())
        self.assertIn('at least one', result['error'])

    def test_partial_report_from_failed_pit_is_not_scored(self):
        def failure(command, *rest):
            self.success(command, *rest)
            return 0 if command[-1] == 'test' else 1
        self.assertEqual(self.evaluate(runner=failure), 1)
        result = json.loads((self.output / 'mutation_summary.json').read_text())
        self.assertTrue((self.output / 'pit-reports/mutations.xml').is_file())
        self.assertIsNone(result['mutation_score'])

    def test_timeout_is_a_failed_measurement(self):
        def timeout(command, *rest):
            raise mutation.subprocess.TimeoutExpired(command, 1)
        self.assertEqual(self.evaluate(runner=timeout), 1)
        result = json.loads((self.output / 'mutation_summary.json').read_text())
        self.assertEqual(result['status'], 'timed_out')
        self.assertIsNone(result['mutation_score'])

    def test_existing_outputs_are_not_reused(self):
        self.output.mkdir()
        (self.output / 'mutation_summary.json').write_text('{}')
        with self.assertRaises(ValueError):
            self.evaluate()

    def test_scope_override_is_rejected_by_cli(self):
        with redirect_stderr(io.StringIO()), self.assertRaises(SystemExit):
            mutation.main(['run', '--output-dir', str(self.output), '--define', 'targetTests=*'])

    def test_real_process_timeout_is_bounded(self):
        with self.assertRaises(mutation.subprocess.TimeoutExpired):
            mutation.run_command([sys.executable, '-c', 'import time; time.sleep(60)'],
                                 self.root, mutation.os.environ, self.root / 'process.log', 0.1)


if __name__ == '__main__':
    unittest.main()

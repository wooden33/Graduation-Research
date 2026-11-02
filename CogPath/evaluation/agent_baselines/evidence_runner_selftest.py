"""Actual single-case runner with isolated fixtures and stubbed Docker/Maven."""
import json
import os
import tempfile
import time
import unittest
from pathlib import Path
from types import SimpleNamespace
from unittest.mock import patch

import evidence_study
import openhands_runner as runner


class Checks(unittest.TestCase):
    def setUp(self):
        self.tmp = tempfile.TemporaryDirectory(); self.addCleanup(self.tmp.cleanup)
        self.root = Path(self.tmp.name)
        self.subject = self.root / "subject"
        self.source = self.subject / "src/main/java/x/Example.java"
        self.test = self.subject / "src/test/java/x/ExampleTest.java"
        self.source.parent.mkdir(parents=True); self.source.write_text("class Example {}")
        self.test.parent.mkdir(parents=True); self.test.write_text("class ExampleTest {}")
        self.python = self.root / "venv/bin/python"
        self.python.parent.mkdir(parents=True); self.python.touch()
        (self.root / "venv/lib/python3.12/site-packages").mkdir(parents=True)
        self.run_dir = self.root / "run"
        self.commands = []
        self.emit_tests = True
        self.profile = dict(model="openai/test", base_url="http://unused", api_key="dummy", litellm_params={})

    def execute(self, command, **kwargs):
        self.commands.append(command)
        if command[0] == "mvn":
            kwargs["stdout"].write("BUILD SUCCESS\n")
            if self.emit_tests:
                reports = Path(kwargs["cwd"]) / "target/surefire-reports"
                reports.mkdir(parents=True, exist_ok=True)
                report = reports / "TEST-ExampleTest.xml"
                report.write_text('<testsuite name="x.ExampleTest" tests="1" failures="0" errors="0" skipped="0"/>')
                os.utime(report, ns=(time.time_ns() + 1000000000,) * 2)
        return SimpleNamespace(returncode=0)

    def run_case(self, *args):
        with patch.object(runner, "_find_class", return_value={}), \
             patch.object(runner, "_subject_paths", return_value=(self.subject, self.source, self.test)), \
             patch.object(runner, "_model_profile", return_value=self.profile), \
             patch.object(runner.subprocess, "run", side_effect=self.execute), patch("builtins.print"):
            return runner.main(["--project", "Dummy", "--class", "Example",
                "--openhands-python", str(self.python), *args])

    def test_initial_and_repair_preserve_graph_artifacts_and_mode(self):
        self.assertEqual(self.run_case("--run-dir", str(self.run_dir), "--evidence-mode", "gate"), 0)
        metadata = json.loads((self.run_dir / "run.json").read_text())
        self.assertTrue(metadata["evidence_graph"]["finish"]["sufficient"])
        initial = (self.run_dir / "evidence-graph.json").read_text()
        self.assertEqual(json.loads(initial)["nodes"][-1]["authority"], "host_final")
        self.assertIn("--evidence-config", self.commands[0])
        self.assertTrue((self.run_dir / "evidence_tool.py").is_file())
        self.assertIn("Evidence Graph policy", (self.run_dir / "task.md").read_text())
        self.assertEqual(self.run_case("--repair-run-dir", str(self.run_dir)), 0)
        metadata = json.loads((self.run_dir / "run.json").read_text())
        repair = Path(metadata["latest_repair_run"])
        graph = json.loads((repair / "evidence-graph.json").read_text())
        self.assertEqual(graph["mode"], "gate")
        self.assertEqual(sum(n["kind"] == "validation" for n in graph["nodes"]), 2)
        for node in graph["nodes"]:
            if node["kind"] == "validation":
                self.assertTrue((repair / node["artifact"]).is_file())
        self.assertEqual((self.run_dir / "evidence-graph.json").read_text(), initial)
        self.assertEqual(json.loads((repair / "evidence-config.json").read_text())["mode"], "gate")

    def test_gate_rejects_build_success_without_executed_tests(self):
        self.emit_tests = False
        self.assertEqual(self.run_case("--run-dir", str(self.run_dir), "--evidence-mode", "gate"), 1)
        metadata = json.loads((self.run_dir / "run.json").read_text())
        self.assertEqual(metadata["final_maven_exit_code"], 0)
        self.assertFalse(metadata["evidence_graph"]["finish"]["sufficient"])

    def test_default_off_and_prepare_only_do_not_run_extra_work(self):
        self.assertEqual(self.run_case("--run-dir", str(self.run_dir)), 0)
        self.assertFalse((self.run_dir / "evidence-graph.json").exists())
        self.commands.clear()
        prepared = self.root / "prepared"
        self.assertEqual(self.run_case("--prepare-only", "--evidence-mode", "gate", "--run-dir", str(prepared)), 0)
        self.assertEqual(self.commands, [])
        self.assertEqual(json.loads((prepared / "evidence-graph.json").read_text())["nodes"], [])

    def test_manifest_resolution_and_factor_override_rejection(self):
        resolved = evidence_study.resolve(evidence_study.DEFAULT_STUDY, "gate")
        self.assertEqual(resolved["parameters"]["evidence_mode"], "gate")
        with patch.object(runner, "main", return_value=0) as invoke:
            self.assertEqual(evidence_study.main(["--variant", "gate", "--project", "Dummy", "--class", "Example", "--prepare-only"]), 0)
            self.assertEqual(invoke.call_args.kwargs["study_context"], resolved)
            self.assertIn("--prepare-only", invoke.call_args.args[0])
        with self.assertRaises(SystemExit), patch("sys.stderr"):
            evidence_study.main(["--variant", "gate", "--evidence-mode=off"])
        with self.assertRaises(SystemExit), patch("sys.stderr"):
            evidence_study.main(["--variant", "gate", "--project", "Dummy", "--class", "Example", "--evidence-m=off"])


if __name__ == "__main__":
    unittest.main(verbosity=2)

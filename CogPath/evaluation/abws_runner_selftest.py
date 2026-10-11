"""Regression check for manifest routing and the child's report filename.

Only the generator subprocess and project copy are stubbed; the actual runner,
manifest resolution, config serialization and completion gate execute locally.
"""

import configparser
import contextlib
import io
import json
import tempfile
import unittest
from pathlib import Path
from types import SimpleNamespace
from unittest.mock import patch

import experiment


class RunnerChecks(unittest.TestCase):
    def test_abws_child_and_completion_gate_agree_on_report_name(self):
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            dataset = root / "classes.csv"
            dataset.write_text("project,class,complexity\nJacksonXml-5f,StaxUtil,12\n")
            workspace = root / "workspace"
            workspace.mkdir()
            run_dir = root / "run"
            args = experiment.build_parser().parse_args([
                "run", "--study", str(Path(__file__).parent / "experiments/studies/abws.yaml"),
                "--variant", "abws", "--model", "deepseek-v4.1-flash",
                "--dataset", str(dataset), "--limit", "1", "--quiet", "--run-dir", str(run_dir)])
            def child(command, **kwargs):
                config = configparser.ConfigParser()
                config.read(command[-1])
                cfg = config["default"]
                self.assertEqual(cfg["slicing_policy"], "jev")
                self.assertEqual(cfg["report_filepath"], "StaxUtil_control_test_results.html")
                report = Path(cfg["result_directory"]) / cfg["report_filepath"]
                report.parent.mkdir(parents=True, exist_ok=True)
                report.write_text("stub child report; not a coverage result")
                return SimpleNamespace(returncode=0)
            with patch.object(experiment, "_copy_workspace_project", return_value=workspace), \
                    patch.object(experiment.subprocess, "run", side_effect=child), \
                    contextlib.redirect_stdout(io.StringIO()):
                self.assertEqual(experiment.cmd_run(args), 0)
            state = json.loads((run_dir / "tasks/JacksonXml-5f/StaxUtil/state.json").read_text())
            self.assertEqual(state["status"], "completed")
            self.assertTrue(state["report_exists"])


if __name__ == "__main__":
    unittest.main(verbosity=2)

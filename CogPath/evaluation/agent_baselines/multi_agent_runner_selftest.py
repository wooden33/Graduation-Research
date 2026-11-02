"""Runner configuration and final checks without Docker, Maven, SDK or a model."""
import json
import unittest
from pathlib import Path

import evidence_runner_selftest as fixtures
import evidence_study


class Checks(fixtures.Checks):
    def test_prepare_multi_records_config_and_study_resolves(self):
        self.assertEqual(self.run_case("--prepare-only", "--run-dir", str(self.run_dir),
            "--agent-architecture", "multi", "--evidence-mode", "gate"), 0)
        metadata = json.loads((self.run_dir / "run.json").read_text())
        self.assertEqual(metadata["agent_architecture"], "multi")
        config = json.loads((self.run_dir / "multi-agent-config.json").read_text())
        self.assertEqual(config["max_challenges"], 3)
        self.assertIn("Multi-agent execution policy", (self.run_dir / "task.md").read_text())
        self.assertEqual(self.commands, [])
        study = evidence_study.DEFAULT_STUDY.with_name("evidence_multi_agent.json")
        resolved = evidence_study.resolve(study, "multi_adaptive")
        self.assertEqual(resolved["parameters"]["agent_architecture"], "multi")

    def test_host_rejects_missing_collaboration_state_and_repair_inherits_mode(self):
        self.assertEqual(self.run_case("--run-dir", str(self.run_dir), "--agent-architecture", "multi",
                                      "--evidence-mode", "gate"), 1)
        metadata = json.loads((self.run_dir / "run.json").read_text())
        self.assertFalse(metadata["collaboration_assessment"]["sufficient"])
        self.assertIn("--multi-agent-config", self.commands[0])
        self.assertTrue((self.run_dir / "multi_agent_worker.py").is_file())
        self.assertEqual(self.run_case("--repair-run-dir", str(self.run_dir)), 1)
        metadata = json.loads((self.run_dir / "run.json").read_text())
        repair = metadata["latest_repair_run"]
        self.assertEqual(json.loads((Path(repair) / "run.json").read_text())["agent_architecture"], "multi")

    def test_multi_requires_gate_and_disallows_unbudgeted_slicing(self):
        with self.assertRaises(SystemExit):
            self.run_case("--prepare-only", "--run-dir", str(self.run_dir), "--agent-architecture", "multi")
        self.assertFalse(self.run_dir.exists())
        with self.assertRaises(SystemExit):
            self.run_case("--prepare-only", "--run-dir", str(self.run_dir), "--agent-architecture", "multi",
                          "--evidence-mode", "gate", "--workflow", "abws")


if __name__ == "__main__":
    unittest.main(verbosity=2)

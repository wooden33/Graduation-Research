"""Offline behavioral checks for evidence freshness, obligations and provenance."""
import json
import os
import tempfile
import time
import unittest
from pathlib import Path

from cogpath.evidence_graph import EvidenceGraph


class Checks(unittest.TestCase):
    def setUp(self):
        self.tmp = tempfile.TemporaryDirectory()
        self.addCleanup(self.tmp.cleanup)
        self.root = Path(self.tmp.name)
        self.workspace = self.root / "workspace"
        self.workspace.mkdir()
        (self.workspace / "Example.java").write_text("class Example { int value() { return 1; } }\n")
        self.graph = EvidenceGraph(workspace=self.workspace, test_file="ExampleTest.java",
                                   graph_path=self.root / "evidence-graph.json")
        self.graph.edit_test(old_text="", new_text="class ExampleTest { int v = broken(); }\n")

    def validation(self, exit_code=1, tests=None, **kwargs):
        payload = dict(exit_code=exit_code,
            evidence=dict(timed_out=False, report_failures=[dict(test_name="value", kind="failure",
                exception_type="AssertionError", message="wrong", trace="at ExampleTest.java:1")]),
            classification=dict(category="assertion") if exit_code else None)
        payload.update(kwargs)
        return self.graph.record_validation(payload=payload, command=["stub", "test"],
            started_ms=int(time.time() * 1000), before=self.graph.snapshot(), test_class="ExampleTest",
            stdout="raw command output", test_summary=tests)

    def hypothesis(self, validation):
        source = self.graph.inspect_source("Example.java", 1, 1)
        return self.graph.propose(statement="The fixture calls a nonexistent helper",
            prediction="Use the supported API so the focal suite passes",
            evidence_ids=[validation["id"], source["id"]], candidate_path="Example.java")

    def test_failure_repair_validation_and_reload(self):
        failure = self.validation()
        self.assertFalse(self.graph.assess("repair")["sufficient"])
        hypothesis = self.hypothesis(failure)
        self.assertTrue(self.graph.assess("repair", hypothesis["id"])["sufficient"])
        edit = self.graph.edit_test(old_text="broken()", new_text="1", hypothesis_id=hypothesis["id"])
        self.assertTrue(edit["applied"])
        self.assertFalse(self.graph.assess("finish")["sufficient"])
        result = self.validation(0, dict(report_found=True, tests=1, failures=0, errors=0, skipped=0))
        self.assertTrue(self.graph.assess("finish")["sufficient"])
        self.assertTrue((self.root / result["artifact"]).is_file())
        artifact = json.loads((self.root / result["artifact"]).read_text())
        self.assertEqual(artifact["stdout"], "raw command output")
        self.assertIn(dict(source=edit["patch"]["id"], relation="validated_by",
                           target=result["id"], origin="executor"), self.graph.data["edges"])
        restored = EvidenceGraph(workspace=self.workspace, test_file="ExampleTest.java",
                                 graph_path=self.graph.path)
        self.assertTrue(restored.assess("finish")["sufficient"])

    def test_gate_blocks_missing_citations_and_observe_records_same_interface(self):
        failure = self.validation()
        blocked = self.graph.edit_test(old_text="broken()", new_text="1")
        self.assertFalse(blocked["applied"])
        self.assertEqual(self.graph.summary()["blocked_edits"], 1)
        self.graph.mode = "observe"
        result = self.graph.edit_test(old_text="broken()", new_text="1")
        self.assertTrue(result["applied"])
        self.assertFalse(result["patch"]["assessment"]["sufficient"])
        self.assertEqual(failure["revision"], result["patch"]["before_revision"])

    def test_old_validation_and_old_hypothesis_cannot_authorize_a_new_revision(self):
        failure = self.validation()
        hypothesis = self.hypothesis(failure)
        self.graph.edit_test(old_text="broken()", new_text="1", hypothesis_id=hypothesis["id"])
        missing = self.graph.assess("repair", hypothesis["id"])["missing_obligations"]
        self.assertIn("current_revision_validation", missing)
        self.assertIn("current_revision_hypothesis", missing)
        self.assertFalse(self.graph.edit_test(old_text="1", new_text="2")["applied"])

    def test_counterevidence_retraction_and_failed_prediction(self):
        failure = self.validation()
        hypothesis = self.hypothesis(failure)
        self.graph.relate(failure["id"], "contradicts", hypothesis["id"], "Observed value refutes the claim")
        self.assertIn("unresolved_counterevidence", self.graph.assess("repair", hypothesis["id"])["missing_obligations"])
        self.graph.retract(hypothesis["id"], "The observed value contradicts the assumption")
        replacement = self.hypothesis(failure)
        self.graph.edit_test(old_text="broken()", new_text="1", hypothesis_id=replacement["id"])
        next_failure = self.validation()
        self.assertTrue(any(e["source"] == next_failure["id"] and e["target"] == replacement["id"]
                            and e["relation"] == "contradicts" for e in self.graph.data["edges"]))
        self.assertEqual(self.graph.summary()["retracted_hypotheses"], 1)

    def test_success_requires_fresh_nonskipped_executed_tests(self):
        for summary in (dict(report_found=False), dict(report_found=True, tests=0),
                        dict(report_found=True, tests=1, skipped=1),
                        dict(report_found=True, tests=1, failures=1)):
            self.validation(0, summary)
            self.assertFalse(self.graph.assess("finish")["sufficient"])
        reports = self.workspace / "target/surefire-reports"
        reports.mkdir(parents=True)
        report = reports / "TEST-ExampleTest.xml"
        report.write_text('<testsuite name="x.ExampleTest" tests="1" failures="0" errors="0" skipped="0"/>')
        os.utime(report, (1, 1))
        self.validation(0)
        self.assertFalse(self.graph.assess("finish")["sufficient"])
        report.write_text(report.read_text())
        os.utime(report, ns=(time.time_ns() + 1000000000,) * 2)
        self.validation(0)
        self.assertTrue(self.graph.assess("finish")["sufficient"])

    def test_protected_changes_and_source_staleness(self):
        failure = self.validation()
        hypothesis = self.hypothesis(failure)
        (self.workspace / "Example.java").write_text("class Example {}")
        missing = self.graph.assess("repair", hypothesis["id"])["missing_obligations"]
        self.assertIn("protected_workspace_changed", missing)
        self.assertIn("current_candidate_source_citation", missing)
        with self.assertRaises(ValueError):
            self.graph.edit_test(old_text="broken()", new_text="1", hypothesis_id=hypothesis["id"])

    def test_paths_invalid_evidence_and_inference_provenance(self):
        with self.assertRaises(ValueError):
            self.graph.inspect_source("../outside", 1, 1)
        with self.assertRaises(ValueError):
            self.graph.propose(statement="x", prediction="y", evidence_ids=["invented"], candidate_path="Example.java")
        failure = self.validation()
        hypothesis = self.hypothesis(failure)
        self.graph.relate(failure["id"], "data_depends_on", hypothesis["id"], "Inferred from source")
        self.assertEqual(self.graph.data["edges"][-1]["origin"], "model_inference")
        target = self.workspace / "ExampleTest.java"
        target.unlink()
        target.symlink_to(self.workspace / "Example.java")
        with self.assertRaises(ValueError):
            self.graph.edit_test(old_text="1", new_text="2")

    def test_environment_timeout_and_classifier_failure_are_not_repair_authority(self):
        for category in ("environment", "timeout"):
            failure = self.validation(classification=dict(category=category))
            hypothesis = self.hypothesis(failure)
            self.assertFalse(self.graph.assess("repair", hypothesis["id"])["sufficient"])
        failure = self.validation(classification=None, classification_error="service unavailable")
        hypothesis = self.hypothesis(failure)
        self.assertIn("failure_classification_unavailable", self.graph.assess("repair", hypothesis["id"])["missing_obligations"])

    def test_missing_or_changed_raw_artifact_invalidates_support(self):
        failure = self.validation()
        hypothesis = self.hypothesis(failure)
        artifact = self.root / failure["artifact"]
        artifact.write_text("changed output")
        self.assertIn("validation_artifact_integrity", self.graph.assess("repair", hypothesis["id"])["missing_obligations"])
        artifact.unlink()
        self.assertFalse(self.graph.assess("repair", hypothesis["id"])["sufficient"])


if __name__ == "__main__":
    unittest.main(verbosity=2)

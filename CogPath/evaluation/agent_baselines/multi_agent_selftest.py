"""Offline behavioral checks: real SDK conversations, scripted model and build responses."""
import json
import os
import re
import shutil
import subprocess
import tempfile
import time
import unittest
import sys
from pathlib import Path
from unittest.mock import Mock, patch

from litellm import ModelResponse
from openhands.sdk import LLM
from openhands.sdk.llm import LLMResponse, Message
from openhands.sdk.llm.message import MessageToolCall
from openhands.sdk.llm.utils.metrics import MetricsSnapshot
from cogpath.assertion_analysis import assertion_catalog, instrument_assertion
from cogpath.evidence_graph import EvidenceGraph
from cogpath.multi_agent import Collaboration
from multi_agent_worker import CollaborationAction, MultiAgentWorker, RoleExecutor
import openhands_sdk_worker as sdk_entry


SOURCE = 'class Example { /** Returns one. */ int value() { return 1; } }'
WEAK_TEST = 'import org.junit.Test; import static org.junit.Assert.*; class ExampleTest { @Test public void value() { assertTrue(new Example().value() > 0); } }'


class Checks(unittest.TestCase):
    def setUp(self):
        self.tmp = tempfile.TemporaryDirectory(); self.addCleanup(self.tmp.cleanup)
        self.root = Path(self.tmp.name); self.workspace = self.root / "workspace"; self.workspace.mkdir()
        (self.workspace / "Example.java").write_text(SOURCE)
        self.graph = EvidenceGraph(workspace=self.workspace, test_file="ExampleTest.java", graph_path=self.root / "evidence-graph.json")
        self.config = dict(workspace=str(self.workspace), test_class="ExampleTest", policy="rules", endpoint="unused",
            model="unused", timeout_seconds=30, maven_timeout_seconds=60, log_path=str(self.root / "decisions.jsonl"))
        self.builds = []
        self.skip_probe = False

    def worker(self, max_calls=24):
        with patch("openhands.sdk.conversation.impl.local_conversation.LLMProfileStore"):
            worker = MultiAgentWorker(llm=LLM(model="openai/test", api_key="dummy"), graph=self.graph,
                failure_config=self.config, source="Example.java", run_dir=self.root,
                max_calls=max_calls, timeout_seconds=120)
        return worker

    def build(self, command, **kwargs):
        workspace = Path(kwargs["cwd"]); self.builds.append(workspace)
        test = (workspace / "ExampleTest.java").read_text()
        source = (workspace / "Example.java").read_text()
        marker = re.search(r'COGPATH_ASSERTION:[A-Za-z0-9:_-]+', test)
        failed = "return 2;" in source and "assertEquals" in test
        reports = workspace / "target/surefire-reports"; reports.mkdir(parents=True, exist_ok=True)
        report = reports / "TEST-ExampleTest.xml"
        failure = '<failure type="java.lang.AssertionError">at ExampleTest.value(ExampleTest.java:1)</failure>' if failed else ''
        skipped = '<skipped/>' if self.skip_probe and marker else ''
        output = marker.group() if marker and not skipped else ''
        report.write_text('<testsuite name="ExampleTest" tests="1" failures="' + str(int(failed)) +
            '" errors="0" skipped="' + str(int(bool(skipped))) + '"><testcase name="value">' +
            failure + skipped + '</testcase><system-err>' + output + '</system-err></testsuite>')
        os.utime(report, ns=(time.time_ns() + 1000000000,) * 2)
        coverage = workspace / "target/jacoco/jacoco.csv"
        coverage.parent.mkdir(parents=True, exist_ok=True)
        coverage.write_text("GROUP,PACKAGE,CLASS,LINE_COVERED,LINE_MISSED,BRANCH_COVERED,BRANCH_MISSED\nfixture,,Example,1,0,1,1\n")
        os.utime(coverage, ns=(time.time_ns() + 1000000000,) * 2)
        process = Mock(returncode=1 if failed else 0)
        process.communicate.return_value = ("AssertionError" if failed else "BUILD SUCCESS", "")
        return process

    def scripted(self, worker):
        def completion(model, **kwargs):
            role = model._role
            task = worker.state.active_task
            self.assertEqual(role, task["role"])
            phase = task["phase"]
            if phase == "plan":
                sources = [n for n in self.graph.data["nodes"] if n["kind"] == "source"]
                if not sources:
                    action = dict(operation="read_source", path="Example.java", start_line=1, end_line=1)
                else:
                    action = dict(operation="submit_plan", payload=dict(obligations=[dict(
                        statement="Return the specified value", precondition="A new instance", action="Call value()",
                        expected_relation="result == 1", basis_ids=[sources[-1]["id"]],
                        basis_quote="Returns one.", basis_kind="documented")]))
            elif phase == "implement":
                target = self.workspace / "ExampleTest.java"
                if not target.exists():
                    data = dict(old_text="", new_text=WEAK_TEST)
                else:
                    data = dict(old_text="assertTrue(new Example().value() > 0);", new_text="assertEquals(1, new Example().value());")
                action = dict(operation="edit_test", payload=data)
            elif phase == "review":
                action = dict(operation="submit_review", payload=dict(mappings=[dict(
                    obligation_id=worker.state.state["obligations"][0], assertion_id=worker.state.catalog()[0]["id"],
                    rationale="Checks the documented returned value; challenge sensitivity separately")]))
            elif phase == "challenge":
                action = dict(operation="submit_challenge", payload=dict(obligation_id=task["obligation_id"],
                    old_text="return 1;", new_text="return 2;", rationale="Violates the documented exact return value"))
            else:
                self.fail("Unexpected phase " + phase)
            index = worker.state.run["calls"]
            return LLMResponse(message=Message(role="assistant", content=[], tool_calls=[MessageToolCall(
                id="call-" + str(index), name="collaboration", arguments=json.dumps(action), origin="completion")]),
                metrics=MetricsSnapshot(), raw_response=ModelResponse(id="response-" + str(index)))
        return completion

    def test_three_conversations_blind_spot_strengthening_and_rechallenge(self):
        worker = self.worker()
        self.assertEqual(len({str(c.id) for c in worker.conversations.values()}), 3)
        with patch.object(LLM, "completion", autospec=True, side_effect=self.scripted(worker)), \
             patch("failure_tool.subprocess.Popen", side_effect=self.build):
            summary = worker.run()
        self.assertEqual(summary["status"], "completed", summary)
        self.assertEqual(summary["calls"], 7)
        self.assertEqual(sum(summary["role_calls"].values()), 7)
        self.assertEqual(summary["validations"], 6)
        checks = [self.graph.node(i) for i in worker.state.state["challenges"]]
        self.assertEqual([c["outcome"] for c in checks], ["blind_spot", "detected"])
        self.assertEqual((self.workspace / "Example.java").read_text(), SOURCE)
        self.assertTrue(summary["assessment"]["sufficient"])
        coverage = [n for n in self.graph.data["nodes"] if n["kind"] == "coverage"]
        self.assertEqual(coverage[-1]["status"], "measured")
        self.assertEqual(coverage[-1]["branch_missed"], 1)
        self.assertTrue((self.root / "assertions.json").is_file())
        for role in ("analyst", "implementer", "challenger"):
            self.assertTrue((self.root / "agents" / role / "events.jsonl").is_file())
        artifact = self.root / checks[-1]["artifacts"][0]["path"]
        artifact.write_text("tampered")
        self.assertFalse(Collaboration.inspect(self.graph)["sufficient"])

    def test_global_budget_is_shared_and_still_records_actual_validation(self):
        worker = self.worker(max_calls=3)
        with patch.object(LLM, "completion", autospec=True, side_effect=self.scripted(worker)) as model, \
             patch("failure_tool.subprocess.Popen", side_effect=self.build):
            summary = worker.run()
        self.assertEqual(summary["status"], "budget_exhausted", summary)
        self.assertEqual(summary["calls"], 3)
        self.assertEqual(model.call_count, 3)
        self.assertEqual(summary["validations"], 1)

    def test_skipped_probe_is_inconclusive_and_never_mutates_canonical_source(self):
        worker = self.worker(); self.skip_probe = True
        with patch.object(LLM, "completion", autospec=True, side_effect=self.scripted(worker)), \
             patch("failure_tool.subprocess.Popen", side_effect=self.build):
            summary = worker.run()
        self.assertEqual(summary["status"], "insufficient_evidence", summary)
        check = self.graph.node(worker.state.state["challenges"][-1])
        self.assertEqual(check["outcome"], "inconclusive")
        self.assertEqual((self.workspace / "Example.java").read_text(), SOURCE)

    def test_role_permissions_stale_task_and_frozen_plan(self):
        worker = self.worker()
        try:
            worker.state.task("analyst", "plan")
            result = RoleExecutor(worker, "analyst")(CollaborationAction(operation="edit_test", payload=dict(old_text="", new_text=WEAK_TEST)))
            self.assertTrue(result.is_error)
            self.assertFalse((self.workspace / "ExampleTest.java").exists())
            source = self.graph.inspect_source("Example.java", 1, 1)
            plan = [dict(statement="Return one", precondition="new instance", action="value()", expected_relation="result == 1",
                         basis_ids=[source["id"]], basis_quote="Returns one.", basis_kind="documented")]
            worker.state.add_plan(plan)
            with self.assertRaises(ValueError):
                worker.state.add_plan(plan)
            (self.workspace / "ExampleTest.java").write_text(WEAK_TEST)
            with self.assertRaises(ValueError):
                worker.state.require("analyst", ("plan",))
        finally:
            for conversation in worker.conversations.values(): conversation.close()
            for handle in worker.event_files: handle.close()

    def test_ast_ignores_comments_strings_and_vacuous_assertions(self):
        source = WEAK_TEST.replace("assertTrue(new Example().value() > 0);", '''
            String s = "assertEquals(9, 9);"; // assertFalse(true);
            if (true) assertEquals(1, new Example().value());
            assertTrue(true);
        ''')
        catalog = assertion_catalog(source)
        self.assertEqual(len(catalog), 2)
        self.assertFalse(catalog[0]["vacuous"])
        self.assertTrue(catalog[1]["vacuous"])
        instrumented = instrument_assertion(source, catalog[0], "COGPATH:Q")
        self.assertIn('if (true) { System.err.println', instrumented)
        self.assertEqual(len(assertion_catalog(instrumented)), 2)

    def test_sdk_entrypoint_runs_the_complete_collaboration(self):
        (self.root / "profile.json").write_text(json.dumps(dict(model="openai/test")))
        (self.root / "task.md").write_text("Generate JUnit tests for Example.value().")
        (self.root / "evidence-config.json").write_text(json.dumps(dict(workspace=str(self.workspace),
            test_file="ExampleTest.java", graph_path=str(self.graph.path), mode="gate")))
        (self.root / "failure-config.json").write_text(json.dumps(self.config))
        (self.root / "multi-agent-config.json").write_text(json.dumps(dict(source="Example.java", timeout_seconds=120,
            max_validations=12, max_challenges=3)))
        created = []
        def factory(**kwargs):
            worker = MultiAgentWorker(**kwargs)
            self.graph = worker.graph
            created.append(worker)
            return worker
        def completion(model, **kwargs):
            return self.scripted(created[0])(model, **kwargs)
        argv = ["worker", "--workspace", str(self.workspace), "--task", str(self.root / "task.md"),
            "--profile", str(self.root / "profile.json"), "--event-log", str(self.root / "openhands.jsonl"),
            "--persistence", str(self.root / "state"), "--max-iterations", "24", "--evidence-config",
            str(self.root / "evidence-config.json"), "--failure-config", str(self.root / "failure-config.json"),
            "--multi-agent-config", str(self.root / "multi-agent-config.json")]
        with patch.object(sys, "argv", argv), patch.dict(os.environ, {"LLM_API_KEY": "dummy"}), \
             patch("multi_agent_worker.MultiAgentWorker", side_effect=factory), \
             patch("openhands.sdk.conversation.impl.local_conversation.LLMProfileStore"), \
             patch.object(LLM, "completion", autospec=True, side_effect=completion), \
             patch("failure_tool.subprocess.Popen", side_effect=self.build), patch("builtins.print"):
            self.assertEqual(sdk_entry.main(), 0)
        summary = json.loads((self.root / "openhands-summary.json").read_text())
        self.assertEqual(summary["execution_status"], "completed")
        self.assertEqual(set(summary["stats"]["usage_to_metrics"]), {"multi-analyst", "multi-implementer", "multi-challenger"})

    def test_plan_cannot_promote_implementation_text_to_documented_basis(self):
        worker = self.worker()
        try:
            source = self.graph.inspect_source("Example.java", 1, 1)
            plan = [dict(statement="Return one", precondition="new instance", action="value()", expected_relation="result == 1",
                         basis_ids=[source["id"]], basis_quote="return 1;", basis_kind="documented")]
            with self.assertRaises(ValueError):
                worker.state.add_plan(plan)
            self.assertEqual(worker.state.state["obligations"], [])
        finally:
            for conversation in worker.conversations.values(): conversation.close()
            for handle in worker.event_files: handle.close()

    def test_probe_with_real_java_preserves_conditional_execution_and_failure_line(self):
        javac, java = shutil.which("javac"), shutil.which("java")
        if not javac or not java:
            self.skipTest("Standalone Java probe smoke needs javac/java")
        source = WEAK_TEST.replace("assertTrue(new Example().value() > 0);",
                                  "if (enabled) assertEquals(1, new Example().value());")
        source = source.replace("class ExampleTest {", "class ExampleTest { static boolean enabled;")
        source = source[:-1] + ' public static void main(String[] a) { enabled=Boolean.parseBoolean(a[0]); new ExampleTest().value(); } }'
        assertion = assertion_catalog(source)[0]
        marker = "COGPATH:JAVA_SMOKE"
        (self.workspace / "ExampleTest.java").write_text(instrument_assertion(source, assertion, marker))
        junit = self.workspace / "org/junit"; junit.mkdir(parents=True)
        (junit / "Test.java").write_text("package org.junit; public @interface Test {}")
        (junit / "Assert.java").write_text("package org.junit; public class Assert { public static void assertEquals(int expected,int actual) { if(expected!=actual) throw new AssertionError(); } }")
        classes = self.root / "classes"; classes.mkdir()
        def compile_fixture():
            subprocess.run([javac, "-d", str(classes), *[str(p) for p in self.workspace.rglob("*.java")]],
                           capture_output=True, text=True, check=True, timeout=30)
        def execute(enabled):
            return subprocess.run([java, "-cp", str(classes), "ExampleTest", enabled],
                                  capture_output=True, text=True, timeout=10)
        compile_fixture()
        skipped = execute("false")
        self.assertEqual(skipped.returncode, 0)
        self.assertNotIn(marker, skipped.stderr)
        baseline = execute("true")
        self.assertEqual(baseline.returncode, 0)
        self.assertIn(marker, baseline.stderr)
        (self.workspace / "Example.java").write_text(SOURCE.replace("return 1;", "return 2;"))
        compile_fixture()
        mutant = execute("true")
        self.assertNotEqual(mutant.returncode, 0)
        self.assertIn(marker, mutant.stderr)
        self.assertIn("ExampleTest.java:" + str(assertion["line"]), mutant.stderr)


if __name__ == "__main__":
    unittest.main(verbosity=2)

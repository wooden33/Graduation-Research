"""Stdlib-only ABWS contract and actual run-hook checks; no model/Maven calls.

Run from CogPath: PYTHONPATH=src python3 evaluation/abws_selftest.py
"""

import ast
import json
import tempfile
import threading
import unittest
from http.server import BaseHTTPRequestHandler, HTTPServer
from pathlib import Path
from types import SimpleNamespace
from unittest.mock import patch

from cogpath.adaptive_slicing import AdaptiveSlicingController
from cogpath.config_validation import ConfigError, normalise_and_validate
from cogpath.run_label import report_label


ROOT = Path(__file__).resolve().parents[1]


def controller(path, **overrides):
    options = dict(policy="jev", endpoint="http://127.0.0.1:8008",
                   model="kev-latest", threshold_percent=50, timeout_seconds=1,
                   instructions="Is slicing useful now?", log_path=str(path))
    options.update(overrides)
    return AdaptiveSlicingController(**options)


class ControllerChecks(unittest.TestCase):
    def test_probability_threshold_and_error_contract(self):
        class Handler(BaseHTTPRequestHandler):
            body = {}
            requests = []

            def do_POST(self):
                self.requests.append((self.path, json.loads(self.rfile.read(int(self.headers["Content-Length"])))))
                self.send_response(200)
                self.end_headers()
                self.wfile.write(json.dumps(self.body).encode())

            def log_message(self, *args):
                pass

        server = HTTPServer(("127.0.0.1", 0), Handler)
        thread = threading.Thread(target=server.serve_forever, daemon=True)
        thread.start()
        try:
            with tempfile.TemporaryDirectory() as tmp:
                log = Path(tmp) / "decisions.jsonl"
                ctl = controller(log, endpoint="http://127.0.0.1:{}".format(server.server_port))
                for probability, expected in ((0.1, False), (0.5, True), (0.9, True)):
                    Handler.body = {"answers": {"use_backward_slicing": {"type": "noul", "noul": probability}}}
                    # An inherited bad proxy must not intercept this client.
                    with patch.dict("os.environ", {"http_proxy": "http://127.0.0.1:1"}):
                        self.assertEqual(ctl.decide({"iteration": 1}, fixed_would_slice=not expected)["should_slice"], expected)
                self.assertEqual(Handler.requests[0][0], "/v1/systemone")
                self.assertEqual(Handler.requests[0][1]["questions"]["use_backward_slicing"]["type"], "noul")
                for invalid in (True, "0.9", -0.1, 1.1, float("nan"), None):
                    Handler.body = {"answers": {"use_backward_slicing": {"type": "noul", "noul": invalid}}}
                    with self.assertRaises(RuntimeError):
                        ctl.decide({"iteration": 2}, fixed_would_slice=True)
                Handler.body = {"answers": {}}
                with self.assertRaises(RuntimeError):
                    ctl.decide({"iteration": 2}, fixed_would_slice=True)
                self.assertIsNone(json.loads(log.read_text().splitlines()[-1])["should_slice"])
        finally:
            server.shutdown()
            server.server_close()
            thread.join()

    def test_transport_failure_is_recorded_and_aborts(self):
        with tempfile.TemporaryDirectory() as tmp:
            ctl = controller(Path(tmp) / "events.jsonl")
            with patch.object(ctl.opener, "open", side_effect=TimeoutError("deadline")):
                with self.assertRaisesRegex(RuntimeError, "deadline"):
                    ctl.decide({"iteration": 0}, fixed_would_slice=True)
            event = json.loads(ctl.log_path.read_text())
            self.assertIsNone(event["should_slice"])
            self.assertIn("error", event)

    def test_fixed_never_calls_service_and_history_is_bounded(self):
        with tempfile.TemporaryDirectory() as tmp:
            ctl = controller(Path(tmp) / "events.jsonl", policy="fixed")
            with patch.object(ctl.opener, "open", side_effect=AssertionError("network")):
                self.assertFalse(ctl.decide({"iteration": 0}, fixed_would_slice=False)["should_slice"])
                self.assertTrue(ctl.decide({"iteration": 2}, fixed_would_slice=True)["should_slice"])
            ctl.slicing_started(2)
            for iteration in range(9):
                ctl.observe({"iteration": iteration, "slice_invoked": False})
            self.assertEqual(len(ctl.history), 5)
            self.assertEqual(ctl.slice_calls, 1)

    def test_config_and_labels(self):
        raw = dict(project_directory="p", source_code_file="s", test_code_file="t",
                   code_coverage_report_path="c", test_execution_command="cmd",
                   model="model", use_constraints=True, use_backward_slice=True, fix_type="")
        fixed, _ = normalise_and_validate(raw)
        adaptive, _ = normalise_and_validate(dict(raw, slicing_policy="jev"))
        self.assertEqual(report_label(fixed), "control_model_constraints_bs")
        self.assertEqual(report_label(adaptive), "control_model_constraints_bs_abws_t50")
        for extra in (dict(slicing_decision_threshold_percent=101),
                      dict(slicing_decision_timeout_seconds=0),
                      dict(slicing_policy="jev", use_backward_slice=False),
                      dict(slicing_policy="jev", slicing_decision_endpoint="invalid"),
                      dict(slicing_policy="jev", slicing_decision_endpoint="http://[bad"),
                      dict(slicing_policy="jev", slicing_decision_endpoint="http://localhost:bad")):
            with self.assertRaises(ConfigError):
                normalise_and_validate(dict(raw, **extra))

    def test_actual_cogpath_run_hook_with_stubbed_dependencies(self):
        # Extract the unchanged real method body without importing heavy CFG/LLM
        # dependencies. All generation, slicing, validation and reports are stubs.
        module = ast.parse((ROOT / "src/cogpath/cogpath.py").read_text())
        method = next(node for cls in module.body if isinstance(cls, ast.ClassDef)
                      and cls.name == "Cogpath" for node in cls.body
                      if isinstance(node, ast.FunctionDef) and node.name == "run")
        import os
        import time
        from unittest.mock import Mock
        namespace = dict(os=os, time=time, json=json,
                         AdaptiveSlicingController=AdaptiveSlicingController,
                         get_settings=lambda: SimpleNamespace(adaptive_slicing_prompt=SimpleNamespace(instructions="Slice?")),
                         ReportGenerator=Mock())
        exec(compile(ast.Module(body=[method], type_ignores=[]), "actual-run", "exec"), namespace)

        class Generator:
            target_coverage = 100
            current_coverage = (0.2, 0.1)
            lines_missed = [3]
            branch_missed = [3]
            path_history = {}
            prompt_builder = SimpleNamespace(path_history={})

            def __init__(self):
                self.calls = 0

            def initial_test_suite_analysis_AST(self): pass
            def generate_init_tests(self, *args, **kwargs): return {"new_tests": []}, 10
            def generate_tests(self, *args, **kwargs): return {"new_tests": []}, 10
            def generate_tests_by_slice(self, **kwargs):
                self.calls += 1
                return [{"generated_tests": [], "tokens": 5}]
            def run_coverage(self): pass

        with tempfile.TemporaryDirectory() as tmp:
            for policy, enabled, probabilities, expected in (
                ("jev", True, [0.9, 0.1, 0.1], 1),
                ("jev", True, [0.1, 0.1, 0.1], 0),
                ("fixed", True, [], 1), ("jev", False, [], 0),
            ):
                out = Path(tmp) / "{}-{}-{}".format(policy, enabled, expected)
                gen = Generator()
                instance = SimpleNamespace(
                    args=SimpleNamespace(use_backward_slice=enabled, slicing_policy=policy,
                        report_filepath="results.html", prompt_type="control", maximum_iterations=3,
                        no_coverage_increase_iterations=3, enable_fixing=0, pick_two_paths=True),
                    beta=0.6, project_name="subject", test_gen=gen, logger=Mock(),
                    _result_directory=lambda: str(out), write_provenance=Mock(), cleanup_test_file=Mock())
                def decide(ctl, state, *, fixed_would_slice):
                    return dict(policy="jev", should_slice=probabilities.pop(0) >= .5,
                                probability=.9, latency_ms=1)
                with patch.object(AdaptiveSlicingController, "decide", decide) if policy == "jev" else patch.dict({}, {}):
                    self.assertEqual(namespace["run"](instance), 0)
                self.assertEqual(gen.calls, expected)
                if enabled:
                    events = [json.loads(line) for line in (out / "results_abws.jsonl").read_text().splitlines()]
                    outcomes = [e for e in events if e["event"] == "iteration_outcome"]
                    self.assertEqual(len(outcomes), 3)
                    self.assertEqual(sum(e["slice_tokens"] for e in outcomes), expected * 5)
                    self.assertEqual(sum(e["iteration_tokens"] for e in outcomes), 30 + expected * 5)
                else:
                    self.assertFalse((out / "results_abws.jsonl").exists())


if __name__ == "__main__":
    unittest.main(verbosity=2)

"""ABWS decision controller; independent of generation, repair and slicing."""

from __future__ import annotations

import json
import hashlib
import math
import time
import urllib.request
from pathlib import Path
from typing import Any, Mapping


class ABWSController:
    """Select BS at its existing hook and append auditable decision/outcome events.

    Jev errors are recorded and raised: a fallback would change the experiment.
    Noul probabilities are model outputs, not calibrated estimates of coverage gain.
    """

    def __init__(self, *, policy: str, endpoint: str, model: str,
                 threshold_percent: int, timeout_seconds: int,
                 instructions: str, log_path: str):
        if policy not in ("fixed", "jev"):
            raise ValueError("Unknown slicing policy: {}".format(policy))
        if not 0 <= threshold_percent <= 100 or timeout_seconds <= 0:
            raise ValueError("Invalid slicing threshold or timeout")
        if policy == "jev" and not instructions.strip():
            raise ValueError("Jev decision instructions are required")
        self.policy = policy
        self.endpoint = endpoint.rstrip("/")
        self.model = model
        self.threshold = threshold_percent / 100.0
        self.timeout = timeout_seconds
        self.instructions = instructions
        self.log_path = Path(log_path)
        self.history = []
        self.slice_calls = 0
        # Only this client bypasses inherited HTTP proxies, including for loopback.
        self.opener = urllib.request.build_opener(urllib.request.ProxyHandler({}))

    def _write(self, event: Mapping[str, Any]) -> None:
        self.log_path.parent.mkdir(parents=True, exist_ok=True)
        with self.log_path.open("a", encoding="utf-8") as handle:
            handle.write(json.dumps(event, sort_keys=True, allow_nan=False) + "\n")

    def decide(self, state: Mapping[str, Any], *, fixed_would_slice: bool) -> dict:
        state = dict(state)
        state["recent_iterations"] = list(self.history[-5:])
        state["previous_slice_calls"] = self.slice_calls
        event = {
            "event": "decision", "iteration": state["iteration"],
            "policy": self.policy, "state": state,
            "fixed_would_slice": bool(fixed_would_slice),
            "threshold": self.threshold, "probability": None,
            "model": self.model if self.policy == "jev" else None,
            "endpoint": self.endpoint if self.policy == "jev" else None,
            "instructions_sha256": hashlib.sha256(self.instructions.encode("utf-8")).hexdigest()
            if self.policy == "jev" else None,
        }
        started = time.monotonic()
        try:
            if self.policy == "fixed":
                event["should_slice"] = bool(fixed_would_slice)
                event["decision_basis"] = "original fixed stagnation rule"
            else:
                payload = {
                    "model": self.model, "state": state,
                    "questions": {"use_backward_slicing": {
                        "type": "noul", "instructions": self.instructions,
                    }},
                }
                request = urllib.request.Request(
                    self.endpoint + "/v1/systemone",
                    data=json.dumps(payload, allow_nan=False).encode("utf-8"),
                    headers={"Content-Type": "application/json"}, method="POST",
                )
                with self.opener.open(request, timeout=self.timeout) as response:
                    body = json.loads(response.read(1024 * 1024))
                answer = body["answers"]["use_backward_slicing"]
                probability = answer["noul"]
                if (answer.get("type") != "noul" or isinstance(probability, bool)
                        or not isinstance(probability, (int, float))
                        or not math.isfinite(probability) or not 0 <= probability <= 1):
                    raise ValueError("Jev returned an invalid Noul probability")
                event.update({
                    "probability": probability,
                    "should_slice": probability >= self.threshold,
                    "decision_basis": "Noul probability >= configured threshold",
                    "response": body,
                })
        except Exception as exc:
            event.update({"should_slice": None, "error": str(exc),
                          "latency_ms": (time.monotonic() - started) * 1000})
            self._write(event)
            raise RuntimeError("ABWS decision failed: {}".format(exc)) from exc
        event["latency_ms"] = (time.monotonic() - started) * 1000
        self._write(event)
        return event

    def observe(self, outcome: Mapping[str, Any]) -> None:
        """Record whole-iteration outcomes; these are not causal BS-only gains."""
        outcome = dict(outcome)
        self.history.append(outcome)
        self.history = self.history[-5:]
        self._write(dict(outcome, event="iteration_outcome"))

    def slicing_started(self, iteration: int) -> None:
        """Count actual invocations even when the slicer subsequently fails."""
        self.slice_calls += 1
        self._write({"event": "slice_invocation", "iteration": iteration,
                     "slice_call_number": self.slice_calls})


# Preserve the original public import used by existing clients and checks.
AdaptiveSlicingController = ABWSController

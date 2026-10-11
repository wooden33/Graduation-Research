"""Exercise the configured local Jev controller; no generator/Maven evaluation.

Writes all artifacts to the requested project directory, never the Kev install.
"""

import argparse
import json
import time
import tomllib
from pathlib import Path

from cogpath.adaptive_slicing import AdaptiveSlicingController


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--output", type=Path, required=True)
    parser.add_argument("--endpoint", default="http://127.0.0.1:8008")
    args = parser.parse_args()
    args.output.mkdir(parents=True, exist_ok=False)
    template = Path(__file__).resolve().parents[1] / "src/cogpath/prompt_templates/slicer_templates/adaptive_slicing.toml"
    instructions = tomllib.loads(template.read_text())["adaptive_slicing_prompt"]["instructions"]
    scenarios = [
        dict(name="recent_progress", iteration=2, line_coverage=70, branch_coverage=60,
             consecutive_stagnant_iterations=0, remaining_iterations=8,
             missed_line_count=30, missed_branch_entry_count=20, recent_validation_passes=10,
             recent_validation_failures=0, recent_iterations=[dict(line_delta_pp=15, branch_delta_pp=12)]),
        dict(name="stalled_valid_tests", iteration=4, line_coverage=60, branch_coverage=35,
             consecutive_stagnant_iterations=2, remaining_iterations=6,
             missed_line_count=40, missed_branch_entry_count=30, recent_validation_passes=10,
             recent_validation_failures=0, target_code="if (initialized && items.size() > limit) flush();"),
        dict(name="compilation_failures", iteration=4, line_coverage=20, branch_coverage=10,
             consecutive_stagnant_iterations=2, remaining_iterations=6,
             missed_line_count=80, missed_branch_entry_count=50, recent_validation_passes=0,
             recent_validation_failures=10, recent_failure_reasons=["Compilation failure: cannot find symbol"]),
    ]
    results = []
    for state in scenarios:
        ctl = AdaptiveSlicingController(policy="jev", endpoint=args.endpoint, model="kev-latest",
            threshold_percent=50, timeout_seconds=60, instructions=instructions,
            log_path=str(args.output / "decisions.jsonl"))
        if state.get("recent_iterations"):
            ctl.history = state.pop("recent_iterations")
        result = ctl.decide(state, fixed_would_slice=state["consecutive_stagnant_iterations"] >= 2)
        results.append(result)
        print("{}: P(slice)={:.4f}; adaptive={}; fixed={}; latency={:.1f}ms".format(
            state["name"], result["probability"], result["should_slice"],
            result["fixed_would_slice"], result["latency_ms"]), flush=True)
    summary = dict(scope="synthetic-state local controller smoke; not coverage evaluation",
        created_unix=time.time(), decisions=len(results),
        adaptive_slice_recommendations=sum(r["should_slice"] for r in results),
        fixed_slice_recommendations=sum(r["fixed_would_slice"] for r in results), results=results)
    (args.output / "summary.json").write_text(json.dumps(summary, indent=2) + "\n")


if __name__ == "__main__":
    main()

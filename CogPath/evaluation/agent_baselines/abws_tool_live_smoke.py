"""Read-only replay of a real case's reports through the OpenHands ABWS tool.

Uses the local Jev service and a bounded real slicing LLM call. This does not
generate tests, rerun Maven, or measure new coverage. Threshold zero is optional
and explicitly a transport/analysis path test, never a research policy result.
"""

import argparse
import json
import xml.etree.ElementTree as ET
from pathlib import Path

from openhands.sdk import LLM
from abws_tool import ABWSAction, ABWSTool
from openhands_runner import _model_profile


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--workspace", type=Path, required=True)
    parser.add_argument("--source", required=True)
    parser.add_argument("--class", dest="class_name", required=True)
    parser.add_argument("--model-profile", default="deepseek-v4.1-flash")
    parser.add_argument("--output", type=Path, required=True)
    parser.add_argument("--exercise-approved-path", action="store_true")
    args = parser.parse_args()
    args.output.mkdir(parents=True, exist_ok=False)
    profile = _model_profile(args.model_profile)
    root = ET.parse(args.workspace / "target/jacoco/jacoco.xml").getroot()
    source_file = next(node for node in root.iter("sourcefile") if node.get("name") == Path(args.source).name)
    missed = [int(node.get("nr")) for node in source_file.findall("line") if int(node.get("mb", "0")) > 0]
    if not missed:
        raise ValueError("Selected real report contains no missed branches")
    action = ABWSAction(target_start_line=missed[0], target_end_line=missed[0])
    results = []
    for threshold in ([50, 0] if args.exercise_approved_path else [50]):
        llm = LLM(model=profile["model"], api_key=profile["api_key"],
                  base_url=profile["base_url"] or None,
                  litellm_extra_body=profile.get("litellm_params", {}).get("extra_body", {}),
                  usage_id="abws-backward-slicer", num_retries=1, timeout=60)
        tool = ABWSTool.create(workspace=str(args.workspace), source=args.source,
            class_name=args.class_name, llm=llm, endpoint="http://127.0.0.1:8008", model="kev-latest",
            threshold_percent=threshold, timeout_seconds=60,
            log_path=str(args.output / "decisions-t{}.jsonl".format(threshold)),
            template_dir=Path(__file__).resolve().parents[2] / "src/cogpath/prompt_templates/slicer_templates")[0]
        observation = tool.executor(action)
        result = dict(threshold_percent=threshold, target_line=missed[0],
            scope="read-only real-report replay" if threshold else "forced-approved-path integration smoke",
            is_error=observation.is_error, result=observation.text,
            decision_calls=tool.executor.calls, slice_calls=tool.executor.controller.slice_calls,
            slice_tokens=tool.executor.invoker.tokens)
        results.append(result)
        # Preserve both success and failure evidence before a possible exception.
        (args.output / "summary.json").write_text(json.dumps(results, indent=2) + "\n")
        print(json.dumps(result), flush=True)
        if observation.is_error:
            raise RuntimeError(observation.text)
    (args.output / "summary.json").write_text(json.dumps(results, indent=2) + "\n")


if __name__ == "__main__":
    main()

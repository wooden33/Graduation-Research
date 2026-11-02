"""Resolve a declared evidence variant and run or prepare exactly one case."""
from __future__ import annotations

import argparse
import json
from pathlib import Path

import openhands_runner


DEFAULT_STUDY = Path(__file__).resolve().parents[1] / "experiments/studies/evidence_graph.json"


def resolve(study_path: Path, variant: str) -> dict:
    study = json.loads(Path(study_path).read_text(encoding="utf-8"))
    if study.get("schema_version") != 1 or variant not in study.get("variants", {}):
        raise ValueError("Unsupported evidence study or unknown variant")
    params = dict(study["shared"], **study["variants"][variant])
    allowed = {"workflow", "failure_classification_policy", "max_iterations", "timeout_seconds",
               "maven_timeout_seconds", "evidence_mode"}
    optional = {"agent_architecture", "collaboration_max_validations", "collaboration_max_challenges"}
    if not allowed <= set(params) or set(params) - allowed - optional or params["evidence_mode"] not in ("off", "observe", "gate"):
        raise ValueError("Invalid evidence study parameters")
    if params["workflow"] not in ("baseline", "cogpath", "abws") or params["failure_classification_policy"] not in ("rules", "jev"):
        raise ValueError("Invalid workflow or classification policy")
    for name in ("max_iterations", "timeout_seconds", "maven_timeout_seconds"):
        if type(params[name]) is not int or params[name] <= 0:
            raise ValueError("Study budgets must be positive integers")
    if params.get("agent_architecture", "single") not in ("single", "multi"):
        raise ValueError("Unknown agent architecture")
    for name in ("collaboration_max_validations", "collaboration_max_challenges"):
        if name in params and (type(params[name]) is not int or params[name] <= 0):
            raise ValueError("Collaboration budgets must be positive integers")
    return dict(study=study["study"], variant=variant, parameters=params)


def main(argv=None) -> int:
    parser = argparse.ArgumentParser(description=__doc__, allow_abbrev=False)
    parser.add_argument("--study", type=Path, default=DEFAULT_STUDY)
    parser.add_argument("--variant", required=True)
    parser.add_argument("--resolve-only", action="store_true")
    args, remaining = parser.parse_known_args(argv)
    resolved = resolve(args.study, args.variant)
    if args.resolve_only:
        print(json.dumps(resolved, indent=2))
        return 0
    # Experimental factors must come from the manifest, not duplicated CLI flags.
    reserved = {"--" + key.replace("_", "-") for key in resolved["parameters"]}
    if any(value.split("=", 1)[0] in reserved or value == "--repair-run-dir" or value.startswith("--repair-run-dir=")
           for value in remaining):
        parser.error("Study factors are manifest-owned; use openhands_runner.py for repair continuations")
    declared = []
    for name, value in resolved["parameters"].items():
        declared.extend(["--" + name.replace("_", "-"), str(value)])
    return openhands_runner.main([*declared, *remaining], study_context=resolved)


if __name__ == "__main__":
    raise SystemExit(main())

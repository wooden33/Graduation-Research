"""Bounded post-coverage refinement, using isolated PIT evaluations as evidence."""

from __future__ import annotations

import contextlib
import hashlib
import io
import json
from pathlib import Path
import time
import xml.etree.ElementTree as ET

from . import mutation
from .provenance import write_json_atomic


def read_mutants(path: Path) -> dict:
    """Use bytecode identity, never a source line alone, to match PIT mutants."""
    mutants = {}
    for item in ET.parse(str(path)).getroot():
        if item.tag.rsplit("}", 1)[-1] != "mutation":
            continue
        fields = {child.tag.rsplit("}", 1)[-1]: child for child in item}
        values = {name: node.text or "" for name, node in fields.items()}
        indices = fields.get("indexes")
        indexes = [node.text for node in indices] if indices is not None else [values.get("index")]
        identity = [values.get(name) for name in
                    ("mutatedClass", "mutatedMethod", "methodDescription", "mutator")]
        if not all(identity) or not indexes or any(value is None for value in indexes):
            raise ValueError("PIT report lacks a stable mutation identity")
        key = hashlib.sha256(json.dumps(identity + [indexes]).encode()).hexdigest()
        if key in mutants:
            raise ValueError("Duplicate mutation identity in PIT report")
        mutants[key] = dict(id=key, status=item.get("status"), indexes=indexes,
                            **{name: values.get(name, "") for name in (
                                "mutatedClass", "mutatedMethod", "methodDescription",
                                "mutator", "lineNumber", "description", "sourceFile")})
    return mutants


class MutationRefinement:
    """Append tests transactionally; failed proposals cannot alter the accepted suite.

    All PIT runs use the same full focal-class scope. This is deliberately more
    expensive than selective replay, but detects lost kills and scope changes.
    Time limits bound each PIT subprocess; an in-flight LLM request uses the
    existing model client's timeout and may finish after the scheduling budget.
    """

    def __init__(self, args, generator, output: Path):
        self.args = args
        self.generator = generator
        self.output = output
        self.deadline = 0.0
        self.summary = dict(schema_version=1, status="running", rounds=[], tokens=0,
                            accepted=0, selection="SURVIVED only", error=None)

    def _save(self) -> None:
        if not write_json_atomic(self.output / "refinement.json", self.summary):
            raise OSError("Could not persist mutation refinement evidence")

    def _evaluate(self, name: str) -> dict:
        remaining = int(self.deadline - time.monotonic())
        if remaining <= 0:
            raise TimeoutError("Mutation refinement scheduling budget exhausted")
        args = self.args
        folder = self.output / name
        command = ["run", "--project-dir", str(Path(args.project_directory).resolve()),
                   "--source-file", str(Path(args.source_code_file).resolve()),
                   "--test-file", str(Path(self.generator.test_code_file).resolve()),
                   "--test-destination", str(Path(args.test_code_file).resolve().relative_to(
                       Path(args.project_directory).resolve())),
                   "--output-dir", str(folder), "--pit-version", args.mutation_pit_version,
                   "--mutators", args.mutation_mutators, "--timeout-seconds", str(remaining)]
        if args.mutation_java_home:
            command += ["--java-home", args.mutation_java_home]
        if args.mutation_junit5_plugin_version:
            command += ["--junit5-plugin-version", args.mutation_junit5_plugin_version]
        options = mutation.build_parser().parse_args(command)
        with contextlib.redirect_stdout(io.StringIO()):
            code = mutation.evaluate(options)
        result = json.loads((folder / "mutation_summary.json").read_text())
        if code or result["status"] not in ("completed", "no_mutations"):
            raise RuntimeError("PIT evaluation failed: {} ({})".format(name, result.get("error")))
        result["mutants"] = read_mutants(Path(result["xml_report"]))
        return result

    def _prompt(self, target: dict, feedback: str) -> dict:
        from jinja2 import Environment, StrictUndefined
        from .config_loader import get_settings

        template = get_settings().mutation_refinement_prompt
        context = dict(target=json.dumps(target, indent=2),
                       source=Path(self.args.source_code_file).read_text(),
                       tests=Path(self.generator.test_code_file).read_text(),
                       dependencies=self.generator.test_dependencies,
                       feedback=feedback, junit_version=self.args.junit_version)
        renderer = Environment(undefined=StrictUndefined)
        return {key: renderer.from_string(str(template[key])).render(**context)
                for key in ("system", "user")}

    def run(self) -> dict:
        self.output.mkdir(parents=True, exist_ok=False)
        started = time.monotonic()
        self.deadline = started + self.args.mutation_timeout_seconds
        suite = Path(self.generator.test_code_file)
        initial = suite.read_bytes()
        accepted_bytes = initial
        (self.output / "before.java").write_bytes(initial)
        self.summary["before_sha256"] = hashlib.sha256(initial).hexdigest()
        self._save()
        current = baseline = None
        try:
            baseline = self._evaluate("baseline")
            current = baseline
            self.summary["baseline_score"] = baseline["mutation_score"]
            attempted = set()
            stale = 0
            for number in range(1, self.args.mutation_max_targets + 1):
                targets = [m for m in current["mutants"].values()
                           if m["status"] == "SURVIVED" and m["id"] not in attempted]
                targets.sort(key=lambda m: (m["mutatedClass"], int(m["lineNumber"]), m["id"]))
                if not targets:
                    self.summary["stop_reason"] = "no_unattempted_survivors"
                    break
                target = targets[0]
                attempted.add(target["id"])
                feedback = "No previous proposal for this target."
                accepted = False
                for attempt in range(1, self.args.mutation_attempts_per_target + 1):
                    if time.monotonic() >= self.deadline:
                        raise TimeoutError("Mutation refinement scheduling budget exhausted")
                    entry = dict(target=target, target_number=number, attempt=attempt,
                                 accepted=False, reason="pending")
                    self.summary["rounds"].append(entry)
                    self._save()
                    proposals, tokens = self.generator.generate_test_by_prompt_llm(
                        self._prompt(target, feedback), max_tokens=4096)
                    self.summary["tokens"] += tokens
                    candidates = proposals.get("new_tests") or []
                    if not candidates:
                        entry["reason"] = "no_candidate"
                        feedback = "Return one concrete new test with a contract-grounded assertion."
                        self._save()
                        continue
                    # Each paid proposal validates exactly one appended test.
                    candidate = candidates[0]
                    entry["candidate"] = candidate
                    if not str(candidate.get("oracle_rationale", "")).strip():
                        entry["reason"] = "missing_oracle_rationale"
                        feedback = "Include oracle_rationale explaining the expected behavior's contract."
                        self._save()
                        continue
                    pointer_names = ("relevant_line_number_to_insert_tests_before",
                                     "relevant_line_number_to_insert_imports_after")
                    pointers = {name: getattr(self.generator, name) for name in pointer_names}
                    queue_size = len(self.generator.failed_test_runs)
                    try:
                        validation = self.generator.validate_test(candidate)
                        entry["original_validation"] = validation
                        if validation["status"] != "PASS":
                            entry["reason"] = "original_program_failed"
                            feedback = str(validation.get("stdout", ""))[-8000:] + str(validation.get("stderr", ""))[-4000:]
                            continue
                        trial = self._evaluate("target-{:03d}-attempt-{:02d}".format(number, attempt))
                        old, new = current["mutants"], trial["mutants"]
                        lost = [key for key in old if old[key]["status"] == "KILLED"
                                and (key not in new or new[key]["status"] != "KILLED")]
                        killed = new.get(target["id"], {}).get("status") == "KILLED"
                        accepted = old.keys() == new.keys() and killed and not lost
                        entry.update(accepted=accepted, lost_kills=lost,
                                     mutation_score=trial["mutation_score"],
                                     reason="accepted" if accepted else "target_survived_or_regression_or_scope_changed")
                        if accepted:
                            current = trial
                            accepted_bytes = suite.read_bytes()
                            self.summary["accepted"] += 1
                            break
                        feedback = "The test passed on the original but did not satisfy the mutation gate. " + entry["reason"]
                    finally:
                        # validate_test queues failed candidates for coverage repair;
                        # refinement owns these retries, so restore that queue too.
                        del self.generator.failed_test_runs[queue_size:]
                        if not entry["accepted"]:
                            suite.write_bytes(accepted_bytes)
                            for name, value in pointers.items():
                                setattr(self.generator, name, value)
                        self._save()
                stale = 0 if accepted else stale + 1
                if stale >= self.args.mutation_stagnation_limit:
                    self.summary["stop_reason"] = "stagnation_limit"
                    break
            else:
                self.summary["stop_reason"] = "target_limit"
            self.summary.update(status="completed", final_score=current["mutation_score"],
                                extra_killed=sum(m["status"] == "KILLED" for m in current["mutants"].values())
                                - sum(m["status"] == "KILLED" for m in baseline["mutants"].values()))
        except TimeoutError as exc:
            self.summary.update(status="budget_exhausted", error=str(exc))
        except KeyboardInterrupt:
            self.summary.update(status="interrupted", error="Interrupted by user")
            raise
        except Exception as exc:
            self.summary.update(status="failed", error=str(exc))
            self.generator.logger.exception("Mutation refinement failed")
        finally:
            suite.write_bytes(accepted_bytes)
            (self.output / "after.java").write_bytes(accepted_bytes)
            self.summary["after_sha256"] = hashlib.sha256(accepted_bytes).hexdigest()
            if baseline is not None and current is not None:
                self.summary.update(final_score=current["mutation_score"],
                    extra_killed=sum(m["status"] == "KILLED" for m in current["mutants"].values())
                    - sum(m["status"] == "KILLED" for m in baseline["mutants"].values()))
            self.summary["elapsed_seconds"] = round(time.monotonic() - started, 3)
            self._save()
        return self.summary

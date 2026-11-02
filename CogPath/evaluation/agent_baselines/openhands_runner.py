#!/usr/bin/env python3
"""Run one OpenHands test-generation case against an isolated Defects4J subject.

This is intentionally a one-case adapter, not a batch evaluation driver. It
copies the Maven subject into a run directory, lets OpenHands work only there,
then performs a final Maven/JaCoCo measurement and stores all raw logs.
"""

from __future__ import annotations

import argparse
import configparser
import csv
import datetime as dt
import json
import os
import shutil
import subprocess
import sys
import time
import uuid
import xml.etree.ElementTree as ET
from pathlib import Path
from typing import Any, Dict, Optional, Tuple


EVAL_DIR = Path(__file__).resolve().parents[1]
REPO_DIR = EVAL_DIR.parent
SUBJECTS_DIR = REPO_DIR / "defects4j-subjects-notests"
CODEFILES_DIR = EVAL_DIR / "defects4j-codefiles"
sys.path.insert(0, str(REPO_DIR / "src"))
sys.path.insert(0, str(EVAL_DIR))
from candidate_projects.adapter import projects as candidate_projects, source_item, prepare as prepare_candidate, config as candidate_config, write_toolchains
from cogpath.failure_classification import FailureClassifier, failure_evidence
from cogpath.evidence_graph import EvidenceGraph
from cogpath.multi_agent import Collaboration

PROFILE_FILE = REPO_DIR / "src" / "cogpath" / "model_profiles.ini"
LOCAL_PROFILE_FILE = REPO_DIR / "src" / "cogpath" / "model_profiles.local.ini"


def _model_profile(alias: str) -> Dict[str, str]:
    parser = configparser.ConfigParser(interpolation=None)
    parser.read([str(PROFILE_FILE), str(LOCAL_PROFILE_FILE)], encoding="utf-8")
    if not parser.has_section(alias):
        raise ValueError("Unknown model profile {!r} in {}".format(alias, PROFILE_FILE))
    section = parser[alias]
    env_name = section.get("api_key_env", "").strip()
    api_key = section.get("api_key", "").strip()
    if not api_key and env_name:
        api_key = os.environ.get(env_name, "")
    if not api_key:
        raise ValueError(
            "Profile {!r} needs api_key or a valid api_key_env setting".format(alias)
        )
    raw_params = section.get("litellm_params", "").strip()
    try:
        litellm_params = json.loads(raw_params) if raw_params else {}
    except json.JSONDecodeError as exc:
        raise ValueError("Invalid litellm_params for profile {!r}: {}".format(alias, exc))
    if not isinstance(litellm_params, dict):
        raise ValueError("litellm_params for profile {!r} must be a JSON object".format(alias))
    return {
        "alias": alias,
        "model": section.get("model", "").strip(),
        "base_url": section.get("api_base", "").strip(),
        "api_key_env": env_name,
        "api_key": api_key,
        "litellm_params": litellm_params,
    }


def _find_class(project: str, class_name: str) -> Dict[str, Any]:
    if project in candidate_projects():
        return source_item(project, class_name)
    index = CODEFILES_DIR / "{}-codefiles.json".format(project)
    if not index.is_file():
        raise ValueError("No source index for project {}: {}".format(project, index))
    data = json.loads(index.read_text(encoding="utf-8"))
    for group in ("src_test_exact_match", "src_test_fuzz_match", "src_without_tests"):
        for item in data.get(group, []):
            if item.get("src_name") == class_name:
                return item
    raise ValueError("Class {!r} not found in project {}".format(class_name, project))


def _subject_paths(project: str, item: Dict[str, Any]) -> Tuple[Path, Path, Path]:
    if project in candidate_projects():
        record = candidate_projects()[project]
        cfg = candidate_config(project, REPO_DIR/record["source_directory"], item["src_name"],
                               "<model>", Path("/usr/lib/jvm/java-17-openjdk-amd64"))
        return tuple(Path(cfg[key]) for key in ("project_directory", "source_code_file", "test_code_file"))
    project_dir = SUBJECTS_DIR / project
    if project == "Gson-16f":
        project_dir = project_dir / "gson"
    source_name = str(item["src_path"]).replace(
        "defects4j-subjects", "defects4j-subjects-notests"
    ).lstrip("../")
    source = (REPO_DIR / source_name).resolve()
    # Preserve the dataset's known source-layout exceptions.
    source_rel = source.relative_to(project_dir.resolve())
    parts = source_rel.parts
    if project == "JxPath-22f":
        if len(parts) < 4 or parts[:2] != ("src", "java"):
            raise ValueError("Unexpected JXPath source path: {}".format(source))
        test_rel = Path("src/test") / Path(*parts[2:-1]) / (str(item["src_name"]) + "Test.java")
    else:
        if len(parts) < 5 or parts[:3] != ("src", "main", "java"):
            raise ValueError("Unexpected source layout: {}".format(source))
        test_rel = Path("src/test/java") / Path(*parts[3:-1]) / (str(item["src_name"]) + "Test.java")
    return project_dir, source, project_dir / test_rel


def _task_text(
    project: str,
    class_name: str,
    source_rel: Path,
    test_rel: Path,
    workflow: str = "baseline",
    junit_version: int = 4,
    test_command: Optional[str] = None,
) -> str:
    test_class = test_rel.stem
    task = """Create a JUnit 4 test suite for the Java class under test.

Project: {project}
Focal class: {source}
Required test file: {test}
Test class name: {test_class}

Goal: maximize line and branch coverage of the focal class with executable tests.
Work only in the required test file. Do not modify production sources, pom.xml,
build scripts, or other existing tests. Inspect the focal class and relevant
project APIs, then create the initial test suite promptly; avoid broad searches
through unrelated files. Add focused tests for distinct behaviors and edge cases.
Run the following command from this project root to compile and execute your
test and generate JaCoCo coverage, then inspect the focal class row in
target/jacoco/jacoco.csv and revise tests to cover feasible missed branches:

    mvn clean package -Dtest={test_class}

Do not claim success unless the command completes successfully. Keep the final
test self-contained and compatible with this project's existing dependencies.
""".format(project=project, source=source_rel.as_posix(), test=test_rel.as_posix(), test_class=test_class)
    if workflow in ("cogpath", "abws"):
        task += """

Use this CogPath-inspired workflow:

1. **Constraint hints:** inspect the focal class and identify its branch
   predicates. For each target branch, record the concrete input condition
   needed to reach it, including relevant object state and call order. Update
   the target list from JaCoCo after each run.
2. **Backward dependency context:** for each target condition, trace only the
   fields, constructors, setters, helper calls, and collaborator behavior that
   can affect it. Read those definitions and use the smallest relevant context
   needed to construct the required state. Avoid unrelated code searches.
3. **Generate and validate:** write focused tests for the target branches. Run
   Maven, inspect Surefire failures and the focal class row in JaCoCo, then
   repair failing tests and target still-uncovered branches in the next round.
4. **Keep evidence:** do not mark a branch covered from reasoning alone; use
   JaCoCo. Do not change production files, build files, or existing tests.

Keep the first pass bounded: read the focal source first, inspect at most three
directly relevant project files, then create the initial test file. Do not search
the full repository or filesystem, inspect dependency caches, or run a separate
dependency-resolution command. Let the specified Maven test command resolve
dependencies. If Maven is still running, wait for that same command instead of
starting exploratory searches.

Before finishing, summarize the target conditions, dependency context used,
Maven result, and final line/branch coverage reported by JaCoCo.
"""
    if workflow == "abws":
        task += """

ABWS (Adaptive Backward Slicing) tool policy:
After the first successful Maven run, identify an uncovered target in the focal
source and call adaptive_backward_slice with its source line range before the
next coverage-directed test batch. Repeat after each new successful measurement
while missed branches remain. This tool reads measured coverage/test outcomes
and asks Jev whether to run the original CogPath backward slicer. Do not bypass
the tool by performing an extra slicing analysis yourself. If should_slice is
false, continue ordinary condition-guided generation and repair; if true, use
the returned slice/prerequisites to construct tests. Never infer coverage from
the tool's reasoning. It is not a CFG selector; you must choose source targets
using code and JaCoCo evidence. Report tool decisions and actual slice calls.
"""
    return task.replace("JUnit 4", "JUnit {}".format(junit_version)).replace(
        "mvn clean package -Dtest="+test_class, test_command or "mvn clean package -Dtest="+test_class)


def _jacoco_metrics(report: Path, class_name: str) -> Dict[str, Any]:
    if not report.is_file():
        return {"jacoco_csv": str(report), "found": False}
    matches = []
    with report.open("r", encoding="utf-8-sig", newline="") as handle:
        for row in csv.DictReader(handle):
            if row.get("CLASS") == class_name:
                matches.append(row)
    if not matches:
        return {"jacoco_csv": str(report), "found": False}
    totals = {key: sum(int(row[key]) for row in matches) for key in (
        "LINE_MISSED", "LINE_COVERED", "BRANCH_MISSED", "BRANCH_COVERED"
    )}
    line_total = totals["LINE_MISSED"] + totals["LINE_COVERED"]
    branch_total = totals["BRANCH_MISSED"] + totals["BRANCH_COVERED"]
    totals.update({
        "jacoco_csv": str(report),
        "found": True,
        "line_coverage": 100.0 * totals["LINE_COVERED"] / line_total if line_total else 0.0,
        "branch_coverage": 100.0 * totals["BRANCH_COVERED"] / branch_total if branch_total else 0.0,
    })
    return totals


def _surefire_metrics(project_dir: Path, test_class: str) -> Dict[str, Any]:
    reports = list((project_dir / "target" / "surefire-reports").glob("TEST-*.xml"))
    found = []
    for report in reports:
        try:
            root = ET.parse(str(report)).getroot()
        except ET.ParseError:
            continue
        if root.get("name", "").endswith("." + test_class) or root.get("name") == test_class:
            found.append(root)
    if not found:
        return {"report_found": False}
    return {
        "report_found": True,
        "tests": sum(int(node.get("tests", 0)) for node in found),
        "failures": sum(int(node.get("failures", 0)) for node in found),
        "errors": sum(int(node.get("errors", 0)) for node in found),
        "skipped": sum(int(node.get("skipped", 0)) for node in found),
    }


def _failing_test_cases(project_dir: Path, test_class: str) -> list[str]:
    names = []
    for report in (project_dir / "target" / "surefire-reports").glob("TEST-*.xml"):
        try:
            root = ET.parse(str(report)).getroot()
        except ET.ParseError:
            continue
        if not (root.get("name", "").endswith("." + test_class) or root.get("name") == test_class):
            continue
        for case in root.findall("testcase"):
            if case.find("failure") is not None or case.find("error") is not None:
                names.append(case.get("name", "unknown"))
    return names


def _copy_subject(source: Path, destination: Path) -> None:
    ignored = shutil.ignore_patterns(".git", "target", "*.class", ".idea", ".DS_Store")
    shutil.copytree(source, destination, ignore=ignored)


def _agent_usage(run_dir: Path) -> Optional[Dict[str, Any]]:
    summary_path = run_dir / "openhands-summary.json"
    if not summary_path.is_file():
        return None
    try:
        summary = json.loads(summary_path.read_text(encoding="utf-8"))
        all_metrics = summary.get("stats", {}).get("usage_to_metrics", {})
        metrics = all_metrics.get("openhands-agent", {})
        if summary.get("multi_agent"):
            keys = ("prompt_tokens", "completion_tokens", "cache_read_tokens", "reasoning_tokens")
            totals = {}
            for key in keys:
                values = [(m.get("accumulated_token_usage") or {}).get(key) for m in all_metrics.values()]
                totals[key] = sum(v for v in values if isinstance(v, (int, float))) if any(v is not None for v in values) else None
            cost_available = any(m.get("costs") for m in all_metrics.values())
            return dict(execution_status=summary["execution_status"],
                request_count=summary["multi_agent"]["calls"], roles=summary["multi_agent"]["roles"],
                reported_cost=sum(m.get("accumulated_cost", 0) for m in all_metrics.values()) if cost_available else None,
                cost_available=cost_available, **totals)
        usage = metrics.get("accumulated_token_usage", {})
        costs = metrics.get("costs") or []
        return {
            "execution_status": summary.get("execution_status"),
            "request_count": len(metrics.get("token_usages") or []),
            "prompt_tokens": usage.get("prompt_tokens"),
            "completion_tokens": usage.get("completion_tokens"),
            "cache_read_tokens": usage.get("cache_read_tokens"),
            "reasoning_tokens": usage.get("reasoning_tokens"),
            "reported_cost": metrics.get("accumulated_cost") if costs else None,
            "cost_available": bool(costs),
        }
    except (OSError, ValueError, TypeError):
        return None


def _python_from_openhands_cli() -> str:
    executable = shutil.which("openhands")
    if not executable:
        raise SystemExit(
            "OpenHands CLI not found. Set OPENHANDS_PYTHON or pass --openhands-python."
        )
    resolved = Path(executable).resolve()
    try:
        first_line = resolved.read_text(encoding="utf-8").splitlines()[0]
    except (OSError, IndexError):
        raise SystemExit(
            "Cannot infer OpenHands Python from {}; pass --openhands-python.".format(resolved)
        )
    if not first_line.startswith("#!"):
        raise SystemExit(
            "OpenHands launcher has no Python shebang: {}; pass --openhands-python.".format(resolved)
        )
    return first_line[2:].split()[0]


def main(argv=None, *, study_context=None) -> int:
    parser = argparse.ArgumentParser(description=__doc__, allow_abbrev=False)
    parser.add_argument("--project", required=True, help="Defects4J id, e.g. JacksonXml-5f")
    parser.add_argument("--class", dest="class_name", required=True, help="Focal Java class")
    parser.add_argument("--model-profile", default="deepseek-v4.1-flash")
    parser.add_argument(
        "--workflow", choices=("baseline", "cogpath", "abws"), default="baseline",
        help="Agent task workflow; cogpath adds target conditions, dependency tracing, and coverage feedback",
    )
    parser.add_argument("--openhands-python", default=os.environ.get("OPENHANDS_PYTHON"),
                        help="Python executable in the OpenHands uv tool environment")
    parser.add_argument("--runtime-image", default=None)
    parser.add_argument("--max-iterations", type=int, default=24)
    parser.add_argument("--timeout-seconds", type=int, default=600)
    parser.add_argument("--maven-timeout-seconds", type=int, default=900)
    parser.add_argument("--prepare-only", action="store_true", help="Copy subject and write task, but do not run the agent")
    parser.add_argument("--run-dir", type=Path, help="Optional explicit output directory")
    parser.add_argument("--repair-run-dir", type=Path,
                        help="Continue a prior failed case in its existing isolated workspace")
    parser.add_argument("--failure-classification-policy", choices=("rules", "jev"), default="rules")
    parser.add_argument("--evidence-mode", choices=("off", "observe", "gate"), default="off",
                        help="Versioned Evidence Graph and optional repair/finish obligations")
    parser.add_argument("--agent-architecture", choices=("single", "multi"), default="single")
    parser.add_argument("--collaboration-max-validations", type=int, default=12)
    parser.add_argument("--collaboration-max-challenges", type=int, default=3)
    parser.add_argument("--failure-classification-endpoint", default="http://127.0.0.1:8008")
    parser.add_argument("--failure-classification-model", default="kev-latest")
    parser.add_argument("--failure-classification-timeout-seconds", type=int, default=30)
    parser.add_argument("--slicing-decision-endpoint", default="http://127.0.0.1:8008")
    parser.add_argument("--slicing-decision-model", default="kev-latest")
    parser.add_argument("--slicing-decision-threshold-percent", type=int, default=50)
    parser.add_argument("--slicing-decision-timeout-seconds", type=int, default=30)
    args = parser.parse_args(argv)
    candidate = candidate_projects().get(args.project)
    if args.runtime_image is None:
        args.runtime_image = "maven:3.9.9-eclipse-temurin-17" if candidate else "maven:3.9.9-eclipse-temurin-8"
    if not 0 <= args.slicing_decision_threshold_percent <= 100 or args.slicing_decision_timeout_seconds <= 0:
        raise SystemExit("Invalid ABWS decision threshold or timeout")

    if args.failure_classification_timeout_seconds <= 0:
        raise SystemExit("Failure classification timeout must be positive")

    item = _find_class(args.project, args.class_name)
    project_dir, source, test_file = _subject_paths(args.project, item)
    if not project_dir.is_dir() or not source.is_file():
        raise SystemExit("Subject or focal source is missing: {} / {}".format(project_dir, source))
    if not test_file.is_relative_to(project_dir):
        raise SystemExit("Resolved test path escaped subject root: {}".format(test_file))
    source_rel = source.relative_to(project_dir)
    test_rel = test_file.relative_to(project_dir)
    test_class = test_file.stem

    profile = None if args.prepare_only else _model_profile(args.model_profile)
    stamp = dt.datetime.now(dt.timezone.utc).strftime("%Y%m%dT%H%M%SZ")
    if args.repair_run_dir:
        if args.run_dir or args.prepare_only:
            raise SystemExit("--repair-run-dir cannot be combined with --run-dir or --prepare-only")
        base_run_dir = args.repair_run_dir.resolve()
        base_metadata_path = base_run_dir / "run.json"
        if not base_metadata_path.is_file():
            raise SystemExit("Cannot repair run without run.json: {}".format(base_metadata_path))
        base_metadata = json.loads(base_metadata_path.read_text(encoding="utf-8"))
        study_context = base_metadata.get("experiment", study_context)
        # Continuations inherit the original workflow instead of silently relabeling it.
        args.workflow = base_metadata.get("workflow", args.workflow)
        args.evidence_mode = base_metadata.get("evidence_graph", {}).get("mode", "off")
        args.agent_architecture = base_metadata.get("agent_architecture", "single")
        previous_collaboration = base_metadata.get("multi_agent_config", {})
        args.collaboration_max_validations = previous_collaboration.get("max_validations", args.collaboration_max_validations)
        args.collaboration_max_challenges = previous_collaboration.get("max_challenges", args.collaboration_max_challenges)
        previous_failure = base_metadata.get("failure_classification", {})
        for key in ("policy", "endpoint", "model", "timeout_seconds"):
            if key in previous_failure:
                setattr(args, "failure_classification_" + key, previous_failure[key])
        if args.workflow == "abws" and base_metadata.get("abws"):
            previous_abws = base_metadata["abws"]
            args.slicing_decision_endpoint = previous_abws["endpoint"]
            args.slicing_decision_model = previous_abws["model"]
            args.slicing_decision_threshold_percent = previous_abws["threshold_percent"]
            args.slicing_decision_timeout_seconds = previous_abws["timeout_seconds"]
        if (base_metadata.get("project"), base_metadata.get("class")) != (args.project, args.class_name):
            raise SystemExit("Repair project/class do not match the prior run metadata")
        if base_metadata.get("model_profile") != args.model_profile:
            raise SystemExit("Repair model profile must match the prior run")
        workspace = base_run_dir / "workspace"
        if candidate:
            workspace = workspace / candidate["module"]
        if not workspace.is_dir() or not (workspace / test_rel).is_file():
            raise SystemExit("Prior run workspace or generated test is missing")
        run_dir = base_run_dir / "repairs" / stamp
        prior_tests = base_metadata.get("metrics", {}).get("tests", {})
        failing_tests = _failing_test_cases(workspace, test_class)
        if base_metadata.get("workflow") in ("cogpath", "abws"):
            maven_log = base_run_dir / "final-maven.log"
            suite_metrics = _surefire_metrics(workspace, test_class)
            compiler_errors = []
            if maven_log.is_file():
                compiler_errors = [
                    line.strip() for line in maven_log.read_text(
                        encoding="utf-8", errors="replace"
                    ).splitlines() if "[ERROR]" in line
                ][-30:]
            repair_task = """Continue the CogPath-inspired test-generation run for {project}::{class_name}.

The existing test file is {test}. The most recent Surefire report says:
{suite_metrics}
These test methods failed:
{failing_tests}

The earlier compiler diagnostics (if already resolved, ignore them) were:
{compiler_errors}

Use the Surefire report, test file and directly relevant focal source/API for
this validity repair. Do not browse unrelated files or repository history.
Keep every test that passed. Diagnose and correct the listed failing methods
while preserving target calls and assertions. Do not delete failing tests or
weaken their assertions to make the suite pass. Then run `mvn clean package -Dtest={test_class}`. If the
suite passes, inspect JaCoCo and report measured line/branch coverage. Do not
add new tests in this continuation.
""".format(
                project=args.project, class_name=args.class_name,
                test=test_rel.as_posix(), test_class=test_class,
                suite_metrics=json.dumps(suite_metrics, sort_keys=True),
                failing_tests="\n".join(failing_tests) or "No failing methods listed.",
                compiler_errors="\n".join(compiler_errors) or "No compiler diagnostics were recorded.",
            )
        else:
            repair_task = """Repair the generated test suite for {project}::{class_name}.

The existing test file is {test}. The last Maven run executed {test_count} tests
and reported {failure_count} assertion failures and {error_count} errors. The
failing methods are: {failing_tests}.

Work only in {test}. Do not edit production files, pom.xml, or other tests. Do
not create scratch Java programs, investigate repository history, or browse
unrelated source. Use the existing Surefire report and listed method names. Do
not browse unrelated source. Diagnose and correct only the listed failing
test methods; preserve every passing method, target call and assertion intent.
Do not delete tests or weaken assertions to make them pass. Run
`mvn clean package -Dtest={test_class}` immediately after the edit. If it still
fails, fix only the newly reported failing methods and rerun Maven. Once Maven
passes, report line and branch coverage for {class_name} from
target/jacoco/jacoco.csv. Do not add tests.
""".format(
            project=args.project, class_name=args.class_name,
            test=test_rel.as_posix(), test_class=test_class,
            test_count=prior_tests.get("tests", "unknown"),
            failure_count=prior_tests.get("failures", "unknown"),
            error_count=prior_tests.get("errors", "unknown"),
            failing_tests=", ".join(failing_tests[:30]) or "not listed",
        )
    else:
        if args.run_dir and args.run_dir.exists():
            raise SystemExit("Run directory already exists: {}".format(args.run_dir))
        base_run_dir = None
        workspace = None
        run_dir = args.run_dir or EVAL_DIR / "result-files" / "openhands" / args.project / args.class_name / stamp
        run_dir = run_dir.resolve()
        workspace = run_dir / "workspace"
        repair_task = None
    if args.agent_architecture == "multi":
        if args.evidence_mode != "gate" or args.workflow == "abws" or args.failure_classification_policy != "rules":
            raise SystemExit("Multi-agent mode requires evidence gate, rules classification, and baseline/cogpath workflow")
        if min(args.collaboration_max_validations, args.collaboration_max_challenges, args.max_iterations, args.timeout_seconds) <= 0:
            raise SystemExit("Multi-agent budgets must be positive")
    run_dir.mkdir(parents=True, exist_ok=False)
    if not args.repair_run_dir:
        if candidate:
            workspace = prepare_candidate(args.project, workspace)
        else:
            _copy_subject(project_dir, workspace)
    container_workspace = "/workspace"
    mount_workspace = workspace
    candidate_test_command = None
    container_maven_command = ["mvn", "clean", "package", "-Dtest="+test_class]
    if candidate:
        mount_workspace = run_dir/"workspace" if not base_run_dir else base_run_dir/"workspace"
        container_workspace = "/workspace" + ("/"+candidate["module"] if candidate["module"] != "." else "")
        container_maven_command = ["mvn", "-B", "-ntp", "-t", ".abws-toolchains-container.xml",
            "-Pabws-evaluation", "-Dtest="+test_class, "clean", "test"]
        import shlex
        candidate_test_command = shlex.join(container_maven_command)
        write_toolchains(workspace, Path("/opt/java/openjdk"))
        (workspace/".abws-toolchains.xml").rename(workspace/".abws-toolchains-container.xml")
        write_toolchains(workspace, Path("/usr/lib/jvm/java-17-openjdk-amd64"))
    failure_policy = """

Test failure classification policy:
Use validate_and_classify_tests after creating or editing tests, before choosing
repair actions, instead of running Maven directly in the terminal. The tool runs
the focal suite and classifies compile/assertion/runtime/timeout/environment/unknown
failures from actual output and fresh reports. Follow its guidance. An assertion
failure is not proof the oracle is wrong. Never delete tests, skip them, swallow
exceptions, or copy actual into expected merely to pass. For environment blockers,
leave the failure unresolved and report it. A failed classifier is not a diagnosis.
For repair continuations, call the tool first to obtain fresh failure evidence.
"""
    evidence_enabled = args.evidence_mode != "off"
    if evidence_enabled:
        failure_policy += """

Evidence Graph policy:
Your available tools are evidence_graph and validate_and_classify_tests (plus
adaptive_backward_slice if ABWS is enabled). There is no terminal or general
file editor. Use evidence_graph list_files/read_source for bounded analysis,
and edit_test to change only the required test. Create the initial test in one
edit, then validate. Validate each edit before making another. On a failure,
read relevant source, propose a hypothesis citing the latest validation ID and
source evidence ID, state a concrete mechanism and why the focal suite should
pass after the proposed repair, then assess the hypothesis before editing.
Missing obligations require additional source inspection or a fresh validation.
Record counterevidence with relate/contradicts, and retract rejected hypotheses.
All dependency edges are inferences unless separately witnessed by execution.
Do not delete tests, weaken assertions, swallow exceptions or change test intent.
Before finishing, call evidence_graph finish and report its actual result.
Operational sufficiency is not proof of root cause or semantic correctness.
"""
    if args.agent_architecture == "multi":
        failure_policy = """

Multi-agent execution policy:
The controller schedules independent analyst, implementer and challenger conversations.
Agents use only their role-constrained collaboration tool. The controller executes
the stated Maven command, collects actual failures, and owns validation and budgets.
The analyst freezes documented behavior/assertion obligations, diagnoses failures and
maps obligations to actual Java AST assertions. The implementer alone edits the focal
test. The challenger proposes a targeted production mutation executed only in a copied
workspace. A passing suite alone is insufficient: each critical obligation requires
a current review and an executed challenge detected by its target assertion.
Missing normative basis, skipped probes, invalid mutations and unassignable failures
remain unresolved. Never change expected values from actual output alone.
"""
    (run_dir / "task.md").write_text(
        (repair_task or _task_text(
            args.project, args.class_name, source_rel, test_rel, args.workflow,
            candidate["junit_major"] if candidate else 4, candidate_test_command
        )).replace("mvn clean package -Dtest="+test_class,
                   candidate_test_command or "mvn clean package -Dtest="+test_class) + failure_policy,
        encoding="utf-8",
    )
    metadata: Dict[str, Any] = {
        "project": args.project,
        "class": args.class_name,
        "model_profile": args.model_profile,
        "model_id": profile["model"] if profile else None,
        "source": source_rel.as_posix(),
        "test_file": test_rel.as_posix(),
        "created_utc": stamp,
        "workspace": str(workspace),
        "phase": "repair" if args.repair_run_dir else "initial",
        "workflow": args.workflow,
        "agent_architecture": args.agent_architecture,
        "base_run_dir": str(base_run_dir) if base_run_dir else None,
        "openhands_timeout_seconds": args.timeout_seconds,
        "maven_timeout_seconds": args.maven_timeout_seconds,
    }
    if candidate:
        metadata["candidate"] = dict(commit=candidate["commit"], module=candidate["module"],
            junit_version=candidate["junit_major"], runtime_image=args.runtime_image,
            container_workspace=container_workspace, maven_command=container_maven_command)
    if study_context is not None:
        metadata["experiment"] = study_context
        (run_dir / "study-resolved.json").write_text(json.dumps(study_context, indent=2) + "\n")
    metadata["failure_classification"] = dict(policy=args.failure_classification_policy,
        endpoint=args.failure_classification_endpoint, model=args.failure_classification_model,
        timeout_seconds=args.failure_classification_timeout_seconds,
        network_mode="host" if args.failure_classification_policy == "jev" or args.workflow == "abws" else "bridge")
    if args.workflow == "abws":
        metadata["abws"] = dict(endpoint=args.slicing_decision_endpoint,
            model=args.slicing_decision_model,
            threshold_percent=args.slicing_decision_threshold_percent,
            timeout_seconds=args.slicing_decision_timeout_seconds,
            network_mode="host", repair_only=bool(args.repair_run_dir))
    if evidence_enabled:
        if base_run_dir:
            previous_run = Path(base_metadata.get("latest_repair_run", str(base_run_dir)))
            previous_graph = previous_run / "evidence-graph.json"
            if not previous_graph.is_file():
                raise SystemExit("Prior evidence graph is missing: {}".format(previous_graph))
            shutil.copyfile(previous_graph, run_dir / "evidence-graph.json")
            if (previous_run / "evidence-artifacts").is_dir():
                shutil.copytree(previous_run / "evidence-artifacts", run_dir / "evidence-artifacts")
            if args.agent_architecture == "multi" and (previous_run / "challenges").is_dir():
                shutil.copytree(previous_run / "challenges", run_dir / "challenges",
                                ignore=shutil.ignore_patterns("workspace"))
        graph = EvidenceGraph(workspace=workspace, test_file=test_rel.as_posix(),
                              graph_path=run_dir / "evidence-graph.json", mode=args.evidence_mode)
        metadata["evidence_graph"] = dict(mode=args.evidence_mode, schema_version=1,
            graph_file="evidence-graph.json", tools="constrained source reads/test edits/fixed validation",
            inherited_from=str(previous_run) if base_run_dir else None)
    if args.agent_architecture == "multi":
        settings = dict(source=source_rel.as_posix(), timeout_seconds=args.timeout_seconds,
            max_validations=args.collaboration_max_validations, max_challenges=args.collaboration_max_challenges)
        metadata["multi_agent_config"] = settings
        (run_dir / "multi-agent-config.json").write_text(json.dumps(settings, indent=2) + "\n")
    if args.prepare_only:
        metadata["status"] = "prepared_only"
        (run_dir / "run.json").write_text(json.dumps(metadata, indent=2) + "\n", encoding="utf-8")
        print(json.dumps(metadata, indent=2))
        return 0

    model_alias = profile["model"]
    if not model_alias:
        raise SystemExit("Model profile {!r} has no LiteLLM model id".format(args.model_profile))
    python_exe = Path(args.openhands_python or _python_from_openhands_cli()).absolute()
    if not python_exe.is_file():
        raise SystemExit("OpenHands Python executable not found: {}".format(python_exe))
    python_venv = python_exe.parents[1]
    python_runtime = python_exe.resolve().parents[1]
    for path in (python_venv, python_runtime):
        if not path.is_dir():
            raise SystemExit("OpenHands Python runtime path does not exist: {}".format(path))
    profile_path = run_dir / "model-profile.json"
    worker_path = run_dir / "openhands_sdk_worker.py"
    shutil.copyfile(Path(__file__).with_name("openhands_sdk_worker.py"), worker_path)
    shutil.copyfile(Path(__file__).with_name("failure_tool.py"), run_dir / "failure_tool.py")
    if args.agent_architecture == "multi":
        for filename in ("multi_agent_worker.py", "multi_agent_prompts.py"):
            shutil.copyfile(Path(__file__).with_name(filename), run_dir / filename)
    if evidence_enabled:
        shutil.copyfile(Path(__file__).with_name("evidence_tool.py"), run_dir / "evidence_tool.py")
        (run_dir / "evidence-config.json").write_text(json.dumps(dict(
            workspace=container_workspace, test_file=test_rel.as_posix(),
            graph_path="/run-data/evidence-graph.json", mode=args.evidence_mode), indent=2) + "\n")
    (run_dir / "failure-config.json").write_text(json.dumps(dict(
        workspace=container_workspace, test_class=test_class, policy=args.failure_classification_policy,
        endpoint=args.failure_classification_endpoint, model=args.failure_classification_model,
        timeout_seconds=args.failure_classification_timeout_seconds,
        maven_timeout_seconds=args.maven_timeout_seconds,
        log_path="/run-data/repair-decisions.jsonl", maven_command=container_maven_command), indent=2) + "\n")
    if args.workflow == "abws":
        shutil.copyfile(Path(__file__).with_name("abws_tool.py"), run_dir / "abws_tool.py")
        (run_dir / "abws-config.json").write_text(json.dumps(dict(
            workspace=container_workspace, source=source_rel.as_posix(), class_name=args.class_name, test_class=test_class,
            endpoint=args.slicing_decision_endpoint, model=args.slicing_decision_model,
            threshold_percent=args.slicing_decision_threshold_percent,
            timeout_seconds=args.slicing_decision_timeout_seconds,
            log_path="/run-data/abws-decisions.jsonl",
            template_dir="/cogpath-src/cogpath/prompt_templates/slicer_templates"), indent=2) + "\n")
    uid = os.getuid() if hasattr(os, "getuid") else 1000
    gid = os.getgid() if hasattr(os, "getgid") else uid
    container_python = str(python_exe.resolve())
    python_site_packages = python_venv / "lib" / "python3.12" / "site-packages"
    if not python_site_packages.is_dir():
        raise SystemExit("OpenHands Python packages not found: {}".format(python_site_packages))
    proxy_metadata = {
        "study": study_context["study"] if study_context else (
            "openhands-evidence-graph" if evidence_enabled else "rq1-agent-baselines"),
        "variant": study_context["variant"] if study_context else (
            args.workflow + "-evidence-" + args.evidence_mode if evidence_enabled else args.workflow),
        "model": args.model_profile, "run_id": run_dir.name,
        "project": args.project, "class": args.class_name,
        "component": "openhands-agent",
    }
    profile_for_worker = dict(profile)
    profile_for_worker["proxy_metadata"] = proxy_metadata
    if str(model_alias).startswith("litellm_proxy/"):
        profile_for_worker["base_url"] = "http://host.docker.internal:4000"
    profile_path.write_text(
        json.dumps({key: value for key, value in profile_for_worker.items() if key != "api_key"}, indent=2)
        + "\n", encoding="utf-8"
    )
    container_name = "cogpath-openhands-{}".format(uuid.uuid4().hex[:12])
    command = [
        "docker", "run", "--rm", "--init", "--name", container_name,
        "--user", "{}:{}".format(uid, gid),
        "--network", "host" if args.workflow == "abws" or args.failure_classification_policy == "jev" else "cogpath-litellm-proxy",
        "--add-host", "host.docker.internal:172.20.0.1",
        "--mount", "type=bind,src={},dst=/workspace".format(mount_workspace),
        "--mount", "type=bind,src={},dst=/run-data".format(run_dir),
        "--mount", "type=bind,src={},dst={},readonly".format(python_venv, python_venv),
        "--mount", "type=bind,src={},dst={},readonly".format(python_runtime, python_runtime),
        "--workdir", container_workspace,
        "--env", "HOME=/workspace/.openhands-home",
        "--env", "MAVEN_CONFIG=/workspace/.m2",
        "--env", "PATH=/usr/local/sbin:/usr/local/bin:/usr/sbin:/usr/bin:/sbin:/bin",
        "--env", "PYTHONPATH={}".format(str(python_site_packages) + ":/cogpath-src"),
        "--env", "PYTHONUNBUFFERED=1",
        "--env", "LLM_API_KEY",
        "--env", "LLM_MODEL={}".format(model_alias),
        "--env", "LLM_BASE_URL={}".format(profile_for_worker["base_url"]),
        args.runtime_image,
        container_python, "/run-data/openhands_sdk_worker.py",
        "--workspace", container_workspace,
        "--task", "/run-data/task.md",
        "--profile", "/run-data/model-profile.json",
        "--event-log", "/run-data/openhands.jsonl",
        "--persistence", "/run-data/state",
        "--max-iterations", str(args.max_iterations),
    ]
    image_position = command.index(args.runtime_image)
    command[image_position:image_position] = ["--mount",
        "type=bind,src={},dst=/cogpath-src,readonly".format(REPO_DIR / "src")]
    command.extend(["--failure-config", "/run-data/failure-config.json"])
    if evidence_enabled:
        command.extend(["--evidence-config", "/run-data/evidence-config.json"])
    if args.agent_architecture == "multi":
        command.extend(["--multi-agent-config", "/run-data/multi-agent-config.json"])
    if args.workflow == "abws":
        # Jev binds only host loopback. Host networking makes it reachable without
        # changing the service bind address; filesystem mounts stay restricted.
        command.extend(["--abws-config", "/run-data/abws-config.json"])
    docker_env = {
        "PATH": os.environ.get("PATH", "/usr/bin:/bin"),
        "HOME": str(Path.home()),
        "LLM_API_KEY": profile["api_key"],
    }
    if os.environ.get("DOCKER_HOST"):
        docker_env["DOCKER_HOST"] = os.environ["DOCKER_HOST"]
    started = time.monotonic()
    agent_exit: Optional[int] = None
    agent_error: Optional[str] = None
    try:
        with (run_dir / "agent-worker.log").open("w", encoding="utf-8") as stdout, \
                (run_dir / "agent-worker.stderr.log").open("w", encoding="utf-8") as stderr:
            completed = subprocess.run(
                command, env=docker_env, stdout=stdout, stderr=stderr,
                timeout=args.timeout_seconds, check=False,
            )
            agent_exit = completed.returncode
    except subprocess.TimeoutExpired:
        agent_error = "OpenHands exceeded the configured timeout"
        subprocess.run(
            ["docker", "rm", "--force", container_name],
            env={"PATH": os.environ.get("PATH", "/usr/bin:/bin")},
            stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL, check=False,
        )
    except OSError as exc:
        agent_error = str(exc)
    agent_elapsed = round(time.monotonic() - started, 2)

    maven_command = ["mvn", "clean", "package", "-Dtest={}".format(test_class)]
    if candidate:
        from candidate_projects.adapter import maven_command as candidate_maven_command
        import shlex
        maven_command = shlex.split(candidate_maven_command(test_class, Path("/usr/lib/jvm/java-17-openjdk-amd64")))
    maven_exit: Optional[int] = None
    maven_error: Optional[str] = None
    final_started_ms = int(time.time() * 1000)
    graph = None
    if evidence_enabled:
        graph = EvidenceGraph(workspace=workspace, test_file=test_rel.as_posix(),
                              graph_path=run_dir / "evidence-graph.json", mode=args.evidence_mode)
        final_before = graph.snapshot()
    try:
        with (run_dir / "final-maven.log").open("w", encoding="utf-8") as log:
            completed = subprocess.run(
                maven_command, cwd=str(workspace), stdout=log, stderr=subprocess.STDOUT,
                timeout=args.maven_timeout_seconds, check=False,
            )
            maven_exit = completed.returncode
    except subprocess.TimeoutExpired:
        maven_error = "Final Maven verification exceeded the configured timeout"
    except OSError as exc:
        maven_error = "Build tool could not start: " + str(exc)

    final_classification = None
    classification_error = None
    if maven_exit != 0:
        classifier = FailureClassifier(policy=args.failure_classification_policy,
            endpoint=args.failure_classification_endpoint, model=args.failure_classification_model,
            timeout_seconds=args.failure_classification_timeout_seconds,
            log_path=run_dir / "repair-decisions.jsonl")
        evidence = failure_evidence(stdout=(run_dir / "final-maven.log").read_text(errors="replace"),
            stderr=maven_error, exit_code=maven_exit,
            timed_out=bool(maven_error and "timeout" in maven_error.lower()),
            workspace=workspace, test_class=test_class, started_ms=final_started_ms)
        try:
            final_classification = classifier.classify(evidence)
        except RuntimeError as exc:
            classification_error = str(exc)
    jacoco_csv = workspace / "target" / "jacoco" / "jacoco.csv"
    metrics = _jacoco_metrics(jacoco_csv, args.class_name)
    metrics["tests"] = _surefire_metrics(workspace, test_class)
    metadata.update({
        "status": "completed",
        "agent_command": ["docker", "run", "<isolated runtime>", args.runtime_image,
                          "OpenHands SDK worker", "max_iterations={}".format(args.max_iterations)],
        "runtime_image": args.runtime_image,
        "openhands_python": str(python_exe),
        "openhands_max_iterations": args.max_iterations,
        "agent_usage": _agent_usage(run_dir),
        "agent_exit_code": agent_exit,
        "agent_error": agent_error,
        "agent_elapsed_seconds": agent_elapsed,
        "final_maven_command": maven_command,
        "final_maven_exit_code": maven_exit,
        "final_maven_error": maven_error,
        "final_failure_classification": final_classification,
        "failure_classification_error": classification_error,
        "metrics": metrics,
    })
    summary_path = run_dir / "openhands-summary.json"
    if summary_path.is_file():
        metadata["failure_classification_usage"] = json.loads(summary_path.read_text()).get("failure_classification")
    if args.workflow == "abws" and summary_path.is_file():
        metadata["abws_usage"] = json.loads(summary_path.read_text()).get("abws")
    evidence_ok = True
    if graph is not None:
        final_output = (run_dir / "final-maven.log").read_text(errors="replace")
        final_evidence = failure_evidence(stdout=final_output, stderr=maven_error,
            exit_code=maven_exit, timed_out=isinstance(maven_error, str) and "timeout" in maven_error.lower(),
            workspace=workspace, test_class=test_class, started_ms=final_started_ms)
        graph.record_validation(payload=dict(exit_code=maven_exit, evidence=final_evidence,
            classification=final_classification, classification_error=classification_error),
            command=maven_command, started_ms=final_started_ms, before=final_before,
            stdout=final_output, stderr=maven_error or "", test_class=test_class,
            authority="host_final")
        metadata["evidence_graph"].update(graph.summary())
        evidence_ok = args.evidence_mode != "gate" or metadata["evidence_graph"]["finish"]["sufficient"]
        if args.agent_architecture == "multi":
            metadata["collaboration_assessment"] = Collaboration.inspect(graph)
            metadata["multi_agent"] = json.loads(summary_path.read_text()).get("multi_agent") if summary_path.is_file() else None
            evidence_ok = (evidence_ok and metadata["collaboration_assessment"]["sufficient"]
                           and agent_exit == 0 and bool(metadata["multi_agent"])
                           and metadata["multi_agent"]["status"] == "completed")
    (run_dir / "run.json").write_text(json.dumps(metadata, indent=2, sort_keys=True) + "\n", encoding="utf-8")
    if base_run_dir:
        base_metadata.setdefault("initial_metrics", base_metadata.get("metrics"))
        base_metadata.setdefault("initial_agent_usage", base_metadata.get("agent_usage"))
        repair_history = base_metadata.setdefault("repairs", [])
        repair_history.append({
            "run_dir": str(run_dir),
            "agent_exit_code": agent_exit,
            "agent_error": agent_error,
            "agent_usage": metadata["agent_usage"],
            "final_maven_exit_code": maven_exit,
            "final_maven_error": maven_error,
            "metrics": metrics,
            "evidence_graph": metadata.get("evidence_graph"),
        })
        base_metadata["latest_repair_run"] = str(run_dir)
        if evidence_enabled:
            base_metadata["latest_evidence_graph"] = str(run_dir / "evidence-graph.json")
            base_metadata["evidence_graph"] = metadata["evidence_graph"]
        if args.agent_architecture == "multi":
            base_metadata["collaboration_assessment"] = metadata["collaboration_assessment"]
            base_metadata["multi_agent"] = metadata["multi_agent"]
        base_metadata["metrics"] = metrics
        base_metadata["latest_metrics"] = metrics
        base_metadata["latest_repair_agent_exit_code"] = agent_exit
        base_metadata["latest_repair_maven_exit_code"] = maven_exit
        tests = metrics.get("tests", {})
        passed = (
            maven_exit == 0
            and evidence_ok
            and tests.get("report_found")
            and tests.get("failures", 0) == 0
            and tests.get("errors", 0) == 0
        )
        base_metadata["status"] = "repaired" if passed else "repair_failed"
        base_metadata_path.write_text(
            json.dumps(base_metadata, indent=2, sort_keys=True) + "\n", encoding="utf-8"
        )
    print(json.dumps(metadata, indent=2, sort_keys=True))
    return 0 if agent_exit == 0 and maven_exit == 0 and evidence_ok else 1


if __name__ == "__main__":
    raise SystemExit(main())

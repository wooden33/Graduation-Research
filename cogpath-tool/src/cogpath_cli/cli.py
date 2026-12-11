"""Lightweight developer CLI: no model, CFG, or build imports at startup."""

from __future__ import annotations

import argparse
import importlib.util
import json
import os
import shutil
import sys
from dataclasses import asdict
from pathlib import Path

from .contracts import RunRequest, ToolError
from .project import discover

CONFIG = """# CogPath developer configuration. Credentials belong in environment variables.
model = ""
api_base = ""
api_key_env = "OPENAI_API_KEY"
maximum_iterations = 8
stagnation_limit = 3
max_calls = 100
timeout = 300
target_coverage = 100
# junit_version = 5  # Override detection for inherited/aliased dependencies.
"""


def settings(project: Path):
    path = project / ".cogpath.toml"
    if not path.exists():
        return {}
    try:
        import tomllib
    except ImportError:
        import tomli as tomllib
    with path.open("rb") as handle:
        data = tomllib.load(handle)
    allowed = set(RunRequest.__dataclass_fields__) - {"project", "source"}
    unknown = set(data) - allowed
    if unknown:
        raise ToolError("Unknown .cogpath.toml options: " + ", ".join(sorted(unknown)))
    return data


def doctor(project: Path):
    problems = []
    checks = {}
    checks["python"] = sys.version.split()[0]
    if not (3, 9) <= sys.version_info[:2] < (3, 13):
        problems.append("Python 3.9–3.12 is required.")
    for name in ("java", "javac", "git"):
        checks[name] = shutil.which(name)
        if not checks[name]:
            problems.append("Missing executable: " + name)
    checks["c_compiler"] = shutil.which("cc") or shutil.which("gcc") or shutil.which("clang")
    if not checks["c_compiler"]:
        problems.append("Install a C compiler for the COMEX grammar library.")
    builds = [name for name in ("pom.xml", "build.gradle", "build.gradle.kts") if (project / name).is_file()]
    checks["build_files"] = builds
    if len(builds) != 1:
        problems.append("Expected one Maven or Gradle build file in --project.")
    else:
        wrapper, executable = ("mvnw", "mvn") if builds[0] == "pom.xml" else ("gradlew", "gradle")
        checks["build_executable"] = str(project / wrapper) if (project / wrapper).is_file() else shutil.which(executable)
        if not checks["build_executable"]:
            problems.append("Install {} or supply {}.".format(executable, wrapper))
    modules = ("litellm", "jinja2", "bs4", "dynaconf", "networkx", "tree_sitter", "javalang", "ollama", "yaml", "loguru")
    checks["python_modules"] = {name: importlib.util.find_spec(name) is not None for name in modules}
    for name, found in checks["python_modules"].items():
        if not found:
            problems.append("Missing Python dependency: " + name)
    config = settings(project)
    checks["model"] = config.get("model") or "not configured"
    if not config.get("model"):
        problems.append("Set model in .cogpath.toml (or pass --model to generate).")
    credential = config.get("api_key_env", "OPENAI_API_KEY")
    checks["credential_present"] = bool(os.environ.get(credential)) if credential else True
    if not checks["credential_present"]:
        problems.append("Set credential environment variable: " + credential)
    checks["cfg_setup"] = "First generation needs Git/network and a C compiler; no setup is run by doctor."
    return dict(ok=not problems, checks=checks, problems=problems)


def parser():
    result = argparse.ArgumentParser(prog="cogpath-tool", description="cogpath-tool: validated Java test generation (legacy: --config FILE)")
    sub = result.add_subparsers(dest="command", required=True)
    for command in ("init", "doctor", "generate", "apply"):
        item = sub.add_parser(command)
        item.add_argument("--project", type=Path, default=Path.cwd())
        if command == "generate":
            item.add_argument("source", type=Path)
            item.add_argument("--dry-run", action="store_true", help="Inspect only: no builds, workspace or model calls")
            item.add_argument("--mode", choices=("workflow", "agent"), default=None)
            item.add_argument("--model")
            item.add_argument("--api-base")
            item.add_argument("--api-key-env")
            item.add_argument("--junit-version", type=int, choices=(4, 5))
            for name in ("maximum-iterations", "stagnation-limit", "max-calls", "timeout", "target-coverage"):
                item.add_argument("--" + name, type=int)
        elif command == "apply":
            item.add_argument("run_id")
    return result


def main(argv=None):
    argv = list(sys.argv[1:] if argv is None else argv)
    if argv and argv[0] in ("--config", "-c", "--print-config", "--no-warn"):
        from cogpath.main import main as research_main
        return research_main(argv)
    if not argv:
        parser().print_help()
        return 0
    args = parser().parse_args(argv)
    project = args.project.resolve()
    try:
        if args.command == "init":
            with (project / ".cogpath.toml").open("x", encoding="utf-8") as handle:
                handle.write(CONFIG)
            print("Created .cogpath.toml. Set model and export its API credential. Add .cogpath/ to your project's .gitignore.")
            return 0
        if args.command == "doctor":
            report = doctor(project)
            print(json.dumps(report, indent=2))
            return 0 if report["ok"] else 2
        if args.command == "apply":
            from .runtime import apply_run
            print(apply_run(project, args.run_id))
            return 0
        config = settings(project)
        for key in RunRequest.__dataclass_fields__:
            if key not in ("project", "source") and getattr(args, key, None) is not None:
                config[key] = getattr(args, key)
        request = RunRequest(project=project, source=args.source, **config)
        request.validate()
        detected = discover(project, args.source, request.junit_version)
        detected.executable()
        if args.dry_run:
            from .build import BuildAdapter
            from .tools import ToolRuntime
            print(json.dumps(dict(request={k: v for k, v in asdict(request).items() if k != "api_base"},
                                  project=asdict(detected),
                                  baseline_command=BuildAdapter(detected, project / ".cogpath/logs").command(),
                                  tools=[name for name in ToolRuntime.specs]), indent=2, default=str))
            return 0
        if not (3, 9) <= sys.version_info[:2] < (3, 13):
            raise ToolError("Run CogPath with Python 3.9–3.12.")
        if request.api_key_env and not os.environ.get(request.api_key_env):
            raise ToolError("Set credential environment variable: " + request.api_key_env)
        from .runtime import RunContext
        from .workflow import WorkflowRunner
        context = RunContext(request, detected)
        print("Run directory: {}".format(context.run_dir), flush=True)
        outcome = WorkflowRunner().run(request, context)
        print(json.dumps(asdict(outcome), indent=2))
        return {"completed": 0, "no_tests": 3, "budget_exhausted": 4, "cancelled": 130}.get(outcome.status, 1)
    except (ToolError, OSError, ValueError, TypeError) as exc:
        print("CogPath: {}".format(exc), file=sys.stderr)
        return 2


if __name__ == "__main__":
    raise SystemExit(main())

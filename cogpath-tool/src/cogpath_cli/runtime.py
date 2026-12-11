"""Run-local workspace, request budget, event ledger and explicit artifact apply."""

from __future__ import annotations

import hashlib
import html
import json
import os
import shutil
import time
import uuid
from dataclasses import asdict, dataclass
from pathlib import Path
from typing import Any, Dict

from .build import BuildAdapter
from .contracts import BudgetExceeded, RunRequest, RunResult, ToolError
from .project import Project, inside

IGNORED = {".git", ".cogpath", "target", "build", ".gradle", "__pycache__", ".venv", "node_modules"}


def ignored_entries(root: Path, directory: str, names):
    ignored = IGNORED if Path(directory) == root else IGNORED - {"target", "build"}
    return [name for name in names if name in ignored or name == ".env" or name.endswith(".pem")]


def digest(path: Path) -> str:
    return hashlib.sha256(path.read_bytes()).hexdigest()


def write_json(path: Path, data: Any) -> None:
    temporary = path.with_name(path.name + ".tmp")
    temporary.write_text(json.dumps(data, indent=2, default=str) + "\n", encoding="utf-8")
    temporary.replace(path)


def fingerprint(root: Path, excluded: str = "") -> Dict[str, str]:
    """Track build inputs and all source/resources, including untracked changes."""
    result = {}
    roots = [root / "src", root / "gradle", root / ".mvn"]
    files = [p for p in root.iterdir() if p.is_file() and (
        p.name in {"pom.xml", "mvnw", "gradlew", "gradle.properties"}
        or p.name.endswith((".gradle", ".gradle.kts")))]
    for directory in roots:
        if directory.exists():
            for parent, dirs, names in os.walk(directory):
                dirs[:] = [d for d in dirs if d not in {".git", "__pycache__", ".cogpath"}]
                files.extend(Path(parent) / name for name in names)
    for path in sorted(files):
        relative = str(inside(root, path))
        if relative != excluded:
            result[relative] = digest(path)
    return result


@dataclass
class Budget:
    limit: int
    calls: int = 0
    tokens: int = 0
    exhausted: bool = False

    def consume(self) -> None:
        if self.calls >= self.limit:
            self.exhausted = True
            raise BudgetExceeded("Shared model request limit ({}) reached.".format(self.limit))
        self.calls += 1

    def check(self) -> None:
        # Analyses in the research core catch broad exceptions. Preserve a hard
        # stop even if one of those analyses catches a budget exception.
        if self.exhausted:
            raise BudgetExceeded("Shared model request limit reached.")


class RunContext:
    def __init__(self, request: RunRequest, project: Project):
        self.request, self.project = request, project
        self.run_id = time.strftime("%Y%m%dT%H%M%SZ", time.gmtime()) + "-" + uuid.uuid4().hex[:8]
        self.run_dir = project.root / ".cogpath/runs" / self.run_id
        self.workspace = self.run_dir / "workspace"
        self.budget = Budget(request.max_calls)
        self.result = RunResult(self.run_id)
        self.tools = None
        self.inputs = fingerprint(project.root)
        self.run_dir.mkdir(parents=True)
        # Never follow a project symlink into an unrelated directory.
        for parent, dirs, names in os.walk(project.root, followlinks=False):
            dirs[:] = [d for d in dirs if d not in ignored_entries(project.root, parent, dirs)]
            for name in dirs + names:
                path = Path(parent) / name
                if path.is_symlink():
                    inside(project.root, path)
                    raise ToolError("v1 workspaces require regular files, found symlink: {}".format(path))
        shutil.copytree(project.root, self.workspace,
                        ignore=lambda directory, names: ignored_entries(project.root, directory, names))
        self.work_project = Project(self.workspace, project.build_system, project.build_file,
                                    project.junit_version, project.source, project.test, project.package)
        self.adapter = BuildAdapter(self.work_project, self.run_dir / "logs", request.timeout)
        # Credentials never enter persisted request metadata.
        write_json(self.run_dir / "request.json", {
            **{k: v for k, v in asdict(request).items() if k != "api_base"},
            "build_system": project.build_system, "junit_version": project.junit_version,
            "input_fingerprints": self.inputs})

    def event(self, name: str, **fields: Any) -> None:
        with (self.run_dir / "events.jsonl").open("a", encoding="utf-8") as handle:
            handle.write(json.dumps(dict(event=name, time=time.time(), **fields), default=str) + "\n")

    def finish(self) -> RunResult:
        self.result.calls, self.result.tokens = self.budget.calls, self.budget.tokens
        write_json(self.run_dir / "summary.json", asdict(self.result))
        (self.run_dir / "report.html").write_text(
            "<!doctype html><meta charset='utf-8'><title>CogPath run</title><h1>CogPath run</h1><pre>"
            + html.escape(json.dumps(asdict(self.result), indent=2)) + "</pre>", encoding="utf-8")
        return self.result

    def export(self) -> Dict[str, Any]:
        """Only called after final whole-suite validation."""
        if not self.result.validated:
            raise ToolError("Only finally validated tests can be exported.")
        source = self.workspace / self.project.test
        artifact = self.run_dir / "artifacts" / self.project.test.name
        artifact.parent.mkdir(exist_ok=True)
        shutil.copyfile(source, artifact)
        manifest = dict(project=str(self.project.root), destination=str(self.project.test),
                        source=str(artifact.relative_to(self.run_dir)), sha256=digest(artifact),
                        input_fingerprints=self.inputs)
        write_json(self.run_dir / "artifacts.json", manifest)
        return dict(test=str(artifact.relative_to(self.run_dir)), destination=str(self.project.test))


def apply_run(project: Path, run_id: str) -> Path:
    root = project.resolve()
    if Path(run_id).name != run_id or run_id in (".", ".."):
        raise ToolError("apply expects a run ID, not a filesystem path")
    run = root / ".cogpath/runs" / run_id
    inside(root, run)
    summary = json.loads((run / "summary.json").read_text())
    if not summary.get("validated") or summary.get("status") != "completed":
        raise ToolError("Only a completed, finally validated run can be applied.")
    manifest = json.loads((run / "artifacts.json").read_text())
    if Path(manifest["project"]).resolve() != root:
        raise ToolError("Run belongs to a different project.")
    artifact, destination = run / manifest["source"], root / manifest["destination"]
    inside(run, artifact)
    inside(root / "src/test/java", destination)
    if digest(artifact) != manifest["sha256"]:
        raise ToolError("Artifact changed since final validation.")
    if fingerprint(root, excluded=manifest["destination"]) != manifest["input_fingerprints"]:
        raise ToolError("Project source/build inputs changed since validation; generate again.")
    if destination.exists():
        if digest(destination) == manifest["sha256"]:
            return destination
        raise ToolError("Refusing to overwrite existing test: {}".format(destination))
    destination.parent.mkdir(parents=True, exist_ok=True)
    # Exclusive creation also protects against another process creating the file.
    with destination.open("xb") as handle:
        handle.write(artifact.read_bytes())
    return destination

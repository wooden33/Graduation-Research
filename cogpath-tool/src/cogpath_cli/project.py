"""Read-only project discovery; build configuration is changed only in a copy."""

from __future__ import annotations

import re
import shutil
import xml.etree.ElementTree as ET
from dataclasses import dataclass
from pathlib import Path
from typing import List, Optional

from .contracts import ToolError


def inside(root: Path, path: Path) -> Path:
    root, path = root.resolve(), path.resolve()
    try:
        return path.relative_to(root)
    except ValueError:
        raise ToolError("Path must be inside project: {}".format(path))


@dataclass(frozen=True)
class Project:
    root: Path
    build_system: str
    build_file: Path
    junit_version: int
    source: Path
    test: Path
    package: str

    def executable(self) -> List[str]:
        wrapper = "mvnw" if self.build_system == "maven" else "gradlew"
        if (self.root / wrapper).is_file():
            return ["sh", str(self.root / wrapper)]
        name = "mvn" if self.build_system == "maven" else "gradle"
        executable = shutil.which(name)
        if not executable:
            raise ToolError("Install {} or add the project {} wrapper.".format(name, wrapper))
        return [executable]


def discover(root: Path, source: Path, junit: Optional[int] = None) -> Project:
    root = root.resolve()
    candidates = [root / name for name in ("pom.xml", "build.gradle", "build.gradle.kts")
                  if (root / name).is_file()]
    if len(candidates) != 1:
        raise ToolError("Expected exactly one pom.xml, build.gradle or build.gradle.kts in --project.")
    build = candidates[0]
    text = build.read_text(encoding="utf-8")
    system = "maven" if build.name == "pom.xml" else "gradle"
    if system == "maven":
        tree = ET.fromstring(text)
        if tree.findall("{*}modules/{*}module"):
            raise ToolError("Multi-module Maven projects are not supported in v1.")
        for tag, expected in (("sourceDirectory", "src/main/java"), ("testSourceDirectory", "src/test/java")):
            element = tree.find("{*}build/{*}" + tag)
            if element is not None and element.text != expected:
                raise ToolError("v1 requires standard src/main/java and src/test/java directories.")
        dependencies = " ".join((e.text or "") for e in tree.findall(".//{*}dependency/{*}artifactId"))
    else:
        for settings in (root / "settings.gradle", root / "settings.gradle.kts"):
            if settings.exists() and re.search(r"\binclude(?:Build)?\s*(?:\(|[\"'])", settings.read_text()):
                raise ToolError("Multi-project/composite Gradle builds are not supported in v1.")
        if re.search(r"\bsourceSets\b", text):
            raise ToolError("Custom Gradle sourceSets are not supported in v1.")
        dependencies = text
    if junit is None:
        has5 = bool(re.search(r"junit-jupiter|org\.junit\.jupiter", dependencies))
        has4 = bool(re.search(r"(?:^|\s)junit(?:\s|$)|junit:junit", dependencies))
        if has4 == has5:
            raise ToolError("Cannot determine JUnit version. Add JUnit 4/5 dependencies or pass --junit-version.")
        junit = 5 if has5 else 4
    source = source if source.is_absolute() else root / source
    relative = inside(root, source)
    if not source.is_file() or source.suffix != ".java" or relative.parts[:3] != ("src", "main", "java"):
        raise ToolError("Specify an existing .java source under src/main/java.")
    # A nested build is a module, rather than a source file in the chosen project.
    for parent in source.parents:
        if parent == root:
            break
        if any((parent / name).exists() for name in ("pom.xml", "build.gradle", "build.gradle.kts")):
            raise ToolError("Source belongs to a nested module; v1 supports single-module projects.")
    code = source.read_text(encoding="utf-8")
    match = re.search(r"^\s*package\s+([\w.]+)\s*;", code, re.MULTILINE)
    package = match.group(1) if match else ""
    expected = Path(*package.split(".")) if package else Path()
    if relative.relative_to("src/main/java").parent != expected:
        raise ToolError("Source package must match its src/main/java directory.")
    test = Path("src/test/java") / expected / (source.stem + "CogPathTest.java")
    if (root / test).exists():
        raise ToolError("Generated test destination already exists: {}".format(test))
    return Project(root, system, build.relative_to(root), junit, relative, test, package)

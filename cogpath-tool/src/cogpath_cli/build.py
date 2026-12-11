"""Maven/Gradle adapters with explicit, fresh JaCoCo report locations."""

from __future__ import annotations

import os
import shutil
import signal
import subprocess
import time
import xml.etree.ElementTree as ET
from dataclasses import dataclass
from pathlib import Path
from typing import List

from .contracts import ToolError
from .project import Project

JACOCO_VERSION = "0.8.12"


@dataclass
class BuildResult:
    stdout: str
    stderr: str
    exit_code: int
    started_ms: int
    duration: float

    def legacy(self):
        return self.stdout, self.stderr, self.exit_code, self.started_ms, self.duration


class BuildAdapter:
    def __init__(self, project: Project, log_dir: Path, timeout: int = 300):
        self.project = project
        self.root = project.root
        self.log_dir = log_dir
        self.timeout = timeout
        self.report_dir = self.root / "target/jacoco"
        self.prepared = False
        self.sequence = 0

    def command(self, coverage: bool = False) -> List[str]:
        if self.project.build_system == "maven":
            command = self.project.executable() + ["-B", "-Dstyle.color=never", "-DfailIfNoTests=false"]
            if coverage:
                command += ["-Pcogpath-tool", "-Dmaven.test.skip=false", "-DskipTests=false"]
            return command + ["test"] + (["org.jacoco:jacoco-maven-plugin:" + JACOCO_VERSION + ":report"] if coverage else [])
        command = self.project.executable() + ["--no-daemon", "--console=plain", "--rerun-tasks"]
        if coverage:
            command += ["--init-script", str(self.log_dir / "cogpath.init.gradle")]
        return command + (["test", "cogpathCoverage"] if coverage else ["test"])

    def prepare(self) -> None:
        """Configure coverage inside the run workspace, never the user's project."""
        self.log_dir.mkdir(parents=True, exist_ok=True)
        if self.project.build_system == "maven":
            path = self.root / self.project.build_file
            tree = ET.parse(path)
            root = tree.getroot()
            namespace = root.tag.split("}")[0] + "}" if "}" in root.tag else ""
            if namespace:
                ET.register_namespace("", namespace[1:-1])

            def add(parent, tag, text=None):
                node = ET.SubElement(parent, namespace + tag)
                node.text = text
                return node

            profiles = root.find(namespace + "profiles")
            if profiles is None:
                profiles = add(root, "profiles")
            if any(e.findtext(namespace + "id") == "cogpath-tool" for e in profiles):
                raise ToolError("Project already declares reserved Maven profile cogpath-tool.")
            profile = add(profiles, "profile")
            add(profile, "id", "cogpath-tool")
            plugins = add(add(profile, "build"), "plugins")
            jacoco = add(plugins, "plugin")
            add(jacoco, "groupId", "org.jacoco")
            add(jacoco, "artifactId", "jacoco-maven-plugin")
            add(jacoco, "version", JACOCO_VERSION)
            config = add(jacoco, "configuration")
            add(config, "outputDirectory", "${project.basedir}/target/jacoco")
            add(config, "destFile", "${project.basedir}/target/cogpath.exec")
            add(config, "dataFile", "${project.basedir}/target/cogpath.exec")
            add(config, "propertyName", "cogpathAgent")
            add(config, "append", "false")
            execution = add(add(jacoco, "executions"), "execution")
            add(execution, "id", "cogpath-agent")
            add(add(execution, "goals"), "goal", "prepare-agent")
            surefire = add(plugins, "plugin")
            add(surefire, "groupId", "org.apache.maven.plugins")
            add(surefire, "artifactId", "maven-surefire-plugin")
            add(surefire, "version", "3.2.5")
            config = add(surefire, "configuration")
            # Preserve an existing argLine; late interpolation receives the agent.
            properties = root.find(namespace + "properties")
            if properties is None:
                properties = add(root, "properties")
            if properties.find(namespace + "argLine") is None:
                add(properties, "argLine", "")
            add(config, "argLine", "@{cogpathAgent} @{argLine}")
            add(config, "forkCount", "1")
            tree.write(path, encoding="utf-8", xml_declaration=True)
        else:
            platform = "t.useJUnitPlatform()" if self.project.junit_version == 5 else "t.useJUnit()"
            (self.log_dir / "cogpath.init.gradle").write_text("""
allprojects { p ->
    p.apply plugin: 'jacoco'
    p.afterEvaluate {
        if (!p.plugins.hasPlugin('java')) {
            throw new GradleException('CogPath v1 requires the Java plugin')
        }
        p.jacoco.toolVersion = '%s'
        def t = p.tasks.getByName('test')
        %s
        t.jacoco.destinationFile = p.file('target/cogpath.exec')
        p.tasks.register('cogpathCoverage', org.gradle.testing.jacoco.tasks.JacocoReport) {
            dependsOn t
            executionData p.file('target/cogpath.exec')
            sourceSets p.sourceSets.main
            reports {
                xml.required = true
                csv.required = true
                html.required = true
                xml.outputLocation = p.file('target/jacoco/jacoco.xml')
                csv.outputLocation = p.file('target/jacoco/jacoco.csv')
                html.outputLocation = p.file('target/jacoco')
            }
        }
    }
}
""" % (JACOCO_VERSION, platform), encoding="utf-8")
        self.prepared = True

    def execute(self, coverage: bool = False) -> BuildResult:
        if coverage and not self.prepared:
            raise ToolError("Prepare build adapter before requesting coverage.")
        if coverage:
            shutil.rmtree(self.report_dir, ignore_errors=True)
            (self.root / "target/cogpath.exec").unlink(missing_ok=True)
        for location in ("target/surefire-reports", "build/test-results/test"):
            shutil.rmtree(self.root / location, ignore_errors=True)
        command = self.command(coverage)
        started = time.time()
        process = subprocess.Popen(command, cwd=self.root, stdout=subprocess.PIPE,
                                   stderr=subprocess.PIPE, text=True, start_new_session=True)
        try:
            stdout, stderr = process.communicate(timeout=self.timeout)
            code = process.returncode
        except (subprocess.TimeoutExpired, KeyboardInterrupt) as exc:
            os.killpg(process.pid, signal.SIGTERM)
            try:
                stdout, stderr = process.communicate(timeout=5)
            except subprocess.TimeoutExpired:
                os.killpg(process.pid, signal.SIGKILL)
                stdout, stderr = process.communicate()
            if isinstance(exc, KeyboardInterrupt):
                raise
            code, stderr = -1, stderr + "\nBuild timed out after {} seconds".format(self.timeout)
        self.sequence += 1
        self.log_dir.mkdir(parents=True, exist_ok=True)
        (self.log_dir / ("build-{:03d}.log".format(self.sequence))).write_text(
            repr(command) + "\n" + stdout + "\n" + stderr, encoding="utf-8")
        return BuildResult(stdout, stderr, code, int(started * 1000), time.time() - started)

    def require_test_execution(self) -> None:
        """A successful build alone does not prove that the generated suite ran."""
        classname = ".".join(filter(None, (self.project.package, self.project.test.stem)))
        for location in ("target/surefire-reports", "build/test-results/test"):
            for path in (self.root / location).glob("TEST-*.xml"):
                tree = ET.parse(path)
                for case in tree.iter("testcase"):
                    if case.get("classname") == classname and case.find("skipped") is None:
                        return
        raise ToolError("Build succeeded but did not execute the generated test class; check test filters/engines.")

    def require_reports(self) -> None:
        for filename in ("jacoco.csv", "jacoco.xml", "index.html"):
            if not (self.report_dir / filename).is_file():
                raise ToolError("Missing fresh JaCoCo report: {}".format(filename))

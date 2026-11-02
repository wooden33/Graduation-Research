"""Pinned candidate subjects, isolated Maven evaluation profiles and smoke checks.

No model calls are made by prepare/smoke. Original checkouts remain read-only.
"""
from __future__ import annotations

import argparse
import configparser
import csv
import hashlib
import json
import os
from pathlib import Path
import re
import shlex
import shutil
import signal
import subprocess
import sys
import time
import xml.etree.ElementTree as ET

ROOT = Path(__file__).resolve().parents[2]
LOCK = Path(__file__).with_name("sources.lock.json")
NS = "http://maven.apache.org/POM/4.0.0"
ET.register_namespace("", NS)


def projects():
    return {p["id"]: p for p in json.loads(LOCK.read_text())["projects"]}


def source_item(project, class_name):
    record = projects()[project]
    candidates = [p for p in record["exploratory_target_files"] if Path(p).stem == class_name]
    if len(candidates) != 1:
        raise ValueError("Unknown or ambiguous candidate class: {}".format(class_name))
    return dict(src_name=class_name, src_path=str(Path(record["source_directory"]) / candidates[0]), candidate_id=project)


def add(parent, tag, text=None, **attrs):
    node = ET.SubElement(parent, "{" + NS + "}" + tag, attrs)
    node.text = text
    return node


def overlay(pom):
    """Only the run-local POM is changed; keep production code/dependencies intact."""
    tree = ET.parse(pom)
    root = tree.getroot()
    def ensure(parent, name):
        return parent.find("{"+NS+"}"+name) if parent.find("{"+NS+"}"+name) is not None else add(parent, name)
    profiles = ensure(root, "profiles")
    if any(p.findtext("{"+NS+"}id") == "abws-evaluation" for p in profiles):
        return
    profile = add(profiles, "profile")
    add(profile, "id", "abws-evaluation")
    props = add(profile, "properties")
    for key, value in {"abwsAgentArgLine":"", "commons.jacoco.haltOnFailure":"false",
                       "checkstyle.skip":"true", "rat.skip":"true", "enforcer.skip":"true",
                       "formatter.skip":"true", "impsort.skip":"true", "spotless.skip":"true"}.items():
        add(props, key, value)
    build = add(profile, "build")
    # The profile controls test selection; the main build sets testSourceDirectory.
    plugins = add(build, "plugins")
    compiler = add(plugins, "plugin")
    add(compiler, "groupId", "org.apache.maven.plugins")
    add(compiler, "artifactId", "maven-compiler-plugin")
    configuration = add(compiler, "configuration")
    includes = add(configuration, "testIncludes", **{"combine.self":"override"})
    add(includes, "testInclude", "**/${test}.java")
    surefire = add(plugins, "plugin")
    add(surefire, "groupId", "org.apache.maven.plugins")
    add(surefire, "artifactId", "maven-surefire-plugin")
    add(surefire, "version", "3.5.2")
    cfg = add(surefire, "configuration", **{"combine.self":"override"})
    add(cfg, "argLine", "@{abwsAgentArgLine} -Xmx512m")
    add(cfg, "failIfNoTests", "true")
    add(cfg, "useModulePath", "false")
    jacoco = add(plugins, "plugin")
    add(jacoco, "groupId", "org.jacoco")
    add(jacoco, "artifactId", "jacoco-maven-plugin")
    add(jacoco, "version", "0.8.12")
    executions = add(jacoco, "executions", **{"combine.self":"override"})
    for name, phase, goal in (("abws-agent", "initialize", "prepare-agent"), ("abws-report", "test", "report")):
        execution = add(executions, "execution")
        add(execution, "id", name); add(execution, "phase", phase)
        add(add(execution, "goals"), "goal", goal)
    cfg = add(jacoco, "configuration", **{"combine.self":"override"})
    add(cfg, "propertyName", "abwsAgentArgLine")
    add(cfg, "destFile", "${project.build.directory}/abws-jacoco.exec")
    add(cfg, "dataFile", "${project.build.directory}/abws-jacoco.exec")
    add(cfg, "outputDirectory", "${project.build.directory}/jacoco")
    add(add(cfg, "excludes"), "exclude", "META-INF/versions/**")
    # Main build model supports testSourceDirectory; restrict it for every run.
    main_build = ensure(root, "build")
    test_source = ensure(main_build, "testSourceDirectory")
    test_source.text = "${project.basedir}/.abws-tests"
    tree.write(pom, encoding="utf-8", xml_declaration=True)


def prepare(project, destination, java_home=Path("/usr/lib/jvm/java-17-openjdk-amd64")):
    record = projects()[project]
    source = ROOT / record["source_directory"]
    sha = subprocess.check_output(["git", "-C", str(source), "rev-parse", "HEAD"], text=True).strip()
    if sha != record["commit"] or hashlib.sha256((source/"pom.xml").read_bytes()).hexdigest() != record["pom_sha256"]:
        raise ValueError("Candidate revision or POM differs from sources.lock.json")
    if subprocess.check_output(["git", "-C", str(source), "status", "--porcelain"], text=True).strip():
        raise ValueError("Candidate source checkout is dirty")
    shutil.copytree(source, destination, ignore=shutil.ignore_patterns(".git", "target", ".idea", "__pycache__"))
    module = destination / record["module"]
    overlay(module / "pom.xml")
    write_toolchains(module, java_home)
    return module


def maven_command(test_class, java_home):
    local_maven = ROOT / ".local-tools/apache-maven-3.9.9/bin/mvn"
    maven = str(local_maven) if local_maven.is_file() else "mvn"
    args = ["env", "JAVA_HOME="+str(java_home), "PATH="+str(Path(java_home)/"bin")+":"+os.environ.get("PATH", ""),
            maven, "-B", "-ntp", "-t", ".abws-toolchains.xml", "-Pabws-evaluation", "-Dtest="+test_class, "clean", "test"]
    return shlex.join(args)


def write_toolchains(module, java_home):
    toolchains = ET.Element("toolchains")
    toolchain = ET.SubElement(toolchains, "toolchain")
    ET.SubElement(toolchain, "type").text = "jdk"
    ET.SubElement(ET.SubElement(toolchain, "provides"), "version").text = "17"
    ET.SubElement(ET.SubElement(toolchain, "configuration"), "jdkHome").text = str(java_home)
    ET.ElementTree(toolchains).write(module/".abws-toolchains.xml", encoding="utf-8", xml_declaration=True)


def config(project, workspace, class_name, model, java_home):
    record = projects()[project]
    item = source_item(project, class_name)
    relative = Path(item["src_path"]).relative_to(record["source_directory"])
    module = workspace / record["module"]
    source = workspace / relative
    package = re.search(r"^\s*package\s+([\w.]+);", source.read_text(), re.M).group(1)
    test = module / ".abws-tests" / Path(*package.split(".")) / (class_name+"ABWSTest.java")
    return dict(project_directory=str(module), source_code_file=str(source), test_code_file=str(test),
        test_file_output_path="", code_coverage_report_path=str(module/"target/jacoco/jacoco.csv"),
        test_execution_command=maven_command(test.stem, java_home),
        test_dependency_command=shlex.join(shlex.split(maven_command(test.stem, java_home))[:-2]+["dependency:list", "-DincludeScope=test"]),
        test_code_command_dir=str(module), junit_version=record["junit_major"], model=model,
        prompt_type="control", coverage_type="jacoco", use_constraints=True, use_backward_slice=True,
        fix_type="", pick_two_paths=True, maximum_iterations=3, enable_fixing=1,
        no_coverage_increase_iterations=3, target_coverage=100,
        additional_instructions="Use JUnit {} and the existing test skeleton imports; do not mix JUnit major versions.".format(record["junit_major"]),
        report_filepath=class_name+"_control_test_results.html")


SMOKES = {
    "commons-configuration-2.15.1": ("CombinedConfiguration", 'org.apache.commons.configuration2.CombinedConfiguration c = new org.apache.commons.configuration2.CombinedConfiguration(); org.junit.jupiter.api.Assertions.assertEquals(0, c.getNumberOfConfigurations());'),
    "json-schema-validator-2.0.4": ("AnyOfValidator", 'com.networknt.schema.Schema s = com.networknt.schema.SchemaRegistry.withDefaultDialect(com.networknt.schema.SpecificationVersion.DRAFT_2020_12).getSchema('+json.dumps('{"anyOf":[{"type":"integer"},{"type":"string"}]}')+'); org.junit.jupiter.api.Assertions.assertTrue(s.validate("7", com.networknt.schema.InputFormat.JSON).isEmpty());'),
    "java-diff-utils-4.17": ("Patch", 'com.github.difflib.patch.Patch<String> p = new com.github.difflib.patch.Patch<>(); org.junit.jupiter.api.Assertions.assertEquals(java.util.Arrays.asList("a"), p.applyTo(java.util.Arrays.asList("a")));'),
    "snakeyaml-2.7": ("Composer", 'Object value = new org.yaml.snakeyaml.Yaml().load("a: 1"); org.junit.Assert.assertTrue(value instanceof java.util.Map);'),
}

SMOKE_TARGETS = {(project, name): body for project, (name, body) in SMOKES.items()}
SMOKE_TARGETS.update({
    ("json-schema-validator-2.0.4", "UnevaluatedPropertiesValidator"):
        'com.networknt.schema.Schema s = com.networknt.schema.SchemaRegistry.withDefaultDialect(com.networknt.schema.SpecificationVersion.DRAFT_2020_12).getSchema('
        + json.dumps('{"type":"object","unevaluatedProperties":false}')
        + '); org.junit.jupiter.api.Assertions.assertFalse(s.validate("{\\\"extra\\\":1}", com.networknt.schema.InputFormat.JSON).isEmpty());',
    ("java-diff-utils-4.17", "MyersDiff"):
        'com.github.difflib.algorithm.myers.MyersDiff<String> d = new com.github.difflib.algorithm.myers.MyersDiff<>(); org.junit.jupiter.api.Assertions.assertFalse(d.computeDiff(java.util.Arrays.asList("a"), java.util.Arrays.asList("b"), null).isEmpty());',
    ("snakeyaml-2.7", "ScannerImpl"):
        'org.yaml.snakeyaml.scanner.ScannerImpl s = new org.yaml.snakeyaml.scanner.ScannerImpl(new org.yaml.snakeyaml.reader.StreamReader("a: 1"), new org.yaml.snakeyaml.LoaderOptions()); int n = 0; while (s.checkToken() && n < 30) { s.getToken(); n++; } org.junit.Assert.assertTrue(n > 1 && n < 30);',
    ("snakeyaml-2.7", "ParserImpl"):
        'org.yaml.snakeyaml.parser.ParserImpl p = new org.yaml.snakeyaml.parser.ParserImpl(new org.yaml.snakeyaml.reader.StreamReader("a: 1"), new org.yaml.snakeyaml.LoaderOptions()); int n = 0; while (p.peekEvent() != null && n < 30) { p.getEvent(); n++; } org.junit.Assert.assertTrue(n > 1 && n < 30);',
})


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("action", choices=["prepare", "smoke"])
    parser.add_argument("--project", choices=sorted(projects()), required=True)
    parser.add_argument("--class", dest="class_name")
    parser.add_argument("--run-dir", type=Path, required=True)
    parser.add_argument("--java-home", type=Path, default=Path("/usr/lib/jvm/java-17-openjdk-amd64"))
    parser.add_argument("--model", default="deepseek-v4.1-flash")
    parser.add_argument("--slicing-policy", choices=["fixed", "jev"], default="fixed")
    parser.add_argument("--timeout-seconds", type=int, default=600)
    args = parser.parse_args()
    class_name = args.class_name or SMOKES[args.project][0]
    if args.action == "smoke" and (args.project, class_name) not in SMOKE_TARGETS:
        parser.error("No built-in smoke for this target")
    if not (args.java_home/"bin/java").is_file():
        parser.error("JDK not found")
    run_dir = args.run_dir.resolve()
    run_dir.mkdir(parents=True, exist_ok=False)
    module = prepare(args.project, run_dir/"workspace", args.java_home)
    cfg = config(args.project, run_dir/"workspace", class_name, args.model, args.java_home)
    cfg["slicing_policy"] = args.slicing_policy
    cfg["result_directory"] = str(run_dir/"artifacts")
    sys.path.insert(0, str(ROOT/"src"))
    from cogpath.config_validation import normalise_and_validate
    resolved, _ = normalise_and_validate(cfg)
    ini = configparser.ConfigParser(); ini["default"] = {k:str(v) for k,v in resolved.items()}
    with (run_dir/"config.ini").open("w") as handle:ini.write(handle)
    metadata = dict(project=args.project, source_revision=projects()[args.project]["commit"],
        workspace=str(module), config=str(run_dir/"config.ini"), status="prepared", model_called=False)
    if args.action == "smoke":
        test = Path(cfg["test_code_file"]);test.parent.mkdir(parents=True, exist_ok=True)
        source = Path(cfg["source_code_file"]).read_text()
        package = re.search(r"^\s*package\s+([\w.]+);", source, re.M).group(1)
        annotation = "org.junit.jupiter.api.Test" if cfg["junit_version"]==5 else "org.junit.Test"
        test.write_text("package "+package+";\npublic class "+test.stem+" {\n @"+annotation+" public void smoke() throws Exception { "+SMOKE_TARGETS[(args.project, class_name)]+" }\n}\n")
        started = time.time()
        original_sources = {str(p.relative_to(module)):hashlib.sha256(p.read_bytes()).hexdigest()
                            for p in (module/"src/main").rglob("*") if p.is_file()}
        with (run_dir/"maven.log").open("w") as log:
            process = subprocess.Popen(cfg["test_execution_command"], cwd=module, shell=True,
                stdout=log, stderr=subprocess.STDOUT, start_new_session=True)
            try:
                metadata["exit_code"] = process.wait(timeout=args.timeout_seconds)
            except subprocess.TimeoutExpired:
                os.killpg(process.pid, signal.SIGKILL);process.wait()
                metadata["exit_code"] = None;metadata["error"] = "Maven timed out"
        report = Path(cfg["code_coverage_report_path"])
        rows = list(csv.DictReader(report.open())) if report.exists() else []
        target = [row for row in rows if row["CLASS"]==class_name]
        reports = list((module/"target/surefire-reports").glob("TEST-*.xml"))
        counts = {key:sum(int(ET.parse(p).getroot().get(key,0)) for p in reports)
                  for key in ("tests","failures","errors","skipped")}
        modified_sources = [name for name,digest in original_sources.items()
                            if not (module/name).is_file() or hashlib.sha256((module/name).read_bytes()).hexdigest()!=digest]
        verified = (metadata["exit_code"]==0 and target and int(target[0]["LINE_COVERED"])>0 and not modified_sources
                    and counts==dict(tests=1,failures=0,errors=0,skipped=0)
                    and (module/"target/jacoco/jacoco.xml").is_file())
        metadata.update(status="verified" if verified else "failed", tests=counts, modified_production_files=modified_sources,
            elapsed_seconds=round(time.time()-started,2), target_coverage_counts=target,
            scope="hand-written adapter smoke, not generated-test evaluation")
    (run_dir/"status.json").write_text(json.dumps(metadata,indent=2)+"\n")
    print(json.dumps(metadata,indent=2))
    return 0 if metadata["status"] in ("prepared","verified") else 1


if __name__ == "__main__":raise SystemExit(main())

"""Adapter and runner regression checks. Model and Docker execution are stubbed."""
import configparser
import contextlib
import io
import json
from pathlib import Path
import subprocess
import sys
import tempfile
from types import SimpleNamespace
import unittest
from unittest.mock import patch

sys.path.insert(0,str(Path(__file__).resolve().parents[1]))
import experiment
from candidate_projects import adapter
from agent_baselines import openhands_runner as runner


class Checks(unittest.TestCase):
    def test_all_targets_resolve_without_writing_sources(self):
        for project,record in adapter.projects().items():
            for source in record["exploratory_target_files"]:
                item=adapter.source_item(project,Path(source).stem)
                cfg=experiment.subject_config(item,project,20,"control")
                self.assertEqual(cfg["junit_version"],record["junit_major"])
                self.assertTrue(Path(cfg["source_code_file"]).is_file())
                self.assertIn(".abws-tests",cfg["test_code_file"])
                self.assertIn("abws-evaluation",cfg["test_execution_command"])
                self.assertIn("java-17",cfg["test_execution_command"])

    def test_wrong_revision_fails_before_copy(self):
        records=adapter.projects()
        records["java-diff-utils-4.17"]["commit"]="0"*40
        with tempfile.TemporaryDirectory() as tmp,patch.object(adapter,"projects",return_value=records):
            with self.assertRaisesRegex(ValueError,"differs"):
                adapter.prepare("java-diff-utils-4.17",Path(tmp)/"copy")
            self.assertFalse((Path(tmp)/"copy").exists())

    def test_manifest_runner_preserves_jupiter_and_module_parent(self):
        with tempfile.TemporaryDirectory() as tmp:
            root=Path(tmp);dataset=root/"classes.csv"
            dataset.write_text("project,class,complexity\njava-diff-utils-4.17,Patch,10\n")
            args=experiment.build_parser().parse_args(["run","--study",
                str(adapter.ROOT/"evaluation/experiments/studies/abws_candidates.yaml"),
                "--variant","abws","--model","test","--dataset",str(dataset),"--run-dir",str(root/"run"),"--quiet"])
            real_run=subprocess.run
            def copy(project,project_dir,run_dir):
                with patch.object(subprocess,"run",real_run):
                    return adapter.prepare(project,run_dir/"workspaces"/project)
            def child(command,**kwargs):
                ini=configparser.ConfigParser();ini.read(command[-1]);cfg=ini["default"]
                self.assertEqual(cfg["junit_version"],"5")
                self.assertIn("JUnit 5",cfg["additional_instructions"])
                self.assertEqual(cfg["slicing_policy"],"jev")
                module=Path(cfg["project_directory"])
                self.assertTrue((module.parent/"pom.xml").is_file())
                self.assertEqual(Path(cfg["test_code_command_dir"]),module)
                self.assertTrue(Path(cfg["source_code_file"]).is_relative_to(module))
                output=Path(cfg["result_directory"])/cfg["report_filepath"]
                output.parent.mkdir(parents=True);output.write_text("stub report; no coverage result")
                return SimpleNamespace(returncode=0)
            with patch.object(experiment,"_copy_workspace_project",side_effect=copy),patch.object(subprocess,"run",side_effect=child),contextlib.redirect_stdout(io.StringIO()):
                self.assertEqual(experiment.cmd_run(args),0)

    def test_openhands_candidate_command_and_mount(self):
        with tempfile.TemporaryDirectory() as tmp:
            run_dir=Path(tmp)/"run"; commands=[]; real_run=subprocess.run
            def prepare(project,destination):
                with patch.object(subprocess,"run",real_run):return adapter.prepare(project,destination)
            def execute(command,**kwargs):
                commands.append(command);return SimpleNamespace(returncode=0)
            argv=["runner","--project","java-diff-utils-4.17","--class","Patch","--workflow","abws",
                "--run-dir",str(run_dir),"--openhands-python","/tmp/cogpath-uv-tools/openhands/bin/python"]
            profile=dict(model="openai/test",base_url="http://127.0.0.1:4000",api_key="dummy",litellm_params={})
            with patch.object(sys,"argv",argv),patch.object(runner,"prepare_candidate",side_effect=prepare),patch.object(runner,"_model_profile",return_value=profile),patch.object(subprocess,"run",side_effect=execute),contextlib.redirect_stdout(io.StringIO()):
                self.assertEqual(runner.main(),0)
            task=(run_dir/"task.md").read_text();self.assertIn("JUnit 5",task)
            self.assertIn("-Pabws-evaluation",task)
            self.assertIn("maven:3.9.9-eclipse-temurin-17",commands[0])
            self.assertEqual(commands[0][commands[0].index("--workdir")+1],"/workspace/java-diff-utils")
            config=json.loads((run_dir/"failure-config.json").read_text())
            self.assertEqual(config["workspace"],"/workspace/java-diff-utils")
            self.assertIn("-Pabws-evaluation",config["maven_command"])
            self.assertEqual(json.loads((run_dir/"abws-config.json").read_text())["test_class"],"PatchABWSTest")
            self.assertEqual(commands[-1][0],"env")


if __name__=="__main__":unittest.main(verbosity=2)

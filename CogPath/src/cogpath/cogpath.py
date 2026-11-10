import os
import shutil
import time
import json

from .logger import cogpathLogger
from .model_invocation.models import validate_and_map_model
from .command_executor import CommandExecutor
from .report_generator import ReportGenerator
from .unit_test_generator import UnitTestGenerator
from .baselines.symprompt import SymPrompt
from .baselines.hits import HITS
from .templates import TEST_CLASS_JUNIT_3, TEST_CLASS_JUNIT_4, TEST_CLASS_JUNIT_5
from .cfg.src.comex.codeviews.combined_graph.combined_driver import line_number_to_node_id_mapping
from .cfg.src.comex.codeviews.CFG.CFG_driver import CFGDriver
from .utils import read_file, get_code_language, get_class_name
from .run_label import report_label
from . import provenance
from .adaptive_slicing import ABWSController
from .failure_classification import FailureClassifier
from .config_loader import get_settings


class Cogpath:
    def __init__(self, args):
        self.args = args
        # Keep a byte-exact snapshot of every test path this run may touch. The
        # run works on these files in place, then restores pre-existing files and
        # removes only files it created itself.
        self._test_file_snapshots = {}
        for test_path in (args.test_code_file, args.test_file_output_path):
            if not test_path:
                continue
            absolute_path = os.path.abspath(test_path)
            if absolute_path in self._test_file_snapshots:
                continue
            original_bytes = None
            if os.path.isfile(absolute_path):
                with open(absolute_path, "rb") as test_file:
                    original_bytes = test_file.read()
            self._test_file_snapshots[absolute_path] = original_bytes

        # Extract project name from project directory path
        project_name = os.path.basename(args.project_directory.rstrip('/'))
        self.project_name = project_name


        cogpathLogger.set_log_path(
            prompt_type=args.prompt_type,
            llm_model=args.model,
            project_name=project_name,
            fix_type=args.fix_type,
            use_constraints=args.use_constraints
        )

        self.logger = cogpathLogger.initialize_logger(__name__)
        self.logger.info(f"Project name: {project_name}")
        self.logger.info(f"Log file path: {cogpathLogger.log_file}")

        # The result-directory label is defined in one place so that the experiment
        # runner can predict a run's output directory without importing the tool.
        # It is computed from the *raw* config (before model short-name mapping),
        # and `solver_model` is included only when explicitly set.
        self.beta = 0.6
        self.report_label = report_label(vars(args))

        # Validate and map the model argument before passing it to UnitTestGenerator
        try:
            self.args.model = validate_and_map_model(args.model)
            if args.solver_model:
                self.args.solver_model = validate_and_map_model(args.solver_model)
            else:
                self.args.solver_model = self.args.model
        except ValueError as e:
            self.logger.error(str(e))
            raise
        self.test_dependencies = self.extract_test_dependency()
        self.validate_paths()
        self.duplicate_test_file()

        self.test_gen = UnitTestGenerator(
            project_dir=args.project_directory,
            source_code_file=args.source_code_file,
            test_code_file=args.test_file_output_path,
            code_coverage_report_path=args.code_coverage_report_path,
            test_execution_command=args.test_execution_command,
            test_code_command_dir=args.test_code_command_dir,
            test_dependencies=self.test_dependencies,
            included_files=args.included_files,
            coverage_type=args.coverage_type,
            target_coverage=args.target_coverage,
            prompt_type=args.prompt_type,
            additional_instructions=args.additional_instructions,
            use_constraints=args.use_constraints,
            use_backward_slice=args.use_backward_slice,
            fix_type=args.fix_type,
            llm_model=args.model,
            solver_model=args.solver_model)

        report_stem = os.path.splitext(args.report_filepath or
            f"{self.project_name}_{args.prompt_type}_test_results.html")[0]
        self.test_gen.failure_classifier = FailureClassifier(
            policy=getattr(args, "failure_classification_policy", "rules"),
            endpoint=getattr(args, "failure_classification_endpoint", "http://127.0.0.1:8008"),
            model=getattr(args, "failure_classification_model", "kev-latest"),
            timeout_seconds=getattr(args, "failure_classification_timeout_seconds", 30),
            log_path=os.path.join(self._result_directory(), report_stem + "_repair.jsonl"))

    def extract_test_dependency(self):
        """
        Extract test dependencies by running the test dependency command.

        Returns:
            str: The output of the test dependency command, or empty string if failed.
        """
        try:
            stdout, stderr, exit_code, time_of_command, command_duration = (
                CommandExecutor.run_command(
                    command=self.args.test_dependency_command,
                    cwd=self.args.test_code_command_dir
                )
            )
            output = ""
            if exit_code == 0:
                output = '\n'.join(
                    line.replace("[INFO]", "").replace(":test", "").strip()
                    for line in stdout.strip().splitlines()
                )
            return output
        except Exception as e:
            self.logger.error(str(e))
            return ""

    def validate_paths(self):
        """
        Validate that the source code file exists and create test file if needed.

        Raises:
            FileNotFoundError: If the source code file is not found.
        """
        if not os.path.isfile(self.args.source_code_file):
            raise FileNotFoundError(f"Source file not found at {self.args.source_code_file}")

        test_file_dir = os.path.dirname(self.args.test_code_file)
        test_class_name = get_class_name(self.args.test_code_file)
        # Ensure the directory for the test file exists
        if test_file_dir and not os.path.exists(test_file_dir):
            os.makedirs(test_file_dir, exist_ok=True)

        # Create an empty test file if it does not exist
        if (not os.path.isfile(self.args.test_code_file) or
            os.path.getsize(self.args.test_code_file) == 0):
            self.initial_test_class_skeleton(test_class_name)

    def initial_test_class_skeleton(self, test_class_name):
        """Create a test class skeleton with basic package, imports and dummy test."""
        language = get_code_language(self.args.source_code_file)
        src_code = read_file(self.args.source_code_file)
        cfg_driver = CFGDriver(language, src_code)
        line_number_to_node_id_mapping(src_code, cfg_driver.CFG_nodes)

        # Only write the package declaration from source file
        package_line = next((line for line in src_code.split('\n')
                           if line.strip().startswith('package ')), None)

        if self.args.junit_version == 3:
            test_class_template = TEST_CLASS_JUNIT_3.format(test_class_name=test_class_name)
        elif self.args.junit_version == 5:
            test_class_template = TEST_CLASS_JUNIT_5.format(test_class_name=test_class_name)
        else:
            test_class_template = TEST_CLASS_JUNIT_4.format(test_class_name=test_class_name)

        with open(self.args.test_code_file, 'a') as f:
            if package_line:
                f.writelines(package_line + "\n\n")
            f.writelines(test_class_template)

    def duplicate_test_file(self):
        if self.args.test_file_output_path != "" and os.path.abspath(
            self.args.test_file_output_path
        ) != os.path.abspath(self.args.test_code_file):
            shutil.copy(self.args.test_code_file, self.args.test_file_output_path)
        else:
            self.args.test_file_output_path = self.args.test_code_file

    def cleanup_test_file(self):
        """Restore pre-existing test files and remove only run-created files."""
        for path, original_bytes in self._test_file_snapshots.items():
            try:
                if original_bytes is None:
                    if os.path.isfile(path):
                        os.remove(path)
                        self.logger.info("Removed run-created test file: %s", path)
                    continue
                os.makedirs(os.path.dirname(path), exist_ok=True)
                with open(path, "wb") as test_file:
                    test_file.write(original_bytes)
                self.logger.info("Restored original test file: %s", path)
            except OSError as e:
                self.logger.error("Failed to restore test file %s: %s", path, e)

    def _result_directory(self):
        """Return the configured run directory or the legacy label directory."""
        configured = getattr(self.args, "result_directory", "")
        if configured:
            return os.path.abspath(configured)
        current_file = os.path.abspath(__file__)
        project_root = os.path.dirname(os.path.dirname(os.path.dirname(current_file)))
        return os.path.join(project_root, "result-files", self.report_label)

    def write_provenance(self, report_path, test_results=None, iterations=None, report_file=""):
        """Record the effective configuration and outcome next to the results.

        The result *directory name* is not a record: it is derived from the runtime
        flags, it is ambiguous, and the config file that produced a run used to be
        mutated in place by the evaluation harness.  Writing the resolved
        configuration, its dependencies and the outcome into the result directory
        makes each run independently auditable.

        ``config.resolved.json`` and ``run_meta.json`` describe the configuration
        and are shared by every class in a directory; the outcome is written per
        class as ``<report stem>_run_summary.json``.

        Test preservation is required; other provenance remains best effort.
        """
        # Persist the suite before cleanup restores/removes the working test.
        # This is independent of best-effort environment provenance so a failed
        # metadata lookup cannot prevent later, offline mutation evaluation.
        generated_test_manifest = None
        try:
            from pathlib import Path
            from .mutation import save_test_artifact
            stem = os.path.splitext(os.path.basename(report_file or ""))[0]
            artifact = save_test_artifact(Path(report_path), stem, vars(self.args))
            generated_test_manifest = str(artifact)
            self.logger.info("Final test class saved for mutation evaluation: %s", artifact)
        except (OSError, ValueError, KeyError) as exc:
            self.logger.error("Could not preserve final test class for mutation evaluation: %s", exc)
            # Do not reach cleanup or report a successful run without its suite.
            # The working test remains available for manual recovery.
            raise RuntimeError("Required generated test archive could not be saved") from exc
        try:
            stem = os.path.splitext(os.path.basename(report_file or ""))[0]
            config = dict(vars(self.args))
            written = provenance.write_run_provenance(
                report_dir=report_path,
                config=config,
                provenance_file=getattr(self.args, "provenance_file", "") or None,
                dataset_path=getattr(self.args, "dataset_file", "") or None,
            )

            coverage = None
            try:
                line, branch = self.test_gen.current_coverage
                coverage = {"line": round(line * 100, 2), "branch": round(branch * 100, 2)}
            except (TypeError, IndexError, AttributeError):
                coverage = None

            written.update(
                provenance.write_run_summary(
                    report_dir=report_path,
                    stem=stem,
                    test_results=test_results or [],
                    coverage=coverage,
                    iterations=iterations,
                    extra={"generated_test_manifest": generated_test_manifest,
                           "mutation_refinement": getattr(self, "mutation_refinement_result", None)},
                )
            )

            if written:
                self.logger.info(
                    "Run provenance written to %s: %s",
                    report_path, ", ".join(sorted(written)),
                )
        except Exception as e:  # pragma: no cover - diagnostics must not break a run
            self.logger.warning("Could not write run provenance: %s", e)

    def run(self):
        iteration_count = 0
        test_results_list = []
        no_coverage_increase = 0
        detailed_path_history = []

        slicing_controller = None
        if self.args.use_backward_slice:
            policy = getattr(self.args, "slicing_policy", "fixed")
            report_stem = os.path.splitext(self.args.report_filepath or
                f"{self.project_name}_{self.args.prompt_type}_test_results.html")[0]
            slicing_controller = ABWSController(
                policy=policy,
                endpoint=getattr(self.args, "slicing_decision_endpoint", "http://127.0.0.1:8008"),
                model=getattr(self.args, "slicing_decision_model", "kev-latest"),
                threshold_percent=getattr(self.args, "slicing_decision_threshold_percent", 50),
                timeout_seconds=getattr(self.args, "slicing_decision_timeout_seconds", 30),
                instructions=str(get_settings().adaptive_slicing_prompt.instructions) if policy == "jev" else "",
                log_path=os.path.join(self._result_directory(), report_stem + "_abws.jsonl"),
            )

        self.test_gen.initial_test_suite_analysis_AST()
        try:
            while (
                    self.test_gen.current_coverage[0] < (self.test_gen.target_coverage / 100)
                    and iteration_count < self.args.maximum_iterations
                    and no_coverage_increase < self.args.no_coverage_increase_iterations
            ):
                cur_line_cov = round(self.test_gen.current_coverage[0] * 100, 2)
                cur_branch_cov = round(self.test_gen.current_coverage[1] * 100, 2)
                self.logger.info(f"Current line Coverage: {cur_line_cov}%, branch coverage: {cur_branch_cov}%")
                g_label = f"g_{iteration_count}"
                f_label = f"f_{iteration_count}"
                s_label = f"s_{iteration_count}"

                time_start = time.time()
                token_count = 0
                iteration_results_start = len(test_results_list)
                slice_invoked = False
                slice_tokens = 0
                slice_elapsed = 0.0
                should_slice = False
                if int(cur_line_cov) == 0 and int(cur_branch_cov) == 0 or iteration_count == 0:
                    self.logger.info(f"initial tests generation using baseline type of prompt")
                    generated_tests_dict, gen_token_count = self.test_gen.generate_init_tests(g_label, max_tokens=4096)              
                else:
                    generated_tests_dict, gen_token_count = self.test_gen.generate_tests(g_label, max_tokens=4096,
                                                                        pick_two_paths=self.args.pick_two_paths)
                    
                if slicing_controller is not None:
                    recent_results = [r for r in test_results_list if r.get("status") in ("PASS", "FAIL")][-20:]
                    decision = slicing_controller.decide({
                        "iteration": iteration_count,
                        "line_coverage": cur_line_cov, "branch_coverage": cur_branch_cov,
                        "consecutive_stagnant_iterations": no_coverage_increase,
                        "remaining_iterations": self.args.maximum_iterations - iteration_count,
                        "stagnation_stop_limit": self.args.no_coverage_increase_iterations,
                        "target_line_coverage": self.test_gen.target_coverage,
                        "missed_line_count": len(self.test_gen.lines_missed or []),
                        "missed_branch_entry_count": len(self.test_gen.branch_missed or []),
                        "explored_path_count": len(self.test_gen.path_history),
                        "pending_candidate_tests": len(generated_tests_dict.get("new_tests") or []),
                        "recent_validation_passes": sum(r.get("status") == "PASS" for r in recent_results),
                        "recent_validation_failures": sum(r.get("status") == "FAIL" for r in recent_results),
                        "recent_failure_reasons": [str(r.get("reason", ""))[:200] for r in recent_results if r.get("status") == "FAIL"][-5:],
                    }, fixed_would_slice=no_coverage_increase >= self.beta * self.args.no_coverage_increase_iterations)
                    should_slice = decision["should_slice"]
                    self.logger.info("ABWS policy=%s slice=%s probability=%s latency_ms=%.1f",
                        decision["policy"], should_slice, decision["probability"], decision["latency_ms"])

                if should_slice:
                    slice_invoked = True
                    slicing_controller.slicing_started(iteration_count)
                    slice_start = time.monotonic()
                    backward_results = self.test_gen.generate_tests_by_slice(method_threshold=10, max_tokens=4096)
                    slice_elapsed = time.monotonic() - slice_start
                    generated_tests_dict["slice_tests"] = []
                    for result in backward_results:
                        generated_tests_dict["slice_tests"].extend(result.get("generated_tests", []))
                    # Add the tokens spent on slice analysis to this iteration's
                    # cost.  This used to hard-zero `gen_token_count`, discarding
                    # both the slice cost *and* the generation cost for every
                    # iteration that triggered slicing.
                    slice_tokens = sum(int(r.get("tokens", 0) or 0) for r in backward_results)
                    gen_token_count += slice_tokens
                
                token_count += gen_token_count

                for generated_test in (generated_tests_dict.get("new_tests") or []):
                    test_result = self.test_gen.validate_test(generated_test)
                    test_result["label"] = g_label
                    test_results_list.append(test_result)
                    
                for generated_test in (generated_tests_dict.get("slice_tests") or []):
                    test_result = self.test_gen.validate_test(generated_test)
                    test_result["label"] = s_label
                    test_results_list.append(test_result)

                # collect code coverage after generation phase
                self.test_gen.run_coverage()
                info_dict_gen = {
                    "status": "INFO",
                    "label": g_label,
                    "reason": time.time() - time_start,
                    "exit_code": token_count,
                    "stderr": "",
                    "stdout": "",
                    "test": "",
                    "line_coverage": round(self.test_gen.current_coverage[0] * 100, 2),
                    "branch_coverage": round(self.test_gen.current_coverage[1] * 100, 2)
                }
                test_results_list.append(info_dict_gen)

                if self.args.enable_fixing:
                    # a separate phase to fix the failed tests in current generation iteration
                    iter_num = self.args.enable_fixing
                    fix_results_list, fix_token_count = self.test_gen.fix_failed_tests(f_label, iter_num, max_tokens=8192)
                    token_count += fix_token_count
                    for fix_result in fix_results_list:
                        test_results_list.append(fix_result)

                    # collect coverage after fixing phase
                    self.test_gen.run_coverage()
                    info_dict_fix = {
                        "status": "INFO",
                        "label": f_label,
                        "reason": time.time() - time_start,
                        "exit_code": token_count,
                        "stderr": "",
                        "stdout": "",
                        "test": "",
                        "line_coverage": round(self.test_gen.current_coverage[0] * 100, 2),
                        "branch_coverage": round(self.test_gen.current_coverage[1] * 100, 2)
                    }
                    test_results_list.append(info_dict_fix)
                else:
                    self.logger.info("fixing phase is disabled.")

                if self.test_gen.current_coverage[0] < (self.test_gen.target_coverage / 100):
                    new_line_cov = round(self.test_gen.current_coverage[0] * 100, 2)
                    new_branch_cov = round(self.test_gen.current_coverage[1] * 100, 2)
                    if new_line_cov > cur_line_cov or new_branch_cov > cur_branch_cov:
                        line_cov_increase = new_line_cov - cur_line_cov
                        branch_cov_increase = new_branch_cov - cur_branch_cov
                        self.logger.info(f"Iteration {iteration_count} increased "
                                         f"line coverage {round(line_cov_increase, 2)}%, "
                                         f"branch coverage {round(branch_cov_increase, 2)}%")
                        no_coverage_increase = 0
                    else:
                        self.logger.info(
                            f"Iteration {iteration_count} cannot increase coverage.")
                        no_coverage_increase += 1

                # Record detailed path history for this iteration
                iteration_path_data = {
                    "iteration": iteration_count,
                    "line_coverage": round(self.test_gen.current_coverage[0] * 100, 2),
                    "branch_coverage": round(self.test_gen.current_coverage[1] * 100, 2),
                    "path_history": dict(self.test_gen.path_history),  # Create a copy of the current path history
                    "lines_missed": list(self.test_gen.lines_missed),  # Copy of missed lines
                    "branches_missed": list(self.test_gen.branch_missed),  # Copy of missed branches
                    "timestamp": time.time()
                }
                detailed_path_history.append(iteration_path_data)

                if slicing_controller is not None:
                    validation_results = [r for r in test_results_list[iteration_results_start:]
                                          if r.get("status") in ("PASS", "FAIL")]
                    slicing_controller.observe({
                        "iteration": iteration_count, "slice_invoked": slice_invoked,
                        "slice_tokens": slice_tokens, "slice_elapsed_seconds": slice_elapsed,
                        "iteration_tokens": token_count,
                        "iteration_elapsed_seconds": time.time() - time_start,
                        "line_coverage": round(self.test_gen.current_coverage[0] * 100, 2),
                        "branch_coverage": round(self.test_gen.current_coverage[1] * 100, 2),
                        "line_delta_pp": round(self.test_gen.current_coverage[0] * 100 - cur_line_cov, 2),
                        "branch_delta_pp": round(self.test_gen.current_coverage[1] * 100 - cur_branch_cov, 2),
                        "validation_passes": sum(r.get("status") == "PASS" for r in validation_results),
                        "validation_failures": sum(r.get("status") == "FAIL" for r in validation_results),
                    })

                iteration_count += 1              
        except Exception as e:
            iteration_error = e
            self.logger.exception("iteration stops due to error: %s", e)
        else:
            iteration_error = None

        if self.test_gen.current_coverage[0] >= (self.test_gen.target_coverage / 100):
            self.logger.info(
                f"Reached above target coverage of {self.test_gen.target_coverage}% "
                f"(Current Coverage: ({round(self.test_gen.current_coverage[0] * 100, 2)}%, "
                f"{round(self.test_gen.current_coverage[1] * 100, 2)}%)) "
                f"in {iteration_count} iterations."
            )
        elif iteration_count == self.args.maximum_iterations:
            failure_message = (f"Reached maximum iteration limit without achieving desired coverage. "
                               f"Current Coverage: ({round(self.test_gen.current_coverage[0] * 100, 2)}%, "
                               f"{round(self.test_gen.current_coverage[1] * 100, 2)}%)")
            self.logger.error(failure_message)
        elif no_coverage_increase == self.args.no_coverage_increase_iterations:
            failure_message = (f"Reached maximum iteration limit without improving coverage. "
                               f"Current Coverage: ({round(self.test_gen.current_coverage[0] * 100, 2)}%, "
                               f"{round(self.test_gen.current_coverage[1] * 100, 2)}%)")
            self.logger.error(failure_message)

        if iteration_error is None and getattr(self.args, "mutation_refinement_enabled", False):
            from pathlib import Path
            from .mutation_refinement import MutationRefinement
            stem = os.path.splitext(self.args.report_filepath or
                f"{self.project_name}_{self.args.prompt_type}_test_results.html")[0]
            refinement = MutationRefinement(self.args, self.test_gen,
                Path(self._result_directory()).resolve() / (stem + "_mutation_refinement"))
            try:
                mutation_result = refinement.run()
            except Exception as exc:
                # Initialization/persistence failures must still reach the usual
                # report, suite archival and cleanup path.
                self.logger.exception("Could not initialize mutation refinement")
                mutation_result = {"status": "failed", "tokens": 0, "error": str(exc)}
            self.mutation_refinement_result = mutation_result
            token_count += mutation_result["tokens"]
            test_results_list.append({
                "status": "INFO" if mutation_result["status"] == "completed" else "FAIL",
                "label": "mutation_refinement", "reason": json.dumps(mutation_result),
                "exit_code": mutation_result["tokens"], "stderr": "", "stdout": "", "test": "",
                "line_coverage": round(self.test_gen.current_coverage[0] * 100, 2),
                "branch_coverage": round(self.test_gen.current_coverage[1] * 100, 2)})
            try:
                # Refresh JaCoCo from the accepted suite, not a rejected proposal.
                self.test_gen.run_coverage()
                if mutation_result["status"] == "failed":
                    iteration_error = RuntimeError(mutation_result.get("error") or "Mutation refinement failed")
            except Exception as exc:
                iteration_error = exc
                self.logger.exception("Post-refinement coverage refresh failed")

        # Fall back to a derived name so an empty `report_filepath` cannot make the
        # report write fail at the very end of a long run.
        report_file = self.args.report_filepath or f"{self.project_name}_{self.args.prompt_type}_test_results.html"

        report_path = self._result_directory()
        info_dict = {
            "status": "FAIL" if iteration_error is not None else "INFO",
            "reason": "Iteration error: {}".format(iteration_error) if iteration_error else "",
            "exit_code": 1 if iteration_error is not None else 0,
            "stderr": "",
            "stdout": self.test_gen.prompt_builder.path_history,
            "test": "",
            "line_coverage": round(self.test_gen.current_coverage[0] * 100, 2),
            "branch_coverage": round(self.test_gen.current_coverage[1] * 100, 2)
        }
        test_results_list.append(info_dict)
        if not os.path.exists(report_path):
            os.makedirs(report_path)
        self.write_provenance(report_path, test_results_list, iteration_count, report_file)
        ReportGenerator.generate_report(test_results_list, os.path.join(report_path, report_file))
        self.logger.info(f"Report generated successfully at: {os.path.join(report_path, report_file)}")

        # Save detailed path history for comparison purposes (first occurrence)
        if detailed_path_history:
            # Generate final missed paths information
            final_line_coverage = round(self.test_gen.current_coverage[0] * 100, 2)
            final_branch_coverage = round(self.test_gen.current_coverage[1] * 100, 2)
            final_missed_data = {
                "final_line_coverage": final_line_coverage,
                "final_branch_coverage": final_branch_coverage,
                "final_lines_missed": list(self.test_gen.lines_missed),
                "final_branches_missed": list(self.test_gen.branch_missed),
                "detailed_path_history": detailed_path_history
            }

            path_history_file = os.path.splitext(report_file)[0] + "_path_history.json"
            path_history_path = os.path.join(report_path, path_history_file)

            with open(path_history_path, "w") as f:
                json.dump(final_missed_data, f, indent=2)

            self.logger.info(f"Detailed path history saved at: {path_history_path}")

            # Log the final coverage status
            self.logger.info(f"\n=== Final Coverage Status ===")
            self.logger.info(f"Line Coverage: {final_line_coverage}%")
            self.logger.info(f"Branch Coverage: {final_branch_coverage}%")
            self.logger.info(f"Final Missed Lines: {list(self.test_gen.lines_missed)}")
            self.logger.info(f"Final Missed Branches: {list(self.test_gen.branch_missed)}")
            self.logger.info(f"Paths Explored: {len(detailed_path_history[-1]['path_history']) if detailed_path_history else 0}")
        # Cleanup test file after run
        self.cleanup_test_file()
        return 1 if iteration_error is not None else 0

    def run_symprompt(self):
        test_results_list = []

        self.test_gen.initial_test_suite_analysis_AST()

        symprompt = SymPrompt(project_dir=self.args.project_directory, source_code_file=self.args.source_code_file,
                              llm_model=self.args.model, junit_version=self.args.junit_version)
        symprompt.generate_test()
        generated_tests = symprompt.generated_tests

        print('generated_tests', generated_tests)

        for method in generated_tests.keys():
            for index, g_test in enumerate(generated_tests[method]):
                test_result = self.test_gen.validate_test(g_test)
                test_result["label"] = f"{method}_{index}"
                test_results_list.append(test_result)
        self.test_gen.run_coverage()
        info_dict = {
            "status": "INFO",
            "reason": "",
            "exit_code": 0,
            "stderr": "",
            "stdout": "",
            "test": "",
            "line_coverage": round(self.test_gen.current_coverage[0] * 100, 2),
            "branch_coverage": round(self.test_gen.current_coverage[1] * 100, 2)
        }
        test_results_list.append(info_dict)
        file_name = self.args.source_code_file.split("/")[-1]
        file_name = file_name.split(".")[0]
        name_list = [file_name, "symprompt", self.args.report_filepath]
        if self.args.report_filepath:
            report_file = self.args.report_filepath
        else:
            report_file = "_".join(name_list) + ".html"

        report_path = self._result_directory()
        if not os.path.exists(report_path):
            os.makedirs(report_path)
        self.write_provenance(report_path, test_results_list, report_file=report_file)
        ReportGenerator.generate_report(test_results_list, os.path.join(report_path, report_file))
        self.logger.info(f"Report generated successfully at: {os.path.join(report_path, report_file)}")
        # Cleanup test file after run
        self.cleanup_test_file()

    def run_hits(self):
        test_results_list = []

        self.test_gen.initial_test_suite_analysis_AST()

        hits = HITS(project_dir=self.args.project_directory, source_code_file=self.args.source_code_file,
                              llm_model=self.args.model, junit_version=self.args.junit_version)

        # Limit slices per method to control token consumption
        max_slices = getattr(self.args, 'max_slices_per_method', 5)
        hits.generate_tests(max_slices_per_method=max_slices)
        generated_tests = hits.generated_tests

        for method_signature in generated_tests.keys():
            for index, g_test in enumerate(generated_tests[method_signature]):
                test_result = self.test_gen.validate_test(g_test)
                test_result["label"] = f"{method_signature}_{index}"
                test_results_list.append(test_result)
        self.test_gen.run_coverage()
        info_dict = {
            "status": "INFO",
            "reason": "",
            "exit_code": 0,
            "stderr": "",
            "stdout": "",
            "test": "",
            "line_coverage": round(self.test_gen.current_coverage[0] * 100, 2),
            "branch_coverage": round(self.test_gen.current_coverage[1] * 100, 2)
        }


        test_results_list.append(info_dict)
        file_name = self.args.source_code_file.split("/")[-1]
        file_name = file_name.split(".")[0]
        name_list = [file_name, "hits", self.args.report_filepath]
        if self.args.report_filepath:
            report_file = self.args.report_filepath
        else:
            report_file = "_".join(name_list) + ".html"

        report_path = self._result_directory()
        if not os.path.exists(report_path):
            os.makedirs(report_path)
        self.write_provenance(report_path, test_results_list, report_file=report_file)
        ReportGenerator.generate_report(test_results_list, os.path.join(report_path, report_file))
        self.logger.info(f"Report generated successfully at: {os.path.join(report_path, report_file)}")
        # Cleanup test file after run
        self.cleanup_test_file()

# Mutation score for generated Java tests

PIT evaluation is a separate, explicit step after test generation. It does not
contact an LLM. The evaluator copies a Maven module, installs the saved final
test class in the copy, checks that it passes without mutations, and runs PIT
on the focal class and its inner classes using only that test class and its
inner classes. The original POM, subjects, generated tests and `config.ini` are
not modified. Compilation can still require other test sources or helpers.

## Evaluate a new CogPath result

CogPath, SymPrompt and HITS now save two artifacts before restoring the input
test file:

```text
<report-stem>_generated_tests/<TestClass>.java
<report-stem>_generated_tests.json
```

The JSON records the Maven module, source/test relative paths, class names and
SHA-256 hashes. It describes the final test class, including any existing input
test methods; this is not a measurement of only newly added methods' marginal
contribution. A failed run's saved class still has to pass the baseline check.

For manifest-driven runs, these files live under
`tasks/<project>/<class>/attempts/<attempt>/artifacts/`. Use the attempt referenced
by the task's `state.json`; older attempts may also contain archived tests.
The state records `generated_test_manifest`, `test_archive_valid` and any
`test_archive_error` for new runs. Completion, resume skipping and `verify
--run-dir` require a nonempty test file whose SHA-256 matches its manifest.
An archive failure stops normal cleanup so the working test can be recovered.

From `CogPath/`, first preview the inputs and commands:

```bash
python evaluation/mutation_score.py run \
  --artifact /path/to/artifacts/Foo_control_test_results_generated_tests.json \
  --output-dir /path/to/mutation/Foo-run-001 --dry-run
```

Remove `--dry-run` to evaluate that one class. `--output-dir` must be new or
empty and outside the source Maven module. Each measurement retains its copied
workspace, so allocate disk space accordingly. The source module must still
exist; use `--project-dir` to relocate it. Changed focal source/test hashes are
rejected rather than silently measuring a different version.

## Evaluate an existing saved test or an agent result

Older runs may not have preserved an executable final suite. The evaluator does
not reconstruct one from HTML snippets. If the generated Java test still exists:

```bash
python evaluation/mutation_score.py run \
  --project-dir /path/to/copied-maven-module \
  --source-file src/main/java/com/example/Foo.java \
  --test-file /path/to/FooTest.java \
  --output-dir /path/to/mutation/Foo-run-001 \
  --java-home /path/to/jdk --timeout-seconds 600
```

`--source-file` is relative to the module or absolute; `--test-file` is relative
to the current directory or absolute. A test already inside the module keeps
its path. An external test defaults to `src/test/java/<package>/<Test>.java`;
for a nonstandard layout use `--test-destination src/test/com/example/FooTest.java`.
The selected directory must build as a Maven module on its own, with required
parent POMs and sibling dependencies resolvable by Maven. Multi-module reactor
orchestration is not provided.

Defaults: PIT **1.15.2**, `DEFAULTS` mutators, one PIT worker, 600 seconds total
copy/build/PIT budget, per-mutant timeout factor 1.25 plus 4000 ms. The copy
operation itself cannot be preempted; the remaining budget is checked before
each Maven phase. `--pit-version`, `--mutators`, `--threads`,
`--timeout-seconds` and `--timeout-constant` make these explicit. Record the same
settings for comparisons. `--offline` requires all Maven dependencies cached.
Additional build properties use repeatable `--define KEY=VALUE`; measurement
scope and baseline test selection cannot be overridden through this option.

JUnit 3/4 uses PIT's built-in support. JUnit 5 requires an explicitly compatible
`--junit5-plugin-version` (and appropriate PIT/JDK/project dependencies). The
plugin is installed in the copied POM only. The evaluator does not download a
new JDK or change project dependency versions to resolve build failures.

## Results and score definitions

```text
mutation_summary.json      # scope, hashes, settings, commands, outcomes, counts
mutation_summary.csv       # one row, percentages and separate status counts
baseline.log               # Maven baseline test output
pit.log                    # PIT Maven output
pit-reports/mutations.xml  # individual mutants
pit-reports/index.html     # PIT's own presentation
workspace/                # isolated project and configured POM
```

All scores are percentages:

- `mutation_score = 100 * KILLED / total_mutants`. `NO_COVERAGE` and
  `TIMED_OUT` remain in the denominator; timeouts are not labelled test kills.
- `pit_mutation_score = 100 * detected_mutants / total_mutants`, using PIT's
  XML `detected` flag. PIT counts timed-out mutants as detected, so its HTML
  percentage may exceed the conservative primary score.
- `test_strength = 100 * KILLED / (KILLED + SURVIVED)`, a supplementary strict
  kill ratio for normally tested mutants; it is not the overall mutation score.

No equivalent-mutant classifier is applied. Every status count is preserved.
`NON_VIABLE`, `MEMORY_ERROR`, `RUN_ERROR`, `STARTED` or `NOT_STARTED` make the
measurement `incomplete` with null scores; inspect the reports rather than
silently dropping these mutants. An empty mutant set is `no_mutations` with
null scores, not zero. A baseline failure, zero executed/non-skipped tests,
Maven/PIT failure or total timeout also has null scores and a nonzero CLI exit.
Nonzero PIT exits cannot produce scores from any partially written XML.

Source: [PIT basic concepts](https://pitest.org/quickstart/basic_concepts/) and
[Maven configuration](https://pitest.org/quickstart/maven/). Scores quantify
mutation sensitivity under these settings, not assertion semantic correctness.
The paper's tables and historical coverage CSV schemas are not changed.

## Import a PIT report

```bash
python evaluation/mutation_score.py report \
  --xml /path/to/mutations.xml --target-class com.example.Foo \
  --output-dir /path/to/parsed-mutation-results
```

This only parses XML and writes JSON/CSV. It cannot verify the command's exit
status, baseline validity or completion of the original execution; imported
reports are labelled `imported_xml_execution_not_verified` in the JSON.

## Verification without generation

```bash
python evaluation/mutation_selftest.py
```

These targeted stdlib checks cover denominators, erroneous/partial results,
scope, saved test preservation, changed artifacts, baseline validity, isolation,
timeouts and dry runs. They do not execute Maven or a model. A real Maven/PIT
smoke measurement can be run separately on a small, explicitly selected class.

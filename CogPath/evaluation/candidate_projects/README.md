# ABWS candidate project sources

Four release-pinned source repositories have been downloaded to
[`../../benchmark-subjects/`](../../benchmark-subjects/). Exact origins, tags,
commits, root POM hashes, modules, and exploratory source paths are recorded in
[`sources.lock.json`](sources.lock.json).

| Project | Release | Source directory from CogPath root | Initial module | JUnit |
| --- | --- | --- | --- | --- |
| Apache Commons Configuration | 2.15.1 | `benchmark-subjects/commons-configuration-2.15.1/` | Root | 5 |
| networknt JSON Schema Validator | 2.0.4 | `benchmark-subjects/json-schema-validator-2.0.4/` | Root | 5 |
| java-diff-utils | 4.17 | `benchmark-subjects/java-diff-utils-4.17/` | `java-diff-utils` | 5 |
| SnakeYAML | 2.7 | `benchmark-subjects/snakeyaml-2.7/` | Root | 4 |

SnakeYAML comes from its official Codeberg repository at `snakeyaml-2.7`, rather
than the development snapshot examined during the initial research.

Each checkout was created with:

```bash
# From the Graduation-Research workspace root; substitute manifest values.
git clone --depth 1 --single-branch --branch '<tag>' '<repository>' \
  'CogPath/<source_directory>'
git -C 'CogPath/<source_directory>' rev-parse HEAD
git -C 'CogPath/<source_directory>' status --porcelain
```

The release tags resolve to the manifest commits and each checkout was clean
after download. The root POM versions and eleven exploratory target files were
also inspected. These checks confirm the source checkout, not buildability or
test generation performance.

The source trees are ignored by the archive's Git configuration. They are local
independent repositories, not archive submodules. Retain the manifest when
sharing the experiment setup; recreate sources using its origins/tags and check
the full commit hashes before a run.

Use these as reference sources and copy into isolated workspaces for evaluation.
Preserve the original tests, fixtures, licenses, and POMs in the source checkouts.
The exploratory files are candidate entry points, not a result-selected dataset.

## Adapter verification (2026-10-19)

All four projects now compile and run one hand-written target smoke test in an
isolated workspace. Each produces fresh JaCoCo CSV/XML/HTML, exactly one passing
test, positive target coverage, and no changes to copied production files. This
does not run the upstream full test suites or measure generated-test performance.
Summary: [`verification.json`](verification.json). Raw build logs and failed
attempts remain under `result-files/candidate-adaptation/` (from the CogPath root).

| Project | Tested target | Result |
| --- | --- | --- |
| Configuration | `CombinedConfiguration` | Build + JUnit 5 + coverage parser passed |
| JSON Schema | `AnyOfValidator` | Build + JUnit 5 + coverage parser passed |
| diff-utils core | `Patch` | Build + JUnit 5 + coverage parser passed |
| SnakeYAML | `Composer` | Build + JUnit 4 + coverage parser passed |

The adapter uses JDK 17 and project-local Maven 3.9.9 at
`.local-tools/apache-maven-3.9.9/bin/mvn`, downloaded from Maven Central with
SHA-512 validation. It leaves the system Maven and Java defaults unchanged.
When this local executable is absent, the adapter uses `mvn` on PATH: supply
Maven 3.9+ there before reproducing the build. `--java-home` selects the local
JDK 17 path; its default is `/usr/lib/jvm/java-17-openjdk-amd64`.

`adapter.py` verifies the pinned commit/POM and clean checkout before copying.
It adds an `abws-evaluation` profile only to the copied module POM. The profile
uses `.abws-tests/`, compiler includes for the specified test, Surefire 3.5.2,
and JaCoCo 0.8.12. Original tests/resources remain available on disk, but only
the specified generated test compiles and executes. Original-test visibility
is not hidden from the agent and must be matched across comparison methods.

Source formatting and upstream full-suite coverage gates are disabled for this
evaluation profile. SnakeYAML's `META-INF/versions/**` classes are excluded from
JaCoCo to avoid duplicate multi-release classes; production Java files are not
changed. Module-info compilation is retained through a run-local JDK toolchain
file. diff-utils retains its parent checkout and evaluates only the core module.

From `CogPath/`, create a fresh workspace and resolved config without model calls:

```bash
conda run -n panta-env python evaluation/candidate_projects/adapter.py prepare \
  --project java-diff-utils-4.17 --class Patch \
  --run-dir result-files/candidate-adaptation/my-prepared-case
```

Change `prepare` to `smoke` and use another new directory to execute the built-in
hand-written smoke. `--timeout-seconds` defaults to 600 and kills the Maven
process group on timeout. Smoke targets are listed in `adapter.SMOKES`; arbitrary
exploratory classes can be prepared, but do not have invented smoke tests.
Prepared configs default to the original `--slicing-policy fixed`; pass
`--slicing-policy jev` for ABWS and start the local decision service before the
subsequent real generation run.

For a later real CogPath run (paid model calls), pass the emitted config:

```bash
conda run -n panta-env python -m cogpath.main \
  --config /absolute/path/to/my-prepared-case/config.ini
```

## Manifest and OpenHands integration

[`pilot.csv`](pilot.csv) contains eleven exploratory class tasks. Its complexity
column is the **maximum per-method JaCoCo COMPLEXITY** (covered + missed), read
from the smoke reports for compiled production classes. This is not the old CFG
complexity measure. Six tasks exceed 10; the rest are lower-complexity controls.
The list is not a finalized benchmark and was not selected using model outcomes.

The existing runner recognizes these project IDs through this registry, preserves
JUnit 5 subject settings, copies the complete checkout, and reports from the
actual module. Preview from `CogPath/`:

```bash
conda run -n panta-env python evaluation/experiment.py run \
  --study evaluation/experiments/studies/abws_candidates.yaml \
  --variant abws --model deepseek-v4.1-flash --dry-run
```

Remove `--dry-run` only for an intended model evaluation. `fixed` is also a
variant in this study; budgets default to three rounds and one repair round.
The original 14-project/130-class dataset is unchanged.

The main `abws.yaml` study now uses a separate revised dataset with eight of
these candidates and 126 retained historical classes. All eight additions have
class-specific handwritten smoke checks; four historical classes are quarantined
for repeated internal path-analysis timeouts. See
[the 18-project/134-class revision](../data/README_ABWS.md). The eleven-task pilot
above remains exploratory and keeps its separate three-round budget.

`smoke --class` also supports `UnevaluatedPropertiesValidator`, `MyersDiff`,
`ScannerImpl` and `ParserImpl` in their corresponding projects.

OpenHands now resolves the same project IDs and uses the appropriate JUnit,
module working directory and `abws-evaluation` Maven command for validation and
final measurement. Candidate runs default to `maven:3.9.9-eclipse-temurin-17`.
The complete checkout is mounted so diff-utils can resolve its parent POM.
Container and host toolchains have separate files, leaving host Java paths out
of the container command. Prepare without Docker/model execution:

```bash
conda run -n panta-env python evaluation/agent_baselines/openhands_runner.py \
  --project java-diff-utils-4.17 --class Patch --workflow abws --prepare-only \
  --run-dir result-files/candidate-adaptation/my-agent-preparation
```

OpenHands candidate orchestration was checked with stubbed Docker/model execution,
and actual prepare-only output was inspected. A real Docker/LLM candidate session
has **not** been run. Source-specific generation/repair success remains unverified.

## Checks executed

From `CogPath/` (all without paid model calls):

```bash
conda run -n panta-env python evaluation/candidate_projects/selftest.py
conda run -n panta-env python evaluation/abws_runner_selftest.py
conda run -n panta-env python evaluation/agent_baselines/failure_runner_selftest.py
```

The installed OpenHands Python also ran `abws_tool_selftest.py` (4 checks) and
`failure_tool_selftest.py` (3 checks). All eleven candidate sources parsed
through the actual CFG driver; the four smoke reports parsed through
`JacocoCoverage`.

These are adapter checks and small hand-written smoke tests, not a claim that a
full upstream suite or a generated-test experiment passes.

Research rationale and sampling recommendations:
[`../../docs/abws_candidate_projects.md`](../../docs/abws_candidate_projects.md).

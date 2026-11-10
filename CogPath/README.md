# CogPath

**CogPath: A Constraint-Guided Context-Reduction Framework for LLM-Based Test Generation.**

CogPath generates JUnit tests for complex Java methods using an LLM inside an iterative
*generate → execute → repair* loop. Its distinguishing features are two analyses that
realign the prompt with the branch being targeted:

- **Branch Reachability Guidance (BRG)** — an LLM externalizes the sufficient conditions for reaching
  the first uncovered branch on a selected CFG path; those conditions are injected into the
  generation prompt as explicit hints.
- **Backward Slicing (BS)** — when coverage plateaus, an LLM rebuilds the prompt around
  only the statements, object states, and setup calls that can influence one specific
  uncovered predicate, discarding the rest of the method body.

BRG is the current name for the stage previously called Constraint-Hints (CS).
The manuscript and published ablation labels still use the historical CS name.
Existing identifiers (`use_constraints`, `solver_model`, `llm_constraint_solver.py`,
`generate_constraints`, and `constraint_solving_prompt.toml`) remain unchanged;
this rename does not change analysis, prompts, or execution behavior. See the
[BRG design note](docs/constraints_hints_subsection.md).

This repository also contains the **evaluation harness** used for the paper's tables and
figures, plus re-implementations of two baselines (SymPrompt, HITS).

> This directory is the implementation subtree of the combined research archive. For the manuscript and the workspace
> overview, see [`../README.md`](../README.md). For working rules, see
> [`AGENTS.md`](AGENTS.md) (and [`../AGENTS.md`](../AGENTS.md) for workspace-wide rules).

---

## Table of contents

- [Repository layout](#repository-layout)
- [Requirements](#requirements)
- [Installation](#installation)
- [Configuration reference](#configuration-reference)
- [Configuration validation](#configuration-validation)
- [Running CogPath](#running-cogpath)
- [Experiments](#experiments)
- [OpenHands agent prototype](#openhands-agent-prototype)
- [Prompts](#prompts)
- [Outputs](#outputs)
- [Mutation score](#mutation-score)
- [Architecture](#architecture)
- [Evaluation harness](#evaluation-harness)
- [Replicating the paper's tables and figures](#replicating-the-papers-tables-and-figures)
- [Known issues and caveats](#known-issues-and-caveats)
- [Citation](#citation)

---

## Repository layout

```
CogPath/
├── src/cogpath/                  # the tool
├── evaluation/                   # benchmark harness, data, parsed results, figures
├── result-files/                 # raw per-class HTML reports + path-history JSON
├── defects4j-subjects-notests/   # 14 checked-out Defects4J v2.0.1 subjects
├── docs/                         # design notes for BRG and BS
├── cogpath-env.yml               # conda environment snapshot
├── pyproject.toml                # Poetry project + `cogpath` console script
└── src/cogpath/config.ini        # single-subject configuration
```

`src/cogpath/` in detail:

```
main.py                  CLI entry point (`python -m cogpath.main`)
cogpath.py               orchestration: the iterative loop, report writing
unit_test_generator.py   prompt dispatch, LLM call, test validation, repair
prompt_builder.py        CFG path enumeration, path selection, prompt assembly
analysis/                Branch Reachability Guidance (BRG) and Backward Slicing (BS)
baselines/               SymPrompt and HITS re-implementations
templates.py             JUnit 3/4/5 test-class skeletons
error_message_parser.py  compiler/runtime error extraction for the repair prompt
yaml_parser_utils.py     tolerant YAML parsing of LLM responses
report_generator.py      HTML report writer
logger.py, utils.py, command_executor.py, file_access_interface.py
config_loader.py         Dynaconf loader for the prompt templates
config_validation.py     config schema, coercion and cross-field validation (stdlib-only)
provenance.py            run_meta / resolved-config / summary records (stdlib-only)
run_label.py             result-directory naming for a config (stdlib-only, shared)
coverage/                JaCoCo (Java) and coverage.py (Python) adapters
model_invocation/        litellm-based LLM clients
cfg/src/comex/           VENDORED third-party CFG/DFG parser (see below)
prompt_templates/        ALL prompts as .toml files
```

Core orchestration stays at the package root. Analysis implementations live in
`analysis/`; baseline implementations live in `baselines/`. Add new analyses and
baselines to those packages and use their package paths for internal imports.
The four historical modules at the root only re-export the existing public classes
and helpers for compatibility with external callers. Package initializers do not
import implementations, so inspecting these packages does not load LLM or CFG dependencies.
Prompts, configuration and vendored CFG paths are unchanged. See the
[structure guide](docs/project_structure.md) for navigation and compatibility boundaries.

---

## Requirements

| Requirement | Version | Why |
| --- | --- | --- |
| Python | **3.9 – 3.12** (`pyproject.toml`: `>=3.9,<3.13`) | pinned dependencies are kept within the project interpreter range |
| JDK | 8+ | subjects are Java; Java ≤ 8-era sources with modern Maven plugins |
| Maven | 3.6.3+ | `mvn clean package -Dtest=…` is the test/coverage driver |
| **`git` + a C compiler + network access** | any | **at runtime**: the vendored CFG parser git-clones two tree-sitter grammars and recompiles `languages.so` on *every* prompt construction (see [Known issues](#known-issues-and-caveats) #11) |
| LLM API key | e.g. `OPENROUTER_API_KEY`, `OPENAI_API_KEY` | read by `litellm`, not by this code |
| `defects4j` | v2.0.1 checkout | only needed to *regenerate* `defects4j-subjects-notests/` |

### Workstation environment check (2026-11-10)

The current Linux workstation has a usable environment for single-case runs:

| Tool | Verified version / environment |
| --- | --- |
| CogPath Python | isolated venv `.venv/cogpath`, Python 3.11.13 |
| `mvn` | 3.6.3 |
| `java` | IBM Semeru OpenJ9 8.0.472 |
| Docker | 28.1.1 |
| OpenHands Python | 3.12.13 in the separate uv tool environment |

The main CogPath workflow uses `.venv/cogpath`; the separately configured OpenHands
runner retains `panta-env`, and OpenHands itself runs from
its separate Python 3.12 environment. The LiteLLM Proxy and Jev keep their own service
environments. The OpenHands worker uses the pinned
`maven:3.9.9-eclipse-temurin-8` container. These are workstation observations,
not installation guarantees for other machines.

---

## Installation

Use a Python 3.9–3.12 interpreter to create an isolated venv named `cogpath`:

```bash
cd CogPath
python3.11 -m venv --prompt cogpath .venv/cogpath
source .venv/cogpath/bin/activate
python -m pip install --upgrade pip
python -m pip install -c constraints-venv.txt -e .
```

On this server the venv was created with
`/mnt/data1/ljh/miniconda3/envs/panta-env/bin/python` (Python 3.11.13).
It does not inherit that environment's packages. The base interpreter must remain
installed; the old conda environment is retained. No `conda activate` is needed.
From any directory, use
`/mnt/data1/ljh/code/Graduation-Research/CogPath/.venv/cogpath/bin/python`.

Verify the install without invoking a model or building a subject:

```bash
python -m pip check
python -m cogpath.main --help
```

Runtime dependencies are declared in `pyproject.toml`; `pip install -e .` does not
install the development group. `cogpath-env.yml` remains a historical conda snapshot,
not the current installation procedure. `constraints-venv.txt` records the compatible
Google SDK / protobuf stack used for this server migration. Other versions resolve within the declared constraints;
this is not a complete or hash-pinned lockfile.

### API keys

Model settings are organized under aliases in `src/cogpath/model_profiles.ini`.
Credentials can come from an environment variable or the ignored local file
`src/cogpath/model_profiles.local.ini`.

```bash
export OPENROUTER_API_KEY=...     # for model = openrouter/<vendor>/<model>
export OPENAI_API_KEY=...         # for model = gpt-4o-mini, ...
# DeepSeek credentials are held by the LiteLLM Proxy in ops/litellm-proxy/.env.
```

Model-specific settings live in `src/cogpath/model_profiles.ini`, keyed by the
alias used in `config.ini`'s `model` (or `solver_model`). For example:

```ini
[deepseek-v4.1-flash]
model = litellm_proxy/deepseek-v4.1-flash
api_base = http://172.20.0.1:4000
api_key_env = LITELLM_PROXY_API_KEY
```

`model` is the exact LiteLLM model identifier used for API calls; the section header is
the user-facing alias. The ignored `model_profiles.local.ini` can hold the complete
profile, including `api_key`, `model`, and `api_base`; local settings override the shared
profile. `api_base` and `api_key_env` are optional, and a direct `api_key` takes precedence
over `api_key_env`. `litellm_params` is an optional JSON object merged into LiteLLM
completion arguments. Profiles apply to regular, tool-calling, OpenHands, and Aider
requests. The Proxy model group maps to DeepSeek's OpenAI-compatible `openai/` route and
disables thinking because CogPath currently consumes streamed `content` chunks and does
not collect `reasoning_content`.

`AWS_*` credentials are needed for Bedrock models, GCP credentials for Vertex models.
For an OpenAI-compatible endpoint, `COGPATH_LLM_API_BASE` overrides the endpoint
selected by LiteLLM; `COGPATH_LLM_MAX_RETRIES` sets the retry count (default: `5`).
These environment settings override or supplement model profiles and are not
written to run provenance. Keep direct credentials in the ignored local profile, never
in the shareable profile or experiment manifests.

### LiteLLM Proxy and central usage tracking

Model requests from CogPath and the OpenHands/Aider runners pass through LiteLLM Proxy.
PostgreSQL stores each request's token counts and cost; experiment requests also carry
`study`, `variant`, `run_id`, `project`, `class`, `attempt`, and `component` tags. Use
the Proxy Usage page or filter spend logs by `run_id` to compare experiment
configurations. Each run's `run_id` is also sent as LiteLLM's end-user `user`, so the
newer Proxy can aggregate its usage by that ID. Token counts are no longer written to
per-run JSONL files.

The local Proxy setup is in `ops/litellm-proxy/`. Its `.env` contains the upstream
DeepSeek key, Proxy admin/salt keys, and database password, and is ignored by Git. Start
it in a terminal from the repository root:

```bash
./ops/litellm-proxy/start.sh
```

The script starts PostgreSQL locally in Docker and LiteLLM Proxy from a dedicated
`litellm-proxy` conda environment; no
externally hosted database is used. LiteLLM requires persistent database storage for
virtual keys and spend logs, and upgrading LiteLLM does not remove that requirement.
Keep that terminal running while experiments execute. Open the admin UI at
`http://172.20.0.1:4000/ui`. The ignored `src/cogpath/model_profiles.local.ini` stores a
model-scoped virtual key, so experiment clients never receive the Proxy admin key or
DeepSeek provider key. The local database volume persists across restarts. LiteLLM
1.80.8+ supports customer usage attribution, allowing a stable experiment `run_id` to
be sent as the request `user` for direct per-run usage views.

To initialize another machine, copy `ops/litellm-proxy/.env.example` to
`ops/litellm-proxy/.env`, set unique values for the master key, salt key, and PostgreSQL password, set the DeepSeek
key, and keep `DATABASE_URL`'s password in sync. Install the Proxy database dependency
and generate its Prisma client once:

```bash
conda create -n litellm-proxy python=3.11 pip -y
conda run -n litellm-proxy pip install -r ops/litellm-proxy/requirements.txt
PRISMA_SCHEMA="$(conda run -n litellm-proxy python -c 'import litellm; from pathlib import Path; print(Path(litellm.__file__).parent / "proxy/schema.prisma")')"
conda run -n litellm-proxy prisma generate --schema "$PRISMA_SCHEMA"
```

---

## Configuration reference

Everything is driven by `[default]` in **`src/cogpath/config.ini`** — one subject per run.
`main.py` (`config_to_namespace`) maps each key to an `argparse.Namespace` field.

| Key | Type | Meaning |
| --- | --- | --- |
| `project_directory` | path | Root of the Maven subject, e.g. `defects4j-subjects-notests/JacksonXml-5f` |
| `source_code_file` | path | **The only** file the LLM is shown as the focal class |
| `test_code_file` | path | Test file the tool reads/writes (skeleton created if missing/empty) |
| `test_file_output_path` | path | If non-empty, the test file is copied here before the run |
| `code_coverage_report_path` | path | JaCoCo CSV to parse, e.g. `<project>/target/jacoco/jacoco.csv` |
| `test_execution_command` | shell | Run after each generation round; must produce the coverage report |
| `test_dependency_command` | shell | e.g. `mvn dependency:list …`; output is pasted into the prompt as available test deps |
| `test_code_command_dir` | path | cwd for both commands above |
| `included_files` | text | Extra file contents appended to the prompt |
| `junit_version` | 3 / 4 / 5 | Selects the test-class skeleton in `templates.py` |
| `model` | str | Model profile name or `litellm` model id. Existing short aliases (`gpt-4o`, `deepseek-v3`, …) are mapped by `model_invocation/models.py`; profile names are resolved from `model_profiles.ini` |
| `failure_classification_policy` | str | `rules` (default) / `jev`; shared failure category and repair guidance |
| `failure_classification_endpoint` | str | Local Choice service; default `http://127.0.0.1:8008` |
| `failure_classification_model` | str | Default `kev-latest` |
| `failure_classification_timeout_seconds` | int | Positive request timeout; default 30 |
| `solver_model` | str | Optional separate model for Branch Reachability Guidance; falls back to `model` |
| `coverage_type` | `jacoco` \| `pycov` | Which coverage adapter to instantiate |
| `report_filepath` | filename | HTML report name inside the run's result directory |
| `target_coverage` | int % | Line-coverage target τ (paper: 100) |
| `maximum_iterations` | int | `maxIter` (paper: 20) |
| `no_coverage_increase_iterations` | int | Λ: consecutive non-improving iterations before stopping (paper: 3) |
| `enable_fixing` | int | Repair rounds per iteration; `0` disables the repair phase |
| `run_symprompt` | bool | Run the SymPrompt baseline instead of CogPath |
| `run_hits` | bool | Run the HITS baseline instead of CogPath (absent from the shipped `.ini`; treated as false) |
| `prompt_type` | str | `control` → CFG-guided (the CogPath path); `coverage` → coverage-report prompt; anything else → baseline prompt |
| `use_constraints` | bool | **Enable Branch Reachability Guidance** |
| `use_backward_slice` | bool | **Enable Backward Slicing** |
| `slicing_policy` | str | `fixed` (default): original rule; `jev`: ABWS controller |
| `slicing_decision_endpoint` | str | Jev base URL; default `http://127.0.0.1:8008` |
| `slicing_decision_model` | str | Local model alias; default `kev-latest` |
| `slicing_decision_threshold_percent` | int | ABWS probability threshold in 0..100; default 50, uncalibrated |
| `slicing_decision_timeout_seconds` | int | Per-decision timeout; default 30; errors are recorded without silent fallback |
| `fix_type` | str | `MCTS` switches the repair prompt template; empty = plain repair |
| `pick_two_paths` | bool | Select two paths per method (highest missed-line impact + least-visited) instead of one |
| `additional_instructions` | text | Appended to the prompt verbatim |
| `max_slices_per_method` | int | HITS only; caps slices per method (absent → 5) |
| `provenance_file` | path | Optional JSON of run metadata, merged into `run_meta.json` (set by the experiment runner) |
| `dataset_file` | path | Class list the run belongs to; hashed into `run_meta.json` |

### Configuration validation

Configuration is coerced and validated **before** any LLM call or Maven build, by
`src/cogpath/config_validation.py`. Every problem is reported at once and the run is
refused with exit code 2, rather than surfacing as a crash or — worse — a silently
different experiment.

```bash
python -m cogpath.main --print-config     # validate, print the resolved config as JSON, exit
python -m cogpath.main --no-warn          # suppress warnings
```

What is enforced:

| Check | Why |
| --- | --- |
| The ablation factors (`use_constraints`, `use_backward_slice`, `fix_type`) must be **stated explicitly** in CogPath mode | a missing factor used to be inherited silently from the previous run — the root cause of the ablation defects |
| `use_constraints=true` requires `pick_two_paths=true` | the constraint solver is only called for the *second* candidate path, so otherwise no constraints are ever generated and the run silently degrades to `w/o BRG` |
| `coverage_type` must be `jacoco` | `PycovCoverage.parse_coverage_report()` is a no-op and the CFG backend has no Python map |
| `run_symprompt` / `run_hits` are mutually exclusive | dispatch is `if/elif` |
| Unknown option names are rejected | a typo such as `use_constraint` previously did nothing |

Warnings (not errors) cover things that run but may not mean what you expect, such as a
non-empty `included_files` (iterated character-by-character) or an empty `solver_model`
(which then follows `model`).

> `solver_model` is intentionally left empty when unspecified rather than resolved to
> `model` in the config: it is part of the result directory name, so resolving it early
> would silently rename every run. Consumers fall back with `solver_model or model`.

---

## Running CogPath

```bash
cd CogPath                                   # must be the repo root: relative paths in config.ini
export OPENROUTER_API_KEY=...

python -m cogpath.main                       # uses src/cogpath/config.ini
python -m cogpath.main -c /path/to/other.ini # explicit config
```

The console script installed by the editable install is equivalent: `cogpath`.

Dispatch (`main.py`):

```
run_symprompt → Cogpath.run_symprompt()
run_hits      → Cogpath.run_hits()
otherwise     → Cogpath.run()        # the CogPath loop
```

### What `Cogpath.run()` does

1. `initial_test_suite_analysis_AST()` — locate the insertion points and skeleton.
2. Loop while `line_coverage < target_coverage` **and** `iterations < maximum_iterations`
   **and** `no_coverage_increase < no_coverage_increase_iterations`:
   - iteration 0 → `generate_init_tests()` (baseline prompt);
   - later iterations → `generate_tests()` (CFG-guided prompt, with Branch Reachability Guidance if
     `use_constraints`);
   - if `use_backward_slice`, the slicing controller chooses whether to call
     `generate_tests_by_slice()`: `fixed` keeps `no_coverage_increase >= 0.6 × Λ`,
     while `jev` uses the local decision probability (ABWS);
   - validate every candidate individually (`validate_test`), then
     `fix_failed_tests()` for up to `enable_fixing` rounds;
   - `run_coverage()` — re-run the test command and re-parse JaCoCo.
3. Write the HTML report, `<report>_path_history.json`, and a saved final Java test
   class with a `<report>_generated_tests.json` manifest into the configured result
   directory (the experiment runner assigns a per-attempt artifact directory), then
   restore the test file state. Saving the suite does not run mutation testing.

### Running a single subject quickly

For an ad-hoc single subject, pass a separate config file to `python -m cogpath.main`.
For reproducible multi-class experiments, use the manifest-driven runner below; it
does not edit `src/cogpath/config.ini`.

---

## Experiments

The ABWS study uses a revised **18-project/134-class** dataset: four historical
classes fail repeated CFG path checks and eight new classes pass class-specific
Maven smokes. See [selection rules and evidence](evaluation/data/README_ABWS.md).
The historical 14-project/130-class list and paper results remain unchanged.

Four additional release-pinned projects have an isolated JDK 17/Maven 3.9 adapter,
with JUnit 4/5 and module-specific JaCoCo support. Each passed a one-test adapter
smoke; generated-test performance remains unmeasured. See
[candidate project setup](evaluation/candidate_projects/README.md) for commands,
the eleven-task pilot, verification evidence, and OpenHands preparation.

> **For any ablation or model sweep, use the manifest-driven runner — not hand-edited
> `config.ini`.** Full documentation:
> [`evaluation/experiments/README.md`](evaluation/experiments/README.md).

Start LiteLLM Proxy in a terminal and leave it running:

```bash
cd /mnt/data1/ljh/code/Graduation-Research/CogPath
./ops/litellm-proxy/start.sh
```

In another terminal, run or inspect the experiment:

```bash
cd /mnt/data1/ljh/code/Graduation-Research/CogPath/evaluation
source ../.venv/cogpath/bin/activate

# Inspect the resolved 130-class RQ1 configuration first.
python experiment.py resolve \
    --study experiments/studies/rq1_main.yaml \
    --variant cogpath \
    --model deepseek-v4.1-flash

# Optional: exercise the setup on one class before starting the full run.
python experiment.py run \
    --study experiments/studies/rq1_main.yaml \
    --variant cogpath \
    --model deepseek-v4.1-flash \
    --limit 1

# Start the full RQ1 run (130 classes).
python experiment.py run \
    --study experiments/studies/rq1_main.yaml \
    --variant cogpath \
    --model deepseek-v4.1-flash
```

The `deepseek-v4.1-flash` alias is defined in
[`src/cogpath/model_profiles.ini`](src/cogpath/model_profiles.ini); its API key is read
and routes through the local Proxy. Keep credentials out of manifests and tracked files.
The runner prints the run directory, under
`result-files/runs/<study>/<model>/<variant>/rep-001/<run-id>/`. If the command is
interrupted, reuse that exact directory to resume; completed classes are skipped and
unfinished tasks are retried as new attempts:

```bash
RUN_DIR=/absolute/path/printed/by/the/runner
python experiment.py run \
    --study experiments/studies/rq1_main.yaml \
    --variant cogpath \
    --model deepseek-v4.1-flash \
    --resume "$RUN_DIR"
python experiment.py verify --run-dir "$RUN_DIR"
```

LiteLLM records usage centrally in the Proxy PostgreSQL database, tagged with each task
attempt's run and variant identifiers. For other studies, variants, models, dry runs and result collection, see
[`evaluation/experiments/README.md`](evaluation/experiments/README.md) and
[`evaluation/README.md`](evaluation/README.md).

```bash
# Example: inspect or run an ablation instead of RQ1.
cd evaluation

python experiment.py list    --study experiments/studies/rq2_ablation.yaml
python experiment.py resolve --study experiments/studies/rq2_ablation.yaml \
                             --variant w_o_cs_bs --model ollama/qwen3-coder:30b-a3b-q8_0
python experiment.py run     --study experiments/studies/rq2_ablation.yaml \
                             --variant w_o_cs_bs --model ollama/qwen3-coder:30b-a3b-q8_0 --dry-run
python experiment.py run     --study experiments/studies/rq2_ablation.yaml \
                             --variant w_o_cs_bs --model ollama/qwen3-coder:30b-a3b-q8_0
# Resume by passing --resume <run-dir> printed by the run command.
RUN_DIR=/absolute/path/printed/by/the/runner
python experiment.py run     --study experiments/studies/rq2_ablation.yaml \
                             --variant w_o_cs_bs --model ollama/qwen3-coder:30b-a3b-q8_0 \
                             --resume "$RUN_DIR"
python experiment.py verify  --run-dir "$RUN_DIR"
```

Why it exists: ablations used to be produced by editing `config.ini` by hand between
sweeps. The drivers wrote only some keys and merged into the existing file, so unset
keys inherited the previous run's values, and the only record of what ran was the result
directory name. Four verified defects in the published artifacts trace back to that.
The runner replaces it with:

* **declarative manifests** whose variant names match the paper's column names;
* a **factor model** in which `repair` (`fix_type`) is an explicit factor, so it can no
  longer co-vary with BRG/BS by accident;
* **resolution + validation** that is printable (`resolve`) and side-effect-free
  (`--dry-run`);
* **provenance written per run and attempt** — `resolved-config.json`, `run.json`,
  exact per-class configs, logs, tool provenance and run summaries;
* explicit **task state files** used to resume interrupted tasks and verify completion;
* per-request **LiteLLM token usage** in the Proxy database, tagged by experiment and task;
* a **completeness gate** (`verify`) that refuses incomplete runs — this is what would
  have caught the RQ3 Qwen column being built from a 2-of-130 run.

Any litellm model id works without editing a manifest, so new backbones need no code
change:

```bash
python experiment.py run --study experiments/studies/rq3_models.yaml \
    --variant cogpath --model openrouter/anthropic/claude-sonnet-4
```

Note that the manifest's `maximum_iterations` overrides the historical per-class budget.
The legacy drivers set the iteration budget to each class's own cyclomatic complexity;
`base.yaml` sets a uniform 20 to match the protocol the paper states. Pick one
deliberately — the two are not mixed silently.

---

## OpenHands agent prototype

ABWS (Adaptive Backward Slicing) adds the local Jev-backed `ABWSController` to the original
CogPath workflow and an `adaptive_backward_slice` tool to OpenHands via
`--workflow abws`. See [ABWS architecture](docs/abws_architecture.md) for the
implementation, configuration, execution boundaries, and tests. The existing
`baseline` and `cogpath` modes retain their prompt-driven behavior.

The adaptive strategy is named ABWS throughout the implementation and its
documentation. The underlying analysis remains Backward Slicing (BS).
`AdaptiveSlicingController` is retained as an alias of `ABWSController` for
existing clients; configuration keys and tool identifiers keep their existing names.

`evaluation/agent_baselines/openhands_runner.py` provides a one-class OpenHands
workflow alongside the manifest-driven CogPath experiments. It copies the selected
Defects4J subject into an isolated run directory, starts an OpenHands SDK worker in a
Java 8/Maven container, and performs a final Maven/JaCoCo measurement on the copied
workspace. The API credential is provided to the model client and removed from the
environment inherited by the agent's shell commands.

The optional `--evidence-mode observe|gate` adds a versioned Evidence Graph for
test failures, source observations, hypotheses, counterevidence, and test edits.
Both modes use the same constrained SDK tools; `gate` additionally checks repair
and completion obligations. The three-variant study, offline checks, artifacts,
and current correctness limits are documented in [Evidence Graph](docs/evidence_graph.md).
The default is `off`. This extension still repairs generated tests, not production bugs.

The [multi-agent testing and assertion-analysis design](docs/evidence_multi_agent_design.md)
now has an optional [executable prototype](docs/evidence_multi_agent_runtime.md): three
independent SDK conversations, frozen assertion obligations, Java AST mapping, isolated
mutation challenges, and one shared model-call budget. Enable it with
`--agent-architecture multi --evidence-mode gate`; the default remains `single`.
The prototype has operational checks and explicit semantic limits, not measured efficacy claims.

In the default single architecture, the worker uses one CLI agent, or one constrained
SDK agent when Evidence Graph is enabled.
The CogPath workflow is a set of explicit reasoning stages in that agent's task:
identify target branch conditions (Branch Reachability Guidance role), trace relevant state and
setup dependencies (Backward-Slicing role), generate tests, then use Surefire and
JaCoCo feedback to repair and select the next targets. These are workflow stages,
not separate planner/generator/reviewer agents. The current prototype asks the model
to perform branch and dependency reasoning; it does not yet invoke CogPath's CFG or
backward-slicer implementation as OpenHands tools.

```mermaid
flowchart LR
    A[One class and model profile] --> B[Host runner copies isolated subject]
    B --> C[OpenHands SDK agent in Java 8 Maven container]
    C --> D[Branch conditions and relevant state dependencies]
    D --> E[Edit test file and run Maven]
    E --> F[Surefire failures and JaCoCo coverage]
    F -->|repair and retarget| C
    F --> G[Final Maven and JaCoCo verification]
    C --> H[OpenHands events; Proxy stores token usage]
    G --> I[run.json and retained workspace]
```

Run one case with the same model profile used by CogPath:

Start LiteLLM Proxy in one terminal from the CogPath root and leave it running.
In another terminal, run the OpenHands case:

```bash
cd /mnt/data1/ljh/code/Graduation-Research/CogPath
conda activate panta-env
export OPENHANDS_PYTHON="$(dirname "$(readlink -f "$(command -v openhands)")")/python"

conda run -n panta-env python evaluation/agent_baselines/openhands_runner.py \
    --project JacksonXml-5f --class ToXmlGenerator \
    --workflow cogpath --model-profile deepseek-v4.1-flash \
    --max-iterations 24 --timeout-seconds 900
```

Use `--repair-run-dir <initial-run-dir>` to continue in the same copied workspace;
each continuation gets its own `repairs/<timestamp>/` logs and updates the base
`run.json` with its latest metrics. The runner and workflow details are in
[`evaluation/agent_baselines/README.md`](evaluation/agent_baselines/README.md).

### First CogPath-workflow pilot

The `JacksonXml-5f::ToXmlGenerator` pilot produced a final passing suite of 22 tests,
with 38.68% line coverage and 32.87% branch coverage. The agent-generated suite needed
human help to correct compile errors, and OpenHands reached its iteration limit even
though the latest Maven verification passed. Treat this as a debugging pilot, not an
autonomous-success claim or a controlled comparison. Its complete logs and metadata are
under `evaluation/result-files/openhands/JacksonXml-5f/ToXmlGenerator/20261009-cogpath-agent-r2/`.

---

## Prompts

**All prompts are data, not code.** They live in `src/cogpath/prompt_templates/` as TOML
and are loaded by Dynaconf through an explicit allow-list in `config_loader.py`
(`SETTINGS_FILES`).

```
prompt_templates/
├── java_templates/
│   ├── test_generation_prompt_baseline.toml
│   ├── test_generation_prompt_with_code_coverage_report.toml
│   ├── test_generation_prompt_with_existing_test_code_and_control_flow_analysis.toml
│   ├── ..._and_constraint_solver.toml          ← CogPath's main generation prompt
│   ├── constraint_solving_prompt.toml          ← Branch Reachability Guidance
│   ├── backward_slice_test_generation.toml     ← generation from a validated slice
│   ├── failed_test_feedback_prompt.toml        ← repair
│   ├── failed_test_feedback_prompt_with_MCTS.toml
│   ├── analyze_suite_test_insert_line.toml
│   └── test_headers_indentation_prompt.toml
├── slicer_templates/backward_slice.toml        ← the slicing analysis prompt
├── hits_templates/{gen_slice,gen_code,test_repair}.toml
├── python_templates/                           ← Python-target variants
└── language_extensions.toml
```

**Two rules when editing prompts:**

1. Templates are rendered by Jinja2 with `StrictUndefined` — referencing an undefined
   variable does **not** raise, it silently produces an empty prompt (the render is wrapped
   in a `try/except` that returns `{"system": "", "user": ""}`). If output looks empty, that
   is why.
2. A new `.toml` file is invisible until it is added to `SETTINGS_FILES` in
   `config_loader.py`. A listed-but-missing file aborts startup with `FileNotFoundError`.

---

## Outputs

For a run with `prompt_type=control`, `model=openrouter/openai/gpt-5.4-mini`,
`use_constraints=true`, `use_backward_slice=true`, the report label becomes
`control_openrouter/openai/gpt-5.4-mini_constraints_bs` — the model id keeps its `/`, so
results nest:

```
result-files/
└── control_openrouter/openai/gpt-5.4-mini_constraints_bs/
    ├── ToXmlGenerator_control_test_results.html          # per-test status + coverage table
    └── ToXmlGenerator_control_test_results_path_history.json
```

The JSON holds per-iteration line/branch coverage, missed lines/branches, the path-visit
history, and the final plateau state — this is the best source for per-iteration plots.

Logs go to `logs/<prompt_type>_<model>[_constraints][_mcts]/<project>.log`
(`logger.py`), created relative to the repo root. `logs/` is not currently in
`.gitignore`.

### Report label composition

```
<prompt_type>_<model>[_constraints][_mcts][_bs][_<solver_model>]
```
with `mcts` only when `fix_type=MCTS`, and `bs` only when `use_backward_slice`.

---

## Mutation score

Evaluate a saved final test class explicitly, without model calls:

```bash
python evaluation/mutation_score.py run \
  --artifact /path/to/Foo_control_test_results_generated_tests.json \
  --output-dir /path/to/mutation/Foo-run-001 --dry-run
```

Remove `--dry-run` to run baseline Maven tests and PIT in a fresh project copy.
JSON/CSV include `KILLED / total_mutants` (uncovered mutants included), PIT's
separate detected ratio, status counts and errors; unsuccessful measurements
have null scores. Existing Java tests and agent outputs are also supported via
explicit project/source/test paths. See [usage and scoring](docs/mutation_score.md)
for settings, JUnit 5 support, report import and limitations.

## Architecture

Implemented: [shared workflow/agent failure classification](docs/jev_failure_classification.md).
Long-term proposal: [Jev-driven test diagnosis and repair](docs/jev_test_repair_design.md)
(the full two-stage repair design is not implemented).

```
                    ┌──────────────────────────────────────────────┐
                    │ cogpath.py — Cogpath.run()  (the loop)       │
                    └───────┬──────────────────────────────┬───────┘
                            │                              │
              ┌─────────────▼─────────────┐   ┌────────────▼─────────────┐
              │ prompt_builder.py         │   │ unit_test_generator.py   │
              │  • CFG via cfg/src/comex  │   │  • build_prompt dispatch │
              │  • enumerate feasible     │   │  • LLM call              │
              │    paths                  │   │  • validate_test         │
              │  • pick_two_paths /       │   │  • fix_failed_tests      │
              │    pick_path (pathHistory)│   └────────────┬─────────────┘
              │  • render Jinja2 TOML     │                │
              └────────┬──────────────────┘                │
                       │                                   │
      ┌────────────────▼───────────┐         ┌─────────────▼─────────────┐
      │ llm_constraint_solver.py   │         │ coverage/                 │
      │   BRG                      │         │  jacoco_coverage.py       │
      ├────────────────────────────┤         │  jacoco_parser.py         │
      │ llm_backward_slicer.py     │         │  pycov_coverage.py        │
      │   Backward Slicing (BS)    │         └───────────────────────────┘
      └────────────────────────────┘                     │
                       │                                 │
                  model_invocation/llm_invocation.py (litellm, streaming)
                       │
                  command_executor.py → mvn clean package -Dtest=…
```

Key entry points, for orientation:

| Concern | Function |
| --- | --- |
| Iteration loop, termination, reporting | `cogpath.py` → `Cogpath.run` |
| Prompt type dispatch | `unit_test_generator.py:214` → `UnitTestGenerator.build_prompt` |
| CFG-guided prompt + path selection + BRG injection | `prompt_builder.py:444` → `build_prompt_cfa_guided` |
| Path ranking | `prompt_builder.py:189` / `:214` → `pick_two_paths` / `pick_path` |
| Branch Reachability Guidance | `analysis/llm_constraint_solver.py` → `generate_constraints` |
| Backward slice analysis | `analysis/llm_backward_slicer.py` → `slice` |
| Test validation + insertion | `unit_test_generator.py:602` → `validate_test` |
| Failure classification | `failure_classification.py` → `FailureClassifier.classify`; shared with agent validation tool |
| Repair | `unit_test_generator.py:784` → `fix_failed_tests` |
| Coverage | `unit_test_generator.py:114` → `run_coverage` |
| Config validation | `config_validation.py` → `normalise_and_validate` |
| Result directory name | `run_label.py` → `report_label` (verified against all 12 existing directories) |
| Run provenance | `cogpath.py` → `write_provenance`; `provenance.py` |

### Vendored code

`src/cogpath/cfg/src/comex/` is **third-party vendored code** (the CoMEX code-views
package) providing Java/C# parsing, control-flow graphs, and combined CFG/DFG views. It is
not part of CogPath's contribution: treat it as read-only, and do not restructure it. It
carries its own `setup.py`, `setup.cfg`, and READMEs (`cfg/README.md`,
`cfg/README-comex.md`). Check those files for provenance/licence before redistributing.

---

## Evaluation harness

`evaluation/` contains the scripts, the curated dataset, the parsed result CSVs, and the
figure sources. See [`evaluation/README.md`](evaluation/README.md) for the short version.

### Dataset

- `defects4j-subjects-notests/` — 14 Defects4J *fixed versions* with their test suites
  removed (Chart, Mockito, Closure excluded as non-Maven/deprecated).
- `evaluation/data/class_list.csv` — the 130 selected classes and their max cyclomatic
  complexity. **Manually curated input**: no script in the repo writes it; the runners only
  read it.
- `evaluation/data/d4j-fixed-version.csv`, `evaluation/data/subject_statistics.csv`.
- `evaluation/defects4j-codefiles/<subject>-codefiles.json` — 14 per-subject indexes of
  methods-under-test and complexity; this is the source of the paper's 130 / 2,971 numbers.
- Paper totals: 130 classes, 2,971 methods with CC > 10.

To regenerate the subjects you need `defects4j`:

```bash
cd CogPath/evaluation/data          # NOTE: the script reads a bare `d4j-fixed-version.csv`
./../setup_d4j-subjects.sh           # clones defects4j at a pinned commit, checks out each subject
```

> The script's comment says "defects4j tag: v2.0.0" while the paper says v2.0.1. The pinned
> commit is the authority; this discrepancy is unresolved.

### Scripts

| Script | Purpose | Reads / writes |
| --- | --- | --- |
| `utils.py` | Shared helpers (glob source files, fuzzy src↔test pairing, token counting) | imported by `compute_statistics.py` |
| `compute_statistics.py` | Builds per-subject CFG/method/CC statistics | reads `data/d4j-fixed-version.csv`, `../defects4j-subjects-notests/**`; writes `defects4j-codefiles/*.json` and `subject_statistics.csv` in the CWD |
| `count_classes_with_high_complexity.py` | Counts classes passing the CC>10 / non-abstract / CC≤40 filter | reads `defects4j-codefiles/*.json`; **prints only — writes no file** |
| `execute_cogpath.py <prompt> <model> [--resume RUN_DIR]` | Compatibility wrapper for the resumable CogPath runner | reads the RQ1 manifest; writes one `result-files/runs/...` directory per run |
| `execute_classes_with_high_complexity.py` | Same, sequential/older driver | writes `result-files/control_*` |
| `execute_symprompt.py <prompt> <model>` | SymPrompt baseline | writes `result-files/symprompt_*` |
| `execute_hits.py <prompt> <model>` | HITS baseline | writes `result-files/hits_*` (directory **hard-coded**, ignores the `prompt` argument) |
| `execute_classes_pick_one.py` | Legacy single-class driver | points at stale paths (`defects4j-subjects-reduced`, `../src`) — not usable as-is |
| **`collect_results.py`** / **`cogpath_eval/`** | **Current pipeline**: class-level and project-level CSVs from a run directory (stdlib only) | `class-level` / `project-level` / `all` / `runs` subcommands; see [`evaluation/README.md`](evaluation/README.md) |
| `parse_coverage_results.py`, `calculate_project_stats.py` | Deprecated thin delegators to `cogpath_eval` (legacy flags still work) | prints a deprecation note on stderr |
| `result-html-parser.py` | Older per-class parser | writes `coverage_statistics.csv` — but reads **non-existent** dirs (see below) |
| `result-parser-different-models.py` | Older per-model parser | writes `coverage_statistics_models.csv` — non-existent dirs |
| `extract_pass_rate.py` | Per-test PASS/FAIL rates | writes `pass_rate_statistics.csv`; **feeds no paper table** |
| `context_limit.py` | Counts rows whose prompt exceeded 64 k tokens | writes `pass_rate_statistics.csv` (**misnamed**, header-only) |
| `cogpath_results/plot_branch_coverage.py` | Branch-growth figure | **broken** — see [Known issues](#known-issues-and-caveats) #5 |
| `experiment.py` | **Manifest-driven runner**: `list` / `resolve` / `run` / `verify` / `backfill` | writes one resumable `result-files/runs/...` folder per configuration |
| `subject_config.py` | Per-class subject paths (stdlib-only; legacy special cases preserved) | consumed by `experiment.py` |

The pipeline that actually produced the checked-in aggregates is:

```bash
cd CogPath/evaluation
python3 compute_statistics.py java                 # → defects4j-codefiles/*.json
python3 execute_cogpath.py control ollama/qwen3-coder:30b-a3b-q8_0
python3 parse_coverage_results.py \
    --result-dir ../result-files/runs/<study>/<model>/<variant>/rep-001/<run-id> \
    --class-list data/class_list.csv \
    --output cogpath_results/<run>.csv --prompt-type control
python3 calculate_project_stats.py \
    --input cogpath_results/<run>.csv --output cogpath_results/project_<run>.csv
```

> ⚠️ **The scripts do not agree on the working directory.** Most expect `evaluation/`
> (`data/class_list.csv`, `../../result-files/…`), but `count_classes_with_high_complexity.py`,
> `result-parser-different-models.py`, `extract_pass_rate.py`, `context_limit.py`, and
> `setup_d4j-subjects.sh` open **bare filenames** and must run from `evaluation/data/`.
> `result-html-parser.py` uses `../result-files` while `extract_pass_rate.py` uses
> `../../result-files` — only one can be right from a given directory. Expect
> `FileNotFoundError` if you follow the commands in `evaluation/README.md` verbatim.

### Experiment workspaces

`experiment.py` and the `execute_cogpath.py` wrapper write each configured run into
one `result-files/runs/...` directory. Per-class configs, logs, reports and retry
attempts live under `tasks/`; Maven runs in a copy under `workspaces/`. This avoids
mutating the tracked config and source Defects4J subjects. Use `--resume RUN_DIR` to
continue an interrupted run. Other legacy drivers may still mutate shared paths;
inspect those drivers before running them.

### Checked-in vs. generated data

| Path | Nature |
| --- | --- |
| `evaluation/data/class_list.csv`, `d4j-fixed-version.csv`, `subject_statistics.csv`, `debug.txt` | curated inputs (checked in) |
| `evaluation/defects4j-codefiles/*.json` | 14 per-subject MUT/CC indexes (checked in) |
| `evaluation/cogpath_results/**/*.csv` | 22 curated per-class / per-project aggregates (checked in) |
| `evaluation/figures/branch_coverage_comparison.{png,pdf,svg}` | rendered figure (checked in) |
| `evaluation/cogpath_results/plot_branch_coverage.py` | script (checked in, **not portable and not runnable** — #5) |
| `evaluation/coverage_statistics*.csv`, `pass_rate_statistics.csv` | generated outputs (**not tracked**) |
| `result-files/**` | raw run outputs — ~1,729 HTML reports; coverage is broad but **not complete** (e.g. `symprompt_openrouter/qwen` has 37 of 130 classes) |

**`coverage_statistics.xlsx` does not exist** anywhere in either repository, despite
[`evaluation/README.md`](evaluation/README.md) naming it as the source of the tables.

### Raw result directory → paper configuration

The directory suffixes name what was **kept**, while the derived `project_*.csv` names say
what was **removed**. Under `result-files/control_ollama/`:

| Raw directory | Paper configuration |
| --- | --- |
| `…_constraints_bs` | CogPath (full) |
| `…_bs` | **w/o CS** (BRG disabled) |
| `…_constraints` | **w/o BS** |
| `…_mcts` | **w/o CS+BS** (BRG and BS disabled) (the "Base" column) |
| `…_constraints_mcts_deepseek-v3` | the DS-V3.1 run |

---

## Replicating the paper's tables and figures

| Paper artifact | Source of truth |
| --- | --- |
| Table 1 — dataset | `evaluation/defects4j-codefiles/*.json` + `data/class_list.csv` → hand-copied to `../paper/tables/dataset.tex` |
| Table 2 — RQ1 coverage | `evaluation/cogpath_results/cogpath/*.csv` → `../paper/tables/rq1_main.tex` |
| Table 3 — RQ2 ablation | `cogpath_results` `wo_bs` / `wo_cs` / `mcts` runs → `../paper/tables/rq2_ablation.tex` |
| Table 4 — RQ3 models | `cogpath_results` per-model runs → `../paper/tables/rq3_different_llms.tex` |
| Figure 2 — branch growth | `evaluation/figures/branch_coverage_comparison.pdf` → `../paper/figures/` |

### The CSV pipeline

```bash
cd evaluation
python collect_results.py all \
    --label control_ollama/qwen3-coder:30b-a3b-q8_0_constraints_bs \
    --prompt-type control --max-iterations 8 \
    --out-dir cogpath_results/cogpath --name <slug>
python -m cogpath_eval.selftest        # 11 tests, incl. byte-equality golden tests
```

Three semantics change the numbers, so choose them deliberately:

* `--max-iterations` — the checked-in CSVs are **inconsistent**: most used `3`, the
  three newer ones used `8`.
* `--fill {carry-forward,raw}` — `carry-forward` repeats the final value for an
  iteration the run never reached; `raw` leaves the cell empty. The 3-iteration CSVs
  used `raw`.
* `--source {html,json}` — HTML `g_N` rows are **pre-repair**, the `_path_history.json`
  sidecar is **post-repair**; they differ on 76 of 319 comparable points. `html` is
  the default and the only source comparable to published numbers.

`all` also writes `summary_<name>.csv` with both the paper's convention (unweighted
mean of the 14 project averages, 53.14 / 44.41) and the class-weighted mean
(53.18 / 45.71), which differ.

Two checked-in class-level CSVs are **stale** relative to the reports on disk
(`*_wo_bs.csv` differs in the iteration curve; `cogpath_deepseek-v3.1.csv` differs on
7 classes). Details and the full reproducibility table are in
[`evaluation/README.md`](evaluation/README.md).

**There is no automated path from result files to `paper/tables/*.tex`.** No script in the
repo writes a `.tex` file; the numbers were transcribed by hand. If you re-run the
benchmark you must update the LaTeX by hand, and say so explicitly in your commit message.
Averages in the tables are **unweighted means of the 14 per-project averages**, not pooled
per-class means (the two differ: e.g. CogPath pooled is 53.18 / 45.71 vs. the published
53.14 / 44.41).

> **Verified defect inherited from the data.** `../paper/tables/rq2_ablation.tex` gives
> Jsoup (CogPath) as `69.11 / 53.76`; `cogpath_results/cogpath/cogpath_qwen3-coder_30b-a3b_q8_0_constraints_bs_8iter.csv`
> gives `66.43 / 52.55`, matching Tables 2 and 4. The table's own average row
> (`53.14 / 44.41`) is reproduced exactly by `66.43 / 52.55`, not by the printed value.
> Confirm with the author before changing it.

---

## Known issues and caveats

These are verified observations from reading the repository, not speculation. Each is
worth checking before you rely on the behaviour.

1. **Hard-coded remote host.** `model_invocation/llm_invocation.py:52` forces the Ollama
   API base to `http://210.28.134.33:11434` — a specific lab machine. Any `ollama*` model
   will fail unless that host is reachable; there is no configuration knob for it.

2. **Runtime import dependencies are declared.** `ollama` and `javalang` are installed
   by `pip install -e .`; the historical conda snapshot is not kept in sync.

3. ~~**`self.backward_slicer` may not exist, and the failure is silent.**~~ **FIXED.**
   `UnitTestGenerator.__init__` now initialises both optional analysers to `None` before
   conditionally constructing them, so `use_backward_slice = false` no longer raises
   `AttributeError` (which the loop's `try/except` used to swallow, producing a silent run
   at baseline coverage). This was the blocker for the `w/o BS` ablation. The same fix
   applies to the slice phase's token accounting: `_generate_tests_from_slice` returned
   only the tests and dropped the token count, and `cogpath.py` then hard-zeroed
   `gen_token_count` — discarding the cost of *both* the slice phase and the generation
   phase for every iteration that triggered slicing. Slice tokens are now added.
   See [Configuration validation](#configuration-validation) and
   [`evaluation/experiments/README.md`](evaluation/experiments/README.md).

4. **The "w/o BS" ablation is not reachable through the shipped configuration.** The
   evaluation harness hard-codes `'use_backward_slice': 'true'` for every run, and the
   ablation variant is not selected by any CLI flag — the `wo_bs` result directories must
   have been produced another way. Do not assume re-running the documented commands
   regenerates the ablation.

5. **`plot_branch_coverage.py` is not portable.** It has absolute Linux paths baked in:
   `INPUT_CSV = '/mnt/data1/ljh/code/Panta/evaluation/cogpath_results/branch_coverage_4configs_8iter.csv'`
   and `OUTPUT_DIR = '/mnt/data1/ljh/code/Panta/evaluation/figures/'`. Furthermore that
   **input CSV is not in this repository**, so the paper's Figure 2 cannot be regenerated
   as-is from checked-in data. The rendered figure is checked in under `evaluation/figures/`.

6. **`prompt_builder.build_prompt_cfa_guided` swallows render errors.** The Jinja2 render is
   wrapped in `try/except` that returns empty prompts (line 567–569) and logs via the root
   logger. If generation quality suddenly collapses, check the prompt is non-empty.

7. **Irrelevant-response filter.** `generate_test_by_prompt_llm` discards any response
   containing "Congress", "government", "policy", or "politics" (line 568) — a safeguard
   against refusal/canned replies. It can silently drop legitimate tests whose text happens
   to contain one of those words.

8. **`_get_default_template` fallbacks.** Both `llm_constraint_solver.py` and
   `llm_backward_slicer.py` embed default prompt templates used if the TOML key is missing.
   Editing only the TOML, or only the fallback, will produce divergent behaviour depending
   on whether the settings loaded.

9. **`code_coverage_report_path` and paths in `config.ini` are relative to the repo root**,
   and `test_code_command_dir` is used as the `cwd` for both Maven commands. Run
   `python -m cogpath.main` from `CogPath/`, not from inside `src/`.

10. **No test suite.** Despite `pytest`, `pytest-cov`, `pytest-mock`, and `pytest-asyncio`
    being declared as dev dependencies, **no tests are tracked** in the repository. There is
    nothing to run; verification must be manual.

11. **The CFG parser clones from GitHub and compiles C at runtime — on every prompt build.**
    `cfg/src/comex/__init__.py` `get_language_map()` `git init`/`fetch`/`checkout`s the
    `tree-sitter-java` and `tree-sitter-python` grammars into `$TMPDIR/comex` and calls
    `Language.build_library(...)` to rebuild `languages.so`. A **new `PromptBuilder`** is
    constructed per generation round *and* per repair round
    (`unit_test_generator.py:232`, `:525`), so a network connection, `git`, and a C compiler
    are effectively hard runtime requirements. It also pins `tree-sitter` 0.20.x, because
    `Language.build_library` was removed in later releases.

12. **CFG dependencies are runtime dependencies.** `networkx`, `tree-sitter`, `loguru`,
    and `pydot`, plus `PyYAML`, are installed by `pip install -e .`. Keep tree-sitter
    below 0.21 for the vendored CFG API.

13. **Python support is nominal.** `coverage_type = pycov` cannot work:
    `coverage/pycov_coverage.py` `parse_coverage_report()` is literally `pass`, so it returns
    `None` and the unpacking in `unit_test_generator.py:152` fails. `CFGDriver.CFG_map` and
    `ParserDriver.parser_map` contain only `java`/`cs`, so a `.py` source raises `KeyError` in
    `PromptBuilder.__init__`. The `python_templates/` prompts that *are* loaded are never
    selected, because prompt dispatch always requests the Java keys.

15. **The SymPrompt result-shape bug is fixed.** The generator now flattens the template's
    `single_test` list and ignores malformed entries, so individual test dictionaries reach
    `validate_test`. Historical SymPrompt results produced before this fix remain affected.

16. **`included_files` is iterated character by character.** `main.py:30` reads it as a raw
    string, but `UnitTestGenerator.get_included_files` (`:184–212`) loops over it expecting a
    list of paths, so every non-empty value produces one failed open per character (errors
    are only printed). Leave it empty unless you also fix the type handling.

17. **Test-file cleanup restores the input state.** CogPath snapshots configured test paths
    before setup, restores pre-existing files byte-for-byte, and removes only files created
    by that run. The final Java test class is preserved under
    `<report>_generated_tests/`, with a hashed `_generated_tests.json` manifest for
    later mutation evaluation. Historical runs without this artifact require an
    independently saved final suite; HTML snippets are not treated as that suite.

18. **Coverage parsing is strict about freshness.** `Coverage.verify_report_update` requires
    the coverage report's mtime (ms) to be **strictly newer** than the test-command start
    time, otherwise it raises `AssertionError` — which `unit_test_generator.py:173–175`
    catches and re-raises. A cached/incremental Maven build that does not rewrite
    `jacoco.csv` aborts the run. Separately, the JaCoCo HTML path used by `jacoco_parser.py:75`
    is built from the *dotted* package name while JaCoCo lays packages out as directories; a
    missing HTML file raises `FileNotFoundError`, which is **not** in the caught exception
    list at `unit_test_generator.py:173–179`.

19. **`test_file_output_path` may equal `test_code_file`.** `duplicate_test_file` skips the
    copy when both paths resolve to the same absolute path, avoiding `SameFileError`.

20. **Branch Reachability Guidance fire on a narrow path.** `prompt_builder.py:525–532` appends
    constraints only when `pick_two_paths=True`, a solver exists, and the two selected paths
    differ — and only for the *second* (least-visited) path. With `pick_two_paths=false` the
    constraint-solver prompt variant is still used but contains **no** constraints.

21. **Dead code that looks live.** `file_access_interface.py` (`FileAccessInterface`),
    `model_invocation/tool_calling_llm.py` (`ToolCalling*`), `AzureOpenAIInvocation`,
    `FilePreprocessor`, `PromptBuilder.build_prompt_backward` (whose `backward_analysis`
    variable is referenced by no template), `UnitTestGenerator.initial_test_suite_analysis`
    (the LLM variant), and the HITS `test_repair` template are **never invoked** in the
    current flow. Reading them as part of the pipeline will mislead you. Also note
    `java_templates/test_headers_indentation_prompt.toml` is *not* in `SETTINGS_FILES`,
    although a dead path requests it.

22. **Packaging version source.** Dynamic versioning reads the existing plain-text
    `src/cogpath/version.py` (`0.0.1`); it is not an importable Python module.

---

## Citation

```bibtex
@inproceedings{cogpath2026,
  title     = {CogPath: A Constraint-Guided Context-Reduction Framework for LLM-Based Test Generation},
  author    = {Liu, Jianhan and Xu, Tangzhi and Yao, Yuan and Xu, Feng and Ma, Xiaoxing},
  booktitle = {IEEE International Conference on Software Analysis, Evolution and Reengineering (SCAM)},
  year      = {2026}
}
```

Replication package: <https://doi.org/10.5281/zenodo.19249603>

### Project concurrency and checkpoints

The manifest runner accepts `--jobs N` (default `1`). It runs different project
workspaces concurrently while keeping classes in each project serial. Model,
variant, repetition, prompts and iteration budgets are unchanged. Do not run two
runner processes against the same run directory. Parallel execution shares the
model service and local Maven cache.

Create `checkpoint.request` inside the run directory to stop scheduling new
classes; active classes finish and archive their results before exit code `75`.
Remove that file before using the original configuration with `--resume RUN_DIR`
and the chosen `--jobs N`. Completed classes are retained; failed classes receive
a new attempt directory. A checkpoint is not a completed evaluation. An already
running older runner does not acquire this feature until restarted.

Model test responses normalize a single `new_tests` object to a one-item list
and reject non-object candidates before validation or repair. Iteration errors
include their traceback in the run log.

## Optional mutation-guided refinement

Generated Java suites are saved before cleanup at
`tasks/<project>/<class>/attempts/<attempt>/artifacts/<report-stem>_generated_tests/`,
with a sibling JSON manifest recording paths, class names and SHA-256 hashes.
The experiment runner requires a valid test archive before marking a task
complete or skipping it on resume. Archive failures retain the working test.
See [saved-test evaluation](docs/mutation_score.md) for locating existing suites.

After coverage generation, CogPath can use surviving PIT mutants to guide
additional tests with stronger inputs and assertions. A test is retained only
if it passes on the original, kills the target and preserves previous kills.
The stage is disabled by default and has not yet been evaluated on the benchmark.
See [the problem, method and usage](docs/mutation_refinement.md).

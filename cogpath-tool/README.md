# cogpath-tool

An installable command-line tool for generating and validating Java unit tests.
It reuses CogPath's CFG-guided generation, Branch Reachability Guidance (BRG),
Backward Slicing (BS), and repair prompts. New product code, tests, examples, and
packaging live in this `cogpath-tool/` directory; the existing research core stays in
`../CogPath/`.

## Install

Use Python 3.9–3.12 on Linux or macOS, a JDK compatible with your project, and
Maven 3.6.3+ or Gradle 7.6+. Project wrappers take priority over global commands.
The CFG parser also needs Git, a C compiler, and network access on first use.
Gradle and JDK versions must be compatible with one another.

From the archive root:

```bash
python3.11 -m venv .venv
. .venv/bin/activate
pip install ./cogpath-tool
# Or, in an existing uv environment:
uv pip install ./cogpath-tool
```

The distribution is named `cogpath-tool`. Both `cogpath` and `cogpath-tool` invoke
the same CLI. Its wheel bundles the research modules and prompt files, so an
installed tool does not need this archive at runtime. Do not install the old
`CogPath/` distribution into the same environment: both supply the `cogpath`
Python package. No package has been published to PyPI by this change.

## Generate and apply

In a single-module Java project with JUnit 4 or JUnit 5 already configured:

```bash
cogpath init
# Edit .cogpath.toml: set model, and api_base for a custom endpoint.
export OPENAI_API_KEY='your-key'
cogpath doctor
cogpath generate src/main/java/com/example/Calculator.java --dry-run
cogpath generate src/main/java/com/example/Calculator.java
cogpath apply <run-id>
```

Configure the model, endpoint and credential variable as shown in
[LLM API configuration](#llm-api-configuration). The tool does not use the
laboratory model aliases/endpoints in the research core's bundled model profiles.

`--project /path/to/project` is available on every command. Relative source paths
are resolved against that project. `init` refuses to overwrite configuration.
Add `.cogpath/` to your project's `.gitignore`.

`doctor` checks local executables, import availability, and credential presence;
it does not call the model, download grammars, or run builds. `--dry-run` checks
the target and configuration and prints the selected build plan without creating
a workspace, running a build, or calling the model. Build and provider
compatibility are verified when generation actually runs.

Generation copies project files (including uncommitted source changes) into
`.cogpath/runs/<run-id>/workspace`. Build outputs, Git metadata, `.env`, private
key files and previous runs are excluded. V1 rejects symlinks. The tool runs the
existing test suite before generation; an existing failure stops the run. A
temporary empty bootstrap test enables initial coverage even in projects with no
existing tests. It is removed before final validation and never exported.

Maven coverage uses a workspace-only profile; Gradle coverage uses an external
init script. Each candidate is tested with the whole existing suite. Reports are
cleared before a coverage build, and successful builds must prove the generated
class actually executed. Missing target coverage is an error, not zero coverage.

Run artifacts include:

- `summary.json` and `report.html`: status, reason, coverage, calls and tokens.
- `events.jsonl`: stage and tool events, without prompts or credentials.
- `logs/`: build diagnostics and research-engine logs.
- `artifacts/`: the independent `<ClassName>CogPathTest.java`, after validation.
- `artifacts.json`: destination and input/artifact hashes used by `apply`.

`apply` accepts only completed, validated runs. It rejects changed source/build
inputs, changed artifacts, and conflicting destination files. Reapplying the
same artifact succeeds without rewriting it. Generation does not modify the
original project's sources, tests or build configuration.

## LLM API configuration

Run `cogpath init` once in the Java project, then edit the generated
`.cogpath.toml`. The examples below show the API-related fields; keep the other
generated settings as needed. Generation, BRG, BS and repair share this model
configuration and the same `max_calls` budget.

### API service or OpenAI-compatible gateway

For a service exposing an OpenAI-compatible chat-completions API, use:

```toml
# .cogpath.toml, in the Java project root
model = "openai/my-model"
api_base = "https://llm.example.com/v1"
api_key_env = "COGPATH_API_KEY"
```

Replace `my-model` with the exact model ID accepted by your service, and replace
the example URL with its API base URL. The `openai/` prefix selects LiteLLM's
OpenAI-compatible transport; it does not require the endpoint to be hosted by
OpenAI. Include `/v1` when it is part of your service's base URL. Do not append
`/chat/completions` to `api_base`.

Export the actual key in the same shell used to run the tool:

```bash
export COGPATH_API_KEY='replace-with-your-api-key'
cogpath doctor
cogpath generate src/main/java/com/example/Calculator.java --dry-run
cogpath generate src/main/java/com/example/Calculator.java
```

`api_key_env` contains the **environment variable name**, not the key itself.
For example, `api_key_env = "COGPATH_API_KEY"` makes the tool read
`os.environ["COGPATH_API_KEY"]`. Alternatively, use
`api_key_env = "OPENAI_API_KEY"` (the default) and export that variable instead.
The CLI requires the selected variable to be set before generation. A `.env`
file alone does not replace this explicit environment setup.

Do not add an `api_key` field to `.cogpath.toml`: it is not a supported option.
The tool does not persist the resolved key in run metadata.

### Local OpenAI-compatible service without authentication

If a local service exposes the same API without requiring a key:

```toml
model = "openai/my-local-model"
api_base = "http://127.0.0.1:8000/v1"
api_key_env = ""
```

Replace the port and model ID with the values configured on your local server.
An empty `api_key_env` disables the tool's credential-variable requirement. For
this OpenAI-compatible route, the client sends the placeholder `not-required`
because the underlying SDK requires a nonempty key value. If the service requires
authentication, use a real key through an environment variable instead.

### Override API settings for one invocation

```bash
export COGPATH_API_KEY='replace-with-your-api-key'
cogpath generate src/main/java/com/example/Calculator.java \
  --model openai/my-model \
  --api-base https://llm.example.com/v1 \
  --api-key-env COGPATH_API_KEY \
  --max-calls 30
```

CLI arguments override `.cogpath.toml`. Without `api_base`, LiteLLM selects the
default endpoint for the model's provider. Provider-specific routes may require
additional provider dependencies and credentials; the examples above use the
bundled OpenAI-compatible transport.

`doctor` checks configuration and credential presence without contacting the API.
`--dry-run` also makes no model request. Actual authentication, model availability
and endpoint compatibility are checked when generation makes its first request.

## Configuration and limits

CLI options override `.cogpath.toml`, which overrides defaults. Unknown options
and invalid budgets are rejected. JUnit detection can be overridden using
`--junit-version 4` or `5` when dependencies are inherited or use Gradle aliases;
the project must already supply the corresponding runtime engine.

| Setting / CLI option | Default |
| --- | --- |
| `model` / `--model` | Required |
| `api_base` / `--api-base` | Provider default |
| `api_key_env` / `--api-key-env` | `OPENAI_API_KEY` |
| `maximum_iterations` / `--maximum-iterations` | 8 |
| `stagnation_limit` / `--stagnation-limit` | 3 |
| `max_calls` / `--max-calls` | 100, shared across generation, BRG, BS, repair and retries |
| `timeout` / `--timeout` | 300 seconds per build/model request |
| `target_coverage` / `--target-coverage` | 100% line coverage |
| `mode` / `--mode` | `workflow` |

Transient model failures retry at most three times, consuming the shared request
budget each time. Token totals record reported usage; an unavailable provider
usage record is marked in events. The workflow enables BRG and BS, repairs failed
tests with at most two attempts, and stops at its target or stagnation/iteration
limit. It does not promise a particular coverage improvement or assertion quality.
Mutation refinement is not enabled in this product workflow.

Exit codes: `0` completed; `1` execution failure; `2` invalid configuration or
environment; `3` no accepted tests/already-covered target; `4` model budget
exhausted; `130` cancelled. Interrupted and failed runs retain diagnostics but
cannot be applied. Resuming interrupted generation is not implemented in v1.

V1 supports one Java source file in a standard `src/main/java` layout, a standard
`src/test/java` test layout, Maven, and Gradle Groovy/Kotlin build scripts with the
Java plugin. Multi-module/composite builds, custom source sets, Android,
method-level selection, batch generation, IDE plugins and Docker are outside v1.
Existing research commands remain available through `cogpath --config FILE` and
`python -m cogpath.main`; their original behavior and configuration are retained.

## Workflow and agent extension

`RunRequest`, `RunContext`, `RunResult`, and the `Runner` protocol define the
execution boundary. `WorkflowRunner` schedules operations from `ToolRuntime`.
The tool catalog publishes names, descriptions and JSON-compatible parameter
schemas; `invoke()` returns a structured `ToolResponse` with data or an error.
Tools cover source search, CFG, BRG, BS, generation, candidate validation, repair,
execution, coverage, final validation and export. Builds, workspace paths and
model budgets remain controlled by the common runtime.

`generate_tests` defaults to CFG/BRG (`prompt_type="control"`). An agent may instead
choose `baseline` or `coverage` and pass separately obtained BRG/BS results through
`instructions`. It can also submit its own candidates to `validate_test`.

A future `AgentRunner` can inspect the catalog and choose operations itself,
then return the same `RunResult`. It does not need a separate build/coverage
pipeline. `--mode agent` currently fails explicitly; no autonomous agent or MCP
server is claimed as implemented. Tests exercise tool calls outside workflow
order with an unpaid simulated scheduler.

## Development and packaging

```bash
pip install './cogpath-tool[test]'
cd cogpath-tool
python -m pytest -q -m 'not integration'
python -m pytest -q -m integration
uv build --out-dir dist
```

Integration tests use small projects from `examples/`, real Java builds and a
scripted model. They make no paid API calls. Maven/Gradle integration cases skip
when the required executable is absent. Run them explicitly before a release;
a skipped adapter is not evidence of build compatibility.

The build backend bundles the current research core into the wheel and a private
`_core/` snapshot in the sdist. It excludes the bare research `version.py`, local
model profiles, evaluation data and generated artifacts. Packaging does not
change the research source tree. Core behavior changes and manuscript results
remain governed by the archive's existing working rules.

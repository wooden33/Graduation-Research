# OpenHands agent smoke runner

`openhands_runner.py` runs one class at a time. It uses the project's
evaluation/data/class_list.csv and defects4j-codefiles/ mapping, copies the
selected Maven subject into a unique run directory, and never gives the agent
the original subject tree.

## Agent architecture

The optional [multi-agent prototype](../../docs/evidence_multi_agent_runtime.md) uses
`--agent-architecture multi --evidence-mode gate`. Three independent SDK conversations
analyze intent/assertions, implement tests and propose isolated mutation challenges.
A code controller owns validation, version checks and one global LLM-call budget.
Install `requirements-multi-agent.txt` in the separate Python 3.12+ SDK environment.
The `evidence_multi_agent.json` study is a pilot; its variants have different completion
obligations and do not replace the planned controlled ablations.

The optional [Evidence Graph experiment](../../docs/evidence_graph.md) is enabled
with `--evidence-mode observe|gate`. Its manifest-backed entrypoint is
`evidence_study.py --variant baseline|observe|gate --project ... --class ...`.
Use `--resolve-only` to inspect study factors or `--prepare-only` to copy one
subject without calling a model. Observe and gate use the same constrained source
reading, test editing, and fixed validation tools; gate enforces repair/finish
obligations. The default `off` retains the original CLI agent.

For the current component diagram, execution flow, isolation boundaries, artifact
layout, and CogPath integration limits, see
[ABWS architecture](../../docs/abws_architecture.md). The earlier
[OpenHands architecture snapshot](../../docs/openhands_agent_architecture.md)
documents the original baseline/cogpath adapter.

`--workflow abws` registers `adaptive_backward_slice`: the tool reads measured
JaCoCo/Surefire state, asks the local Jev-compatible Kev service whether slicing
is useful, and invokes the original CogPath `LLMBackwardSlicer` only when approved.
It returns analysis for the main agent to use in tests. This mode uses Linux
Docker host networking to reach the loopback-only service and mounts CogPath's
source read-only. Decisions and slice usage are recorded separately from the
main agent's usage. Agent tool scheduling remains prompt-driven.

The adapter separates run orchestration from test-generation decisions:

| Component | Responsibility |
| --- | --- |
| Host runner | Resolve the model profile, locate the focal source/test paths, copy the subject, construct the task, launch OpenHands, and perform final Maven/JaCoCo measurement. |
| OpenHands SDK worker | Create one OpenHands conversation with the default CLI agent and persist its events; LiteLLM Proxy stores token usage centrally. |
| Agent tools | Use terminal, file editor, and task tracking tools inside the copied workspace. |
| Maven container | Compile and execute tests with Java 8; produce Surefire and JaCoCo artifacts in that same workspace. |

The `baseline` workflow asks the agent to generate and refine tests for coverage.
The `cogpath` workflow organizes one agent's work into target-condition reasoning,
backward dependency tracing, test generation, and execution-feedback repair. The
Branch Reachability Guidance and Backward-Slicing names describe these stages' purposes; they
are not separate OpenHands agents. The current prompt prototype does not invoke
CogPath's CFG enumerator, path selector, or backward-slicer implementation.
Connecting those analyses as callable tools is a later architecture step.

The worker sees only the run's copied project and run artifacts. Its shell receives
neither the host Maven cache nor the API key; the SDK retains the key for model
requests. The host-side final Maven command is the authoritative pass/fail and
coverage check, regardless of the agent's completion message.

## Prepare and run

OpenHands CLI 1.x requires Python 3.12+. Install it outside CogPath's
panta-env (the adapter itself runs with the project's Python):

~~~bash
uv tool install openhands --python 3.12
export OPENHANDS_PYTHON="$(dirname "$(readlink -f "$(command -v openhands)")")/python"
~~~

Start LiteLLM Proxy in a separate terminal from the CogPath root with
`./ops/litellm-proxy/start.sh`, then run the case below. If that path differs on your machine, pass --openhands-python directly.
Set the environment variable named by `api_key_env`, or add `api_key` for the alias in
the ignored `src/cogpath/model_profiles.local.ini` file.

The runner supports two task workflows, described above. `--workflow baseline`
is the default; select `--workflow cogpath` to run the CogPath-inspired stages.

Preview the resolved one-class workspace without contacting the model:

~~~bash
cd CogPath
conda run -n panta-env python evaluation/agent_baselines/openhands_runner.py \
  --project JacksonXml-5f --class ToXmlGenerator --prepare-only \
  --run-dir /tmp/cogpath-openhands-prepare
~~~

Run one actual case:

~~~bash
conda run -n panta-env python evaluation/agent_baselines/openhands_runner.py \
  --project JacksonXml-5f --class ToXmlGenerator \
  --workflow cogpath \
  --model-profile deepseek-v4.1-flash \
  --max-iterations 12 --timeout-seconds 900
~~~

The generated `task.md` and `run.json` record the selected workflow. The final
Maven/JaCoCo measurement remains independent of the agent's own completion
claim.

Continue a failed run while preserving its workspace and original logs:

~~~bash
conda run -n panta-env python evaluation/agent_baselines/openhands_runner.py \
  --project JacksonXml-5f --class ToXmlGenerator \
  --model-profile deepseek-v4.1-flash \
  --repair-run-dir evaluation/result-files/openhands/JacksonXml-5f/ToXmlGenerator/<initial-run-id> \
  --max-iterations 12 --timeout-seconds 600
~~~

The continuation gets the prior Surefire failure counts and can inspect the
full XML reports. It writes a separate run under repairs/ and updates the
initial run.json with the latest metrics and both run paths.

The default run directory is
evaluation/result-files/openhands/<project>/<class>/<UTC timestamp>/. It
contains the copied workspace/, task, OpenHands JSONL events, worker logs,
final Maven log, and run.json with final JaCoCo and Surefire metrics.

## Aider one-case run

Aider is installed outside `panta-env`; the runner invokes it inside the same
isolated Maven/Java 8 container used by OpenHands. Aider reads the focal source
and can edit only the generated test file. The model profile's LiteLLM
`extra_body` is passed through Aider's model settings file, and the generated
Maven command removes the API key from the test process environment. Start LiteLLM
Proxy in a separate terminal from the CogPath root before running Aider.

~~~bash
uv tool install aider-chat==0.86.2 --python 3.12
cd CogPath
conda run -n panta-env python evaluation/agent_baselines/aider_runner.py \
  --project JacksonXml-5f --class ToXmlGenerator \
  --model-profile deepseek-v4.1-flash \
  --aider-executable "$(command -v aider)" --timeout-seconds 900
~~~

Continue a failed Aider run from its copied workspace:

~~~bash
conda run -n panta-env python evaluation/agent_baselines/aider_runner.py \
  --project JacksonXml-5f --class ToXmlGenerator \
  --model-profile deepseek-v4.1-flash \
  --aider-executable "$(command -v aider)" \
  --repair-run-dir evaluation/result-files/aider/JacksonXml-5f/ToXmlGenerator/<run-id>
~~~

The adapter writes Aider's JSONL usage events and a model metadata file.
DeepSeek documents a 1,048,576-token context and a 393,216-token maximum
output; this smoke runner caps Aider responses at 8,192 tokens and chat history
at 32,768 tokens. The metadata schema follows [Aider's advanced model
settings](https://aider.chat/docs/config/adv-model-settings.html), and the
limits follow [DeepSeek's API model list](https://api-docs.deepseek.com/api/list-models/).

## Isolation and measurement

The OpenHands SDK worker runs inside maven:3.9.9-eclipse-temurin-8. Only the
copied subject, that run's logs/config, and the read-only OpenHands Python
environment are mounted. The model key is removed from the worker environment
before it starts agent shell tools. Maven dependencies are downloaded into the
throwaway workspace; the host Maven cache is not mounted into the agent.

The runner's final verification is mvn clean package -Dtest=<Class>Test in
the copied project. It extracts the focal class's line/branch coverage from
target/jacoco/jacoco.csv, and test counts from Surefire XML. Agent completion,
Maven success, generated tests, coverage, and tokens are separate outcomes;
the adapter does not interpret a clean agent exit as a successful test run.

This is an end-to-end agent baseline: OpenHands can inspect the complete copied
project, use shell/file tools, and iterate on tests. It is not a prompt-only
comparison with CogPath. The adapter intentionally has no dataset loop; create
an explicit manifest/runner extension only after the one-case protocol and
resource budget have been reviewed.

## First smoke-run record

The first DeepSeek V4.1 Flash run used `JacksonXml-5f::ToXmlGenerator`. OpenHands
created 94 tests, but the initial Maven run reported 4 failures and 26 errors.
After six repair continuations, the suite contained 83 passing tests and the
final JaCoCo report showed 76.92% line coverage and 85.65% branch coverage.
The initial failed run and all repair logs are retained under
`evaluation/result-files/openhands/JacksonXml-5f/ToXmlGenerator/`. Across the
initial run and repairs, recorded prompt usage was about 2.74 million tokens;
LiteLLM did not provide a cost estimate for this model ID. Treat the coverage
as a repaired-run result, not a one-shot result, and report the initial test
validity and repair usage alongside it. The failure reports included
unsupported generator operations and XML writes outside a root element.

## One-case comparison across three methods

All runs target `JacksonXml-5f::ToXmlGenerator` with the
`deepseek-v4.1-flash` profile and isolated subject copies. CogPath used four
iterations, one repair round per iteration, Branch Reachability Guidance, and Backward
Slicing. Its run summary is in
`result-files/control_deepseek-v4.1-flash_constraints_bs_deepseek-v4.1-flash/`.
Aider 0.86.2 ran one generation session and two repair continuations; its final
summary is in `evaluation/result-files/aider/JacksonXml-5f/ToXmlGenerator/`.

| Result | OpenHands | Aider | CogPath |
| --- | ---: | ---: | ---: |
| Final line coverage | 76.92% | 48.93% | 14.74% |
| Final branch coverage | 85.65% | 43.98% | 10.19% |
| Passing tests in final measurement | 83 | 21 | 12 of 60 validation attempts |
| Failures before final pass | 4 failures + 26 errors | 5 errors, then 1 error | 48 total (45 test failures, 3 compilation failures) |
| Runner-reported tokens | 2,799,976 | 873,975 | 217,557 |
| Repair budget | 6 continuation runs | 2 continuation runs | 1 repair round per CogPath iteration |

This is a debugging pilot, not a controlled performance result. OpenHands had
Aider's final passing suite contains 21 tests after two repair continuations.
Its initial agent session used 717,751 prompt tokens; two repair sessions used
about 75k tokens each. The first session did not yet have the chat-history cap
now supported by the runner, so treat its token total as an upper-bound pilot
measurement. Two earlier adapter-debug runs are retained separately and are
excluded from this selected-run total.

The test counts describe different things: OpenHands and Aider report their
passing final suites after repair, while CogPath's summary aggregates generated
test validations across iterations. OpenHands had six continuation runs, Aider
had two, and CogPath stopped after four iterations. Token counts are the
runners' reported prompt-plus-completion totals; cache-read tokens are a subset
of OpenHands prompt tokens and are not added twice. This pilot suggests that
agentic generation can reach higher coverage on this class, with more model
usage and repair, but it is not a controlled performance conclusion. A fair
comparison needs an agreed budget/repair policy, repeated runs, and matched
reporting of valid tests, wall time, tokens, and coverage.

## CogPath-workflow pilot

On 2026-10-09, `openhands_runner.py --workflow cogpath` was tried on the same
`JacksonXml-5f::ToXmlGenerator` case. The agent first generated 72 tests; the
first Maven run exposed test-compilation mistakes, which were corrected in the
isolated generated test file before continuing. Its first executable suite had
50 errors. OpenHands then used the Surefire failure list to remove invalid
methods while preserving the passing ones. The latest Maven run passed all 22
remaining tests and JaCoCo measured 38.68% line coverage and 32.87% branch
coverage.

This verifies that the prompt workflow and result capture can run end to end,
with human help on the initial compile errors. The OpenHands conversations hit
their iteration limits (`agent_exit_code=1`), even though the latest Maven
verification passed (`latest_repair_maven_exit_code=0`). Treat this as a
debugging pilot, not an autonomous-success claim or a controlled comparison.
The complete event logs, workspaces, and run metadata are under
`evaluation/result-files/openhands/JacksonXml-5f/ToXmlGenerator/20261009-cogpath-agent-r2/`.

## Shared failure classification

The worker now registers `validate_and_classify_tests`, which runs the fixed focal
Maven command and returns shared workflow/agent failure categories plus repair
guidance. Use `--failure-classification-policy jev` to enable local Choice inference
(default: rules). Repair continuations inherit this configuration. Final host
validation also records classification. See [architecture and checks](../../docs/jev_failure_classification.md).
Tool scheduling is prompt-driven; actual call counts are the adherence evidence.

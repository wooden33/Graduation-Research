# ABWS dataset revision

`class_list.csv` remains the historical CogPath dataset used to trace the paper.
`abws_class_list.csv` is the revised work list selected for ABWS. The `fixed` and
`abws` variants in `experiments/studies/abws.yaml` both use this revised list.
Other studies keep their existing datasets; the candidate pilot remains separate.

## Current revision (2026-10-19)

130 historical classes − 4 exclusions + 8 additions = **134 classes in 18 projects**.

| Excluded project | Class | Internal path timeouts per attempt |
| --- | --- | --- |
| JacksonCore-26f | JsonStringEncoder | 2 / 2 |
| JacksonCore-26f | ReaderBasedJsonParser | 3 / 3 |
| JacksonCore-26f | UTF8JsonGenerator | 1 / 1 |
| Jsoup-93f | CharacterReader | 2 / 2 |

Each timeout leaves an affected method without paths. All four processes still
return exit code zero: checking process success or graph construction alone
would miss this failure.

| Added project | Classes |
| --- | --- |
| commons-configuration-2.15.1 | CombinedConfiguration |
| json-schema-validator-2.0.4 | AnyOfValidator, UnevaluatedPropertiesValidator |
| java-diff-utils-4.17 | Patch, MyersDiff |
| snakeyaml-2.7 | Composer, ScannerImpl, ParserImpl |

`ConfigurationInterpolator`, `InMemoryNodeModel` and `RefValidator` pass the CFG
gate but remain deferred lower-complexity candidates. They were not excluded
for instability.

## Selection rule

Selection does not use model outputs, coverage improvements, or ABWS decisions.

1. Run the actual `CombinedDriver` used by prompt construction twice per class,
   each in a fresh process with a 45-second deadline. Require a nonempty graph
   and analysed methods, no exception, and no internal path-analysis timeout.
   The existing analyser's internal per-method timeout is five seconds.
2. Quarantine historical tasks that fail either attempt. This includes deterministic
   incompatibilities and timeouts; it does **not** prove that a class has flaky tests.
3. Add new tasks with maximum JaCoCo method complexity above ten, plus
   `CombinedConfiguration` (a lower-complexity project control) and `Patch`
   (a boundary-complexity control). Require both CFG checks and a class-specific
   handwritten Maven/Surefire/JaCoCo smoke. Other candidates remain in the pilot.

The deadline is an explicit operational selection parameter, not a property of
the source. Changing it can change the work list. Check the exclusions before
generalising results to large or difficult control-flow graphs. Empty method
paths are recorded separately; absence alone is not used to exclude a class.

## Evidence and reproduction

- `abws_cfg_audit.json`: all 130 historical tasks, source hashes and both attempts.
- `abws_candidate_cfg_audit.json`: all eleven new candidate tasks.
- `abws_class_smokes.json`: class-specific handwritten smoke results for additions.
- `abws_dataset_changes.csv`: every retain/exclude/add/defer decision and its reason.
- `abws_dataset_summary.json`: counts and final CSV hash.

From `CogPath/`, using a Python environment with CogPath's CFG dependencies:

```bash
python evaluation/candidate_projects/audit_dataset.py \
  --output evaluation/data/abws_cfg_audit.json
python evaluation/candidate_projects/audit_dataset.py \
  --dataset evaluation/candidate_projects/pilot.csv \
  --output evaluation/data/abws_candidate_cfg_audit.json
python evaluation/candidate_projects/curate_dataset.py
python evaluation/experiment.py run \
  --study evaluation/experiments/studies/abws.yaml \
  --variant fixed --model deepseek-v4.1-flash --dry-run
```

Class smoke commands use `candidate_projects/adapter.py smoke --project ID
--class CLASS --run-dir NEW_DIRECTORY`; see the candidate adapter README for
JDK/Maven prerequisites. Original subjects remain read-only.

## Limits

This revision certifies a narrow CFG compatibility gate. It does not certify
repeated end-to-end stability for retained historical classes, and does not
re-run their Maven builds. Handwritten smokes of additions are not model
evaluation results. No paid model evaluations or full upstream suites are run
as part of this selection.

The historical complexity column uses the old CFG metric; new rows use maximum
per-method JaCoCo `COMPLEXITY` (covered + missed). These values must not be pooled
as a common complexity distribution. The ABWS manifest inherits a fixed twenty
generation iterations and three repairs for every task and both variants;
neither budget is inferred from the CSV complexity column. A future uniformly
computed complexity metric can support a stricter complexity-based benchmark.

The new list requires new results. Do not mix historical coverage tables with
results from this revised dataset or rewrite the manuscript's original numbers.

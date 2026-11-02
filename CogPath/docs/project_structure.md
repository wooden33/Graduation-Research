# Project structure

The implementation and manuscript are subtrees of one research archive. Run tool
commands from `CogPath/`; run experiment commands from `CogPath/evaluation/`.

| Responsibility | Location | Start here |
| --- | --- | --- |
| CLI and iteration loop | `src/cogpath/` | `main.py`, `cogpath.py` |
| Generation and repair | `src/cogpath/` | `unit_test_generator.py`, `prompt_builder.py` |
| BRG and BS | `src/cogpath/analysis/` | `llm_constraint_solver.py`, `llm_backward_slicer.py` |
| Baseline implementations | `src/cogpath/baselines/` | `symprompt.py`, `hits.py` |
| LLM providers and profiles | `src/cogpath/model_invocation/` | `llm_invocation.py` |
| Coverage | `src/cogpath/coverage/` | `jacoco_coverage.py` |
| Research prompts | `src/cogpath/prompt_templates/` | explicit allow-list in `config_loader.py` |
| Third-party CFG parser | `src/cogpath/cfg/src/comex/` | vendored; keep unchanged |
| Experiment execution | `evaluation/` | `experiment.py`, `experiments/README.md` |
| Result extraction | `evaluation/cogpath_eval/` | `evaluation/collect_results.py` |
| Published result inputs | `evaluation/cogpath_results/` | curated CSVs; retain paths for traceability |
| Design notes | `docs/` | BRG and BS design notes |

## Compatibility

Use `cogpath.analysis.*` and `cogpath.baselines.*` for new implementation imports.
The old root modules re-export their public classes and helpers so existing imports
continue to work. Logger names retain their historical `cogpath.<module>` values.
CLI entry points, configuration paths, prompt loading order and prompt text are
unchanged. HITS remains a re-implementation, as recorded in the manuscript.

Adaptive slicing and failure classification remain shared root modules because
both workflow and agent evaluation code consume them. Avoid moving them merely
to make every file fit into a subpackage.

## Experiment assets

Keep benchmark checkouts, run workspaces, logs and generated reports separate from
source changes. Existing experiment paths are retained: scripts and manifests may
resolve them relative to the working directory. Do not move data or remove old
scripts without first migrating their callers and documenting result provenance.
The manifest runner and result collector are the preferred entry points; older
`execute_*.py` scripts are compatibility entry points.

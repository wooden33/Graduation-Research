# ABWS experiment splits

Design date: 2026-10-21. See the [full protocol](../../../docs/abws_experiment_protocol.md).

| File | Classes | Projects | Role |
| --- | ---: | ---: | --- |
| development.csv | 49 | 4 | Development; all Jackson projects grouped together |
| calibration.csv | 29 | 4 | Threshold/budget calibration for stage two |
| test.csv | 56 | 10 | Confirmation; includes all four new projects |
| pilot.csv | 12 | 4 | Subset of development, three classes per project |

The first three files are disjoint and cover all 134 current classes.
`split_manifest.json` records source/output hashes and exact project membership.
No model outcomes were used to produce the split. Historical project exposure
and dependency relationships still limit any claim of a completely unseen benchmark.

Pilot selection: sort each development project's classes by historical complexity,
then class name; select indices `0`, `(n-1)//2`, and `n-1`. Original row order is
preserved in the three main splits. These rules reproduce the shipped files
without choosing classes from observed ABWS performance.

These are design artifacts, not measured experiment results. No generation runs
are authorized or launched by placing these files in the project.

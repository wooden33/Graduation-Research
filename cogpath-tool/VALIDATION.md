# cogpath-tool validation

Verified on 2026-11-04, Linux, with Python 3.11.13 (`panta-env`), Maven 3.6.3,
and IBM Semeru OpenJ9 JDK 8.0.472. Gradle is not installed on this workstation.

The product directory was subsequently renamed from `cli/` to `cogpath-tool/`;
commands below use the current directory name.

## Tests

From the archive's `cogpath-tool/` directory:

```bash
/mnt/data1/ljh/miniconda3/envs/panta-env/bin/python -m pytest -q
```

Result: **26 passed, 2 skipped**. Both skips are actual Gradle build cases;
Gradle project detection, wrapper selection and adapter configuration have
non-build tests, but Gradle execution compatibility is not verified here.

Real builds used only the small `maven-junit4` and `maven-junit5` examples,
copied into pytest temporary directories. They exercised initial existing-test
execution, deliberate compilation/assertion failures, repair, whole-suite
validation, JaCoCo, artifact export, explicit apply and source preservation.
The model was a deterministic scripted invoker. Model transport was separately
tested against an in-process OpenAI-compatible HTTP fixture bound to loopback;
it did not contact a model provider.

The suite also covers shared request/retry budgets (including swallowed analysis
exceptions), configuration precedence, dry-run side effects, traversal rejection,
build timeout, unappliable failures/cancellation, artifact tampering, changed
inputs, destination conflicts, idempotent apply and independently scheduled tools.

Dependencies emitted deprecation/serialization warnings from LiteLLM, Pydantic,
and the workstation's optional WandB/Sentry installation. No test failed because
of these warnings. No paid model requests or full/parallel evaluations ran.

## Packaging and installed checks

From `cogpath-tool/`:

```bash
uv build --out-dir dist
```

Both the sdist and its wheel built successfully. Archive inspection confirmed
the bundled core, prompt allow-list resources, tests and four examples; the wheel
excludes the invalid research `version.py`, local model profiles, and evaluation
artifacts. Source distribution wheels build without access to the sibling
research checkout.

A fresh environment was created with:

```bash
uv venv --python /mnt/data1/ljh/miniconda3/envs/panta-env/bin/python /tmp/cogpath-tool-verify
uv pip install --python /tmp/cogpath-tool-verify/bin/python /tmp/cogpath-tool-dist/cogpath_tool-0.1.0-py3-none-any.whl
```

The initial wheel's full dependency installation succeeded. The final source
tree was then installed into that environment from the archive root with:

```bash
uv pip install --python /tmp/cogpath-tool-verify/bin/python --reinstall --no-deps ./cogpath-tool
```

From `/tmp`, the installed `cogpath-tool --help`, core/CLI imports, bundled prompt
loading, `doctor` and a Maven example `generate --dry-run` all succeeded. Module
paths were checked to reside in the verification environment, not the checkout.
The dry-run created no workspace and made no build or model request.

## Smoke checks and workspace

From `cogpath-tool/`:

```bash
/mnt/data1/ljh/miniconda3/envs/panta-env/bin/python -m compileall -q src
PYTHONPATH=src:../CogPath/src /mnt/data1/ljh/miniconda3/envs/panta-env/bin/python -c 'import cogpath_cli; import cogpath_cli.cli; import cogpath.config_validation, cogpath.run_label, cogpath.provenance'
```

From `CogPath/`:

```bash
/mnt/data1/ljh/miniconda3/envs/panta-env/bin/python -m compileall -q -x 'version\.py' src/cogpath
PYTHONPATH=src /mnt/data1/ljh/miniconda3/envs/panta-env/bin/python -c 'import cogpath.config_validation, cogpath.run_label, cogpath.provenance'
```

All smoke checks succeeded. New implementation files live under `cogpath-tool/`; the
research core, `config.ini`, manuscript and existing user edits were preserved.
Build products, egg metadata and Python/test caches are ignored by `cogpath-tool/.gitignore`.
No Git commit, package publication, benchmark run or paper rebuild was performed.

Autonomous agent scheduling, macOS execution, missing-cache COMEX bootstrap and
live provider behavior remain unverified. `--mode agent` is explicitly reserved,
not implemented; only the shared extension interfaces and tools are delivered.

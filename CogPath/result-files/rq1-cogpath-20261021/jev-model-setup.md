# Local Kev service

Installed independently at `/mnt/data1/ljh/apps/kev` (`~/apps/kev`).
Official source: https://github.com/jaredpalmer/kev
Source commit: fc4a17e194bca35a48c57211392ec49ea54a94ac
Default checkpoint: `jaredpalmer/kev-0.8b@v1.0`.
Checkpoint revision: bf75a6a8848ea6960ff2ed108d9ed44c2941174f.
Base: `Qwen/Qwen3.5-0.8B-Base`, revision dc7cdfe2ee4154fa7e30f5b51ca41bfa40174e68.
Model paths are recorded in `model-location.json`; downloads reuse `~/.cache/huggingface/hub`.

## Commands

```sh
# Start in the background; the script detaches the server and checks readiness.
~/apps/kev/start.sh

# Test the supplied question with both Noul and Choice, twice.
~/apps/kev/.venv/bin/python ~/apps/kev/test_api.py

# Verify the Jev SDK, HTTP validation, loopback binding, and sampled resources.
~/apps/kev/.venv/bin/python ~/apps/kev/verify_service.py

# Inspect model/device information directly, bypassing inherited HTTP proxies.
curl --noproxy '*' http://127.0.0.1:8008/v1/models

# Follow logs.
tail -f ~/apps/kev/server.log

# Stop only this service using its recorded PID.
~/apps/kev/stop.sh
```

API base: `http://127.0.0.1:8008`.
Decision route: `POST /v1/systemone`.
Jev-compatible SDK model aliases: `kev-latest` and `jev-latest`.
No boot registration, shell startup edits, system Python changes, or project integration.
The start script backgrounds the service; no additional `nohup` or `&` is needed.

## Use from another project

Any HTTP client can call the decision route; Python environments remain independent.
Example request:

```json
{
  "model": "kev-latest",
  "state": "Code coverage has stopped improving and the target branch has complex dependencies.",
  "questions": {
    "use_backward_slicing": {
      "type": "noul",
      "instructions": "Should backward slicing be used when code coverage stops improving and the target branch has complex dependencies?"
    }
  }
}
```

For an existing TypeSafe SDK client, set `base_url="http://127.0.0.1:8008"`,
`api_key="local"`, and `model="kev-latest"` (or `jev-latest`). If that project's
HTTP proxy intercepts loopback, use a client-local proxy bypass. The installed SDK
0.6.0 accepts `http_client=httpx2.Client(trust_env=False, timeout=300)`;
`verify_service.py` contains a tested example. No global proxy changes are needed.

Noul returns the probability of true/Yes. The test uses a 0.5 threshold to print
Yes/No; this threshold is a test convention, not a validated experimental policy.
Choice returns the selected option and full probabilities. These two prompts may
produce different probabilities. The supplied smoke-test context explicitly says
that backward slicing can identify statements and inputs influencing the branch.

## Environment and installation

Ubuntu 20.04.6, i7-8700K (6 cores / 12 threads), 62 GiB RAM, two GTX 1080 Ti
11 GiB GPUs, NVIDIA driver 530.30.02, CUDA toolkit 12.1.
System Python 3.8.10 was untouched. uv 0.10.10 created `.venv` with Python 3.13.12.
Installed with the official source workflow:

```sh
git clone --depth 1 https://github.com/jaredpalmer/kev.git ~/apps/kev
cd ~/apps/kev
uv sync --extra serve --no-dev
```

The serving extra is installed; developer/testing/training extras were not added.
The repository's official locked dependencies include PyTorch 2.8.0+cu128,
Transformers 5.17.0, PEFT 0.21.0, and TypeSafe SDK 0.6.0.
Do not use `pip install kev`: that PyPI name belongs to a different project.

The installed PyTorch wheel supports sm_70 and newer, while GTX 1080 Ti is Pascal
(sm_61). Kev's official CUDA allocation probe failed. The service therefore uses
the documented `--device cpu` option with FP32 and reference PyTorch kernels,
without changing drivers or building CUDA extensions. Optional fused CUDA kernels
are absent; startup/inference warnings describe the slower reference path.
`service-env.json` scopes CPU thread limits (6), precision, disabled CUDA
optimizations, and offline model loading to the server process. Model downloads
completed before offline mode was enabled. No global environment variables changed.

The scripts invoke the Python interpreter managed by uv directly to avoid changing
or resyncing the environment on each start. The server entrypoint is the official
`python -m kev.serve --run jaredpalmer/kev-0.8b@v1.0 --host 127.0.0.1 --port 8008 --device cpu`.
All model weights are reused from the existing Hugging Face cache, including the
base revision named by the checkpoint. The source dependency lock remains intact.

## Verification artifacts

`test-results.json`: actual decisions, model inference latency, and HTTP latency.
`verification.json`: SDK result, PID, sampled CPU/RSS, loopback listener, model card.
`model-location.json`: cached checkpoint and base paths, revisions, temperature.
`server.log`: model load, request status, and runtime messages.

Measurements are from a short local smoke test, not an accuracy benchmark or
long-context memory bound. CPU percentages are process percentages: 600% means
about six logical CPU cores. RSS includes model weights and framework overhead;
observed request peak is sampled, not the full model-loading peak.

"""Model transport behavior without network requests or paid invocations."""

import sys
from types import SimpleNamespace

import pytest

from cogpath_cli.contracts import BudgetExceeded, RunRequest, ToolError
from cogpath_cli.model import ModelClient
from cogpath_cli.runtime import Budget


def transport(monkeypatch, responses):
    class APIError(Exception):
        pass
    class Transient(APIError):
        pass
    class AuthenticationError(APIError):
        pass
    attempts = []
    def complete(**params):
        attempts.append(params)
        value = responses.pop(0)
        if value == "transient":
            raise Transient("private provider diagnostics")
        if value == "auth":
            raise AuthenticationError("secret credential in upstream error")
        return SimpleNamespace(choices=[SimpleNamespace(message=SimpleNamespace(content=value))],
                               usage=SimpleNamespace(prompt_tokens=10, completion_tokens=2))
    monkeypatch.setitem(sys.modules, "litellm", SimpleNamespace(
        completion=complete, RateLimitError=Transient, Timeout=Transient,
        ServiceUnavailableError=Transient, APIConnectionError=Transient,
        AuthenticationError=AuthenticationError, APIError=APIError))
    monkeypatch.setattr("cogpath_cli.model.time.sleep", lambda delay: None)
    return attempts


def context(tmp_path, limit):
    return SimpleNamespace(request=RunRequest(tmp_path, tmp_path / "Target.java", "openai/fixture", api_key_env=""),
                           budget=Budget(limit), event=lambda *args, **kwargs: None)


def test_retries_share_budget_across_components(monkeypatch, tmp_path):
    attempts = transport(monkeypatch, ["transient", "guidance", "test"])
    run = context(tmp_path, 3)
    assert ModelClient(run, "brg").call_model({"user": "path"}) == ("guidance", 10, 2)
    assert ModelClient(run, "generator").call_model({"user": "source"}) == ("test", 10, 2)
    assert run.budget.calls == 3
    assert run.budget.tokens == 24
    with pytest.raises(BudgetExceeded):
        ModelClient(run, "repair").call_model({"user": "failure"})
    assert len(attempts) == 3
    assert all(p["num_retries"] == 0 for p in attempts)
    assert all(p["max_retries"] == 0 for p in attempts)
    assert all("api_base" not in p for p in attempts)  # no lab endpoint inherited


def test_authentication_is_not_retried_and_does_not_expose_upstream_error(monkeypatch, tmp_path):
    attempts = transport(monkeypatch, ["auth"])
    run = context(tmp_path, 3)
    with pytest.raises(ToolError, match="authentication failed") as error:
        ModelClient(run, "generator").call_model({"user": "source"})
    assert "secret" not in str(error.value)
    assert len(attempts) == 1


def test_missing_credential_does_not_spend_budget(monkeypatch, tmp_path):
    transport(monkeypatch, [])
    run = context(tmp_path, 3)
    run.request = RunRequest(tmp_path, tmp_path / "Target.java", "openai/fixture", api_key_env="COGPATH_TEST_MISSING_KEY")
    monkeypatch.delenv("COGPATH_TEST_MISSING_KEY", raising=False)
    with pytest.raises(ToolError, match="Missing credential"):
        ModelClient(run, "generator").call_model({"user": "source"})
    assert run.budget.calls == 0


def test_openai_compatible_http_transport(tmp_path, monkeypatch):
    import json
    import threading
    from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
    pytest.importorskip("litellm")
    monkeypatch.setenv("NO_PROXY", "127.0.0.1,localhost")
    received = []

    class Handler(BaseHTTPRequestHandler):
        def do_POST(self):
            received.append(json.loads(self.rfile.read(int(self.headers["Content-Length"]))))
            body = json.dumps(dict(id="fixture", object="chat.completion", created=1, model="fixture",
                choices=[dict(index=0, message=dict(role="assistant", content="fixture response"), finish_reason="stop")],
                usage=dict(prompt_tokens=10, completion_tokens=2, total_tokens=12))).encode()
            self.send_response(200)
            self.send_header("Content-Type", "application/json")
            self.send_header("Content-Length", str(len(body)))
            self.end_headers()
            self.wfile.write(body)

        def log_message(self, *args):
            pass

    server = ThreadingHTTPServer(("127.0.0.1", 0), Handler)
    worker = threading.Thread(target=server.serve_forever, daemon=True)
    worker.start()
    run = context(tmp_path, 1)
    run.request = RunRequest(tmp_path, tmp_path / "Target.java", "openai/fixture", api_key_env="",
                             api_base="http://127.0.0.1:{}/v1".format(server.server_port))
    try:
        assert ModelClient(run, "generator").call_model({"user": "source"}) == ("fixture response", 10, 2)
        assert received[0]["model"] == "fixture"
        assert run.budget.calls == 1
    finally:
        server.shutdown()
        server.server_close()
        worker.join(timeout=2)

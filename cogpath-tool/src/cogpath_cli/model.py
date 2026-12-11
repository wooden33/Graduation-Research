"""Model adapter with shared request accounting and bounded transient retries."""

from __future__ import annotations

import os
import time

from .contracts import ToolError


class ModelClient:
    def __init__(self, context, component: str):
        self.context, self.component = context, component
        self.model = context.request.model

    def call_model(self, prompt: dict, max_tokens: int = 4096, temperature: float = 0.2):
        import litellm
        if not isinstance(prompt, dict) or "user" not in prompt:
            raise ToolError("Model prompt requires user text.")
        messages = []
        if prompt.get("system"):
            messages.append(dict(role="system", content=prompt["system"]))
        messages.append(dict(role="user", content=prompt["user"]))
        request = self.context.request
        params = dict(model=self.model, messages=messages, max_tokens=max_tokens,
                      temperature=temperature, timeout=request.timeout, num_retries=0, max_retries=0)
        if request.api_base:
            params["api_base"] = request.api_base
        if request.api_key_env:
            key = os.environ.get(request.api_key_env)
            if not key:
                raise ToolError("Missing credential environment variable: " + request.api_key_env)
            params["api_key"] = key
        elif request.api_base and self.model.startswith("openai/"):
            # The OpenAI client requires a value even for an explicitly
            # unauthenticated, OpenAI-compatible local endpoint.
            params["api_key"] = "not-required"
        for attempt in range(3):
            self.context.budget.consume()
            self.context.event("model_start", component=self.component, attempt=attempt + 1)
            try:
                response = litellm.completion(**params)
                text = response.choices[0].message.content
                if not isinstance(text, str) or not text.strip():
                    raise ToolError("Model returned no test/analysis text.")
                usage = getattr(response, "usage", None)
                inputs = int(getattr(usage, "prompt_tokens", 0) or 0)
                outputs = int(getattr(usage, "completion_tokens", 0) or 0)
                self.context.budget.tokens += inputs + outputs
                self.context.event("model_complete", component=self.component,
                                   input_tokens=inputs, output_tokens=outputs,
                                   usage_source="reported" if usage else "unavailable")
                return text, inputs, outputs
            except (litellm.RateLimitError, litellm.Timeout, litellm.ServiceUnavailableError,
                    litellm.APIConnectionError):
                self.context.event("model_retry", component=self.component)
                if attempt == 2:
                    raise ToolError("Model service unavailable after three attempts.") from None
                time.sleep(2 ** attempt)
            except litellm.AuthenticationError:
                raise ToolError("Model authentication failed; check api_key_env and api_base.") from None
            except litellm.APIError:
                raise ToolError("Model request failed; check model/endpoint configuration.") from None

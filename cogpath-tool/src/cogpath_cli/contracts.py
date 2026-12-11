"""Stable execution boundary shared by workflow and future agent runners."""

from __future__ import annotations

from dataclasses import dataclass, field
from pathlib import Path
from typing import Any, Dict, Optional, Protocol


class ToolError(RuntimeError):
    """An actionable project, tool, or validation failure."""


class BudgetExceeded(ToolError):
    """The shared request budget has been exhausted."""


@dataclass(frozen=True)
class RunRequest:
    project: Path
    source: Path
    model: str
    api_base: str = ""
    api_key_env: str = "OPENAI_API_KEY"
    junit_version: Optional[int] = None
    maximum_iterations: int = 8
    stagnation_limit: int = 3
    max_calls: int = 100
    timeout: int = 300
    target_coverage: int = 100
    mode: str = "workflow"

    def validate(self) -> None:
        if self.mode != "workflow":
            raise ToolError("Agent mode is reserved but not implemented; use --mode workflow.")
        if not isinstance(self.model, str) or not self.model.strip():
            raise ToolError("Set model in .cogpath.toml or pass --model.")
        for name in ("maximum_iterations", "stagnation_limit", "max_calls", "timeout"):
            value = getattr(self, name)
            if type(value) is not int or value <= 0:
                raise ToolError("{} must be a positive integer".format(name))
        if type(self.target_coverage) is not int or not 1 <= self.target_coverage <= 100:
            raise ToolError("target_coverage must be an integer in 1..100")
        if self.junit_version not in (None, 4, 5):
            raise ToolError("junit_version must be 4 or 5")
        if not isinstance(self.api_base, str) or not isinstance(self.api_key_env, str):
            raise ToolError("api_base and api_key_env must be strings")
        if self.api_base:
            from urllib.parse import urlsplit
            address = urlsplit(self.api_base)
            address.port
            if (address.scheme not in ("http", "https") or not address.hostname
                    or address.username or address.password or address.query or address.fragment):
                raise ToolError("api_base must be an HTTP(S) URL without credentials")


@dataclass
class RunResult:
    run_id: str
    status: str = "running"
    reason: str = ""
    validated: bool = False
    artifacts: Dict[str, Any] = field(default_factory=dict)
    coverage: Optional[Dict[str, Any]] = None
    calls: int = 0
    tokens: int = 0


class Runner(Protocol):
    def run(self, request: RunRequest, context: Any) -> RunResult:
        """Execute a request using context.tools; persist one terminal result."""
        ...

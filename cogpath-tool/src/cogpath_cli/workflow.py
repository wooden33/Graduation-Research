"""Fixed scheduling policy over the same catalog a future agent can use."""

from __future__ import annotations

from .contracts import BudgetExceeded, RunRequest, RunResult, ToolError
from .tools import ToolRuntime


class WorkflowRunner:
    def run(self, request: RunRequest, context) -> RunResult:
        request.validate()
        tools = context.tools or ToolRuntime(context)
        context.tools = tools
        try:
            tools.call("execute_tests")
            stagnant = 0
            for iteration in range(request.maximum_iterations):
                before = tools.call("read_coverage")["coverage"]
                if (before["line"]["percent"] or 0) >= request.target_coverage:
                    break
                context.event("iteration", iteration=iteration + 1)
                candidates = tools.call("generate_tests")
                if stagnant >= max(1, int(0.6 * request.stagnation_limit)):
                    candidates += tools.call("generate_slice_tests")
                for candidate in candidates:
                    tools.call("validate_test", candidate=candidate)
                tools.call("repair_tests")
                tools.call("execute_tests")
                after = tools.call("read_coverage")["coverage"]
                increased = any((after[key]["percent"] or 0) > (before[key]["percent"] or 0)
                                for key in ("line", "branch"))
                stagnant = 0 if increased else stagnant + 1
                if stagnant >= request.stagnation_limit:
                    context.result.reason = "Coverage plateau reached."
                    break
            if not tools.accepted:
                context.result.status = "no_tests"
                context.result.reason = "No generated tests passed validation (or target already covered)."
            else:
                tools.call("final_validate")
                tools.call("export_artifacts")
                context.result.status = "completed"
        except BudgetExceeded as exc:
            context.result.status, context.result.reason = "budget_exhausted", str(exc)
        except KeyboardInterrupt:
            context.result.status, context.result.reason = "cancelled", "Interrupted by user."
        except Exception as exc:
            context.result.status, context.result.reason = "failed", str(exc)
        context.event("run_finished", status=context.result.status)
        return context.finish()

### Branch Reachability Guidance (BRG)

For complex functions with intricate branch logic, simply instructing the LLM to "cover a specific path" often fails because the decision conditions are buried deep within nested conditionals, method calls, or arithmetic expressions. The LLM struggles to infer the exact input requirements from code structure alone. To address this, we introduce a **Branch Reachability Guidance** mechanism that makes branch conditions explicit during test generation.

BRG（分支可达性引导）was previously called Constraint-Hints (CS). This is a
terminology update; the existing configuration, code identifiers, and prompts are
unchanged. The filename is retained for existing links.

#### Approach

The Branch Reachability Guidance module operates within the CFG-guided test generation loop. The intended role is to analyze a selected path and its first uncovered branch, then provide input relations, object-state requirements, and setup actions for test generation. These are LLM-generated guidance, not a formal satisfiability proof. Compilation, test execution, and coverage measurement remain the validation evidence. The current implementation limitations are listed below.

```mermaid
flowchart TD
    A[CFG selects target path] --> B[Invoke BRG Analyzer]
    B --> C[Source Code + Path + Branch Info]
    C --> D[LLM infers input conditions]
    D --> E[Reachability hints: price > 10<br/>list.isEmpty == true<br/>status != null]
    E --> F[Embed as hints in prompt]
    F --> G[Generate test with explicit guidance]
    G --> H[Validate & Measure Coverage]
```

**Example.** Consider a function with nested branches:
```java
public double calculateDiscount(Price price, Customer customer) {
    if (price.getAmount() > 100) {           // branch 1
        if (customer.isVIP()) {                // branch 2
            if (!discountService.isExcluded(customer.getId())) {  // branch 3
                return price.getAmount() * 0.2;
            }
        }
    }
    return 0.0;
}
```

To reach the innermost return statement (branch 1 TRUE, branch 2 TRUE, branch 3 TRUE), an illustrative BRG output is:
```
Input Conditions:
- price.getAmount() > 100
- customer.isVIP() == true
- discountService.isExcluded(customer.getId()) == false
```

These explicit conditions guide the LLM to construct appropriate mocks and input values, rather than relying on blind guessing.

#### Implementation and current limitations

The existing BRG analyzer is `llm_constraint_solver.py` → `generate_constraints`.
It loads `constraint_solving_prompt.toml`, renders source code, path information,
and the first uncovered branch, and returns the LLM response as text. There is no
schema enforcement or formal constraint solver.

The feature retains the `use_constraints` flag and optional `solver_model` override.
In `prompt_builder.py` → `build_prompt_cfa_guided`, the current solver call occurs
only for the second, distinct path selected with `pick_two_paths=true`.
Furthermore, that branch appends the rendered template to the accumulated prompt
before adding the returned constraints to the local template. The later addition
is therefore not propagated to the accumulated prompt. This documentation rename
does not fix that existing injection issue; effective BRG injection must be checked
before evaluating changes to this stage.

Jev currently controls ABWS only. Adaptive BRG routing, structured hint validation,
and per-target hint feedback are proposed extensions, not implemented features.

# Mutation-guided test refinement

## Problem

High coverage does not guarantee that tests detect incorrect behavior. A test
may execute a branch without exercising its boundary conditions or checking its
result. CogPath uses mutation feedback to identify these gaps and generate
stronger inputs and assertions.

## Method

```text
CogPath generation + BRG / ABWS + Repair
    → PIT mutation testing
    → select a covered, surviving mutant
    → generate an additional test
    → validate on the original program and with PIT
    → accept or roll back
```

1. **Find a weakness.** Run PIT on the generated suite and select a `SURVIVED`
   mutant: its location was covered, but the tests did not detect the change.
2. **Generate a targeted test.** Give the LLM the mutation location, operator,
   description, source and existing tests. Ask for distinguishing inputs or
   state and an assertion justified by the behavioral contract.
3. **Validate the improvement.** Keep the new test only when it passes on the
   original program, kills the target mutant, and preserves every previous
   kill within the same mutant scope. Timeouts do not count as kills.
4. **Iterate within a budget.** Use failure diagnostics to revise rejected
   candidates. Stop at the target, retry, time or stagnation limit; retain
   accepted additions and roll back rejected ones.

The coverage stage establishes reachability; the refinement stage strengthens
fault detection. The current refinement loop appends tests and reuses existing
candidate validation and failure classification. It does not invoke additional
BRG or ABWS analysis.

## Use and evidence

The stage is disabled by default. Enable `mutation_refinement_enabled` in a new
study manifest; see
[`mutation_refinement.yaml`](../evaluation/experiments/studies/mutation_refinement.yaml).
Defaults are 5 targets, 2 attempts per target, a 1,800-second scheduling budget,
and stopping after 3 targets without improvement. An in-flight model request
can exceed the scheduling budget.

Each proposal reruns PIT for the full focal class in an isolated Maven copy.
The output directory `<report-stem>_mutation_refinement/` contains before/after
suites, PIT reports and `refinement.json` with decisions, extra kills, mutation
scores, time and tokens. Compare these to assess detection gains and cost.

## Current limits

The first version targets covered survivors only. PIT descriptions represent
bytecode changes, not exact source patches. An LLM's assertion rationale still
requires scrutiny; passing originals and killing mutants do not prove contract
correctness. Suspected equivalent mutants remain in score denominators.
**Benchmark effectiveness has not yet been measured.**

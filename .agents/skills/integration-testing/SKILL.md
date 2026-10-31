---
name: integration-testing
description: Author or review real-protocol integration tests with local dependencies and observable side effects.
---

# Integration testing

Explicitly load `delivery-work` for delivery author/review/QA work, or
`specification-support` for specification/planning-only work. Read
`docs/TESTING_STRATEGY.md`. Do not reload skills already present in this execution.
Author duties apply only to assigned test authors; reviewer duties only to assigned
test reviewers. Other consumers (implementation, QA, design, planning, documentation
and their reviewers) use shared criteria and evidence checks only, retaining their
own role's ownership and permissions. Planning records expected checks, not results.
Loading this skill never grants test edits or test-review ownership to those roles.

## Inputs and proof

- Approved scope/contracts/errors, plan/design, existing tests, local build/config
  prerequisites, actual evidence and agreed report destination.
- Prove component interactions through real HTTP/protocols, not production-class
  coupling. Use Spring with containerized local PostgreSQL/Redis, never H2/in-memory
  substitutes. Use random-port full application tests and dynamic container properties
  for Spring Boot 4; do not use removed test annotations.
- Assert all meaningful side effects: persisted/deleted database state, event data,
  file changes as applicable, not only HTTP responses or internal invocation counts.
  Use real isolated temporary directories and controlled external substitutes.
- Cover contract-defined happy/error paths (including relevant 400/404), deterministic
  independent setup and isolation. Never call live cloud/application systems.

## Author

- Inspect existing coverage and reuse it; trace assigned behavior/errors to contracts.
  Own assigned tests/config only. Request missing build/config prerequisites with
  bounded ownership rather than unauthorized production edits or writing around them.
- Observe expected missing-behavior red before implementation. Compilation or broken
  infrastructure is not that proof. Record commands and expected versus observed
  results, then corresponding implemented green. Link actual evidence.
- Do not add contract tests/tools; that stage stays explicitly deferred.

## Reviewer

- Inspect actual tests/config/evidence and author's journal, not the summary. Check
  protocol realism, local container dependencies, specified errors and side effects.
- Reject internal-production coupling, weak response-only assertions, shared state,
  uncontrolled external calls and infrastructure failures mislabeled behavioral red.
- Check requirement coverage, isolation and real red/green evidence. Preserve deferred
  contract testing. Do not invent requirements or fix tests/configuration.
- Give ranked concrete findings and expected verification; unclear prerequisites,
  criteria or intent → HITL. Approval is not delivery or expected-red tests passing.

## Handoff

Trace requirements to tests/results and explicit gaps; include changed paths, actual
commands, environment, side-effect evidence, outcomes and limitations in the assigned
report/journal. Reviewers write reports only; follow shared round/commit boundaries.

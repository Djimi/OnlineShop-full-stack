---
name: e2e-testing
description: Author or review critical user-journey proof through the public assembled-system boundary.
---

# End-to-end testing

Explicitly load `delivery-work` for delivery author/review/QA work, or
`specification-support` for specification/planning-only work. Read
`docs/TESTING_STRATEGY.md`. Do not reload skills already present in this execution.
Author duties apply only to assigned test authors; reviewer duties only to assigned
test reviewers. Other consumers (implementation, QA, design, planning, documentation
and their reviewers) use shared criteria and evidence checks only, retaining their
own role's ownership and permissions. Planning records expected checks, not results.
Loading this skill never grants test edits or test-review ownership to those roles.

## Inputs and criteria

- Approved journey scope, specifications/contracts and plan, existing coverage,
  approved isolated local environment, actual evidence and agreed report destination.
- Prove critical user journeys through public protocols of the assembled system,
  never internal production classes or delegation mocks. Derive assertions from
  approved contracts; include meaningful observable effects and errors.
- Inspect/reuse coverage before adding expensive tests. Duplicate lower levels only
  for a distinct risk. Keep independent deterministic setup and controlled external
  substitutes. Never call live external systems.
- Preserve approved manual UI verification where automation was not requested.
  Combined testing ownership does not authorize adding browser frameworks or making
  manual levels automatically automated. Describe manual steps and evidence limits.

## Author

- Own only assigned journey tests, not production code. Use the approved local
  assembled environment. Observe expected missing-behavior red before implementation;
  compilation/infrastructure failure is not expected behavioral red.
- Record actual commands/manual steps, environment, results and evidence. Distinguish
  completed writing, expected_red and passed; corresponding implemented parts must
  become green. No contract-test tooling or unrequested frameworks.

## Reviewer

- Inspect actual tests/manual evidence and author's journal against journeys and
  requirements, not summaries. Check critical coverage, reuse, real-protocol public
  boundary, independence and meaningful expected-red/green evidence.
- Reject production-class coupling and unjustified duplicated layers. Preserve
  approved manual scope and settled decisions unless actual new evidence invalidates
  them. Do not invent requirements or fix tests.
- Return ranked findings with required fixes and expected verification. Unclear intent
  or missing scope/evidence → BLOCKED/HITL. Approval is not delivery or test success.

## Handoff

Trace journeys to requirements, tests/manual steps and evidence or gaps. Record
changed paths, commands, environment, results and limits in assigned report/journal;
follow shared rounds, permissions and commit rules. Reviewers write reports only.

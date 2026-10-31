---
name: unit-testing
description: Author or independently review meaningful unit/slice tests and existing scoped mutation checks.
---

# Unit and slice testing

Explicitly load `delivery-work` for delivery author/review/QA work, or
`specification-support` for specification/planning-only work. Read
`docs/TESTING_STRATEGY.md`. Do not reload skills already present in this execution.
Author duties apply only to assigned test authors; reviewer duties only to assigned
test reviewers. Other consumers (implementation, QA, design, planning, documentation
and their reviewers) use shared criteria and evidence checks only, retaining their
own role's ownership and permissions. Planning records expected checks, not results.
Loading this skill never grants test edits or test-review ownership to those roles.
The same session cannot provide independent review of its own work.

## Inputs and shared criteria

- Bounded scope, approved requirements/contracts and low-level design, actual public
  types, existing coverage/build configuration, evidence and agreed report destination.
- Prefer fastest reliable meaningful business tests; use slices only when they improve
  coverage, feedback speed or diagnosis. Reuse existing coverage; avoid duplicate layers.
- Tests must be deterministic and independent. No simple getter/framework tests.
  Assert domain-event properties, not just event type. Cover business edges/errors.
- Do not assert arbitrary internal delegation. Call counts/mocks must protect an
  actual correctness, performance, cost or side-effect requirement. Prefer real
  lightweight collaborators; use boundary doubles where isolation requires them.
- Missing public types/build prerequisites → report the prerequisite, not fake
  implementation or compilation failure mislabeled expected behavioral red.

## Author

- Own only assigned unit/slice tests and authorized scoped build configuration.
  No production changes. Trace assertions to approved behavior/design.
- Observe expected behavioral red before corresponding implementation, then green.
  Record actual commands/results and prerequisites; never mark unrun checks passed.
- Scope existing PIT to implemented code. Tool configuration alone is not a score.
  Do not install coverage/mutation tools implicitly; explicit setup requires current
  versions and compatibility checks. Ordinary workflow approval is not setup authority.
- Apply checks independently per affected module only where tooling exists, unless
  setup expressly requested. Absence is out of scope, not passed/blocking; existing
  failures remain findings. Require mutation strictly >80% per applicable class and
  overall, separate from >90% unit-code coverage. Improve meaningful live mutants.
- Record intentional survivors' identity, rationale and evidence in the change's
  `workflow/artifacts/mutation-survivors.md`, or an agreed manual evidence path.
  Keep survivors in score. Unmet gates → HITL, never exclusions/fake passes.

## Reviewer

- Inspect actual tests, configuration, requirement/design traceability, results and
  author's journal, not summaries. Check observable behavior, fastest reliable level,
  slice justification, reuse and meaningful edge cases; reject delegation-only tests.
- Check PIT scope/compatibility, actual scores and independently justified survivor
  records. Absent tooling is not a reason to demand unauthorized setup; existing-tool
  failures remain findings. Never confuse configuration or unrun checks with success.
- Apply the same score/coverage criteria and survivor-in-score rule. Require precise
  fixes and verification for rejection; unavailable prerequisites/unclear gates → HITL.
- Do not fix tests/configuration. Write only assigned review report/journal.

## Handoff

Trace each assigned requirement to tests/evidence or explicit gaps. Report changed
paths, actual commands, expected/observed red/green, survivor evidence, findings and
limits. Review approval is scoped quality assessment, not passing tests or delivery.
Contract testing remains deferred; no live application/cloud calls or new frameworks.

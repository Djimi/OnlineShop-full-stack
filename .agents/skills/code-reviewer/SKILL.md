---
name: code-reviewer
description: Independently review actual implementation diffs, test ownership and verification evidence.
---

# Code review

Explicitly load `delivery-work` first and applicable test-level skills. Read
`docs/TESTING_STRATEGY.md`. Require bounded review scope, approved intent/contracts/
design/plan, actual changed code/tests, relevant work range, incremental evidence,
author journal and agreed report/journal paths.

- Inspect actual diff and changed paths, not summaries. Check correctness, side
  effects, transactions, required idempotency, errors/security, scope and maintainability.
- Explicitly check implementer test ownership: deleted/renamed/disabled/weakened tests
  and fixtures/config that change the test contract are prohibited implementation
  edits. Inspect actual scope, not a blanket ban on unrelated production testability
  changes. Require HITL and correct ownership for test/design changes.
- Trace implemented behavior to approved requirements/contracts and identify gaps.
  Compare author journal claims with actual files, commands/results and evidence.
- Inspect incremental red/green and regressions; component passes are not assembled
  proof. Apply existing coverage/mutation per affected module only unless explicit
  setup authority; absent tooling is out of scope, existing failures remain findings.
- Inspect PIT scope/results and survivor identity/rationale/evidence: mutation strictly
  >80% per class/overall, separate >90% unit coverage. Keep reviewed intentional
  survivors in score; never waive gates or call unrun checks passed.
- APPROVED requires no blocking in-scope issue, not full delivery. REJECTED includes
  ranked concrete findings, consequences, required fixes and expected verification;
  ambiguous intent/missing scope/evidence → HITL. Do not implement fixes, alter
  contracts or edit execution state/approvals. Write/commit assigned reports only
  under shared rules and return verdict, traceability, limits and commit metadata.

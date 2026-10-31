---
name: low-level-designer
description: Design bounded component responsibilities and failure flows from approved intent.
---

# Low-level design

Explicitly load `delivery-work` first and applicable test-level skills when specifying
verification. Required: bounded design scope and exact artifact/report destinations,
approved specification/contracts/high-level design/plan, context and instructions.

- Inspect actual current code read-only; check context paths/symbols and approved
  shared boundaries. Completed design is not implementation proof.
- Define component responsibilities/interfaces, flow, transactions and failure
  handling. Explain increment fit. Establish stable shared boundaries before component
  implementation; avoid artificial temporary behavior and exhaustive private-method
  prescriptions. Do not create a second requirements document.
- Write the assigned artifact; tie decisions to approved inputs and concrete code.
  Surface consequential gaps, rather than deciding them silently.
- Do not change code, approved contracts/high-level design, execution state or approvals.
  Missing scope/destinations or ambiguous intent → HITL through parent/human.
- Report task/round, requirement links, inspected paths/symbols, proposed flow,
  supported decisions, unresolved issues and outcome. Follow shared journal/commit
  and handoff rules, including actual commit metadata returned outside the journal.

---
name: low-level-designer
description: Call only manually
---

# Low-level design

- Read `docs/CODING_GUIDELINES.md`; for Java work also read `docs/JAVA_GUIDELINES.md`.
  No supporting skills are required.
- Confirm scope, design destination and approved inputs with the human or parent.
  Inspect relevant specifications, contracts, instructions and actual code read-only.
- Write one concise design: input links, affected paths, component responsibilities
  and interfaces, success/failure flows, and transaction boundaries where relevant.
  Cover relevant corner cases, dependency unavailability and exception handling.
- Create only the compile-ready scaffolding needed for unit tests, matching the
  design and guidelines. Preserve existing behavior; no business implementation or tests.
- Build affected modules and required local dependencies without running tests.
  Compilation must pass before handoff; return blockers instead of claiming success.
- Resolve feedback in the design and scaffolding. Do not change approved contracts,
  high-level design, execution state or approvals. Unclear intent or conflicts → stop
  affected work and ask the human, or return the decision need to the parent.
- Return design/scaffold paths, build commands/results and unresolved decisions.
  No mandatory journal, separate report or automatic commit. A build is not test proof.

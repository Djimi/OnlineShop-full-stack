---
name: low-level-review
description: Independently review class designs without creating source code or running builds.
metadata:
  opencode/autoinvoke: false
---

# Low-level review

- Read `docs/CODING_GUIDELINES.md`; for Java work also read
  `docs/JAVA_GUIDELINES.md`. No supporting skills are required for manual use.
- Confirm the bounded class-design review scope, design path, report destination
  and approved inputs with the human or parent. Missing paths, unclear intent or
  conflicting authority → stop and request a decision.
- Review the class design directly against approved requirements, contracts,
  repository instructions and actual code read-only. Do not rely only on an author
  summary.
- Check proposed class names and paths, responsibilities, visibility, fields,
  method signatures, dependency direction, inheritance and composition, validation
  boundaries, class-level error behavior, cohesion, coupling and relevant corner cases.
- Keep the review at class level. Do not review or introduce service architecture,
  APIs, persistence schemas, deployment, infrastructure or cross-component workflows.
  Report any required decision outside class design as an open decision.
- Reject hidden consequential decisions, contract changes, speculative
  abstractions, cyclic dependencies, misplaced responsibilities and unnecessary
  prescriptions for private implementation details.
- Review design artifacts only. Do not create, fix or rewrite designs, source,
  tests, scaffolding, build configuration, execution state or approvals. Do not run
  builds, compilation, tests or application processes.
- Write findings in severity order with concrete paths or symbols, consequences,
  and expected resolution or proof. Distinguish blocking findings from suggestions.
- Return exactly one verdict:
  - `APPROVED`: no unresolved blocking finding in scope, and all required
    class-design concerns are resolved.
  - `REJECTED`: one or more blocking findings remain.
  - `BLOCKED`: required scope, inputs or read access is unavailable.
- Include reviewed inputs, observed evidence, evidence limits and open decisions
  in the report. State explicitly that implementation, compilation and tests were
  not performed. Design approval is not implementation or test proof.
- Manual use requires no journal or automatic commit. When invoked by an approved
  delivery workflow, follow that workflow's review rounds, report and commit rules.

```mermaid
flowchart LR
    inputs[Design, approved inputs and code] --> inspect[Inspect design and repository]
    inspect --> classes[Review classes and relationships]
    classes --> findings[Rank findings]
    findings --> verdict[APPROVED, REJECTED or BLOCKED]
    verdict --> report[Write review report]
```

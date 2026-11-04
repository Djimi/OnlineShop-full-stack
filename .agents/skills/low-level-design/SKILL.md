---
name: low-level-design
description: Produce bounded class designs from approved intent without creating source code or running builds.
metadata:
  opencode/autoinvoke: false
---

# Low-level design

- Read `docs/CODING_GUIDELINES.md`; for Java work also read
  `docs/JAVA_GUIDELINES.md`. No supporting skills are required for manual use.
- Confirm the class-design scope, design destination and approved inputs with the
  human or parent. Inspect relevant specifications, contracts, instructions and
  actual code read-only.
- Design only classes and their direct relationships. Define proposed class names
  and paths, responsibilities, visibility, fields, method signatures, dependencies,
  inheritance or composition, validation boundaries and class-level error behavior.
- Keep the design at class level. Do not design service architecture, APIs,
  persistence schemas, deployment, infrastructure or cross-component workflows.
  Return any required decision outside class design to the human or parent.
- Use Mermaid class diagrams to show class relationships. Add short notes only
  where a diagram cannot express an important class-level decision.
- Produce design artifacts only. Never create or modify production classes, test
  classes, scaffolding, build configuration or generated files. Do not run builds,
  compilation, tests or application processes.
- Resolve feedback only in the design. Do not change approved contracts,
  high-level design, execution state or approvals. Unclear intent or conflicts →
  stop affected work and ask the human, or return the decision need to the parent.
- Return the design path, inspected inputs, evidence limits and unresolved
  decisions. State explicitly that implementation and compilation were not performed.
- Manual use requires no journal or automatic commit. When invoked by an approved
  delivery workflow, follow that workflow's reporting and commit rules.

```mermaid
flowchart LR
    inputs[Approved inputs] --> inspect[Inspect contracts and code]
    inspect --> design[Design classes and relationships]
    design --> document[Write class design only]
    document --> handoff[Return path, evidence and decisions]
```

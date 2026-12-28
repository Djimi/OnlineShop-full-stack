# Delivery workflow — idea

**Status: idea only.** No agents, skills or tooling implement this.
It does not apply to direct delivery, the default in
[delivery modes](../../../AGENTS.md#delivery-modes).

## Goal

Deliver an approved plan in small, reviewed steps under explicit human control.

## Flow

```mermaid
flowchart TD
  inputs[Approved specification, design and plan] --> slice[Human approves next slice]
  slice --> design[Low-level design and review]
  design --> tests[Tests and review]
  tests --> code[Implementation and review]
  code --> green[Checks green]
  green --> docs[Documentation and review]
  docs --> qa[Slice QA]
  qa -->|next slice| slice
  qa -->|all slices done| final[Final QA on the assembled result]
  final --> accept[Human acceptance]
```

## Principles

- The coordinator manages steps. It does not implement or judge the work.
- A writer and a separate reviewer handle each stage.
- At most three review rounds. Then the human decides.
- Reviewers report findings. They do not fix them.
- Implementers do not change tests without human approval.
- Show skipped stages. Never report them as passed.
- A missing or unclear answer is not approval.
- Record what was run and observed. Do not invent evidence.

## Open questions

- Is the full pipeline worth its cost for small changes?
- Which stages deserve a dedicated skill or agent?
- How is state kept and checked: by instructions or by tooling?

# Skills-first agent delivery

Reusable specialist skills support delegated delivery and direct human-managed work.
Thin agents provide role selection, required loading and runtime permissions.
The orchestrator and explorer retain self-contained instructions.

This workflow is available only within the opt-in specification-driven delivery
mode defined by the project-wide [delivery mode rules](../../../AGENTS.md#delivery-modes).
Ordinary direct delivery does not require this workflow, its specialist roles, or
its approval artifacts. Once this workflow is selected, all gates below still apply.

- [Specification and decisions](specification.md): maintained contract, not runtime instructions.
- [Migration handoff](skills-migration-handoff.md): migration scope/acceptance, not a runtime dependency.
- [Verification evidence](artifacts/skills-migration-verification.md) and
  [independent review](artifacts/skills-migration-review.md): checks, findings and limits.
- Skills: `.agents/skills/<id>/SKILL.md`. Load explicitly; missing required skills block.
- Agent adapters: `.opencode/agents/`. Their frontmatter is runtime-specific;
  portable procedure bodies should not need rewriting for a different adapter.

## Orchestrated delivery

1. Approve feature specification/design, then the planner's exact plan revision.
   The planner preserves agent navigation in `workflow/context.md`.
2. Give approved input paths to `workflow/orchestrator`. Review its proposed YAML,
   derived Mermaid and role/runtime/provider/model/thinking assignments.
3. Approve that exact workflow revision, each slice and each new subflow.
4. Let routine internal handoffs and feedback run within the approved subflow.
   Missing/ambiguous answers and permission prompts are not approval.

```mermaid
flowchart TD
  approved[Approved inputs] --> proposal[Workflow proposal and exact-revision approval]
  proposal --> slice[Slice approval]
  slice --> design[Approved design subflow: writer and independent reviewer]
  design --> testing[Approved testing subflow: applicable unit, integration, E2E levels]
  testing --> code[Approved implementation subflow: writer and independent reviewer]
  code --> green[Applicable checks green]
  green --> docs[Approved documentation subflow: writer and independent reviewer]
  docs --> qa[Approved slice QA]
  qa -->|Next slice| slice
  qa -->|All slices| final[Approved final assembled QA]
  final --> human[Final human acceptance]
  testing -.-> deferred[Contract testing deferred]
```

Delivery specialists are sequential; focused explorer investigations may run
concurrently where useful and supported. No arbitrary explorer count. Parents
verify cited evidence; agreement is not proof. Explorers do not mutate, commit,
start services, contact live authenticated systems or spawn children.

## Manual use

Invoke a specialist skill directly and supply:

- Bounded task, approved intent/contracts and relevant inputs.
- Applicable test levels and existing tooling, where relevant.
- Agreed report/journal destinations, decision authority and ownership.

Example: invoke `testing-writer` for an approved storage slice, with the design,
test matrix, local prerequisites and agreed report/journal paths. It explicitly
loads `delivery-work` and the relevant level skills. Hand its actual tests/evidence
to a separate execution using `testing-reviewer`. No workflow YAML or fabricated
workflow/session IDs are needed. See the role skill for exact supporting loads.

Skills do not grant tools, isolation or proof of execution. Review in the author's
existing session is self-review, not independent review. Missing consequential
inputs or runtime capabilities require clarification, not assumptions.

## Catalog

| Role | Agent ID | Required role skill |
|---|---|---|
| Requirements/design | `specification` | `specification` |
| Specification review | `spec-reviewer` | `spec-reviewer` |
| Planning | `planner` | `planner` |
| Coordination | `workflow/orchestrator` | Self-contained |
| Read-only investigation | `explorer` | Self-contained |
| Authorized context enrichment | `workflow/context` | `context` |
| Low-level design/review | `workflow/low-level-designer`, `workflow/design-reviewer` | `low-level-designer`, `design-reviewer` |
| Combined testing/review | `workflow/testing-writer`, `workflow/testing-reviewer` | `testing-writer`, `testing-reviewer` |
| Implementation/review | `workflow/implementer`, `workflow/code-reviewer` | `implementer`, `code-reviewer` |
| Documentation/review | `workflow/documentation-writer`, `workflow/documentation-reviewer` | `documentation-writer`, `documentation-reviewer` |
| Slice and final QA | `workflow/verifier` | `verifier` |

The `specification` skill contains its full authoring procedure, restored from the
pre-migration agent. Its wrapper loads only that skill; specification review and
planning retain their supporting skill loads.

Delivery role skills explicitly load shared delivery guidance and relevant supporting
skills. Combined testing retains explicit unit/slice, integration and E2E visibility;
the approved matrix determines applicability, not which skills happen to be loaded.
Keep approved manual UI checks where no automation is requested. Separate test-level
agents and the mandatory final auditor are retired, not alternative execution modes.

## Evidence and recovery

| Path in a feature's `workflow/` directory | Purpose |
|---|---|
| `context.md` | Planner-owned navigation; authorized enrichment may update it |
| `workflow.yaml` | Canonical procedure, approvals and complete attempt history |
| `workflow.mmd` | Diagram derived after every state change |
| `artifacts/` | Journals, reports, reviews and evidence |

- One appended journal per role per slice; preserve rounds and feedback dispositions.
  Record scope/inputs, changed paths, actual checks/results, gaps and handoff.
  No commit hashes in journals.
- Delivery workers commit assigned work/reports by default; reviewers/QA commit
  only their assigned reports/journals. No empty commits or unrelated staging.
  Specification/planning roles retain their existing commit-authorization boundaries.
- Workers return actual start/end/produced commits and uncommitted state. The
  orchestrator records these in YAML per round, including reviewed ranges separate
  from report-only commits. Its own state updates gain no automatic commit authority.
- Three rounds maximum by default: initial write/review plus at most two revisions.
  Reuse the same distinct writer/reviewer sessions within the slice; fresh sessions
  for the next slice. Third rejection, unclear intent or inaccessible sessions -> HITL.
- Preserve requested assignments separately from observed runtime metadata and
  source; retain parent/session references and access/retention limits. No invented
  IDs, secrets or raw transcripts. Reconcile interrupted work before replacement.
- Reviewers check actual artifacts and journal claims. Writers challenge feedback
  with evidence; they cannot silently dismiss rejection or extend budgets.
- Implementers do not edit tests, including fixtures/config changing the test
  contract. Stop for HITL and the correct owner; reviewers check the actual diff.
- Testing, implementation and documentation pairs own requirement/contract checks;
  QA runs slice and final assembled checks. Keep gaps visible; no auditor report
  is required. Documentation covers all affected specs, guides and instructions
  but cannot silently rewrite approved contracts.
- Behavioral expected red may precede implementation; compilation/infrastructure
  failure is not red evidence. Final applicable checks must be green. Coverage and
  mutation apply independently where existing tooling is relevant per module;
  absent tools are out of scope, not passed or blocking. No implicit tooling setup.

## Limits and maintenance

YAML/diagrams and prompt guidance are not deterministic enforcement or authenticated
approvals. Native loading, effective permissions, settings capture, session resumption,
diagram clicks/rendering and a full delegated delivery remain unverified until exercised.
The migration session's explicit `delivery-work` load probe failed; files alone do
not make it runnable. Before using these roles, confirm native skill discovery and
explicit loading in the intended runtime/session. If a required load fails, stop
affected role execution and reconcile discovery/configuration; do not substitute
reading the file or claim the skill loaded.
No custom validator/runner, fallback skill loader or inline/embedded mode is provided.
No token/cache savings are promised.

Explicit human overrides must record source/scope; material changes need revised
workflow approval. Overrides cannot waive platform restrictions or authorize fake
evidence, secrets exposure or unrelated destructive actions. No implicit push,
merge, history rewriting, archival or deployment.

Update the maintained specification for workflow/planner-handoff changes. Keep
tooling contracts outside product specs and immutable archives. The wishlist
migration cleanup removes only execution YAML/Mermaid and their plan links;
the planner context and approved feature inputs remain intact.

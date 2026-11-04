# Specification-driven development

This is the project's opt-in specification-driven delivery flow. Direct delivery
is the default unless the user explicitly selects this flow or explicitly asks to
continue an existing change package under `spec/changes/`. See the project-wide
[delivery mode rules](../AGENTS.md#delivery-modes).

Once selected, this flow's specification, design and plan approval gates apply
until its work is completed or the user explicitly changes modes. Changing modes
does not approve unresolved decisions or authorize changes to approved contracts.

## Migration status
Migration is in progress. Coverage is incomplete; specs are **not yet the
project-wide source of truth**. Read relevant code and existing documentation
alongside specs. Report conflicts and ask before making consequential decisions.
Missing specifications do not mean missing requirements.

Approved change specs define intended behavior, not proof of implementation.
Current specs become authoritative for a covered area only after its baseline
has been checked and explicitly approved. Mark incomplete coverage clearly.
Project-wide specification authority is the migration target, not today's state.

## Where to look
```text
spec/
├── domains/<domain>/spec.md       # Documented current contracts; coverage marked
├── architecture/spec.md          # Current architecture/constraints; coverage marked
├── changes/<feature>/            # Proposed or approved work, not necessarily delivered
│   ├── specification.md          # ADDED/MODIFIED/REMOVED delta + contract links
│   ├── design.md                 # Technical approach and flows
│   ├── plan.md                   # Implementation and verification tasks
│   ├── contracts/                # Canonical resulting contracts when needed
│   └── adr/<decision-name>.md     # Optional significant architectural decisions
├── archive/<seq>_<date>_<id>_<name>/ # Completed changes, immutable
├── templates/                    # Reusable document outlines
├── changelog.md                  # Only global specification change history
└── README.md                     # This workflow
```

Empty domains/change/archive folders are scaffolding, not completed baselines.
Use the files a change needs; combine small prose sections rather than repeat
them. Link instead of duplicating. Keep canonical contract artifacts separate.
Start `specification.md` with a short purpose-and-scope paragraph, normally two or
three sentences. Keep detailed requirements and rationale in their relevant sections
or ADRs.

## Workflow

The following workflow applies only after specification-driven delivery has been
selected. Its approval gates are not prerequisites for direct delivery.

```mermaid
flowchart LR
  investigate[Investigate] --> propose[Propose]
  propose --> specify[Specify]
  specify --> design[Design]
  design --> specApproval[Human spec approval]
  specApproval --> plan[Risk-first plan]
  plan --> planApproval[Human plan approval]
  planApproval --> delivery[Implement and verify]
  delivery --> finalize[Finalize current specs]
  finalize --> archive[Archive and changelog]
```

1. **Investigate:** read relevant current specs, architecture, code and existing
   docs. Separate observations from approved requirements. Clarify intent first.
2. **Propose:** clarify the intended outcome and scope with the human. Record their
   essence in the specification's short opening paragraph; put details below it.
3. **Specify:** show explicit deltas and link complete final contracts for only
   added/changed operations/resources and necessary referenced types. Omit
   unrelated unchanged operations. Use OpenAPI for HTTP, AsyncAPI/payload schemas
   for messages, `.proto` for gRPC, database schemas and structured logging
   contracts when affected. Keep artifacts inside the change folder.
4. **Design:** lead with focused Mermaid diagrams of relevant data, component and
   internal flows, then explain details. Follow the specification skill's
   [flow-diagram guidance](../.agents/skills/specification/SKILL.md#make-flows-quick-to-grasp).
   Discuss consequential ordering,
   parallelism, retries, timeouts and partial failures before committing to them.
   Add ADRs only for significant architecture, not feedback on unapproved drafts.
5. **Approve specification:** obtain explicit human approval of requirements and
   design. Finish with links to the authored files, approval state and unresolved
   risks. Approval is not proof of delivery or authority to execute.
6. **Plan and approve:** the planner owns `plan.md`. Show consequential risks and
   unknowns first; propose experiments and decision gates for human choice. Plan
   small increments with verification methods, expected evidence and stop/continue
   conditions. A feasibility PoC and gate may be the entire plan; plan the full
   sequence when confidence supports it. Obtain explicit human plan approval.
   No answer means stop; do not repeatedly seek editorial approvals.
7. **Implement and verify:** follow approved contracts. Report deviations and get
   approval rather than silently changing the design. Respect the agreed gates.
   A PoC proves only its tested assumption. If evidence invalidates the approach,
   stop dependent work, return necessary spec/design decisions for human approval,
   and replan. Remove invalid future steps from the active plan, preserve completed
   evidence, and obtain approval of materially revised plans before resuming.
8. **Finalize:** update affected current domain/architecture specs to match the
   verified result; preserve explicit gaps elsewhere. Never promote an unbuilt
   feature as current behavior.
9. **Archive and changelog:** complete the serialized procedure below together.

The [specification agent](../.opencode/agents/specification.md) owns requirements
and design; the [planner](../.opencode/agents/planner.md) owns the plan. Both stop
at their handoffs. The planner does not implement or run experiments or checks;
execution belongs to the human or a separately authorized implementation task/agent.
An approved PoC-only plan does not authorize later implementation. A scoped
experiment against a defined but provisional spec needs explicit human approval;
production delivery through this flow requires approved requirements, design and
plan. Documentation-only
restructuring is not delivery of the features described in those documents.

## Responsibilities
| Document | Content |
|---|---|
| Domain spec | Current business rules, invariants, contract links, acceptance and coverage |
| Architecture spec | Components, boundaries, communication, persistence, security, cross-cutting constraints and coverage |
| Change specification | Delta, affected current-spec links, complete resulting contract links and approval state |
| Design | Implementation approach and technical flows, not a second contract copy |
| Plan | Implementation/verification tasks and evidence |
| ADR | Context, chosen architecture, alternatives, rationale, consequences and approval evidence |
| Archive | Original completed change, including its ADRs and contract artifacts |

ADRs live only in change/archive folders. Do not duplicate them in architecture.
Name them for the feature's architectural decision, not session edits. Historical
ADRs are not automatically current rules: use current specs for documented
constraints and the changelog/archived ADRs to understand past reasoning.
Keep historical approval evidence distinct from current contracts; do not keep
a second evolving approved-proposal/package document. Do not add feature
announcements to AGENTS.md or implemented service guides.

## Archive procedure
Archive only completed, verified and finalized changes. Never modify files after
they have been archived. Do not archive in-progress migration documents.

Name: `<sequence>_<YYYY-MM-DD>_<feature-id>_<short-kebab-name>`.
Example: `0001_2026-05-25_0042_add-wishlist` (illustrative, not an assigned ID).

- Sequence is global archive order, assigned at archive time; date is archive date.
- Feature ID is the story/task identifier, independent of sequence. If it is
  unknown, ask; never invent one from the sequence or an example.
- One archive integration at a time: the operator owns the serialization from
  allocation through merge. Check the latest target branch before allocating;
  if another archive operation is active, wait. Do not allocate in parallel.
- Allocate the next unused sequence, move the complete change folder, and verify
  its relative links before freezing it. Update `spec/changelog.md` in the same
  commit/PR. Resolve sequence collisions before merge, never by editing a frozen
  archive. Archive and changelog must never be published separately.
- Changelog rows are newest first and link to the archived **folder**, not an
  individual file. No per-domain changelogs or duplicate global history.

No archive automation or distributed lock is implemented by this documentation.
The serialized integration rule must also be honored by future automation.

## Agent delivery workflow

Specifications and plans are human-facing. Use progressive reading: purpose,
scope and high-level flows first, lower-level requirements and technical detail
afterward. A reader with the specification must understand the plan's delivery
order, outcomes, completion criteria and decisions without reading agent context.
Each plan increment has one completion checkbox, checked only against supporting
reviewed/accepted evidence; detailed execution state remains in workflow records.

The [workflow specification](../docs/agent/workflow/specification.md) records agreed
direction, rationale, open decisions and implementation status. Update it whenever
the workflow or planner handoff changes. Thin specialist agents explicitly load
portable skills from `.agents/skills/`; orchestrator and explorer are self-contained.
The document is a maintained specification, not a runtime dependency.
The planner preserves discovery in `workflow/context.md` inside the owning change,
using [the context template](templates/workflow-context.md). Context maps are
for agents, not required human reading; identify that audience and the planner as
the initial producer in their introduction. Authorized enrichment may maintain them.
They are navigation aids, not requirements or delivery evidence. Plans support vertical,
component-first or hybrid increments and ordinary delivery, PoCs or mixed work.
Agent-led orchestration requires separate human workflow/subflow authorization;
approved plans alone do not authorize delegation. See the
[usage guide](../docs/agent/workflow/README.md) for profiles and entry points. This is not
an autonomous runner or tamper-proof enforcement of agent behavior.
Skills also support direct human-managed execution and handoffs without workflow YAML;
same-session self-review does not satisfy independent review.
Workflow proposals show agent, harness, provider/model and thinking assignments;
execution records preserve observed settings and session retrieval references
separately from those plans.
The maintained tooling contract lives outside product `spec/`; execution artifacts
for each feature stay under that feature's `workflow/` directory.

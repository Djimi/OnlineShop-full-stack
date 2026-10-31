# <Feature> — implementation and verification plan

Status: DRAFT / BLOCKED / APPROVED. Approval is not completion or execution authority.
<Link the specification/design and their approval states; record explicit plan
approval and its scope only when supplied. Omit irrelevant sections below.>

<Audience: humans. Start with a short scope and delivery roadmap, then active
issues and short increment cards; progressively link deeper detail. A reader of
the specification must understand the high-level plan without the agent context map.
Treat this template as a content checklist, not a mandatory field dump.>

## Risks and unknowns first
<None, or stable risk IDs with uncertainty, existing evidence, consequence of being
wrong, and dependent work. Distinguish intent questions from factual unknowns.>

## Proposed experiments and decision gates
<For each material unknown, compare a PoC with checking inside a delivery increment
or other useful alternatives. Record the human's choice and gate placement;
proposals and unanswered questions remain unapproved.>

## Iterative steps
<Plan only as far as confidence supports. A feasibility PoC plus a decision gate
may be the entire plan. Otherwise order verifiable increments by risk/dependency.>

### Decomposition and context handoff
<Before the steps, explain vertical/component-first/hybrid decomposition and why
it avoids unnecessary rework. Link workflow/context.md using workflow-context.md
as its template. Keep task IDs, dependencies, verification and human gates explicit.
Delivery specialists are sequential; focused read-only explorers are the exception.
Workflow, slice and subflow approval precede affected execution.>

### <Step ID — experiment or delivery increment>
- [ ] Complete — <check only against reviewed/accepted completion evidence; link it>
- Objective: <linked requirement/contract or risk ID>
- Dependencies and assumptions: <including any prerequisite approval/gate>
- Bounded work: <what a separately authorized executor will do>
- Component tasks: <stable IDs, scope, dependencies and ownership boundaries;
  one or several implementers as justified, not automatically one per component>
- Context: <relevant section of workflow/context.md>
- Verification: <method, prerequisites, pass/fail criteria, expected evidence>
- Test applicability: <existing coverage, needed levels and reasons for omissions;
  assembled-flow verification even for component-first delivery>
- Stop/continue: <failure/inconclusive response and any agreed human gate>
- PoC only: <hypothesis, representative conditions, agreed time/resource limit,
  limits of the proof, and artifact disposal/reuse decision>

## Actual evidence
<Actual results only: step ID, source, observed result and supporting evidence.
Distinguish reported from directly inspected results. Planned checks are not proof;
a passing PoC is not production readiness. Preserve completed evidence on replanning.>

## Blockers and replanning
<None, or unresolved/deferred choices, failed assumptions, affected decisions and
spec/design changes requiring human approval. Remove invalid future steps from the
active sequence and briefly explain their withdrawal. Material revisions return
to DRAFT/BLOCKED for approval; prior evidence does not prove a replacement design.>

## Delivery finalization handoff
<Include only when delivery is planned; these are executor tasks, not planner actions.>
- [ ] Update affected current specs after verified delivery; preserve gaps.
- [ ] Archive and update global changelog together using the serialized workflow.

## Execution handoff
<Approved plan/specification/design references, decomposition, first task, context
map and expected evidence. Plan approval is not delegation approval. Agent workflow
execution requires compatibility preflight, YAML-derived Mermaid and explicit human
workflow/subflow authorization. The orchestrator maintains YAML/Mermaid directly;
do not duplicate runtime state in the plan.>
<Default each slice to reviewed low-level design, combined applicable testing,
reviewed implementation, green checks, reviewed documentation and QA; final
assembled QA follows all slices. Link the shared workflow policy, not a copied
procedure. Explicit level skills preserve unit/integration/E2E and manual UI scope.>

### Execution tracking
<Once created, link workflow/workflow.yaml and workflow/workflow.mmd here. Do not
duplicate status. The orchestrator records the input baseline and approved revision.>

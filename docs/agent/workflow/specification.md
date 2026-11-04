# Agent delivery workflow — specification and decisions

**Status:** static skills-first migration implemented and independently approved
in round 2; see [verification evidence](artifacts/skills-migration-verification.md)
and [review](artifacts/skills-migration-review.md). The migration session's required
skill-load probe failed; native role execution is blocked pending discovery/loading
reconciliation. A full delegated delivery run remains unverified.

## Purpose

Coordinate bounded work from an approved feature specification and plan.
Use independent review and explicit human control.

This workflow belongs to the opt-in specification-driven delivery mode defined
by the project-wide [delivery mode rules](../../../AGENTS.md#delivery-modes). It is
not a prerequisite for direct delivery. Selecting it does not weaken any approval
gate in this document.

- This document specifies the workflow for maintainers.
- Specialist skills own operating rules; thin agents explicitly load them.
- Orchestrator and explorer retain self-contained procedures.
- Agents still read their assigned feature specifications, contracts and plans.
- Update this document when workflow behavior or responsibilities change.

## Authority and boundaries

- The orchestrator manages procedure. It does not implement or technically review work.
- It maintains YAML and derives Mermaid after every recorded change.
- No custom validator, runner or dependency installation is required.
- Prompts guide the procedure. There is no automated enforcement.
- Agents record approvals and state. Those records are not authenticated.
- Diagrams are snapshots, not live monitoring or proof of correctness.
- Approved feature contracts define intended behavior.
- Incomplete current specifications are not automatically project-wide authoritative.

Conflicting requirements or missing consequential decisions → `HITL-checkpoint`.
Affected work stops until the human decides.
No answer, dismissal or ambiguity is not approval.

## Flow

```mermaid
flowchart TD
  inputs[Approved feature specification, design and plan] --> prepare[Prepare YAML and derive Mermaid]
  prepare --> human[HITL: approve workflow revision]
  human --> context[Optional authorized shared preparation]
  context --> slice[HITL: approve slice]
  slice --> design[Approved design subflow: writer and independent reviewer]
  design --> tests[Approved combined testing subflow: applicable unit, integration, E2E levels]
  tests --> code[Approved implementation subflow: writer and independent reviewer]
  code --> green[Applicable checks green]
  green --> docs[Approved documentation subflow: writer and independent reviewer]
  docs --> qa[Approved slice QA]
  qa -->|Next slice| slice
  qa -->|All slices done| verify[Approved final assembled QA and full applicable checks]
  verify --> accept[Final human acceptance]
  context -.-> contracts[Contract testing: explicitly deferred]
```

### Human gates

1. Approve the workflow revision before execution.
2. Approve useful preparation subflows separately.
3. Approve each slice and each design, testing, implementation, documentation and QA subflow.
4. Approve final assembled/full QA separately. No default separate compliance audit.
5. Give explicit final acceptance.

Internal writer/reviewer rounds run within their approved subflow scope.

### Review loops

- Maximum: three rounds per writer/reviewer pair.
- Round one is the initial write/review.
- At most two revision/review rounds follow.
- Approval ends the loop early.
- Third rejection → HITL. Do not extend the loop or waive findings silently.
- Resume the same distinct writer and reviewer sessions within a slice; start fresh
  role sessions for the next slice. Reconcile inaccessible sessions before replacement.
- Writers verify feedback and return evidence-backed disputes, not unilateral dismissal.
- Reviewers inspect actual artifacts and writer journal claims. False implemented,
  tested, fixed or passed claims are findings ranked by consequence, not assumed intent.

### Scheduling and skips

- Delivery specialists remain sequential.
- Any parent may delegate authorized focused explorer investigations concurrently
  where supported, without a fixed numerical cap or wasteful duplicate work.
- Explorers are read-only, safe-public/local-boundary investigators; no edits,
  commits, service startup, live authenticated actions, human decisions or children.
- GET is not inherently safe; keep secrets out and verify sources, not agreement.
- Planner-proposed skips need reasons and workflow approval.
- Newly discovered skips need HITL.
- Show skipped/deferred stages. Never report them as passed.
- Do not force PoCs or non-code work through irrelevant production stages.

## Shared task context

- The optional project skill [work-dir](../../../.agents/skills/work-dir/SKILL.md)
  keeps decisions, completed work and links in a user-selected folder across sessions.
- Invoking it activates its mandatory selection and index-reading gate. Without
  a supplied or session-selected folder, ask the user and stop task work.
  Read the existing index fully or create it once the folder is resolved.
  Confirm the folder and index status; failed reads or creation block work.
  Editing the skill does not activate it.
- Each session selects the folder and reads prior context; delegated agents receive
  its path from their parent. A missing folder requires approval before creation.
- Sessions and delegates must read an existing `INDEX.md` before other task context
  or work. It links every file in the folder tree except itself, with relative
  Markdown links and short purpose descriptions. Keep this inventory current.
- Existing specs and plans keep their organization. Empty folders allow freely
  organized notes with `INDEX.md` as the entry point. Existing delivery gates and
  canonical report destinations still apply.
- This is instruction-based coordination, without file locking or automatic
  activation in other sessions. Static validation does not prove multi-session use.

## Planning and ownership

### Human-readable planning handoff

- Specifications and plans are human-facing: purpose/scope and high-level flows
  come first, followed progressively by lower-level detail. A reader familiar with
  the specification must understand the high-level plan without the agent context map.
- Each increment has one completion checkbox, checked only with supporting
  reviewed/accepted evidence, not plan approval. Detailed execution state remains
  authoritative in workflow records; link evidence instead of duplicating step status.
- The plan is a delivery roadmap, not a combined policy manual and test schedule.
- Start with status/revision, short scope and a sequence of increments/human gates.
  Show active blockers and consequential choices next, before task details.
- Use short increment cards: outcome, bounded work, observable completion criteria,
  dependencies and specific detail links. Keep stable task IDs and ownership scopes.
- Keep material stop conditions and human gates visible; preserve full traceability,
  prerequisites, test applicability and proof limits in cards or linked sections.
- Link canonical acceptance criteria/contracts for detailed scenarios. Keep code
  navigation and additional planned verification detail in the context map, clearly
  distinguished from observed evidence. Do not create competing requirements.
- Link shared policies once, keep history below active work, and link runtime records
  rather than duplicating status/evidence. Avoid dense tables or extra files solely
  to shorten the plan. Templates are content checklists, not mandatory field dumps.
- Before approval, the roadmap, next human decision and increment completion criteria
  must be understandable without reading implementation/test-schedule details.
- Target roughly 60–100 words per increment card and 800 words of main narrative
  for an ordinary multi-increment plan, allowing justified exceptions for consequential
  conditions. Use short sentences and behavior-level language for a reader familiar
  with the specification but not the implementation. Move technical matrices and
  long traceability lists to specific supporting sections, not compressed jargon.
- Summarize active risks by consequence and resolving increment; link their evidence.
  Keep resolved issues/history out of active issues, state authority limits once,
  and do not append shared workflow/replanning instructions to the plan.

### Choose increments

- Support ordinary delivery, PoCs and mixed plans.
- Choose vertical, component-first or hybrid work based on dependencies and rework risk.
- Do not manufacture vertical slices with fake behavior or repeated rewrites.
- Verify the assembled flow even when implementation is component-first.
- Use several component implementers/reviewers within an increment when justified.
- Do not mechanically assign one agent per component.
- Keep each service's instructions independent.

### Define each task

- Stable ID and bounded scope.
- Requirement/contract or risk links.
- Dependencies.
- Verification method and expected evidence.
- Stop conditions.

### Preserve useful context

- The planner owns the plan and initial context map.
- The context map is for agents, not required human reading. Its introduction names
  the planner as initial producer and authorized context enrichment as a later
  maintainer. Keep human-facing scope, outcomes, criteria and decisions in specs/plans.
- It does not execute, delegate or write runtime state.
- The map records the known revision and relevant local changes.
- Include instructions, contracts, flows, paths/symbols, coverage, gaps and unknowns.
- Treat the map as navigation, not proof.
- Workers check freshness and receive relevant intervening outputs.
- Authorize optional enrichment only when useful.
- Explorer findings are read-only returns; parents retain useful evidence in their
  journals/reports. Authorized context enrichment may maintain the map.

## Execution records

Each change keeps its execution history beside its approved inputs:

```text
spec/changes/<feature>/
  specification.md
  design.md
  plan.md
  workflow/
    context.md
    workflow.yaml
    workflow.mmd
    artifacts/
```

- The plan links to YAML and Mermaid. Do not duplicate runtime state in the plan.
- YAML links to canonical feature inputs and every attempt's outputs.
- Keep this tooling specification outside product `spec/` and immutable archives.

### Workflow record

- Revision, input paths and known baseline.
- Sequential delivery policy with the focused explorer exception.
- Planned execution assignments for the coordinator and each agent step.
- Coordinator runtime identity and session/retrieval reference, when exposed.
- Explicit approval and available source reference.
- Final human acceptance, separate from reviews and test success.

### Propose execution assignments

Before approval, show who will do each step and how it will run. Store assignments
in YAML and include a concise step-to-assignment summary in the workflow proposal.
Reuse named assignments rather than repeating identical settings.

Each assignment identifies:

- Agent profile/role and a short selection reason.
- Execution runtime.
- Model developer, serving provider/route and exact provider/model ID.
- Native thinking level/variant, including whether explicit or inherited.

These are separate dimensions: the same model through two serving providers may
have different settings. A provider route does not identify the execution runtime.
Do not translate thinking labels into a supposedly equivalent cross-provider scale.
Record unsupported controls and unknown defaults explicitly.

Discover valid IDs and available settings through the active harness. Profiles do
not pin models; inheritance remains possible but must be visible in the proposal.
Cover permitted explorer investigations too. Human-only/skipped/deferred steps do
not need model assignments. No worker may silently choose a different assignment.

Check whether the delegation interface can apply the proposed harness/settings.
Unsupported selections → HITL with supported alternatives, not silent fallback.
Changes to approved harness, provider/model or thinking policy require a new
workflow revision and approval before affected work. This is not a cross-harness
launcher or authority to install tooling.

### Subflow record

- Stable ID and plan-task reference.
- Dependencies and human gate.
- Three-round limit and steps/transitions.
- Status, current step and approval record.
- Each agent step references its planned execution assignment.

### Attempt record

- Agent, step and round.
- Approved assignment reference and requested settings, separate from observed
  harness, provider/model and thinking metadata with its source.
- Runtime/session ID and parent session/attempt links, including explorer children.
- Non-secret retrieval locator: workspace/project plus native session reference or
  retained transcript path. Record unknown/unavailable values with reasons and
  access/retention limits. Never infer observed settings from planned assignments.
- Status/outcome and output links.
- Earlier reports and rejected rounds. Do not overwrite history.
- Fresh actual starting/ending commits and produced commits per resumed round;
  reviewed work range if distinct from report-only commits; journal/evidence paths;
  known uncommitted changes or commit failure/unknown reason. Intervening commits
  mean the next start is not necessarily the previous writer end.

Capture returned session references immediately and preserve them on completion,
interruption, replacement and resumption, even if no report was produced. The
parent returns child metadata to the orchestrator; workers do not edit workflow state.
Record the coordinator's session too when exposed. A locator supports investigation
but does not guarantee transcript access or retention. Do not copy raw transcripts,
credentials or sensitive prompts into workflow records.

### Status, notes and diagram

- Use stable, readable fields. There is no machine-enforced schema.
- Statuses: pending, running, awaiting human, completed, skipped, blocked, interrupted.
- Verdicts: approved, rejected, unresolved.
- Completed writing may still have expected-red tests. It is not approval or a test pass.

#### Notes

- Attach notes to a workflow, subflow, step or attempt.
- Record human/agent author, source, text and optional artifact.
- Notes are not approvals, verdicts or hidden requirements.
- Keep detailed findings in linked files.

#### Diagram

- Derive it solely from YAML after every recorded state change.
- Group slices/subflows with readable titles and stable IDs, role/session boundaries
  and applicable test levels under combined ownership. Label current status/round/max.
- Show writer → reviewer, APPROVED → next stage, REJECTED → same writer within
  budget, third rejection/unclear intent → HITL, all human gates, slice/final QA and acceptance.
- Show deferred/skipped stages, especially contract tests; skipped stages are dashed.
- Derive clickable plan/design/contract and existing journal/report links from YAML.
  Never invent file links. Use rendering-context-relative paths; restricted clicks
  need an explicit limitation and adjacent normal Markdown links.
- Do not maintain its structure independently.
- Consistency is agent-maintained, not deterministically guaranteed.

| State | Appearance |
|---|---|
| Pending | Gray |
| Running | Blue |
| Completed | Green |
| Awaiting human | Yellow |
| Blocked | Red |
| Skipped | Dashed |

Always show text status as well as color.

## Delegation and review

### Assign work and inspect evidence

Every delegation includes:

- Scope and task/subflow/step/round.
- Feature inputs and relevant context.
- Prior findings.
- Approved execution assignment and any required child-investigation assignment.
- Exact unique report path under `workflow/artifacts/`.
- Exact journal path, one per role per slice, reused for appended round sections.

Missing scope or report path → block. Do not invent a task.

Workers report even when blocked. Each report includes:

- Requirement links and changes/observations.
- Commands actually run.
- Expected versus observed results.
- Evidence, findings and outcome.

Reviewers:

- Inspect actual artifacts and specification, not only summaries.
- Rank findings by severity.
- Give concrete paths, consequences and expected verification.
- Do not implement fixes.

The orchestrator checks procedure and output presence.
Reviewers assess technical correctness.
Keep chat handoffs concise.

### Keep authority bounded

Without separate authority, workers must not:

- Edit state or approvals.
- Change approved requirements.
- Push, rewrite history, archive or deploy.
- Call live application/cloud systems.

Public documentation research must not transmit repository-sensitive data.
Only the orchestrator asks the human.
Workers return decision needs to their parent.

### Skills, manual use and commits

- Canonical portable procedures live in `.agents/skills/<id>/SKILL.md`; wrappers
  retain role, required loading and adapter metadata/permissions only.
- The specification author's skill is self-contained, restored from the agent body
  at `1419938` with harness-neutral tool references, then revised to describe its
  output files rather than downstream agent handoffs. Its wrapper loads only
  `specification`; support and test-level skill loads are no longer prerequisites
  for that role. Review and planning retain their own required loads.
- Native skill loading is required. Unavailable required skills/capabilities block;
  no fallback file-loading system or inline/embedded execution mode is provided.
- Direct human invocation supplies scope, contracts/inputs, reporting destination
  and decision authority. No YAML, fabricated workflow IDs or session records are
  required. Manual roles ask the human; delegated roles escalate through their parent.
- Review in the author's existing session is not independent review. Use separate
  execution where independence is required; a skill does not create isolation.
- Delivery roles, reviewers, documentation roles and QA commit assigned work/reports
  by default. Reviewers commit reports/journals only, never partner fixes. Inspect
  starting state, stage only assigned changes, run required checks, no empty commits.
- Append journals before committing: role/scope/round, inputs, changed paths,
  feedback dispositions/evidence, fixes, actual commands and expected/observed results,
  gaps, interruptions, next handoff and available non-secret retrieval references.
  Preserve history; concise summaries may change. No commit hashes in journals.
- Workers return actual start/end/produced commits and known uncommitted state;
  the orchestrator owns YAML metadata. Unknown beats invented state.
- Specification/planning roles retain existing ownership, approvals and commit
  authorization. They do not inherit delivery journaling or automatic commits.
- Coordinator state updates have no new automatic commit authority. No implicit
  amendments, squash/reset, push, archival or deployment.

### Distributed compliance and QA

- Testing pair traces requirements/contracts to tests; implementation pair checks
  approved intent against actual behavior; documentation pair checks all affected
  specs/contracts, guides and agent/skill instructions against verified results.
- QA executes applicable checks per slice and across the final assembled result,
  starting owned isolated local components when needed. Image builds and reports
  alone do not prove success. Record environment, commands, results, effects and gaps.
- Keep requirement → paths/tests → evidence → satisfied/gap/unknown traceability.
  No requirement loses an owner when the separate auditor stage is retired.
- QA routes failures back to the proper bounded pair, reopening affected dependents;
  it does not fix code/tests. Preserve earlier audit evidence.
- Documentation covers all affected documents, but cannot silently rewrite approved
  contracts to match a bug; return changes to the human/owner.
- Implementers must not edit tests. Required test/design changes stop affected work
  for evidence, HITL and explicit authority with the correct owner. Ordinary
  implementation approval is insufficient. Code review checks actual diff including
  deleted/renamed/disabled/weakened tests and fixtures/config changing test contracts.

## Testing requirements

Follow [the testing strategy](../../TESTING_STRATEGY.md).

### Test behavior at the right level

- Inspect existing coverage first.
- Use the fastest reliable level.
- Keep tests independent and deterministic.
- Avoid redundant layers and delegation-only mocks/counts.
- E2E and Spring integration tests use real protocols/HTTP, not production internals.
- Use Testcontainers/local dependencies and isolated temporary directories.
- Substitute unavailable external systems at controlled boundaries.
- Assert meaningful side effects. Never call live cloud systems for test evidence.

### Record red and green honestly

- Observe expected behavioral red for missing functionality.
- Expect green for each implemented part.
- Compilation/infrastructure failures do not prove expected red.
- Explicit red test-first commits are permitted, not arbitrary failures.
- Delivery commit authority follows the scoped policy above, not merely a red result.
- Final applicable verification must be green.

### Verify low-level tests and mutation results

- Apply coverage and mutation checks independently per affected module only where
  the relevant tooling already exists, unless the human explicitly requests setup.
- Record absent-tool checks as out of scope, not passed or blocking. This is the
  agreed applicability rule, not a newly discovered skip requiring another decision.
- Do not introduce tooling or setup tasks implicitly; ordinary plan/workflow
  approval is not an explicit setup request. Existing-tool failures remain findings.
- Combined testing writers own unit tests, justified slice tests and explicitly requested
  PIT setup or scoped configuration of existing tooling.
- Setup alone is not a passing mutation result.
- Java mutation score must be strictly >80% per applicable class and overall.
- Unit-code coverage has a separate >90% target.
- Improve tests for meaningful live mutants.
- Record intentional survivors in `workflow/artifacts/mutation-survivors.md`.
- Include each survivor's identity, rationale and evidence.
- Reviewers validate the rationale. Survivors still count in the score.
- Unmet gates → HITL. Do not silently exclude mutants.

### Defer contract testing explicitly

- Keep a visible deferred stage. Add no contract tests/tools initially.
- Track provider/specification conformance and consumer/provider compatibility in
  [Concepts to Try](../../CONCEPTS_TO_TRY.md#contract-testing).

## Revisions and interruption

### Changed inputs or procedure

1. Record a new workflow revision for material changes.
2. Obtain renewed approval before affected work resumes.
3. Reopen affected stages and downstream dependents, not the entire pipeline by default.
4. Retain unaffected evidence only with human reaffirmation.
5. Label that evidence retained, not rerun.

### Interrupted work

- Reconcile agents and side effects before resuming or replacing work.
- Apply this rule after revisions too.
- Do not hide uncertainty by resetting history or launching duplicates.
- Preserve prior evidence. Report uncertainty honestly.

### Explicit human overrides

Defaults for roles, ordering, gates, budgets and commits may be explicitly overridden.
Record source/scope; material workflow changes need revised-definition approval before
execution. Silence or permission prompts are not overrides. No override grants absent
capabilities, supersedes platform restrictions, fabricates evidence, exposes secrets
or implicitly authorizes unrelated destructive actions.

## Decision record

Source: human workflow-design conversation.
Earlier decisions remain unless explicitly superseded.
This record explains rationale; it is not a second contract.

| ID | Decision | Reason/status |
|---|---|---|
| D1 | Separate orchestration and technical review | Keep coordinator context bounded |
| D2 | YAML-derived Mermaid and mandatory human approval | Review the procedure before execution |
| D3 | Sequential now; represent dependencies for future parallelism | Delivery remains sequential; explorer exception added by D24 |
| D4 | Task-dependent vertical/component/hybrid decomposition | Avoid artificial rewrites and late integration surprises |
| D5 | Shared preparation, bounded increment loops | Do not multiply the entire pipeline per slice |
| D6 | Multiple component implementers where justified | Bound ownership without requiring parallel execution |
| D7 | Initial planner context plus optional enrichment | Reuse discovery; workers verify freshness |
| D8 | Build incrementally; maintain workflow specification | Make decisions and limitations visible |
| D9 | Human-approved subflows, at most three automatic review rounds | Control cost without prompting per handoff |
| D10 | Real-protocol red→green high-level tests | Prove behavior without internal coupling |
| D11 | Defer both contract-testing approaches | Keep future work explicit |
| D12 | Review and retain intentional-survivor rationale | Avoid unreviewed exclusions/repeated rediscovery |
| D13 | Allow explicit expected-red test-first commits | Preserve test-first evidence, not arbitrary failures |
| D14 | >80% mutation score; survivors remain in score | Separate effectiveness from code coverage |
| D15 | Initially agent-led execution with validation tooling | Superseded by D19; no deterministic runner was selected |
| D16 | Record explicit human answers and available source references | Traceable, not authenticated approvals |
| D17 | Maintained tooling spec under docs/agent/workflow | Separate tooling from product contracts |
| D18 | Full explained design and human/agent notes approved | Tooling portion subsequently superseded by D19 |
| D19 | Remove bespoke tool, dependency, tests and setup | Human: too much code/cost for current needs; agents maintain files directly |
| D20 | Self-contained agent mindset/rules; no workflow-doc loading | Specialist packaging superseded by D24; maintained docs remain non-runtime |
| D21 | Coverage/mutation checks only where relevant tooling exists per module, unless setup is explicitly requested | Missing tooling is out of scope, not a delivery blocker; applicable thresholds remain unchanged |
| D22 | Roadmap-first plans with short increment cards and linked execution detail | Human-readable delivery sequence without losing traceability, gates or verification requirements |
| D23 | Propose agent/harness/provider/model/thinking assignments before workflow approval; preserve actual settings and session locators per attempt | Human: make execution choices visible and support later workflow investigations without confusing requested settings with observed runtime metadata |
| D24 | Portable skills with thin specialist wrappers; self-contained coordinator/explorer | Human-approved migration handoff; explicit native loads, manual use, no inline selector |
| D25 | Per-slice design, combined testing pair, code pair, green checks, documentation pair and QA; final assembled QA | Slice and subflow gates; distributed compliance replaces mandatory separate audit |
| D26 | Delivery-role journals and scoped commits; metadata in YAML, no hashes in journals | Preserve rounds/recovery, reuse role sessions within a slice; spec/planning exempt |
| D27 | Project-wide safe explorer delegation, concurrent where useful | Read-only non-recursive exception, not parallel delivery authority |
| D28 | Harness-neutral instructions/docs; shared skills under `.agents/skills/` | Human correction during migration; adapter configuration and verified runtime details stay separate |
| D29 | Restore the pre-migration specification author procedure inside one self-contained skill | Human requested the old agent content in the skill; later additions remain for discussion before adoption |
| D30 | Describe specification authoring through its output files, without downstream agent references | Human requested file-focused scope instead of planner-agent coupling; planning and execution remain separate responsibilities |
| D31 | Put brief purpose and scope in the specification | Human requested a short opening; detailed requirements and rationale stay in their relevant sections or ADRs |
| D32 | Use focused Mermaid diagrams as quick-grasp views of specified flows; place this cross-cutting guidance before the procedure | Human requested relevant data, component and internal flows with useful contract details; omit unrelated interfaces and keep full contracts canonical |

## Verification status

- Readability trial: two fresh general subagents read the planner profile and rewrote
  the wishlist plan into temporary files outside the repository. Round 1 remained
  dense; generic sentence/card budgets and plain-language rules were added. Round 2
  passed a separate specification-reviewer assessment of readability and preserved
  scope, with minor shorthand/identifier/handoff polish findings. This tests prompt
  guidance, not native planner-profile loading, permissions or human usability.
  Temporary drafts/review notes are under `/tmp/opencode/planner-readability-round-1/`
  and `/tmp/opencode/planner-readability-round-2/`; they are not durable delivery evidence.
- Removed automation and its test counts are not current evidence.
- Check wrappers for explicit skill loads, preserved responsibilities, permissions and handoffs.
- Check links and confirm removed-tool references are absent.
- Execution-assignment and session-traceability guidance is present in the
  coordinator/parent instructions and usage guide. Runtime setting selection,
  metadata capture, transcript retrieval and cross-harness execution remain unverified.

Do not claim these have been verified without actually exercising them:

- Native profile and required skill loading.
- Effective runtime permissions.
- Mermaid visual rendering.
- An assembled delegated workflow.

# Agent delivery workflow — specification and decisions

**Status:** prompt-driven agent profiles implemented.
An actual delegated OpenCode delivery run remains unverified.

## Purpose

Coordinate bounded work from an approved feature specification and plan.
Use independent review and explicit human control.

- This document specifies the workflow for maintainers.
- Each agent prompt contains its own mindset and operating rules.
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
  human --> context[Optional authorized context enrichment]
  context --> e2e[E2E test preparation and review]
  e2e --> integration[Integration test preparation and review]
  integration --> contracts[Contract testing: explicitly deferred]
  contracts --> design[Low-level design and review]
  design --> tests[Increment unit/slice tests and PIT preparation/review]
  tests --> code[Bounded component implementation and review]
  code --> assembled[Assembled-flow verification]
  assembled -->|Next increment| tests
  assembled -->|All increments done| verify[Full applicable verification]
  verify --> audit[Specification-compliance audit]
  audit --> docs[Documentation update and review]
  docs --> accept[Final human acceptance]
```

### Human gates

1. Approve the workflow revision before execution.
2. Approve each preparation subflow separately.
3. For each increment, approve low-level testing, then component implementation.
4. Approve full verification, compliance and documentation as separate subflows.
5. Give explicit final acceptance.

Internal writer/reviewer rounds run within their approved subflow scope.

### Review loops

- Maximum: three rounds per writer/reviewer pair.
- Round one is the initial write/review.
- At most two revision/review rounds follow.
- Approval ends the loop early.
- Third rejection → HITL. Do not extend the loop or waive findings silently.

### Scheduling and skips

- Run all delegation sequentially, including independent tasks.
- Record dependencies for potential future parallelism. Do not enable it now.
- Only the compliance auditor may delegate sequential report-only investigation.
- Keep those investigations within the approved audit scope.
- Planner-proposed skips need reasons and workflow approval.
- Newly discovered skips need HITL.
- Show skipped/deferred stages. Never report them as passed.
- Do not force PoCs or non-code work through irrelevant production stages.

## Planning and ownership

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
- It does not execute, delegate or write runtime state.
- The map records the known revision and relevant local changes.
- Include instructions, contracts, flows, paths/symbols, coverage, gaps and unknowns.
- Treat the map as navigation, not proof.
- Workers check freshness and receive relevant intervening outputs.
- Authorize optional enrichment only when useful.
- Auditor investigations produce reports, not context-map edits.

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
- Sequential execution policy.
- Explicit approval and available source reference.
- Final human acceptance, separate from reviews and test success.

### Subflow record

- Stable ID and plan-task reference.
- Dependencies and human gate.
- Three-round limit and steps/transitions.
- Status, current step and approval record.

### Attempt record

- Agent, step and round.
- Session reference, when known.
- Status/outcome and output links.
- Earlier reports and rejected rounds. Do not overwrite history.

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
- Group steps by subflow. Label status and round.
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
- Exact unique report path under `workflow/artifacts/`.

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
- Commit, push, archive or deploy.
- Call live application/cloud systems.

Public documentation research must not transmit repository-sensitive data.
Only the orchestrator asks the human.
Workers return decision needs to their parent.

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
- This policy does not give workers commit authority.
- Final applicable verification must be green.

### Verify low-level tests and mutation results

- Low-level writers own unit tests, justified slice tests and applicable PIT setup.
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

## Decision record

Source: human workflow-design conversation.
Earlier decisions remain unless explicitly superseded.
This record explains rationale; it is not a second contract.

| ID | Decision | Reason/status |
|---|---|---|
| D1 | Separate orchestration and technical review | Keep coordinator context bounded |
| D2 | YAML-derived Mermaid and mandatory human approval | Review the procedure before execution |
| D3 | Sequential now; represent dependencies for future parallelism | Limit coordination risk |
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
| D20 | Self-contained agent mindset/rules; no workflow-doc loading | Human: docs specify the workflow, not runtime prompt dependencies |

## Verification status

- Removed automation and its test counts are not current evidence.
- Check prompts for self-contained responsibilities, permissions and report handoffs.
- Check links and confirm removed-tool references are absent.

Do not claim these have been verified without actually exercising them:

- OpenCode profile loading.
- Effective runtime permissions.
- Mermaid visual rendering.
- An assembled delegated workflow.

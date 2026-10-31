# Agent delivery workflow

## What this is

An agent-led delivery procedure with human approval and independent review.

- YAML records the execution history.
- Mermaid shows the workflow and its recorded state.
- The orchestrator maintains both files directly.
- No custom tool, validator, runner or dependency installation is required.
- Prompts guide the procedure. Automation does not enforce it.

- [Specification and decisions](specification.md): maintained behavior and rationale.

Agent prompts contain their own operating rules.
These documents specify the workflow for maintainers.

## Start from approved inputs

1. Approve the feature specification and design.
2. Use `planner` to prepare bounded tasks and context references:
   - `spec/changes/<feature>/plan.md`
   - `spec/changes/<feature>/workflow/context.md`
3. Approve the plan. This does not authorize execution.
4. Select `workflow/orchestrator` and provide the approved input paths.
5. Review its YAML, derived Mermaid and proposed agent assignments (harness,
   provider/model and thinking level per step). Approve the workflow revision.
6. Authorize each new subflow separately.

Writer/reviewer rounds run within the approved subflow.
Routine handoffs inside that scope need no additional approval.

```mermaid
flowchart LR
  inputs[Approved inputs] --> planner[Planner handoff]
  planner --> workflow[YAML and Mermaid]
  workflow --> human[Human approval]
  human --> subflow[Approved subflow]
  subflow --> reports[Attempts and evidence]
  reports --> gate[Next human gate]
```

## Agent catalog

- Profiles live under `.opencode/agents/workflow/`.
- Agent IDs use the `workflow/` prefix.
- Profiles do not pin provider/model IDs. The orchestrator proposes explicit or
  visibly inherited assignments before approval and checks runtime support.
- Keep model developer, serving provider and harness separate. For example,
  DeepSeek through DeepInfra is not the same route as DeepSeek through OpenCode;
  neither route alone identifies the harness (OpenCode, Codex, etc.).
- Thinking levels use each harness/provider's native setting. Unsupported or
  unknown settings are explicit, not guessed equivalents.

| Responsibility | Profile IDs |
|---|---|
| Coordinate procedure | `workflow/orchestrator` |
| Optional focused discovery | `workflow/context` |
| E2E preparation/review | `workflow/e2e-writer`, `workflow/e2e-reviewer` |
| Integration preparation/review | `workflow/integration-writer`, `workflow/integration-reviewer` |
| Low-level design/review | `workflow/low-level-designer`, `workflow/design-reviewer` |
| Unit/slice/PIT preparation/review | `workflow/low-level-test-writer`, `workflow/low-level-test-reviewer` |
| Bounded component implementation/review | `workflow/implementer`, `workflow/code-reviewer` |
| Assembled/full verification | `workflow/verifier` |
| Specification audit | `workflow/compliance-auditor` |
| Documentation update/review | `workflow/documentation-writer`, `workflow/documentation-reviewer` |

### Delegation boundaries

- The compliance auditor may delegate sequential read-only context investigation.
- Other workers do not delegate.
- Reviewers inspect actual code, tests and evidence. Summaries alone are not proof.
- Shell execution remains permission-controlled.
- Permission prompts do not replace workflow approval.

## Execution artifacts

Each change keeps a `workflow/` directory beside its plan:

| Path | Purpose |
|---|---|
| `context.md` | Repository navigation and observations |
| `workflow.yaml` | Procedure, approvals and execution history |
| `workflow.mmd` | Diagram derived from YAML |
| `artifacts/` | Reports, reviews and evidence |

- The plan links to YAML and Mermaid. No extra index is needed.
- YAML links to feature inputs and each attempt's outputs.
- YAML holds planned assignments and separate observed settings/session references,
  including the coordinator and auditor child investigations. Each session has a
  non-secret retrieval locator or an explicit availability/access limitation.
- Preserve every attempt for investigations; a session ID alone does not guarantee
  access or retention. Do not copy raw transcripts or secrets into workflow records.
- Completed writing does not mean tests passed or a reviewer approved.
- Expected-red tests are valid before implementation.
- Final applicable verification must be green.
- Coverage/mutation checks apply only where the relevant tooling already exists
  per module. Otherwise they are out of scope unless setup is explicitly requested.
- Contract testing remains visibly deferred initially.

## Maintenance and limitations

- Update the specification when workflow behavior changes.
- Keep tooling rules out of product domain specifications.
- Do not modify immutable product archives.
- Use one orchestrator per execution.
- Treat diagrams as snapshots, not live monitoring.
- Approval records come from the orchestrator. They are not independently authenticated.
- Assignment/session recording is prompt guidance, not a cross-harness launcher or
  transcript archive. Unsupported selections require a human decision, not fallback.
- Finishing a workflow does not authorize commits, deployment, archival or cloud actions.

**Not yet verified:** an actual OpenCode end-to-end delegation run.
Record its evidence separately when performed.
YAML and diagrams alone do not prove correct work.

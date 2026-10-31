# Implement the skills-first agent workflow migration

## Implementation-session clarification

This file preserves the original handoff and reported pre-migration limits below;
those limits do not describe the implementing session's capabilities. The human
subsequently selected `.agents/skills/` for canonical shared skills and required
harness-neutral wording across all instructions and documentation, not only skills.
Keep necessary runtime configuration and verified runtime details separate from
portable procedures. See the maintained specification and migration evidence for
implementation status; this handoff is not a runtime dependency.

## Purpose and authority

This is a maintainer implementation handoff for reusable agent behavior, not a
wishlist feature specification or permission to implement wishlist functionality.
The human confirmed the design below, requested implementation, independent review,
application of justified findings, and commits. They subsequently reported that
they committed the pre-change checkpoint. That checkpoint has not been verified by
the coordinator; verify it before editing.

The human's latest instruction is to write this detailed handoff so a general
coding agent can implement it. The current coordinator cannot perform the migration:
its implementation profiles prohibit editing agent/workflow definitions, and no
Git/shell tool is exposed to it. Use a coding-capable primary session with the actual
permissions needed. Do not route this task through an implementation profile that
forbids the target paths or attempt to override higher-priority instructions.

No migration edits, commands, commits, runtime tests or independent migration
reviews have been performed by the coordinator. This handoff itself was written
after the human-reported checkpoint.

## Read first

Read current files rather than assuming that the observations below remain fresh:

- Root `AGENTS.md`.
- `.opencode/agents/`, including primary specification/planning profiles and every
  `workflow/` profile.
- `docs/agent/workflow/specification.md` and `docs/agent/workflow/README.md`.
- `docs/TESTING_STRATEGY.md`, `docs/GIT_WORKFLOW.md`, and relevant linked guidance.
- `spec/README.md` and affected specification/planning/context templates.
- Any relevant more-specific repository instructions.

The existing workflow specification is a maintained description for humans, not a
document agents must load instead of their actual operating instructions. Migration
will intentionally move specialist operating instructions into explicitly loaded
skills. Preserve that distinction: do not make a prose workflow description the
runtime source of all behavior.

Inspect branch, HEAD, working-tree changes and permissions without exposing secrets.
Never commit directly on main. Use the repository's branch and commit conventions.
Do not switch branches destructively or discard unrelated work.

## Confirmed goal

Make specialist procedures reusable both through delegated role agents and through
manual human orchestration. Reduce needless agent proliferation without hiding test
levels, weakening review, or confusing prompt guidance with enforcement.

The architecture is **skills-first with thin agent wrappers**, not an optional
inline/embedded execution mode.

### Skills own all specialist behavioral logic

Move specialist procedures, quality criteria, constraints, test techniques,
review rules, feedback handling, journaling, commit/reporting behavior and
escalation logic into skills.

Do not leave substantive specialist logic in agent prompts and merely add skills
as optional extra reading. Do not duplicate the same operating procedure in both
an agent and its skill.

Common responsibilities may be factored into narrowly useful shared skills or
references, but loading must be explicit. Do not produce a large dependency maze
or silently rely on automatic skill discovery. Keep the required load order and
applicability understandable.

### Agents are thin wrappers

Every specialist agent except orchestrator and explorer becomes a thin wrapper:

- Short role description.
- Harness-required metadata, permissions and settings.
- Explicit mandatory loading of its role skills and applicable supporting skills.

Permission configuration remains in the wrapper/harness where required. A skill
does not grant permissions, create an isolated session, or prove its instructions
were followed. Required skill unavailability is a visible blocked condition, not
permission to improvise or pretend the skill was loaded.

The exceptions are:

- **Orchestrator:** keeps coordination logic and execution-state ownership.
- **Explorer:** keeps a self-contained investigation contract.

Keep these two exceptions genuinely self-contained.

### Include specification and planning roles

The human explicitly expanded this migration beyond delivery profiles to all
specialists: specification writer, specification reviewer, planner, low-level
designer/reviewer, test writer/reviewer, implementer/code reviewer, documentation
writer/reviewer, QA, and any other retained specialist role.

For specification and planning roles, move their procedures into skills but do
**not** extend the new automatic delivery commit/journal policy to them. The human
said: “ignore spec and plan for now. Just convert them to skills as well.” Preserve
their existing ownership, approval, handoff and commit-authorization boundaries.
Do not use migration as permission to implement their planned features.

### Manual use is a first-class requirement

A human must be able to invoke a skill directly, give the task and inputs, and
manage handoffs manually without running the orchestrator or creating workflow
YAML.

Examples:

```text
Delegated:
  orchestrator -> testing agent -> applicable testing skills -> evidence

Manual:
  human -> testing skill(s) -> evidence -> human-managed independent review
```

Skills may require task scope, contracts, relevant inputs, reporting destination
and decision authority. They must distinguish truly required task inputs from
orchestrator-only metadata. Manual use must not require fabricated workflow IDs,
approval records or session metadata. Missing consequential inputs require
clarification, not assumptions.

Manual invocation of a reviewer skill in the author's existing session is not
equivalent to independent review. State the limitation. When independence is
required, use a genuinely separate execution/session.

## Harness portability

Keep skill content and operating contracts harness/provider agnostic. Existing
harness-specific profile packaging may remain as thin adapters. Do not migrate
the whole repository to another harness or invent an adapter framework.

- Refer to capabilities rather than hardcoding product-specific tool names into
  portable procedures when an equivalent generic instruction is sufficient.
- Keep real tool names, permission syntax and model-setting mechanics in the
  applicable adapter instructions.
- Do not pin provider/model choices into reusable skills.
- Preserve explicit model/harness/thinking assignments and distinguish requested
  settings from observed runtime metadata.
- The human chose to assume native skill loading. Supporting runtimes without
  skill-loading capability is out of scope. No text-file fallback compatibility
  system is requested.
- Do not claim installed harness behavior, discovery, loading, permissions or
  routing work merely because files exist. Verify what is practical and report
  unverified capabilities honestly.

Choose a canonical repository skill location consistent with actual supported
discovery and the project's conventions. Inspect current setup before selecting
it. Native packaging is an implementation detail, not authority to make portable
procedures product-dependent. Do not modify unrelated third-party plugin skills.

## Default delivery flow

Start with human-approved feature specifications and plan. Respect the approved
vertical, component or hybrid decomposition. The human calls the bounded
increments “slices”; do not force fake vertical slices when dependencies justify
a component/hybrid structure.

```text
Approved specification + plan
  -> workflow proposal and explicit exact-revision approval

For each slice:
  explicit slice approval
  -> low-level designer <-> independent design reviewer
  -> combined test writer <-> independent combined test reviewer
  -> implementer <-> independent code reviewer
  -> applicable checks green
  -> documentation writer <-> independent documentation reviewer
  -> QA verification of the slice

All slices complete
  -> final assembled QA/full applicable verification
  -> final human acceptance
```

Every subflow inside a slice also requires explicit approval. For example,
approving the testing subflow authorizes the test writer, test reviewer and bounded
feedback rounds for the assigned scope, not the implementation subflow.

Do not ask after each routine internal handoff. A missing, dismissed or ambiguous
answer is not approval. Tool permission prompts are not workflow/subflow approval.

Include optional preparation/enrichment only where useful. Avoid repeating
expensive unrelated preparation for every slice. Per-slice low-level design/review
is now the standard default; preserve common references without copying an entire
pipeline unnecessarily.

The human rejects adding an inline/embedded execution mode or selector. Do not
reintroduce the previously proposed “one worker does the entire increment” mode.

## Combined testing ownership

Replace the separate E2E, integration and low-level test writer/reviewer agent
pairs with:

- One testing writer agent.
- One separate testing reviewer agent.

Each loads explicit skills for the applicable test levels, for example:

```text
Unit/slice work -> unit-testing skill
Integration work -> integration-testing skill
E2E work -> E2E-testing skill
```

The applicable test matrix comes from the approved scope and requirements. An
agent must not silently omit a test level because it did not choose to load that
skill. Use only relevant levels; do not force non-code work through irrelevant
production test stages.

Skills should be usable for both authoring and review, with distinct duties clearly
expressed or through role-specific companion skills where justified. Keep the
implementation simple; do not duplicate every testing checklist merely to create
more files.

The reviewer checks actual tests, requirements, behavior, evidence and the writer's
journal. It does not fix tests. Preserve observable high-level tests, deterministic
setups, real protocols/local dependencies, side-effect assertions and sensible
fastest-reliable-level selection.

Retire superseded test-level profiles and repair references. Do not keep them as
an unrequested alternative execution mode. Their substantive expertise must survive
in skills. If a retained reference genuinely requires compatibility, make the
decision explicit rather than silently creating duplicate policy.

### Preserve existing verification boundaries

- Prepare relevant tests before corresponding implementation and record observed
  expected behavioral red, then green.
- Compilation/infrastructure failures are not expected behavioral red.
- Test-first commits may contain explicitly evidenced expected behavioral red;
  unexplained failures are not authorized.
- Final applicable verification must be green.
- Apply coverage/mutation independently per affected module only where relevant
  tooling already exists, unless the human explicitly requests setup.
- Absent tooling is out of scope, neither passed nor blocking. Existing-tool
  failures remain findings.
- Preserve applicable coverage/mutation thresholds, actual-score reporting and
  intentional-survivor rationale requirements from current approved policy.
- Do not install tools or add frameworks implicitly.
- Keep contract testing visibly deferred; add no contract-testing tooling merely
  because documentation/contract consistency is reviewed.
- Preserve approved manual UI testing levels where no automation framework is
  requested. A combined testing agent does not imply all test levels become
  automated.

## Implementation and review boundaries

The implementer must not edit tests. If a test is wrong, impossible, incomplete or
requires changing an approved design assumption:

1. Stop the affected work.
2. Explain the evidence and required test/design change.
3. Raise HITL through the orchestrator, or to the human in manual use.
4. Resume only with explicit authority and correct ownership.

Do not treat ordinary implementation approval as permission to alter tests.
Code reviewers must inspect the actual diff/changed paths for this boundary,
including deleted, renamed, disabled or weakened tests and fixtures/configuration
that effectively change the test contract. Do not invent blanket bans on unrelated
production changes merely because they affect testability; inspect the real scope.

Writers, especially implementers, must evaluate review comments rather than blindly
apply them. Verify against requirements and actual evidence. For a disputed comment,
record the reasoning and evidence, return it to the reviewer, and escalate unresolved
requirements/authority conflicts. “Challenge feedback” does not mean unilaterally
dismissing a rejection or extending a round budget.

## Review loops and session reuse

- Default maximum: three rounds per writer/reviewer pair.
- Round one includes the initial writing/review; at most two revision/review rounds
  follow.
- Approval ends the loop early.
- Third rejection or unclear requirements -> HITL.
- No silent budget extensions or ignored findings.
- Reuse the **same writer session** for that slice's writer revision rounds.
- Reuse the **same reviewer session** for that slice's reviewer rounds.
- Pass concrete feedback/evidence to those resumed sessions.
- Start fresh role sessions for the next slice.
- Writer and reviewer are distinct executions, not one agent changing hats.
- Missing/inaccessible sessions require explicit reconciliation before replacement.
  Never pretend a new session is a resumed one or launch duplicate interrupted work.
- Preserve all prior attempts, settings, evidence, outcomes and parent links.

Reusing sessions may preserve useful context; do not promise token/cost savings or
equate caching with smaller requests without measurement.

## Journals, commits and recovery

### Journals

The orchestrator assigns each delivery role an exact journal path, one per role
per slice. The worker appends round sections to the same file. In manual use, the
human supplies or agrees the destination; no workflow YAML is mandatory.

Each round records:

- Role, task/slice/subflow, round and bounded scope.
- Requirement/contract and relevant input references.
- High-level work completed and changed paths.
- Feedback received, verified, accepted, rejected or escalated.
- Issues fixed and supporting evidence.
- Actual commands/checks and expected versus observed results.
- Unresolved issues, limitations, interruptions and next handoff.
- Available session/retrieval reference where appropriate, with access limits.

Keep prior rounds. A concise current summary may be updated without erasing round
history. Do not copy secrets, raw sensitive prompts or raw transcripts.

**Do not put commit hashes in the agents' journal files.** This supersedes the
human's earlier idea of a top-of-file commit index. The final decision was that
workers return start/end commits and the orchestrator records them in YAML.

### Commits

Delivery workers, reviewers, documentation roles and QA commit their own assigned
work/reports by default. Reviewers commit reports/journals only, not fixes to their
partner's work. No artificial empty commits.

- Inspect the starting HEAD and working-tree state.
- Stage only assigned files/hunks; do not accidentally include unrelated changes.
- Never commit secrets or unwanted build outputs.
- Follow repository branch and Conventional Commit rules.
- Run required checks and distinguish expected-red test-first evidence from failures.
- Write the journal before committing the corresponding work/report.
- Return starting HEAD, ending HEAD and produced commit hashes in the final handoff.
- A failed/interrupted attempt still reports known state and remaining uncommitted
  changes; do not fabricate a commit.
- Do not amend, squash, reset, rewrite history, push, archive or deploy unless separately
  authorized.

Every resumed round records a fresh actual start/end commit pair in YAML. The
start may follow another role's intervening commit; do not assume a round starts
at the previous writer's end. Separate the reviewed work range from report-only
commits when necessary, so reviewers inspect the intended changes.

### YAML ownership and records

The orchestrator owns YAML execution state. Workers return metadata rather than
editing approvals/state themselves.

Preserve existing requested-versus-observed assignment/session records. Extend
attempt/round records to include:

- Starting commit.
- Ending commit.
- Produced commits.
- Relevant reviewed commit/range when different.
- Journal path and relevant evidence/verdict paths.
- Known uncommitted changes or commit failure/unknown reason.

Unknown is preferable to invented hashes or runtime settings. A session locator
is not a transcript retention guarantee. Do not store credentials in records.

The orchestrator's own state updates do not gain automatic commit authority merely
because workers now commit. Manual users receive the same worker handoff metadata
without requiring YAML.

### False claims are findings

Every reviewer checks the paired writer's journal against actual files, commands,
results and evidence. A false “implemented”, “tested”, “fixed” or “passed” statement
is a review finding, not cosmetic documentation drift. Rank severity by consequence;
do not invent deliberate deception when the evidence only shows an inconsistency.

The same principle applies to inaccurate review/QA claims when inspected by later
roles. Do not use journals as substitutes for actual artifacts.

## QA, documentation and compliance

### QA

QA verifies quality by running applicable tests/checks and, where needed, booting
owned isolated local components. It does not infer success from writer reports or
image builds. Run QA per slice and final assembled verification across all slices.

Record actual commands, environments, results, side effects and evidence gaps.
Escalate failures to the proper writer/reviewer loop; QA does not silently fix code
or tests. Preserve bounded rounds and reopen affected downstream work when required.

### Documentation pair

Documentation writer/reviewer cover **all affected documentation**, not just public
README files:

- Specifications and canonical contract documentation.
- Current-domain/architecture descriptions where verified updates are authorized.
- Agent/skill instructions affected by the actual change.
- Public/service/API/deployment/developer guides and references.

Check documentation/contract consistency against verified implementation and
requirements. Do not silently rewrite an approved contract to match a bug. Contract
changes return to their human/owner. Preserve module independence, current-versus-
proposed distinctions and gaps in incomplete specification baselines.

### Distributed compliance

Do not retain a mandatory separate final compliance-auditor session by default.
The human placed requirement/contract checking with the responsible roles:

- Test writers/reviewers trace tests to requirements/contracts.
- Implementers/code reviewers verify implemented behavior against approved intent.
- Documentation writer/reviewer check affected specs/contracts/docs against actual
  evidence.
- QA executes the quality checks and verifies the assembled result.

Ensure no requirement loses ownership when retiring the old audit stage. Keep
traceability and unresolved gaps visible; removal of an auditor is not a waiver
of compliance. Adapt final handoffs so they do not require a nonexistent separate
auditor report. Existing historical audit records must not be erased.

## Explorer: project-wide capability

The human requested a reusable explorer and a durable project-wide rule, not just
a workflow-specific exception.

Any primary agent or subagent, including orchestrator, may request focused explorer
investigations within its already authorized scope. Use multiple/concurrent
explorers when useful for separate areas or difficult questions. Do not impose an
arbitrary hardcoded count such as “at most three”. Respect actual harness/resource
limits and avoid wasteful duplicate investigation.

Specialist workers otherwise remain sequential; concurrent explorers are an
explicit exception, not authority to parallelize implementation or reviewers.

Explorer scope:

- Search/read relevant repository files, specs, configuration and tests.
- Research public internet sources and documentation.
- Send requests only when non-mutating and within safe public or explicitly
  approved local/test boundaries.
- Do not assume HTTP GET is inherently safe.
- No code/docs edits, commits, service startup, destructive operations or live
  authenticated application/cloud actions by default.
- No secrets in prompts, public queries, requests or returned evidence.
- No deciding requirements, asking humans directly on behalf of a parent, or
  hidden scope expansion.
- Explorers do not recursively spawn children.

Return concise cited facts, source/version/freshness, uncertainties and limitations.
Agreement among explorers is not proof; verify actual sources and behavior.

Explorers are exempt from the commit rule. Parents incorporate useful findings into
their own journal/reports and return child session/settings metadata for tracking.

Put the universal rule in root `AGENTS.md` and specific runtime instructions in the
explorer/parent profiles as needed. Ensure actual profile permissions support the
documented delegation and native skill loading. Root prose cannot grant denied
tools. Unsupported capabilities must be reported, not worked around silently.

## Human overrides

These are defaults. Explicit human instructions may override workflow defaults
such as roles, ordering, gates, round budgets or commit behavior.

Record scope and source of each override. Material workflow changes require a
revised definition and approval before affected execution. Do not infer an override
from silence, general enthusiasm, permission dialogs or an unrelated instruction.

Overrides cannot supersede platform/system restrictions, grant nonexistent tools,
authorize fabricated evidence, expose secrets, or implicitly authorize unrelated
destructive actions. Preserve explicit approval and safety boundaries.

## Diagrams and workflow records

Improve the reusable generation instructions, not just an example Mermaid file.
YAML remains canonical; Mermaid is derived after each state change. No bespoke
runner, validator or setup tooling is requested.

Generated diagrams must show:

- Slices/subflows and readable titles alongside stable IDs.
- Role/session boundaries and explicit test-level visibility within combined test
  ownership.
- Writer -> reviewer edges.
- APPROVED -> next stage.
- REJECTED -> same writer within remaining rounds.
- Third rejection/unclear intent -> HITL.
- Default maximum rounds and current round/status as text.
- Human gates, QA, final assembled checks and final acceptance.
- Deferred/skipped stages, especially contract testing.
- Appropriate status colors plus text; skipped stages are dashed.
- Clickable links to relevant plan/design/contract sections and available journals/
  reports, sourced from YAML fields rather than maintained separately.

Do not invent report links before files exist. If Mermaid clicks are restricted by
a renderer, explain the limitation and provide normal adjacent Markdown links.
Use relative paths where practical and account for actual rendering context.

Chat remains plain-text flow diagrams; root instructions say Mermaid is not rendered
there. No claim of live monitoring, authenticated approvals or deterministic
enforcement.

## Concrete wishlist cleanup only

Do not implement wishlist, change its requirements/contracts, redesign its approved
plan or regenerate an improved concrete wishlist workflow.

The human explicitly wants to restart execution later. Delete only:

- `spec/changes/add-wishlist/workflow/workflow.yaml`.
- `spec/changes/add-wishlist/workflow/workflow.mmd`.
- Their execution-tracking links added to `spec/changes/add-wishlist/plan.md`.

Keep `spec/changes/add-wishlist/workflow/context.md` and its valid planner links.
Other context/approved task content must remain intact. Do not delete the folder
wholesale. Existing `.mmd`/YAML history remains in the pre-change checkpoint.

This maintainer handoff resides in `docs/agent/workflow/skills-migration-handoff.md`,
outside wishlist's execution artifacts. It is not part of wishlist's behavior or
execution approval. Preserve it while implementing; do not expand wishlist cleanup
to delete it. Do not require future agents to load it at runtime.

## Expected affected areas

Actual changes depend on inspection; this is a scope guide, not an exhaustive
mandatory file checklist:

- Root `AGENTS.md`: project-wide explorer rule and affected references only.
- `.opencode/agents/specification.md`, `spec-reviewer.md`, `planner.md`: thin
  wrappers, preserving existing human approvals and ownership.
- `.opencode/agents/explorer.md`: self-contained general exploration contract.
- `.opencode/agents/workflow/orchestrator.md`: new orchestration defaults,
  combined testing, gates, session reuse, journals/commit metadata, explorers,
  diagrams, manual-skill distinction and final handoffs.
- Remaining workflow specialist profiles: thin wrappers.
- New combined testing writer/reviewer wrappers and new canonical specialist skills.
- Superseded separate testing and mandatory audit profiles/references: retire or
  reconcile without losing requirements or deleting historical evidence.
- `docs/agent/workflow/specification.md`: agreed behavior, superseded decisions,
  rationale, scope and verification limitations.
- `docs/agent/workflow/README.md`: role/skill catalog, manual and orchestrated flows,
  usage, journal/commit policy and portable/runtime boundaries.
- `docs/TESTING_STRATEGY.md`: affected role references and commit/test ownership
  conflicts only; do not rewrite unrelated testing rules.
- `spec/README.md`, relevant `spec/templates/` and linked agent guidance: affected
  handoff/context/skills/ownership references only.
- Wishlist cleanup paths listed above.

Do not edit unrelated third-party plugins, immutable feature archives, service
business code or every linked document indiscriminately. Follow the affected
reference chain in both directions.

## Implementation and review procedure for this migration

1. Verify the human-reported checkpoint, current branch and working-tree inventory.
   Do not make another all-files commit blindly. This handoff may be the only new
   uncommitted file since that checkpoint; inspect actual state.
2. Present a concise implementation map and concrete file/skill organization.
   The design above is approved; do not reopen settled choices. Raise HITL for a
   real conflict or consequential ambiguity, not routine editorial decisions.
3. Implement in small coherent steps, preserving existing substantive guidance
   while moving its canonical location to skills. Do not replace detailed procedures
   with shallow summaries that lose important rules.
4. Update permissions to match the actual thin wrappers and new explorer/report/
   commit requirements. Do not leave a role documented as able to commit while its
   runtime profile categorically denies the necessary capability.
5. Repair references, old role IDs, catalog entries, diagrams and examples. Preserve
   decision history by marking supersession rather than rewriting old decisions as
   if they never existed.
6. Perform actual available verification. Record evidence and unverified limitations.
7. Start a genuinely independent reviewer with this handoff, current instructions,
   changed files, diff/commit range and verification evidence. Do not use a profile
   whose restrictions make the assigned review impossible. Give it an exact report
   location appropriate to this tooling change, outside product behavior specs where
   the chosen session can write.
8. Require the reviewer to inspect actual changes and requirement coverage, not
   merely the writer's summary. Ask for ranked findings with concrete paths,
   consequences and verification expectations.
9. Evaluate every finding; apply justified fixes, document evidence-backed disputes
   and escalate unresolved intent. Resume the same writer/reviewer sessions for
   feedback rounds where supported. Use the default three-round limit unless the
   human explicitly changes it.
10. Re-run affected checks after fixes and re-review material changes. Commit the
    reviewed migration separately from the pre-change checkpoint, using conventional
    commits and only intended files. Intermediate scoped commits are acceptable;
    do not squash/rewrite without authorization.
11. Hand off commit hashes/ranges, changed scope, review verdict/report, verification
    commands/results, unverified runtime capabilities and any remaining human action.
    Do not push, merge, archive or deploy as a side effect.

The human expressly requested independent review and application of agreed fixes.
This is implementation authority for this migration, not permission to fake an
unavailable review or silently use an agent with a conflicting permission profile.

## Verification and acceptance checklist

Use existing tooling where available. Do not install a custom validator/runner or
new coverage/mutation tooling. A small one-off read/check command is not evidence
of deterministic workflow enforcement. Report actual commands and results.

### Structural and reference checks

- All intended non-exception roles are genuinely thin wrappers.
- All specialist behavior moved to explicitly loaded skills without meaningful loss.
- Orchestrator/explorer are self-contained exceptions.
- Native skill files have supported structure/names and resolve from wrappers.
- Required skill loads are explicit, including nested/shared guidance if used.
- Combined testing roles retain applicable unit, integration and E2E expertise.
- Superseded profiles and stale IDs are removed/reconciled across affected references.
- No inline/embedded execution selector appears.
- Specs/planner preserve approval/ownership boundaries and do not acquire the new
  automatic delivery commit policy.
- Git/report permissions reflect documented capabilities without weakening unrelated
  safeguards.
- Relative links, Markdown references, examples and YAML/Mermaid snippets are consistent.

### Behavioral instruction checks

- A human can directly invoke specialist skills without workflow YAML.
- Required missing scope/skills/capabilities block rather than generate invented
  metadata or assumed approval.
- Test writer/reviewer are distinct from implementer/code reviewer.
- Implementer test edits require HITL and reviewer enforcement.
- Writers critically verify feedback; disputed findings cannot be silently ignored.
- Reviewer checks include the paired writer's journal claims.
- Revisions reuse role sessions within a slice, not across slices by default.
- Three-round default, explicit overrides and exhaustion gates are visible.
- Per-slice and per-subflow approvals coexist without per-handoff approval spam.
- QA covers slices and final assembled behavior.
- Distributed requirement/contract/doc checking has explicit owners.
- Contract testing remains deferred; existing module-specific coverage/mutation scope
  is preserved.

### Recovery and traceability checks

- Journals append rounds and contain no commit hashes.
- Workers return actual start/end/produced commits; YAML owns those fields.
- Reports-only roles can commit only their own report/journal changes.
- Intervening role commits and uncommitted changes are not hidden.
- Interrupted work/session replacement has a visible reconciliation path.
- Requested settings and observed runtime metadata remain separate.
- Explorer child evidence/session metadata is retained without fabricated IDs.

### Explorer and diagram checks

- Project-wide exploration is documented with actual supported permissions.
- Concurrent explorers are allowed without an arbitrary fixed numerical cap.
- Other delivery workers remain sequential by default.
- Explorers are non-mutating, do not commit and cannot recurse.
- Multiple-agent agreement is never treated as proof.
- Diagram instructions explicitly show loop branches, limits, gates, statuses and
  links derived from YAML.
- Existing renderer/click limitations are reported honestly.

### Cleanup and delivery checks

- Wishlist execution YAML/Mermaid and only their tracking links are removed.
- Planner `context.md`, its references and approved feature content are preserved.
- No wishlist runtime implementation, destructive data change or archive operation.
- Independent review occurred and justified fixes were verified.
- Commit(s) exist on a permitted branch; no unrelated staging, secrets or generated
  artifacts were included.
- Final report distinguishes static checks, actual runtime exercises and unverified
  claims. Do not call an end-to-end delegated workflow verified if only files were
  inspected.

## Research context and limits

The human supplied external research supporting a portable hybrid: reusable skills
for procedures, genuine separate sessions for review/investigation, explicit loading
and durable evidence. The coordinator could not independently retrieve the sources
because `webfetch` was denied. Treat the supplied research as reported, not personally
verified; no community-consensus claim is needed to implement the approved design.

Reported sources included:

- https://vercel.com/blog/agents-md-outperforms-skills-in-our-agent-evals
- https://scottspence.com/posts/measuring-claude-code-skill-activation-with-sandboxed-evals
- https://scottspence.com/posts/how-to-make-claude-code-follow-hook-instructions
- https://github.com/openai/codex/issues/23496
- https://forum.cursor.com/t/is-there-a-better-way-to-orchestrate-multi-step-agent-workflows-than-chaining-skills/165868
- https://github.com/anomalyco/opencode/issues/29616
- https://github.com/openai/codex/issues/44737
- https://github.com/github/copilot-cli/issues/2146
- https://github.com/github/copilot-cli/issues/1632

The relevant cautions are already requirements above: do not rely on autonomous
activation, do not confuse instructions with enforced permissions, verify real
reviewer execution, do not promise token savings, and keep portable knowledge
separate from actual harness mechanics. No further broad research is necessary
unless implementation exposes a concrete factual gap.

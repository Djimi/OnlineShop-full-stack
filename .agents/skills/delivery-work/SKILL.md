---
name: delivery-work
description: Shared bounded delivery, review, evidence, safety and manual handoff contract.
---

# Shared delivery contract

Explicitly load this skill before every delivery role skill. It owns the shared
rules below; role skills add specialist duties, not exceptions by omission.
Load each required skill once per execution; already loaded dependencies need not
be reloaded when another skill references them.

## Inputs and authority

- **Required:** bounded task/slice, role (author, reviewer or QA), approved intent
  and contracts, relevant plan/design/context, applicable instructions, evidence,
  and exact agreed report/journal destinations. Clarify missing consequential inputs.
- **Manual use:** the human supplies or agrees these inputs and manages handoffs.
  No execution-state file, fabricated workflow ID, session ID or approval record
  is required. Route decision needs to the human, or through the delegating parent.
- **Delegated use:** also accept assigned round, approvals, execution assignment
  and prior findings. Workers do not edit execution state or approval records.
- Preserve requested settings separately from observed runtime metadata and its
  source. A differing assignment or unsupported selection requires reconciliation
  with the parent/human before affected work; do not silently fall back. Report
  inherited defaults, unsupported controls and unknowns honestly. These skills
  neither select a model nor grant permissions or session isolation.
- Required skill/capability unavailable → BLOCKED; never substitute silent guesses.
- Human approval of specification/plan is not execution authority. Respect approved
  workflow, slice and each subflow gate. Approval covers bounded internal handoffs,
  not the next subflow. Silence, dismissal and permission prompts are not approval.
- Record explicit human overrides with source and bounded scope. Material procedure
  changes require renewed approval. Overrides cannot waive platform safety or evidence.

## Safety and investigation

- Inspect actual files, applicable instructions and approved contracts before edits.
  Specs remain incomplete project-wide; approved intent is not delivery evidence.
- Stay within assigned paths/ownership. Do not invent requirements or silently
  change contracts/design. Consequential conflict → HITL-checkpoint: affected work,
  evidence, options and decision needed; stop affected work pending explicit answer.
- No secrets in reports, research queries, requests or transcripts. No deployment,
  live authenticated application/cloud operations, destructive changes, history
  rewriting, pushing or archival without separate authority.
- Focused read-only explorer investigations may be delegated inside authorized scope.
  Multiple independent explorers may run concurrently without an arbitrary cap,
  subject to actual capacity; other specialists remain sequential by default.
  Explorers cannot recurse, edit, commit, start services, decide requirements or
  ask humans for the parent. Requests must be non-mutating and within safe public
  or approved local/test boundaries; a read-shaped request is not inherently safe.
- Verify cited child findings; agreement is not proof. Preserve available child
  session/settings/retrieval metadata and limitations in handoffs; incorporate useful
  evidence in the parent's report. Explorers are exempt from delivery commits.
- For delegated exploration, honor approved execution settings; return missing or
  inapplicable settings for reconciliation rather than inventing observed values.
  Preserve child parent/attempt links even when investigation is interrupted.

## Review rounds and feedback

- Default maximum three rounds per author/reviewer pair: initial write/review plus
  at most two revisions. Approval ends early; third rejection or unclear intent →
  HITL. Never extend the budget or ignore findings silently.
- Reuse the same author session and same distinct reviewer session for that slice's
  revision rounds, with concrete feedback/evidence. Start fresh role sessions next
  slice. Reconcile inaccessible/interrupted sessions before replacement; preserve
  attempts, parent links, settings and evidence, and avoid duplicate launches.
- A reviewer invocation in the author's session is not independent review. Disclose
  that limit; required independence needs a genuinely separate execution/session.
- Authors evaluate every finding against intent and actual evidence. Accept justified
  fixes; return evidence-backed disputes for reviewer evaluation. Escalate unresolved
  authority/requirements conflicts; disagreement is not permission to bypass rejection.
- Reviewers inspect actual artifacts/diffs and the author's journal against commands,
  results and evidence. False implemented/tested/fixed/passed claims are findings,
  ranked by consequence, not assumed deception. Later roles check review/QA claims too.
- Reviewers never fix the reviewed work. Write only assigned reports/journals.
  APPROVED means no unresolved blocking finding in scope, not whole-feature delivery.
  REJECTED includes ranked paths, consequences, evidence and expected verification;
  BLOCKED identifies missing intent, evidence or authority.

## Journals and reports

- One exact journal per role per slice; append a section for each round, including
  blocked/interrupted rounds. The human agrees destinations in manual use. A report
  may serve as the journal if agreed. Keep prior rounds; a current summary may change.
- Each round: role/task/slice/subflow and scope; requirement/contract/input links;
  work and changed paths; feedback verified/accepted/disputed/escalated; fixes and
  evidence; actual commands/checks with expected versus observed results; unresolved
  issues, limits, interruptions and next handoff; available retrieval reference and
  access limits. Never copy raw sensitive prompts/transcripts or secrets.
- Do not put commit hashes in journals. Return them separately to the parent/human.
  A session locator is not a retention guarantee. Unknown metadata stays unknown.
- Use assigned report paths under the change's workflow artifacts, or agreed tooling
  report locations such as `docs/agent/workflow/artifacts/`. Arbitrary manual report
  paths require permission approval if not supported; block rather than bypass scope.

## Commits and return

- Delivery authors, reviewers, documentation roles and QA commit their assigned
  work/reports by default, subject to explicit human override and runtime permission.
  Reviewers/QA commit reports/journals only, never partner fixes. No empty commits.
- Inspect actual starting HEAD and working-tree changes every round; another role
  may have committed since the previous round. Separate reviewed work range from
  intervening report-only commits. Stage only assigned files/hunks, never unrelated
  work, secrets or build outputs. Follow `docs/GIT_WORKFLOW.md`; never commit on main.
- Run required checks, write the journal, then request any required commit permission.
  Expected behavioral red test-first commits are allowed only with explicit evidence;
  unexplained failures are not. Failed/denied/interrupted commits remain visible.
- Return concise outcome, report/journal/evidence paths, actual start/end commits,
  produced commits, reviewed range if different, known uncommitted changes and
  failure/unknown reasons, next decision, and available requested-versus-observed
  execution/session metadata. Never invent hashes/settings or place hashes in journals.
  The coordinator owns execution-state recording; manual users receive the same data.

## Verification and distributed compliance

- Load `unit-testing`, `integration-testing`, `e2e-testing` explicitly whenever
  their levels apply to the assignment, including review/QA/planning verification.
  Read `docs/TESTING_STRATEGY.md` before designing, writing or improving tests.
- Tests precede corresponding implementation: observed expected behavioral red,
  then green. Compilation/infrastructure failures are not behavioral red. Final
  applicable verification must be green; image packaging is not test proof.
- Apply coverage/mutation independently per affected module only where tooling
  exists, unless setup is explicitly requested. Absence is out of scope, neither
  passed nor blocking; existing-tool failures remain findings. Do not install new
  frameworks implicitly. Contract testing stays visibly deferred.
- Existing applicable policy: mutation score strictly >80% per class and overall;
  separate >90% unit-code-coverage target. Intentional survivors remain in score;
  record identity, rationale and evidence for independent review. Never fake passes
  or exclude mutants to evade gates. Unattainable gates require HITL.
- Test roles trace requirements/contracts to tests; implementation/code review trace
  approved intent to behavior; documentation roles trace affected docs/specs/contracts
  to verified evidence; QA executes slice and assembled verification. Keep uncovered
  requirements and evidence gaps explicit. No separate auditor is required, and no
  requirement is waived by retiring that role.
- For every in-scope requirement and significant contract element, record
  requirement → paths/symbols/tests → observed evidence → satisfied/gap/unknown.
  Each role owns its applicable part and passes unresolved gaps downstream; never
  equate component success with assembled-flow proof or rewrite intent to fit code.

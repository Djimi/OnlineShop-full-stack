# Skills migration — independent review

## Round 1 — REJECTED

One blocking instruction-applicability finding (R1). R2–R3 are minor clarity and
navigation findings. No product-code or wishlist-scope violation found.

### R1 — MAJOR: supporting test skills require incompatible role duties

- **Paths:** `.agents/skills/integration-testing/SKILL.md:7-9`,
  `.agents/skills/e2e-testing/SKILL.md:7-9`,
  `.agents/skills/unit-testing/SKILL.md:7-10`;
  `.agents/skills/implementer/SKILL.md:8-11`,
  `.agents/skills/verifier/SKILL.md:8-11`.
- **Observed:** implementation and QA must load every applicable test-level skill.
  Integration explicitly requires choosing author or independent-review duties;
  E2E likewise requires that selection. Unit testing offers author/reviewer duties
  only. There is no explicit criteria-only applicability for implementation, QA,
  design, documentation or their reviewers.
- **Consequence:** an implementation assignment is neither test authoring nor test
  review. Selecting author duties imports “Own assigned tests/config only” and
  “No production changes”; selecting reviewer duties imports reports-only/no-fix
  constraints. QA also cannot select test-author duties without conflicting with
  its reports-only assignment. Required loading currently forces an unexplained
  role choice or an implicit waiver. This is a static instruction conflict, not an
  observed runtime failure.
- **Expected fix:** explicitly scope author duties to assigned test authors and
  reviewer duties to assigned test reviewers. Other consumers use shared criteria
  and evidence checks only, retaining their own ownership/permissions. Make that
  rule clear in each level skill or an explicitly loaded shared applicability rule.
- **Verification:** trace an implementation assignment and a QA assignment through
  all three level skills. Neither should acquire test-edit authority, a prohibition
  on its legitimate production work, or a requirement to claim test-review ownership.
  Retain all actual test-author/reviewer safeguards and planning-only limits.

### R2 — MINOR: shared specification support loads its own consumers

- **Paths:** `.agents/skills/specification-support/SKILL.md:10-11` and the opening
  load instructions of `specification`, `spec-reviewer` and `planner` skills.
- **Observed:** each role requires loading support first; support in turn requires
  explicitly loading the assigned role. Wrappers already specify support → role.
- **Consequence:** the load graph is bidirectional and the intended once-only order
  is unnecessarily unclear, especially for direct manual invocation. This does not
  prove recursion or a runtime loader defect.
- **Expected fix:** keep dependency direction role → support; support can require a
  known assignment without instructing a reverse role load. Alternatively state
  clearly that already loaded skills are not reloaded and document the entry order.
- **Verification:** inspect all three manual entry paths and wrappers for one clear
  load order with no reverse mandatory dependency.

### R3 — MINOR: verification-status navigation points to no evidence link

- **Paths:** `docs/agent/workflow/specification.md:3-4` and
  `docs/agent/workflow/README.md`.
- **Observed:** the status tells readers to see “the linked migration evidence in
  the usage guide”; the usage guide links the specification and handoff, but not
  `artifacts/skills-migration-verification.md`.
- **Consequence:** readers cannot follow the advertised evidence chain to the
  actual partial verification record.
- **Expected fix:** link the evidence record from the usage guide or directly from
  the status, preserving its explicit runtime-evidence limits.
- **Verification:** follow the status/evidence navigation and check the target exists.

## Scope and inspected evidence

- Reviewed the actual working tree against checkpoint `1419938`, not a proposed
  patch or implementation summary. HEAD still equals that checkpoint; branch is
  `feature/skills-first-agent-workflow`. No reviewer commit was made, under the
  explicit aggregate-migration commit exception.
- Read root `AGENTS.md`, the entire migration handoff including acceptance criteria
  and clarification, the maintained workflow specification/usage guide, testing
  strategy's relevant policies, Git workflow, specification navigation and context
  template. Read all 18 new skills and all 15 retained/new agent adapters.
- Inspected all tracked changed paths and all untracked migration skills, combined
  testing wrappers and documentation artifacts present before this report. Read
  original specialist bodies with `git show 1419938:<path>`, including retired
  E2E/integration/unit-test pairs and compliance auditor, to compare expertise.
- Expertise retained: real-protocol/public-boundary testing, side-effect assertions,
  deterministic isolation, controlled local dependencies, coverage reuse, meaningful
  unit/slice tests, scoped existing-tool mutation checks, actual scores and reviewed
  survivor rationale. No material expertise loss found beyond R1's applicability gap.
- Specification author can delegate `spec-reviewer`; support explicitly preserves
  that exception. Planning/specification retain ownership, human approval and no
  automatic delivery commit/journal policy. Delivery roles require actual diffs,
  journal-claim verification, bounded independent reviews and correct test ownership.
- Coordinator/explorer are self-contained exceptions. Coordinator instructions cover
  slice/subflow gates, three rounds, same-session revisions/fresh next-slice sessions,
  recovery, requested-versus-observed settings, appended journals without commit
  hashes, returned commit metadata and YAML ownership. Distributed compliance retains
  requirement → artifact → evidence → satisfied/gap/unknown tracing. Diagram rules
  cover loop branches, gates, limits, statuses and YAML-derived existing-file links.

## Independent non-mutating checks

- `git status --short`, `git diff --stat 1419938`, `git rev-parse HEAD`,
  `git branch --show-current`, `git diff --name-only 1419938`: inventory and baseline
  inspected. Changes are workflow/instruction/docs migration and permitted wishlist
  cleanup; no application implementation, archive or approved feature contract edits.
- `git diff --check 1419938`: passed, no tracked patch whitespace errors.
- One-off Python using existing PyYAML parsed frontmatter for **18 skills and 15
  adapters**. Skill names match directories, descriptions exist and wrapper skill
  references resolve. This is packaging inspection, not native discovery/loading.
- The same check inspected Markdown relative file links in **42 changed/untracked
  Markdown files**: no missing literal file target. It does not validate anchors,
  renderer behavior, inline-code path examples or the missing link described in R3.
- Read-only search for retired `workflow/` role IDs found none in current Markdown.
  Harness-name search found only necessary coordinator permission configuration and
  excluded third-party plugin documentation. No provider/model pins in new skills.
- Byte comparisons against the checkpoint confirmed wishlist `workflow/context.md`,
  `specification.md` and `design.md` unchanged. Actual plan diff removes only the two
  YAML/Mermaid execution-link lines; only their execution files are deleted.
- A separate literal-presence check confirmed the mandatory level-skill loads and
  author/reviewer-only selection wording underlying R1, and both directions of the
  specification-support dependency underlying R2.

## Evidence limits and next handoff

- `skills-migration-verification.md` is explicitly partial. Its native-runtime
  documentation consultation and initial clean-checkpoint observations are author
  reports; this reviewer did not independently reproduce those earlier events.
  Its runtime limitations are honest; no fabricated full-workflow pass found.
- This is an independent general execution, not evidence that a native reviewer
  wrapper was loaded. No subagents, services, application tests, full workflow,
  cloud operations, tool installation, commits or runtime profile exercises ran.
- Frontmatter inspection cannot prove effective permissions, shell scoping, native
  loading, setting selection, session resumption or commit behavior. Mermaid visual
  rendering/clicks and full delegated delivery remain unverified, not failed.
- Resolve R1 and evaluate R2–R3, then return the actual revised files/evidence to this
  same reviewer session for round 2. Default limit remains three rounds. Migration
  commit existence and final staged-content checks belong to the later delivery step,
  not a finding against this expressly uncommitted review source.

## Round 2 — APPROVED (static migration scope)

All three round-1 findings are resolved. No new blocking finding found. Approval
covers the instruction/configuration migration, not native runtime readiness or
execution of a delivery workflow. Round 1 above remains historical evidence.

### Finding dispositions

- **R1 — resolved:** all three test-level skill introductions now limit author and
  reviewer duties to assigned test authors/reviewers. Implementation, QA, design,
  planning, documentation and their reviewers use shared criteria/evidence checks
  while retaining their own role ownership and permissions. The introductions
  explicitly grant neither test edits nor test-review ownership; planning records
  expected checks, not observed results. Traced implementation and QA through these
  introductions and their role skills: neither imports the testing author's
  no-production-change restriction or gains test-writing authority. Test-author and
  test-reviewer sections retain their safeguards.
- **R2 — resolved:** `specification-support/SKILL.md:11-13` removes the reverse role
  load and states that entry instructions own loading support. Delivery support and
  all level skills explicitly avoid reloading dependencies already present in the
  execution. Specification/planning support and level skills still reference one
  another for applicable verification, but the once-only rule makes this a finite
  shared dependency rather than a requirement to repeatedly reload. Wrapper and
  manual role entry paths retain explicit supporting loads.
- **R3 — resolved:** `docs/agent/workflow/README.md:9-10` now links both verification
  and review artifacts. The specification's advertised usage-guide evidence path
  resolves to actual files.

### Failed native probe and approval boundary

- Read the updated verification artifact, including its reported exact native
  `delivery-work` request and `Unable to load skill delivery-work` result. This
  reviewer did not execute or independently reproduce that earlier probe.
- The verification record identifies the undiagnosed cause and blocks affected
  role execution in the implementation session. The usage guide also discloses the
  failed probe and requires intended-runtime discovery/loading confirmation before
  role use. It explicitly forbids substituting file reads or claiming successful
  loading. No fallback loader, runtime configuration workaround or runtime-ready
  claim was introduced.
- This is a disclosed readiness blocker for affected runtime execution, not an
  unresolved static migration finding. Effective permissions, native skill loading,
  commit actions, settings/resumption and full delegated delivery remain unverified.

### Independently repeated evidence

- Re-read all materially revised level/shared skills and the usage/verification
  changes; inspected current working-tree inventory and README diff against the
  checkpoint. HEAD remains the checkpoint and migration remains uncommitted.
- `git diff --check 1419938`: passed.
- Re-ran a one-off Python check using existing PyYAML: **18 skills and 15 adapters**
  parsed; names/descriptions, ordered permission-rule shapes, literal wrapper skill
  references and thin specialist bodies passed. Applicability and once-only clauses
  were checked directly. New skill content has no searched harness/tool-name pins.
- Rechecked **42 literal relative file links across 43 changed/new Markdown files**:
  all targets exist. Seven retired profiles remain absent; no current `workflow/`
  references to their IDs found in that Markdown inventory. Anchors and Mermaid
  rendering/clicks were not tested.
- Byte-compared wishlist context and every existing top-level feature Markdown file
  other than the plan against the checkpoint: unchanged. The plan equals baseline
  minus exactly the two execution-link lines; execution YAML/Mermaid remain absent.
- No product tests, services, full workflow, native role wrapper exercise, subagents,
  installation, implementation edits or commits were performed. Only this report
  was changed by the reviewer. Final staged-content checks and the separately
  authorized aggregate migration commit remain the parent's next delivery steps.

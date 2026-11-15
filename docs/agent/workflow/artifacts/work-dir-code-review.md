# Work-dir instruction review

## Round 1 — REJECTED

- **Assignment:** independent code/instruction review, direct delivery, 2026-11-14.
  Reviewed the assigned baseline-to-working-tree diff and actual
  [skill](../../../../.agents/skills/work-dir/SKILL.md),
  [prompt](../../../../prompts/test-prompt.md),
  [shared-context section](../specification.md#shared-task-context), and
  [author evidence](work-dir-authoring.md). No work directory was activated.
- **Authority:** parent-supplied user intent; loaded `delivery-work`, then
  `code-reviewer`; read root instructions and testing strategy.
  Unit, integration, E2E, coverage and mutation are inapplicable: instructions only.

### Finding

1. **P2 — Exempt read-only delegates from the writability activation gate.**
   Skill lines 24–25 unconditionally stop work when the folder is unwritable.
   Lines 99–104 explicitly support read-only delegates with parent-owned persistence.
   A delegate given a readable existing index on a read-only mount must therefore
   stop despite having everything needed for its authorized investigation.
   Make writability and index creation conditional on write ownership.
   Read-only delegates should read existing context, return findings to the parent,
   and report missing/unreadable context without attempting writes.
   **Verification:** statically walk a read-only delegate through activation with
   an existing index, then a missing index. The first must proceed; the second must
   return the blocker to its parent. Neither may create files.

### Traceability and evidence

| Intent | Inspected instructions | Result |
|---|---|---|
| Fresh-session resumption without chat | Activation, index, milestone records | Covered statically; current-state and authority checks remain explicit |
| Ideas, decisions and partial work | Record-work bullets | Covered, including approval provenance and failed approaches |
| Optional history and truthful metadata | Locate-session-history section | Covered; unknowns and retention/access limits explicit |
| Read-only delegates | Activation and delegated-agent sections | Gap above |
| Concurrent writes and stale context | Coordinate-writers and activation sections | Distinct records, serialized index/fallback and freshness checks present |
| Concision and workflow independence | Prompt, shared-context section | Canonical instructions linked; no extra workflow prerequisites |

- **Checks:** scoped `git diff --check` passed. Independent Python checks found
  balanced fences, existing local file-link targets and expected skill frontmatter.
  These support the author's static claims; link fragments were not validated.
- **Limits:** no live resumption, compaction, permission or concurrent-write run.
  No application code/tests changed in scope. Unrelated root instruction edits and
  task-note deletions were excluded, not attributed to the author.
- **Changes:** this report only. No fixes, delegation or commits; parent owns the
  final scoped commit. Next: author revision, then this reviewer rechecks.
- **Metadata:** inherited runtime/settings, no model selection requested.
  Runtime declares `openai/gpt-6-astra`; harness indicated by tool context: OpenCode.
  Reviewer/parent session IDs and retrieval locators are unknown.
   Checkout: repository root; branch: `feature/skills-first-agent-workflow`.

## Round 2 — APPROVED

- **Scope:** same independent instruction-review assignment and baseline; reread
  all four assigned files and the actual diff. Prior skills remain loaded.
  No work directory activation or additional delivery authority was inferred.
- **Finding resolved:** skill lines 24–27 now reserve writability and index creation
  for writers. Lines 101–105 leave read-only persistence to the parent.
  The author's round-2 description matches the actual revision.
- **Static case review:**

  | Read-only delegate context | Expected and instructed outcome |
  |---|---|
  | Existing readable index, unwritable folder | Read context and proceed with authorized investigation; parent saves findings |
  | Missing index | Stop and report blocker to parent; no creation |
  | Existing unreadable index | Stop and report blocker to parent; no attempted repair/write |

- **Remaining findings:** zero. Rechecked the round-1 intent mapping, including
  durable context, metadata truth, partial work, stale state, writer coordination,
  concise canonical guidance and workflow independence. No further actionable
  in-scope regressions found.
- **Checks:** scoped `git diff --check` passed. Repeated independent Python checks
  passed for local file targets, balanced fences and expected skill frontmatter.
  Expected static structure matched observed files; link fragments remain unchecked.
- **Limits:** case review is instruction inspection, not a live permission test.
  No session-resume, compaction or concurrency execution claim. Test levels,
  coverage and mutation remain inapplicable. Unrelated user changes remain excluded.
- **Changes/handoff:** appended this report only; no reviewed-file edits or commits.
  Parent may continue independent documentation review and final scoped delivery.
- **Metadata:** same inherited OpenCode/model settings as round 1. Parent now
  supplies reviewer session ID `ses_e243e1c68ffeZpURx8GQZIWV2d`, citing its
  `functions.subagent` response. Exact parent session ID and retrieval locator
  remain unknown; no retention or cross-harness access is established.
  Round-1 metadata remains unchanged as the historical observation.

## Follow-up — compaction selection, 2026-11-15 — APPROVED

- **Scope:** reviewed the actual follow-up diff, full skill, author journal,
  prompt and shared-context section against the parent's explicit user intent.
  Existing delivery/review skills remain loaded; no work directory was activated.
- **Findings:** zero. The author description matches the changed instructions.
- **Static cases:** lines 16–19 require exactly one current absolute-path assignment
  when selected, replacing superseded assignments after folder switches.
  Same-session compaction restores it without reselection; a lost or conflicting
  selection requires clarification and stops work.
  The conditional does not require inventing an assignment when unset.
  Reading/editing remains exempt from activation (line 23).
  Folder-change activation and new-session selection remain required (lines 41–42);
  same-session restoration does not waive task authority or write permissions.
- **Evidence/limits:** scoped `git diff --check` passed. This is static instruction
  review only, not proof that a harness preserves summaries or restores sessions.
  No applicable unit, integration, E2E, coverage or mutation checks.
- **Changes/handoff:** this report append only; no other writes or commits.
  Parent owns final scoped delivery. Unrelated user changes remain excluded.
- **Provenance:** same inherited OpenCode/model settings; parent-supplied reviewer
  session `ses_e243e1c68ffeZpURx8GQZIWV2d`. Parent ID and retrieval locator remain
  unknown; no retention or cross-harness access guarantee.

## Follow-up — section ownership, 2026-11-15 — APPROVED

- **Scope:** inspected the actual follow-up diff, full skill and appended author
  evidence against the parent-supplied intent. Prior delivery/review skills remain
  loaded; editing/review did not activate a work directory.
- **Findings:** zero. Compaction retains its single current assignment and
  same-session restoration rules. Delegation still passes the folder and relevant
  links, requires index reading, and preserves read-only boundaries.
  Removing the mixed summary sentence leaves task details in the canonical index,
  with milestone/pre-handoff persistence and new-session activation still required.
  No separate new-session handoff section is needed for that flow.
- **Checks/limits:** scoped `git diff --check` passed; repository content search
  found no `#include-delegated-agents` references. Static instruction review only;
  no runtime claims. Application test levels, coverage and mutation are inapplicable.
- **Changes/handoff:** report append only; no other writes or commits.
  Parent owns final scoped delivery; unrelated user changes remain excluded.
- **Provenance:** inherited OpenCode/model settings unchanged; reviewer session
  `ses_e243e1c68ffeZpURx8GQZIWV2d` remains parent-supplied. Parent session ID,
  retrieval locator and retention guarantees remain unknown.

## Follow-up — manual invocation and optional delegation, 2026-11-15 — round 1 APPROVED

- **Scope:** inspected the four assigned files and actual baseline diff against
  the new explicit user intent. Earlier mandatory delegation rules are superseded,
  not regressions to restore. Delivery/review skills remain loaded; loaded OpenCode
  guidance for configuration review. Did not invoke the unavailable reviewed skill.
- **Findings:** zero. Explicit invocation gates activation; folder mentions,
  path passing and editing do not activate it. Parent-selected delegation adds
  no duties. Generic read-only activation retains its readable-index requirement.
  Same-session compaction and fresh-session selection remain distinct.
- **Metadata:** the illustrative six-field header matches the requested convention.
  Missing metadata remains unknown and nonblocking; `parent_record` distinguishes
  absent parents from delegated relative references. No invented IDs are required.
- **Evidence:** scoped `git diff --check` passed. Independent PyYAML checks verified
  both invocation booleans and the example's fields/string values. Fence and local
  file-target checks passed; fragments were not checked. Independently counted
  833 → 788 whitespace-delimited skill words.
- **Limits:** fetching the four supplied official documentation URLs was denied
  (`Permission denied: webfetch`); no alternate access was attempted. Their
  configuration semantics remain author-supplied evidence, not independently
  retrieved sources. This session also received the skill-unavailable notification;
  that establishes catalog removal only. Explicit invocation and other harnesses
  remain untested. Approval covers static consistency, not runtime portability.
  Application test levels, coverage and mutation remain inapplicable.
- **Changes/handoff:** this report append only; no fixes, commits or delegation.
  Parent owns scoped delivery. Unrelated root instructions/task deletions excluded.
- **Provenance:** inherited OpenCode/model settings unchanged; parent-supplied
  reviewer session `ses_e243e1c68ffeZpURx8GQZIWV2d`. Parent session ID and retrieval
  locator remain unknown; no retention guarantee.

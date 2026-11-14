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

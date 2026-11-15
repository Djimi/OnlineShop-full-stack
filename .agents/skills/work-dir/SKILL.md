---
name: work-dir
description: Save and resume task context across sessions and harnesses, with or without a workflow. Use when the user selects a folder for decisions, changes, ideas, or handoff notes.
---

# Work directory

Use `WORK_DIR` as durable task memory, with or without a workflow.
Save enough to continue without the original chat; avoid transcript dumps.

## Variable

`WORK_DIR`: the user-selected folder, resolved once against the invocation directory
to an absolute path. Keep it until changed; it does not change command directories.

When selected, every compaction summary MUST retain exactly one assignment:
`WORK_DIR = <current absolute path>`. Replace superseded assignments.
After compaction, restore that value before task work; no reselection is needed
within the same session. If missing or conflicting, ask and STOP; never guess.

## Activate and resume

Reading or editing this skill does not activate it. Otherwise, before task work:

1. Require a folder selected in this session or supplied by the parent.
   If absent or ambiguous, ask and STOP.
   A missing folder requires explicit approval to create that exact path.
   Report unusable paths and ask for a usable folder.
2. Read applicable instructions, then `WORK_DIR/INDEX.md` in full.
   Writers require a writable folder and create the index if missing.
   Read-only delegates require an existing readable index; otherwise report the
   blocker to the parent. Stop on required read/write failures.
3. Confirm the resolved folder and whether the index was read or created.
   Read relevant records; check for unindexed records from interrupted sessions.
4. Check relevant claims against current files and verification evidence.
   Summarize the goal, state, blockers and next action.
   Ask about unclear tasks or conflicting decisions. Folder selection and
   historical next steps do not authorize execution or override approved contracts
   and approval gates.

Repeat activation on folder changes; do not move records or carry unrelated
conclusions over automatically. New sessions must select the folder again.

## Keep an entry point

Keep `WORK_DIR/INDEX.md` compact and current:

- State the goal and scope, or mark them unresolved.
- Summarize current status, blockers, open decisions and the next concrete step.
- Link every file under `WORK_DIR`, including nested files, except this index.
  Use relative Markdown links and short purpose descriptions; group when useful.
- Link canonical specs, plans and external evidence instead of copying them.

Check the inventory when updating the index; repair missing or stale links.
Mark missing context. Links do not prove reading or verification.

Preserve existing organization. Use descriptive filenames; split notes only for
readability or ownership. No specs, plans or fixed report collection are required.

## Record work during the session

Save at meaningful milestones and before ending, handoff or planned compaction.
If saving fails, report unsaved context and the blocker; never claim it persisted.

- **Decisions:** choice, reason, who decided, and source reference when available.
  Summarize required human approval; never treat suggestions as approval.
- **Ideas and attempts:** alternatives, questions, failed/rejected approaches and why.
- **Changes:** completed and partial work, affected paths, and relevant uncommitted
  changes. For repository work, record checkout/worktree, branch and known revision.
- **Evidence:** checks, results and limits; link durable evidence when available.
  Distinguish proposed, approved, implemented and verified work.
- **Remaining:** blockers, pending decisions and actionable next steps.
- **History:** preserve useful records; mark superseded conclusions and link replacements.

Exclude secrets and raw sensitive transcripts.

## Locate session history

Include date, scope and provenance once per session record:

- Harness name, exact session ID and retrieval locator, when exposed.
  Mark unavailable fields unknown; never invent metadata or resume commands.
  Missing metadata does not block work.
- For delegated work, retain the child reference and its parent/record link.
  Keep different sessions' contributions attributable.

Use runtime/user-supplied metadata; do not search private session stores.
Locators guarantee neither retention nor cross-harness access; note known limits.
Essential context must remain in the folder.

## Coordinate writers

- Re-read shared records before editing. Merge other sessions' changes.
  Never replace a record using a stale snapshot.
- Overlapping sessions use distinct record paths; never overwrite each other's records.
- Serialize `WORK_DIR/INDEX.md` updates across sessions when possible.
  Otherwise save a separate record and report its path for later linking.

Files provide neither locking nor automatic activation. Handoffs include the current
`WORK_DIR`; handoffs and compaction summaries retain key links, open decisions
and the next action.

## Include delegated agents

Delegate only when otherwise authorized.

- Pass `WORK_DIR`, scope, relevant links and distinct output paths.
  Delegates read the index first, then relevant records, and return findings,
  evidence and provenance. Read-only delegates leave writes to the parent.
- The parent checks results, saves read-only delegates' findings, and maintains
  `WORK_DIR/INDEX.md`. This skill grants no additional write permissions.
- Notify active delegates when `WORK_DIR` changes.

## Respect project boundaries

Save new task notes in `WORK_DIR`. Keep source edits, tests, builds, canonical docs
and required reports in their prescribed locations; link rather than duplicate them.
Run commands in their required directories with explicit output paths.

## Continuation flow

```mermaid
flowchart LR
  A[Select folder] --> B[Read index and relevant records]
  B --> C[Check current state and task authority]
  C --> D[Work and save milestones]
  D --> E[Update index and hand off]
  E --> A
```

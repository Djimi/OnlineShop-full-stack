---
name: work-dir
description: Share task context across sessions and delegated agents. Use when the user selects a folder for decisions, completed work, specs, plans, or freeform notes.
---

# Work directory

Use `WORK_DIR` as shared task memory.
Read previous work. Leave context for the next session.
Keep this selection until the user changes it.
Each separate session must select `WORK_DIR` itself.

## Variable

`WORK_DIR`: the user's folder path or reference.
Resolve it once to an absolute path before use.
This variable names task context; it is not automatically exported.

## Select and read

- **Input:** `WORK_DIR`.
- **Resolve:** normalize `WORK_DIR` to one absolute path.
  Resolve relative paths against the current directory at invocation.
  Keep that result stable when commands run elsewhere.
- **Unclear reference:** ask which folder the user means.
- **Missing folder:** ask before creating that exact folder.
  Wait for explicit approval. Do not silently choose another location.
- **Unusable path:** report files, access failures, or unwritable folders.
  Ask for a usable folder.
- **Existing context:** read applicable instructions and `WORK_DIR/INDEX.md`.
  Read relevant specs, plans, decisions, and recent records.
  Follow links as needed. Preserve existing organization and content.
  Do not claim unread files were read.
- **Empty folder:** organize notes freely around the task.
  This skill requires no specs, plans, or fixed report collection.
- **Outcome:** confirm `WORK_DIR` and current task context.
  Ask if the task is unclear.
  Folder selection alone does not authorize implementing its contents.

## Keep an entry point

Maintain `WORK_DIR/INDEX.md` once the issue is known:

- Describe the issue in one or two sentences.
- Link relevant context and work records.
- Summarize the current status and next step.
- Preserve useful existing content.

Use existing files where suitable. Otherwise choose descriptive filenames.
Keep small notes together. Split files when reading or ownership benefits.
Link details from `WORK_DIR/INDEX.md`; avoid copying them.

## Record work during the session

Save progress in `WORK_DIR` at meaningful milestones.
Update records before ending or handing off.
Do not rely on chat history or the final response.

- **Decisions:** record the choice, reason, and human decision source.
- **Changes:** describe important changes and completed work.
- **Evidence:** link verification results and state their limits.
- **Remaining:** record blockers, open decisions, and next steps.
- **Status:** distinguish proposed, approved, implemented, and verified work.
- **Freshness:** check relevant claims against current files before reuse.
- **History:** preserve earlier decisions and useful work records.
  Explain superseded conclusions and link their replacements.
- **Privacy:** exclude secrets and raw sensitive transcripts.

## Share across sessions

- Re-read shared records before editing. Merge other sessions' changes.
  Never replace a record using a stale snapshot.
- Overlapping sessions use distinct work-record files.
  Example: `2026-11-01-checkout-retry-investigation.md`.
  Add a unique suffix when needed; never overwrite another session's record.
- Include scope, date, and any known session reference.
  Do not invent session metadata.
- Serialize `WORK_DIR/INDEX.md` updates across sessions when possible.
  If coordination fails, save a separate record.
  Report its path for later linking.

Files provide neither locking nor automatic activation across sessions.

## Include delegated agents

Delegate only when otherwise authorized.

- Pass the resolved `WORK_DIR` and relevant context links.
- Assign distinct output paths and require relevant prior reading.
- Require delegates to return their work records.
- The parent checks results and maintains `WORK_DIR/INDEX.md`.
- Read-only delegates return findings for the parent to save.
  This skill grants no additional write permissions.
- Include `WORK_DIR`, key links, and open decisions in handoffs.
  Preserve them in compaction summaries too.
- Notify active delegates when `WORK_DIR` changes.

## Respect project boundaries

- Save new task notes and work records in `WORK_DIR`.
- Keep source edits, tests, builds, and canonical docs where required.
- Link existing specs, plans, and required reports.
  Do not move or duplicate them.
- Preserve approved contracts and applicable approval gates.
- Run commands in their required directories. Use explicit output paths.
  This selection does not globally change tool working directories.
- When changing `WORK_DIR`, read the new context first.
  Do not automatically move files or carry unrelated conclusions over.

## Example

- **Input:** `WORK_DIR = docs/work/checkout-retries/` (existing, empty).
- **Action:** resolve `WORK_DIR` and create `WORK_DIR/INDEX.md`.
  Describe the retry issue there.
  Save findings in a freely named file and link it.
- **Later session:** select the same `WORK_DIR` and read its records.
  Check the current implementation before continuing.
- **Outcome:** add new decisions, completed work, and verification evidence.

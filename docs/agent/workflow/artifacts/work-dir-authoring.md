# Work-dir revision — author journal

## Round 1

- **Intent:** user requested concise, durable task memory outside workflows,
  harness/session provenance, and independent review with correction rounds.
- **Scope:** [skill](../../../../.agents/skills/work-dir/SKILL.md),
  [prompt entry point](../../../../prompts/test-prompt.md), and the
  [shared-context specification](../specification.md#shared-task-context).
- **Changes:** added resume checks, ideas/failed attempts, checkout state,
  milestone persistence, write-failure reporting and available session provenance.
  Replaced the stale prompt copy with a canonical link; shortened the workflow
  summary to avoid maintaining a second instruction set.
- **Decisions:** essential context lives in files; session history is optional.
  Preserve the existing full file inventory and activation gates. Read relevant
  detail rather than importing all history. No runtime adapters or scripts added.
- **Evidence:** `git diff --check` passed. Python checks of all three changed
  documents found valid local file links, balanced code fences and skill
  frontmatter. These are static checks, not cross-harness execution proof.
- **Limits:** no live session-resume, compaction or concurrent-writer experiment.
  Existing unrelated root instructions and deleted task notes are outside scope.
- **Provenance:** OpenCode author session; its exact ID/locator is unavailable.
  Branch: `feature/skills-first-agent-workflow`; checkout: repository root.
- **Next:** independent code/instruction review, then documentation review.

## Round 2

- **Accepted:** [instruction review](work-dir-code-review.md) found that the
  unconditional writability gate contradicted read-only delegate support.
- **Fix:** writers require writability and own index creation; read-only delegates
  require an existing readable index and return missing-context blockers to the parent.
- **Static walkthrough:** a readable index on a read-only mount permits delegated
  investigation; a missing or unreadable index blocks it without file creation.
  This is instruction inspection, not a live permission test.
- **Checks:** final round-1 checks passed for all changed documents and the journal:
  local file links, balanced fences, frontmatter and `git diff --check`.
- **Review provenance:** OpenCode child session `ses_e243e1c68ffeZpURx8GQZIWV2d`,
  supplied by the delegation tool; access/retention outside this harness is unknown.
- **Next:** same-session re-review, then independent documentation review.

## Completion

- **Reviews:** [instruction review, round 2](work-dir-code-review.md#round-2--approved)
  and [documentation review](work-dir-documentation-review.md) both approved with
  zero remaining findings. The author checked both reports against their scope.
- **Documentation-review provenance:** OpenCode child session
  `ses_e243b8809ffeoAMhiwikyNiYz1`, supplied by the delegation tool.
  Cross-harness retrieval and retention are unknown.
- **Size:** the skill is 804 words, down from 908; the duplicate prompt is now a
  four-line entry point. Runtime execution limits remain as recorded above.
- **Outcome:** ready for use and final scoped delivery; no open review finding.

## Follow-up — compaction selection, 2026-11-15

- **Intent:** user explicitly requested retaining only the current folder value
  through compaction.
- **Change:** require one absolute-path assignment per compaction summary,
  replace superseded assignments, and restore the value within the same session.
  Missing/conflicting values require clarification; new-session selection still applies.
- **Scope:** skill variable and handoff rules only; callers already link the
  canonical procedure. Prior review approvals cover the earlier revision.
- **Limit:** instruction clarification, not an automatic-compaction runtime guarantee.
- **Outcome:** focused independent review approved with zero findings;
  `git diff --check` passed. Ready for scoped delivery.

## Follow-up — section ownership, 2026-11-15

- **Intent:** separate compaction and delegated-agent instructions; avoid a
  redundant new-session handoff section.
- **Change:** dedicated compaction heading; delegated-agent rules remain together.
  Removed the mixed handoff/compaction summary rule. The index owns task details;
  activation already requires each new session to select the folder and read it.
- **Outcome:** independent review approved with zero findings; `git diff --check`
  passed, and no links target the renamed heading. No runtime verification claimed.

## Follow-up — manual invocation and optional delegation, 2026-11-15

- **Intent:** user requested parent-selected path passing without extra delegate
  duties, a consistent session-metadata example, and manual-only skill invocation.
- **Changes:** shortened description and delegation section; path passing does not
  activate the skill. Added a six-field YAML record header and explicit user
  invocation rule. Updated the workflow summary and existing Codex adapter policy.
- **Configuration evidence:** official [OpenCode](https://opencode.ai/docs/skills),
  [Claude Code](https://code.claude.com/docs/en/skills), and
  [Copilot in VS Code](https://code.visualstudio.com/docs/agent-customization/agent-skills)
  document `disable-model-invocation: true`.
  [Codex](https://developers.openai.com/codex/build-skills) documents
  `policy.allow_implicit_invocation: false` in `agents/openai.yaml`.
  Sources checked 2026-11-15; these are configuration semantics, not runtime tests.
- **Limits:** Copilot CLI's consulted guide did not document this flag; do not
  generalize VS Code support to every Copilot surface. The explicit activation
  instruction remains portable. Existing skill-discovery locations are unchanged.
- **Checks:** PyYAML parsed the frontmatter, adapter and six-field example;
  invocation booleans matched the requested settings. Local links, fences and
  `git diff --check` passed. Skill length fell from 833 to 788 words.
- **Observed OpenCode behavior:** after the edit, the active harness notified this
  session that `work-dir` was removed from available skills. This confirms removal
  from this model's advertised catalog, not a successful explicit invocation.
- **Outcome:** instruction and documentation reviews both approved with zero
  findings. Reviewers independently confirmed static checks and catalog removal;
  their URL fetches were denied, so source semantics remain author-retrieved evidence.
  Explicit invocation and other harnesses remain untested.

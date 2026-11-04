# Low-level skill migration

Date: 2026-11-01

## Human decisions

- Replace `design-reviewer` with a new `low-level-review` skill.
- Rename `low-level-designer` to `low-level-design`.
- Require compilation when review scope includes scaffolding.

## Changes

- Added `.agents/skills/low-level-design/SKILL.md`.
- Added `.agents/skills/low-level-review/SKILL.md`.
- Removed the superseded skill IDs.
- Renamed the corresponding workflow agent adapters.
- Updated the orchestrator profile references and workflow catalog.
- Allowed the design adapter to request source-edit permission for scaffolding.
  Review remains report-only.

## Verification

- Checked repository Markdown, YAML and JSON for stale superseded IDs.
- `git diff --check` completed without whitespace errors.
- Confirmed the skill layout follows OpenCode V2 project compatibility discovery
  under `.agents/skills/<skill-id>/SKILL.md`.

No skill execution, scaffolding compilation, or application test was applicable
to this instruction-only change.

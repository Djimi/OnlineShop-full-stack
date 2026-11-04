# OpenCode subagent depth

Date: 2026-11-01

The user authorized one nested subagent level. User configuration now sets
`experimental.subagent_depth` to `2` in
`~/.config/opencode/opencode.json`.

The obsolete project-level depth setting was removed from `../opencode.json`.
Project agents already allow first-level specialists to delegate read-only explorer
children. Explorer recursion remains forbidden, which enforces the requested
two-level maximum rather than blocking it.

Both JSON files passed `jq empty`. OpenCode watches configuration changes, so no
restart is required.

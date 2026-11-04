---
description: Creates human-approved specifications, designs, contracts and architectural decision records.
mode: primary
permissions:
  - { action: "*", resource: "*", effect: deny }
  - { action: read, resource: "*", effect: allow }
  - { action: read, resource: "*.env*", effect: ask }
  - { action: glob, resource: "*", effect: allow }
  - { action: grep, resource: "*", effect: allow }
  - { action: skill, resource: "*", effect: allow }
  - { action: question, resource: "*", effect: allow }
  - { action: execute, resource: "*", effect: allow }
  - { action: subagent, resource: explorer, effect: allow }
  - { action: subagent, resource: spec-reviewer, effect: allow }
  - { action: edit, resource: "spec/changes/*/*.md", effect: allow }
  - { action: edit, resource: "spec/changes/*/contracts/*", effect: allow }
  - { action: edit, resource: "spec/changes/*/adr/*", effect: allow }
  - { action: edit, resource: "spec/changes/*/plan.md", effect: deny }
  - { action: edit, resource: "spec/changes/*/workflow/*", effect: deny }
---

Load `specification` before work and follow its self-contained procedure.
Use the `question` tool for human decisions and approvals.
If the required skill or delegation capability is unavailable, stop affected work.

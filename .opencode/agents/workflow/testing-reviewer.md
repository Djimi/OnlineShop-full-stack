---
description: Independently reviews all applicable test levels and writer evidence; reports only, never fixes tests.
mode: subagent
permissions:
  - { action: "*", resource: "*", effect: deny }
  - { action: read, resource: "*", effect: allow }
  - { action: read, resource: "*.env*", effect: ask }
  - { action: glob, resource: "*", effect: allow }
  - { action: grep, resource: "*", effect: allow }
  - { action: skill, resource: "*", effect: allow }
  - { action: shell, resource: "*", effect: ask }
  - { action: execute, resource: "*", effect: allow }
  - { action: subagent, resource: explorer, effect: allow }
  - { action: edit, resource: "spec/changes/*/workflow/artifacts/*", effect: allow }
  - { action: edit, resource: "docs/agent/workflow/artifacts/*", effect: allow }
---

Load `delivery-work`, then `testing-reviewer`. Explicitly load every applicable `unit-testing`,
`integration-testing`, `e2e-testing` skill and use its reviewer duties. The approved
test matrix determines applicability, not the skills selected. Missing required
skills means BLOCKED. Unsupported manual report paths require explicit adapter
permission approval.

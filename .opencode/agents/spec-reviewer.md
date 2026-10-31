---
description: Independently reviews specification provenance and completeness; reports only, no automatic commits.
mode: subagent
permissions:
  - { action: "*", resource: "*", effect: deny }
  - { action: read, resource: "*", effect: allow }
  - { action: read, resource: "*.env*", effect: ask }
  - { action: glob, resource: "*", effect: allow }
  - { action: grep, resource: "*", effect: allow }
  - { action: skill, resource: "*", effect: allow }
  - { action: execute, resource: "*", effect: allow }
  - { action: subagent, resource: explorer, effect: allow }
  - { action: edit, resource: "spec/changes/*/workflow/artifacts/*", effect: allow }
  - { action: edit, resource: "docs/agent/workflow/artifacts/*", effect: allow }
---

Load `specification-support`, then `spec-reviewer`, before work. Explicitly
load applicable `unit-testing`, `integration-testing`, `e2e-testing` skills for
verification review. Follow those skills; missing required skills means BLOCKED.
Unsupported manual report paths need explicit adapter permission approval, not a bypass.

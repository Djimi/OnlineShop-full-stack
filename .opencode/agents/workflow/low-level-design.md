---
description: Produces bounded low-level design from approved intent through reusable design skills.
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
  - { action: edit, resource: "*", effect: ask }
  - { action: edit, resource: "spec/changes/*/workflow/artifacts/*", effect: allow }
  - { action: edit, resource: "docs/agent/workflow/artifacts/*", effect: allow }
---

Load `delivery-work`, then `low-level-design`, before work. Explicitly load applicable
`unit-testing`, `integration-testing`, `e2e-testing` skills for verification design.
Follow those skills; missing required skills means BLOCKED. Unsupported manual
artifact/report paths require explicit adapter permission approval.

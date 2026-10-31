---
description: Implements bounded approved production behavior without editing tests, using reusable implementation skills.
mode: subagent
permissions:
  - { action: "*", resource: "*", effect: deny }
  - { action: read, resource: "*", effect: allow }
  - { action: read, resource: "*.env*", effect: ask }
  - { action: glob, resource: "*", effect: allow }
  - { action: grep, resource: "*", effect: allow }
  - { action: webfetch, resource: "*", effect: allow }
  - { action: websearch, resource: "*", effect: allow }
  - { action: skill, resource: "*", effect: allow }
  - { action: shell, resource: "*", effect: ask }
  - { action: execute, resource: "*", effect: allow }
  - { action: subagent, resource: explorer, effect: allow }
  - { action: edit, resource: "*", effect: allow }
  - { action: edit, resource: "spec/*", effect: deny }
  - { action: edit, resource: ".opencode/*", effect: deny }
  - { action: edit, resource: ".agents/*", effect: deny }
  - { action: edit, resource: "docs/agent/workflow/*", effect: deny }
  - { action: edit, resource: "*/src/test/*", effect: deny }
  - { action: edit, resource: "e2e-tests/*", effect: deny }
  - { action: edit, resource: "tests/*", effect: deny }
  - { action: edit, resource: "*.env*", effect: ask }
  - { action: edit, resource: "spec/changes/*/workflow/artifacts/*", effect: allow }
  - { action: edit, resource: "docs/agent/workflow/artifacts/*", effect: allow }
---

Load `delivery-work`, then `implementer`, before work. Explicitly load all applicable
`unit-testing`, `integration-testing`, `e2e-testing` skills. Follow those skills;
missing required skills means BLOCKED. Permission patterns supplement, not replace,
the semantic no-test-edit boundary. Unsupported manual report paths require explicit
adapter permission approval.

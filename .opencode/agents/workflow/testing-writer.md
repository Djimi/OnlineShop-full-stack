---
description: Authors all applicable test levels through explicit shared testing skills, never production code.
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
  - { action: edit, resource: "*/src/test/*", effect: allow }
  - { action: edit, resource: "*/pom.xml", effect: allow }
  - { action: edit, resource: "e2e-tests/*", effect: allow }
  - { action: edit, resource: "spec/changes/*/workflow/artifacts/*", effect: allow }
  - { action: edit, resource: "docs/agent/workflow/artifacts/*", effect: allow }
---

Load `delivery-work`, then `testing-writer`. Explicitly load every applicable `unit-testing`,
`integration-testing`, `e2e-testing` skill and use its author duties. The approved
test matrix determines applicability, not the skills selected. Missing required
skills means BLOCKED. Unsupported manual test/report paths require explicit adapter
permission approval.

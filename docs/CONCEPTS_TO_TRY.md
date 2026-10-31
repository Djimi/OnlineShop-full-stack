# Concepts to Try

## Architectural Patterns
- SAGA
- CQRS
- Event sourcing
- Transactional outbox

## Analytics
- Create an analytics store (data warehouse solution)

## Features
- OIDC with external provider

## Low-Level Design
- Domain-driven design (DDD)
- Test-driven development (TDD)

## Contract Testing

Future product work, explicitly deferred from the initial
[agent delivery workflow](agent/workflow/specification.md):
- Provider/specification conformance: verify real HTTP behavior against approved
  API contracts.
- Consumer/provider compatibility: verify consumer expectations against providers
  using suitable Spring-compatible contract tooling.

The workflow retains a visible deferred contract-test stage, but initially adds
neither kind of test. Select tooling and versions after a compatibility check;
avoid duplicating assertions unless they protect distinct risks.

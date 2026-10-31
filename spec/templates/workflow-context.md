# <Feature> — context map

## Purpose

- Audience: agents, not required reading for humans. The planner produces the
  initial map; authorized context enrichment may maintain it afterward.
- Humans should understand scope, delivery order, outcomes, completion criteria
  and decisions from the specification and plan alone.
- Help workers find relevant code, contracts and tests.
- Verify references against current code before using them.
- Do not treat this map as requirements, an implementation plan or delivery proof.
- Omit sections that do not apply.

## Observation baseline
- Source revision: <known revision, or explicitly unavailable>
- Relevant local changes: <known changes and their effect, or unknown>
- Areas inspected: <bounded investigation scope>
- Freshness limits: <limitations and when to investigate again>

## Authoritative inputs
- Instructions: <repository/service instructions>
- Specification/contracts: <canonical links and approval state>
- Design and plan: <links and approval state>

## Current flow

- Entry point: <path and symbol>
- Component flow: <observed interactions and external boundaries>
- Intended differences: <approved behavior not yet implemented>
- Diagram: <Mermaid, if useful>

<Describe observed behavior separately from approved intent. Never include secrets.>

## Task navigation
### <Stable plan task ID>
- Relevant flow and boundaries: <observations>
- Entry points: <paths + symbols; line numbers optional>
- Existing coverage: <test paths + behavior covered>
- Gaps/conflicts: <evidence; do not invent requirements>
- Dependencies: <related task IDs and relevant findings>

## Unknowns and follow-up

### Facts to investigate
- <Discoverable question and where to check>

### Human decisions needed
- <Intent question requiring HITL-checkpoint; affected task>

### Proposed context enrichment
- <Bounded investigation and why authorization is needed>

## Subsequent evidence

- Worker reports: <links to relevant summaries and corrections>
- Invalidated observations: <what changed and what needs rechecking>

<Do not treat invalidated observations as current. Keep runtime state in workflow YAML.>

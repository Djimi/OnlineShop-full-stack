# <Feature> — change specification

Status: DRAFT (human approval pending).

<Audience: humans. Use progressive reading: explain purpose, scope and overall
behavior first, then requirements/flows, then linked technical contracts. The
specification and plan must be understandable without the agent context map.>

## Purpose and scope
<One short paragraph, normally two or three sentences: problem, intended outcome
and essential scope boundary. Keep detailed requirements, exclusions and rationale
in the relevant sections or ADRs; do not repeat them here.>

## Delta
| Area | ADDED / MODIFIED / REMOVED | Resulting contract |
|---|---|---|
| <affected operation/resource> | <delta> | [Complete contract](contracts/<artifact>) |

## Current specs affected
<Links to current domain/architecture specs; identify missing coverage honestly.>

## Contracts
<Link canonical artifacts inside this change folder. Use OpenAPI, AsyncAPI/payload
schemas, .proto, database or logging schemas as relevant. Include complete final
definitions only for changed operations/resources and necessary referenced types;
not unrelated unchanged interfaces. No inline or parallel contract copies.>

## Requirements and acceptance
<Stable IDs, source/approved ADR links, and testable scenarios. Split only when
it improves reading. State authorization, errors, compatibility and failure rules
in their canonical contracts, not duplicate schema definitions here.>

## Read next
<Relevant design, plan and optional change-local ADR links.>

## Open issues
<None, or unresolved decisions. No review/approval history here.>

## Approval
<Explicit human evidence; DRAFT until approved. Not proof of implementation.>

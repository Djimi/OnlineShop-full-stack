# Wishlist — implementation and verification plan

Status: APPROVED task breakdown derived from the approved specification. After
independent migration review, the human explicitly selected “Approve plan
(Recommended)”. This approves the handoff only, not implementation, committing or
merging wishlist changes. No feature implementation or acceptance verification
has started; all tasks remain unchecked.

## Implementation
- [ ] Items: implement [database schema](contracts/database.sql), persistence and
  scoped wishlist operations according to [design](design.md) and [data flows](data.md).
- [ ] Items: preserve product DELETE responses and make bookmark cleanup atomic.
- [ ] Gateway: implement trusted account-ID replacement, wishlist protocol/error
  behavior and literal paths in the [OpenAPI](contracts/http.openapi.yaml).
- [ ] Deployment: remove direct Items host publication in supported Compose;
  preserve the approved private-network trust boundary and fresh-only installation.
- [ ] Frontend: implement bookmark controls, protected page and shared-session
  state safeguards in the [frontend contract](contracts/frontend.md).

## Verification
- [ ] Automate Items/PostgreSQL persistence, ownership, ordering, capacity,
  concurrent writes, lock rollback, cascades and deletion races (AC-02–AC-08).
- [ ] Automate gateway/Items protocol, identity spoofing, errors, literal routing,
  no-store and HEAD checks; API E2E for isolation/persistence/deletion (AC-09–AC-11).
- [ ] Complete manual browser acceptance for cards/details/list, accessibility,
  loading/failures, stale reads and previous-session responses (AC-01, AC-12–AC-15).
- [ ] Verify fresh initialization, private deployment and rollback (AC-16).
- [ ] Run affected module verification and frontend lint/build per the repository
  testing strategy; record actual results, not expected passes.

Trace: [requirements](requirements.md), [acceptance](acceptance.md), ADR-0004 P6
and ADR-0005. No new framework, performance target or business behavior is added.

## Finalization — only after implementation and verification
- [ ] Update affected current domain/architecture specs to verified behavior;
  keep unbaselined coverage explicit and update implemented service guides as needed.
- [ ] Obtain the human-supplied feature/story ID; never infer it from ADR numbers.
- [ ] Serialize archive allocation and publish the complete folder move plus
  global changelog entry together using [the workflow](../../README.md#archive-procedure).

## Evidence
None for feature implementation. Historical specification reviews are in
[review.md](review.md); they are not acceptance-test execution.

## Issues
Feature ID remains UNASSIGNED and is required only before archiving.

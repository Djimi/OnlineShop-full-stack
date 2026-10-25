# Independent review record

Status: APPROVED specification; independent PASS and final human approval recorded. This record is evidence of review, not execution of feature acceptance tests.

## Review 1
Agent: spec-reviewer. Session: `ses_ea254f546ffeRaame2X30QCsDk`.
Scope: full feature directory, ADR-0001–0004, provenance supplied from human checkpoints, relevant Items/gateway/frontend/database/testing evidence.
Verdict: NOT PASS; four MAJOR findings, no BLOCKER.

| Finding | Location at review | Resolution | Authority |
|---|---|---|---|
| Refresh can overwrite confirmed mutation | frontend contract state/refresh; AC-14 | Defer requested reads during pending writes; invalidate earlier reads; cover both response orders and concurrent products | ADR-0005, explicit human safeguard approval |
| Duplicate-save deletion race contradicts commit-order promise | data transactions; AC-08 | Permit duplicate-save 204 overlapping deletion; keep FK integrity and new-insert 404 | ADR-0005, explicit human overlap approval |
| HEAD error-body requirement violates HTTP | wishlist API methods/errors; AC-10/11 | Keep unsupported HEAD status/headers, omit all HEAD response content | ADR-0005, explicit human 405-without-body approval |
| Old-session 401 interceptor can terminate new session | frontend session handling | Require session check before Axios authentication side effects; delayed old-session 401 acceptance | ADR-0005, explicit human safeguard approval |

Corrections were propagated to the package, detailed contracts, data, requirements and acceptance before independent re-review.

## Review 2
Agent: spec-reviewer, continuing session `ses_ea254f546ffeRaame2X30QCsDk`.
Scope: complete updated specification, accepted package and ADR-0001–0005, including human approval evidence for the material corrections.
Verdict: PASS. All four previous MAJOR findings were independently verified resolved; no known BLOCKER or MAJOR remains.

One MINOR editorial finding: the entry document's delta provenance cited ADR-0001–0004 instead of including ADR-0005. The primary agent corrected that citation after review; no behavior or decision changed.

This pass is a specification review, not implementation/test execution. Final human specification approval followed separately, as recorded below.

## Final human approval
After the PASS summary and accepted-risk summary, the human selected “Approve specification (Recommended)” in the final question covering the complete specification linked from the entry document, its contracts, acceptance criteria and ADR-0001–0005. The approval was explicitly specification-only, with no implementation by this agent. Entry and detail-document statuses were then marked APPROVED; planned-feature documentation links remain explicit that no runtime feature was delivered.

## Subsequent naming-only change
The human explicitly selected “Rename + instructions (Recommended)” to rename the entry document from README.md to spec.md, update links, and change the specification agent/template guidance for future specs. This is a naming-only change; approved requirements and final approval remain unchanged.

## Contract artifact and provenance cleanup
The human instructed the agent to use complete final contracts for changed operations/resources only, necessary referenced types included, with artifacts inside the feature folder and links from spec.md. This supersedes the earlier whole-interface suggestion; unchanged Auth/catalog operations are excluded. The human also approved separating historical evidence from current contracts, then instructed adapting the files to that agent guidance.

The duplicate evolving proposal package and parallel HTTP prose contracts were removed. OpenAPI and the database schema are canonical; the frontend contract and transaction/installation flows remain separate readable details. ADR-0004 retains initial approval evidence, original rules later corrected by ADR-0005, and a mapping of P1–P6 provenance labels. ADR-0003 is retained as a historical feedback record rather than erased or treated as a new architectural change. No feature behavior or runtime code was changed.

### Conversion review
Agent: spec-reviewer, Sol medium. Session: `ses_ea10c2f21ffeQ4h9tOuM2vIsB1`.
Verdict: PASS; no known BLOCKER or MAJOR. Scope included agent/templates, the complete converted feature, ADR provenance and parity with approved behavior.

Two MINOR editorial findings were corrected: product DELETE error descriptions now spell out absolute HTTPS URIs; HEAD response descriptions state the media-header requirement and OpenAPI's inability to enforce Content-Type through its response-header map. Existing AC-11 remains the protocol check. No design decision changed. OpenAPI/YAML was reviewed manually; no formal validator, database script or acceptance test was executed.

## Accepted limitations
Fresh databases only; trusted private-network identity; unchanged token-cache semantics; deferred account cleanup/ID reuse; unchanged broad catalog-delete permissions; no realtime synchronization, browser-test framework or quantitative performance target. These were explicitly recorded in approved decisions, not omissions inferred from code.

## SDD layout migration
The human instructed migration to the spec/ workflow after merging the separate
workflow PR. They explicitly selected specification-only migration: no wishlist
implementation, current-domain promotion, archive or changelog entry.

The approved contracts and historical ADR identifiers are preserved. The change
entry is now specification.md; architecture.md became design.md; proposal.md
restates the approved why/scope, and plan.md was introduced as a DRAFT task breakdown.
Feature ID is UNASSIGNED until supplied by the human; no archive ID was invented.
Planned-feature announcements are removed from service guides rather than moved
to other implemented documentation. This applies the human's earlier correction
that specs must not flood AGENTS/service guides.

Migration review: PASS, spec-reviewer at Sol medium, session
`ses_e956d4605ffejNtYg2rnfyXiFw`. No known BLOCKER or MAJOR; the new task plan
correctly remains DRAFT pending human approval. Local Markdown-link checks,
unchanged OpenAPI/SQL SHA-256 comparisons, five change-local ADR checks,
NOT BASELINED/no-promotion/no-archive assertions and whitespace checks passed.
YAML parse/local OpenAPI-reference checks passed; no full OpenAPI validator or
feature acceptance tests were run. CI passed for the separate SDD workflow PR
#97 before merge; that is not verification of the unimplemented wishlist.

After this review, the human explicitly selected “Approve plan (Recommended)”
for the new task breakdown. This approves the handoff only, not implementation,
committing or merging wishlist changes. All implementation tasks remain unchecked.

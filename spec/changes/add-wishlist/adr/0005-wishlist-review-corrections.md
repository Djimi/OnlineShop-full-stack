---
id: '0005'
status: accepted
---
# ADR-0005: Correct overlapping responses, deletion races and HEAD errors

## Context
Independent review identified four MAJOR correctness gaps in the draft decomposition and accepted package: reads overlapping writes could undo confirmed membership; previous-session 401 interception could log out the current session; HEAD error bodies violated HTTP; and the duplicate-save algorithm could not meet the stated product-deletion commit-order promise.

## Options
| Choice | Benefits | Costs / risks |
|---|---|---|
| Defer refresh while writes are pending; invalidate earlier reads; guard session before response side effects | Simple state reconciliation and account safety | Refresh waits for outstanding actions |
| Merge reads with per-product write history | Reads proceed during writes | More reconciliation complexity |
| Keep HEAD unsupported, with status/headers but no content | Preserves method scope and HTTP semantics | Explicit exception to error-body contract |
| Support HEAD | GET-equivalent header access | Expands interface |
| Permit duplicate-save 204 overlapping product deletion | No additional explicit product lock | 204 cannot promise survival of concurrent deletion |
| Stronger ordering with product coordination | Stronger timing guarantee | Reopens the rejected product-lock design |

## Recommendation
Defer reads during pending writes, prevent old-session response side effects, omit HEAD bodies, and relax the overstrong product-deletion timing promise while retaining FK integrity. These were recommendations until the human answers below.

## Human decision
- Wait until pending bookmark actions finish before refreshing; invalidate earlier reads when an action starts. Different products may still have concurrent actions.
- Check response session identity before any state change or authentication side effect, including the Axios 401 logout/redirect path. An old-session response cannot affect the new session.
- HEAD stays unsupported: authenticated/otherwise-valid HEAD returns 405 with the applicable headers, no response body. HEAD errors from earlier layers also have no body.
- A duplicate Save overlapping permanent product deletion may return 204 after finding an existing bookmark, even if deletion removes it before that response. Deletion still removes the product/bookmarks atomically; no orphans survive and the next read excludes the product. New inserts losing the product-FK race still roll back and return 404. No explicit product lock is restored.

## Approval evidence
After the reviewer report, the human selected “Approve safeguards (Recommended)” for refresh deferral, read invalidation and session checks before logout effects; “405 without body (Recommended)” for HEAD; and “Allow overlap (Recommended)” for the duplicate-save/product-deletion race. The options explicitly explained these behaviors and alternatives.

## Consequences
This ADR supersedes the conflicting timing promise in ADR-0004's accepted P3 and refines P1/P2/P4. Earlier package approval remains historical provenance, not a reason to retain its known contradictions. Updated acceptance covers read/write response orders, concurrent unrelated writes, previous-session 401, HEAD without content, and duplicate-save deletion overlap. Final specification approval is still pending.

## References
- [ADR-0004](0004-wishlist-contract-and-delivery-details.md)
- [Review record](../review.md)
- [HTTP OpenAPI contract](../contracts/http.openapi.yaml)
- [Frontend contract](../contracts/frontend.md)
- [Data](../data.md)
- [Acceptance](../acceptance.md)

# Customer flow and state contract — UI-01

Status: APPROVED specification; final human approval recorded in ../specification.md. Normative source throughout: [ADR-0004 P4/P6](../adr/0004-wishlist-contract-and-delivery-details.md), with feature boundary from ADR-0001/0002. These are planned behaviors.

Overlapping read/write and previous-session response safeguards are refined by [ADR-0005](../adr/0005-wishlist-review-corrections.md).

## Entry and list flow
```text
Signed-in navbar → Wishlist (/wishlist) → loading
  ├─ success with products → open product / remove bookmark
  ├─ success with []       → empty explanation → Shop
  ├─ load failure         → error → Try again
  └─ 401                  → clear private data → login → return and reload
```

- `/wishlist` is protected. Guests follow login-and-return; navbar Wishlist link is signed-in only, without count badge. Product links open existing `/items/{id}`.
- Show current product name/description/quantity from the loaded list. Out-of-stock products stay visible and bookmarkable; no purchase action, bulk control, filter or sort control is added.
- Loading, successful empty, and failure are distinct. On load failure do not present stale rows as a successfully loaded current list; show error plus Try again. Exact visual design and wording are not fixed.

## Product action flow
```text
Catalog card or product detail → Save / Remove
  → disable this product's controls across mounted views
  → PUT / DELETE
    ├─ 204 → confirm shared membership → re-enable
    └─ failure → prior appearance + feedback → manual retry / reload
```

- Wait for server success rather than optimistic state changes. Unrelated products remain actionable. Actions do not trigger the surrounding card's navigation.
- After confirmed new save, insert displayed product fields at the front of shared state; a duplicate save does not reposition an existing entry. After confirmed removal, remove its row. These displayed fields can be stale until the next read.
- An action failure normally preserves prior appearance. PUT 404 is an explicit exception: product is gone, remove any stale local bookmark and offer catalog navigation. 409 explains the 100-product ceiling and links to Wishlist for removal. Network failures/timeouts explain unknown completion, offer reload to confirm, and permit manual retry of the explicit operation.
- A known 204 remains successful even if an independent later read fails. Never queue offline actions or automatically replay a failed write, including after login.

## Shared state and refresh contract
- Reuse Axios and a shared in-memory Zustand state; no persisted wishlist cache or new state library.
- Fetch on first catalog/detail use in an authenticated session. Already-loaded catalog/detail navigation reuses state. Fetch afresh when entering `/wishlist`, on full page refresh, and on explicit Retry. No polling, realtime, background-focus refresh or offline queue.
- While bookmark state is unavailable, catalog/detail browsing still works. Controls offer retry-loading, not guessed saved/not-saved state.
- Defer requested list reads while any bookmark write is pending. Different-product writes remain concurrent; perform the pending refresh only after all those actions settle. Starting a write invalidates any already-issued list read; a discarded requested refresh waits for actions to settle rather than publishing stale membership. A newer refresh supersedes an older refresh. This covers both response orders and multiple pending products. Source: ADR-0005.
- Check response auth-session identity before any state or authentication side effect, including Axios interceptors. Ignore every previous-session response, including 401, before it can log out or redirect the current account. Same-product mounted controls share pending state. Source: ADR-0005.
- Logout/account/token change clears membership, private data, pending errors and outstanding-response validity. State is not shared across account sessions.

## Failure/session contract
- A current-session wishlist 401 clears state, uses existing login-and-return navigation, then reloads; do not replay the failed operation. Session validation must precede the existing Axios logout/redirect interceptor: a delayed previous-session 401 does not log out the current session. Source: ADR-0005.
- Wishlist 429 keeps login, shows retry-later feedback, and does not trigger automatic retries. Scope this Axios exception to the exact collection/member wishlist paths; preserve current behavior for other requests.
- Wishlist 400/5xx and network failures are not proof of expired login and must not trigger a wishlist login redirect. Use safe error feedback, never raw internal diagnostics.

## Accessibility and responsive contract
- Product-specific accessible action names, keyboard activation, visible focus, and `aria-pressed` for save/remove toggle state. Announce feedback/state to assistive technology.
- Preserve existing mobile-width and reduced-motion conventions; no new animation requirement. Manual acceptance includes 320px, 375px and 414px widths (observed existing convention: `frontend/AGENTS.md`, UI Behavior and Verification).

Acceptance: AC-01, AC-12 through AC-15. HTTP semantics: [OpenAPI](http.openapi.yaml).

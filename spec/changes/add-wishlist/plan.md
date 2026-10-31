# Wishlist — implementation and verification plan

Status: **APPROVED**. Revision: **R3**, 2026-10-31.
Approval is not completion, delegation authority or permission to reset data.

Scope: deliver the approved [specification](specification.md), [design](design.md),
[requirements](requirements.md), [contracts](specification.md#contracts) and
[AC-01–AC-16](acceptance.md). Their approval is recorded in [review.md](review.md).
R3 applies the reloaded tooling-conditional verification policy to R2's delivery
sequence; it does not change those contracts.

## Risks and unknowns first

| ID | Uncertainty and inspected evidence | Consequence / dependent work | Treatment |
|---|---|---|---|
| R-01 (resolved scope) | Reloaded planner instructions, testing strategy and workflow specification now explicitly apply coverage/mutation independently only where tooling exists. Items has JaCoCo; gateway has no coverage tooling; neither Java module has PIT. No current passing score was inspected. | Missing tooling is out of scope, not a pass or blocker. Existing Items coverage still needs evidence; its configured ≥90% gate alone does not prove the >90% target. | Use the applicability table below; no tooling setup. T00 revalidates the baseline, not a new requirement to install tools. |
| R-02 | Correct account locking, post-rollback FK error classification and deletion overlap are unverified. Existing Items tests use Hibernate create-drop, not the initialization schema. | Capacity overflow, orphan/stale bookmarks, false 404 or broken installation; I1/I2 and all downstream work. | Real PostgreSQL checks inside I1/I2, including two Items instances and deterministic race control. No separate PoC. |
| R-03 | AuthenticationFilter.HeaderMapRequestWrapper uses case-sensitive map lookups/name merging. Auth/rate errors write ordinary JSON. Items has generic UUID routes and global catalog error handling. | Forged identity or wrong method/error behavior; changing shared code could regress catalog/auth behavior. I3 before UI. | Wire-level identity/protocol tests, accessor-level focused tests, unchanged catalog regression tests; human gate G1. |
| R-04 | Axios currently logs out on non-public 401 and authenticated 429 without session provenance. No wishlist store or frontend unit-test script exists. | Old-session responses can terminate a new login; reads can undo confirmed writes. I4/I5. | Session-first interception and shared read/write coordination delivered together, with controlled manual response schedules. |
| R-05 | Compose publishes Items to a host port; production validates schema while inspected integration tests generate it. Existing volumes do not rerun init scripts. | Trust-boundary bypass or false fresh-install proof; I1/I3/I5. | Test actual init scripts and supported private deployment in a separate fresh environment. No existing-volume reset. |

These are implementation/verification uncertainties, not requests to reopen settled
ownership, schema, locking or UI intent. Accepted limitations remain those in
[specification.md](specification.md#accepted-risks-and-limits).

## Decisions and approval history

- Previous task breakdown was explicitly approved as a handoff only, after migration
  review ([review.md:70–72](review.md)). It had no completed tasks or delivery evidence.
  That approval is preserved as history; it does **not** approve R3.
- In this planning conversation the human selected **backend-first + gate**:
  database concurrency and gateway identity/protocol evidence before frontend work.
- Human declined tooling setup and requested coverage/mutation checks only where
  the relevant tooling exists, otherwise out of scope unless explicitly requested.
- R2 recorded a policy blocker. After the human reported policy updates, this planner
  directly re-read `.opencode/agents/planner.md`, `docs/TESTING_STRATEGY.md:113–126`
  and `docs/agent/workflow/specification.md` (D21 and verification rules). All now
  explicitly support that scope. R-01 is resolved; the obsolete G0 policy gate is
  withdrawn, not passed as a test. No tooling setup task is added.
- Human explicitly selected **“Approve R3 (Recommended)”** for the exact R3 plan
  and context-map handoff, including the applicability table and no tooling setup.
  This is plan approval only, not implementation or delegation authority.
  Work remains unstarted. No spec/design approval,
  ADR, workflow-policy definition or implemented service guide is changed here.

## Delivery shape and gates

Backend-first hybrid: prove Items storage/API integrity, then the public gateway and
deployment boundary, then one complete frontend customer flow. This avoids temporary
UI behavior and proves the expensive security/data assumptions before UI investment.
Each component increment has observable evidence; I5 verifies the assembled flow.

No standalone PoC is justified: the stack and mechanisms are established. Increment-local
checks prove the specific integration assumptions without disposable implementations.
If compatibility or concurrency cannot be demonstrated, stop rather than invent a
replacement design or widen tooling scope.

Sequence: **I0 → I1 → I2 → I3 → G1 → I4 → I5 → G2 → I6**.
All delivery is conditional on exact-revision plan approval and separate
execution authorization. Delegation remains sequential, even for separable work.
One cohesive Items implementation scope spans I1/I2; one gateway/deployment scope I3;
one frontend scope I4; assembled verification I5. Reviewer assignments belong to the
approved workflow, not a compulsory agent per file or component.

| Gate | Decision and reason |
|---|---|
| Plan approval | Explicit approval of R3 includes its tooling applicability/out-of-scope table. Approval does not authorize tooling setup or delegation. |
| G1 — human-selected risk gate | After I3, review I1–I3 evidence: fresh schema, capacity/races, identity replacement, protocol errors and private ingress. Continue to frontend only on explicit approval; missing/inconclusive proof stops I4. |
| G2 — final acceptance | Review I5 automated and manual evidence, unchanged-behavior regressions and any proposed reasoned skips. Failed or missing required evidence prevents delivery acceptance/finalization. |

Mandatory workflow/subflow approvals are additional minimum gates; G1/G2 do not
replace them. No approval is demanded after each routine green task.

## Verification rules for every increment

- Follow [docs/TESTING_STRATEGY.md](../../../docs/TESTING_STRATEGY.md). Prepare the
  relevant high-level test/check before implementation and observe expected
  **behavioral red**, then green for the implemented part. Use real HTTP/SQL and
  observable behavior, not assertions coupled to production classes. Focused unit
  tests may exercise logic directly. Compilation or infrastructure failure is not red.
- Explicit test-first red commits are allowed by the central strategy only with
  command, test, expected failure, linked requirement and intentional-red label.
  Record unexpected failures separately; never commit unexplained failures as red.
  Service-guide all-green wording must not be used to erase that explicit policy.
- Apply coverage and mutation independently per affected module only where the
  relevant tooling already exists. Absent-tool checks are **out of scope**, not
  passed or blocking. No setup is included; ordinary plan approval is not a setup
  request. Existing-tool failures remain findings, not grounds for skipping checks.
- Where applicable, unit coverage **>90%** and Java PIT **strictly >80% per
  applicable class and overall** remain separate criteria. Reviewed intentional
  mutation survivors remain in the score with a maintained rationale/evidence record.
  No configuration or check was performed by this planner.
- Automated protocol assertions below are integration/E2E acceptance, not adoption
  of consumer/provider or OpenAPI contract-testing tooling; contract tests stay deferred.
- Real PostgreSQL must match Compose (`postgres:18-alpine` as inspected); use actual
  initialization SQL for fresh-schema proof. Hibernate create-drop alone is insufficient.
  Use independent transactions, bounded waits and explicit barriers/lock observation
  for races, not timing sleeps that merely hope for an overlap.
- Each evidence record must identify task/AC/risk, source revision/local changes,
  environment, command or manual schedule, expected/actual result and redacted report.
  Missing reports, unexercised schedules or setup failures are inconclusive, not passes.
- Executors run affected Java checks after changes and before commits using each
  module's wrapper from its own root: `./mvnw clean verify` in Items/api-gateway;
  build/install common from common's root before Items when required. Applicable
  API E2E: `./mvnw clean test` from e2e-tests with the correct gateway base URL.
  Frontend: lint/build from its module, also inside the Compose frontend container
  per its guide. Packaging with skipped tests is not verification.
- Use isolated fresh test resources; record resource ownership before cleanup.
  Never copy general `docker compose down -v` instructions onto an existing/shared
  environment. Existing-volume deletion needs separate explicit authorization.
- No browser-test framework, quantitative performance benchmark, new state/migration
  framework or real deployment is added. Manual browser evidence is required, not
  replaced by lint/build. No assembled-flow skip is proposed; any later skip needs
  a reason, impact, human approval and policy compatibility.

### Coverage and mutation applicability — approved with R3

| Affected module | Coverage | Mutation | Evidence / reason |
|---|---|---|---|
| Items | Applicable: >90% unit-code coverage using existing JaCoCo; report actual results separately from its configured ≥90% bundle gate. | Out of scope: no PIT setup. | Inspected `Items/pom.xml`; no setup or threshold-configuration changes planned. |
| api-gateway | Out of scope: no coverage tooling. | Out of scope: no PIT setup. | Inspected `api-gateway/pom.xml`. Unit/HTTP tests still required. |
| frontend | Out of scope: no coverage tooling. | Out of scope: no mutation tooling. | Existing scripts provide lint/build/screenshot, not unit/coverage/mutation checks. Approved manual acceptance still required. |
| e2e-tests | Out of scope: no coverage tooling; this is an API test harness. | Out of scope: no mutation tooling. | Inspected `e2e-tests/pom.xml`; real-protocol E2E remains required. |

Auth/common are not feature implementation targets; no new quality-tooling scope
is added there. Recheck applicability if actual ownership scope changes. This table
does not waive feature tests, expected-red/green, regression checks or acceptance.

## Iterative steps

### I0 — establish executable prerequisites (T00)
- [ ] Objective: protect all requirements against stale inputs and R-05; revalidate
  the resolved R-01 tooling scope.
- Dependencies: none for read-only preparation; exact-revision approval before
  delivery execution. See [context baseline and T00](workflow/context.md#t00--prerequisites).
- Bounded work: record actual revision/local changes, verify this navigation map,
  confirm the tooling applicability table against current inputs, identify isolated
  fresh resources and tool/runtime availability. No tooling setup or test execution
  is authorized by this planning task.
- Expected proof: prerequisite report with the approved applicability table, commands/
  tool availability, module coverage/PIT applicability and non-destructive environment
  plan. Read-only inspection suffices here; unit/integration/E2E tests do not prove
  approval or resource ownership and are unnecessary for T00 itself.
- Stop/continue: changed contracts, incompatible instructions or unknown resource
  ownership block I1. Missing coverage/mutation tooling does not. A material policy/
  spec change returns to its owner and requires a new plan revision.

### I1 — private Items save/read/remove slice (T10, T11)
- [ ] Objective: FR-01/03/05/06/07, SEC-01, DATA-01/API-01; AC-02–05 and fresh-schema
  part of AC-16. Reduce R-02/R-05 before gateway/frontend work.
- Dependencies: T00 and approved plan/workflow. Context:
  [T10/T11](workflow/context.md#t10t11--items-private-api-and-storage).
- T10 (Items tests): prepare HTTP acceptance for empty/account-scoped lists,
  idempotent writes, current fields/out-of-stock, ordering/ties, limit/precedence;
  observe red through real Items HTTP. Prepare initialization/DB assertions too.
- T11 (Items implementation): extend actual init schema without changing product
  seeds; add bounded wishlist persistence/use cases and private HTTP operations with
  joined reads, positive single identity validation and approved transaction locking.
  Include wishlist-local protocol/error handling; preserve catalog interfaces and
  layered DTO boundaries. Do not knowingly defer write serialization to I2.
- Verification: real fresh PostgreSQL init plus mapping validation; HTTP/DB assertions
  for exact fields and account isolation, 100/101/duplicate/missing-product precedence,
  immutable saved time, remove/re-add, deterministic tie order, unchanged inventory,
  null description normalization and no metadata leakage. Check Items-side input,
  UUID, Accept, method/HEAD and no-store requirements from API-01.
- Pass: all covered AC assertions green with database side effects and applicable
  unit quality reports; fresh schema matches DATA-01 and seeds are unchanged.
  Unit tests cover nontrivial decisions; HTTP/DB integration proves persistence;
  public E2E is deferred until I3, not claimed here.
- Stop/continue: rollback/constraint/schema mismatch blocks I2/I3; do not reset a
  volume, relax the limit or alter approved contracts to get green.

### I2 — multi-instance concurrency and product lifecycle proof (T20)
- [ ] Objective: FR-04/08, API-02/DATA-01; AC-06–08; R-02.
- Dependencies: T11. Context: [T20](workflow/context.md#t20--concurrency-and-product-deletion).
- Bounded work: add controlled DB/HTTP race scenarios before corresponding fixes;
  complete any transaction/error mapping corrections exposed. Preserve existing
  DeleteItemUseCase transaction, response and domain-event behavior; use FK cascade,
  not asynchronous cleanup or explicit application product-row locking.
- Verification: two separately running Items application instances against one
  PostgreSQL database, each with independent connection pools; 99→100 last-slot race,
  duplicate writers, opposing save/remove commit order, distinct account lock keys,
  lock wait exceeding five seconds with rollback/release/subsequent success, and
  nonblocking preceding-snapshot GET. Capture lock/transaction evidence and final rows.
- Deletion schedules: multiple-account cascade/unrelated rows; deletion rollback;
  insertion wins then cascade; deletion wins before insertion → specific FK 404 after
  rollback; unrelated constraint failure not mislabeled 404; duplicate PUT paused
  after existing-bookmark read then deletion commits → allowed 204, no orphan, next
  GET absent. Verify unchanged repeated product DELETE 404 and domain-event properties.
- Pass: all AC-06–08 schedules actually exercised and green, no count >100/orphans/
  partial changes, unchanged catalog behavior. DB integration is indispensable;
  unit tests alone cannot prove PostgreSQL lock/FK behavior. No load benchmark needed.
- Stop/continue: unreproduced schedules are inconclusive; stop I3 if integrity or
  approved semantics fail. Escalate design conflicts rather than restoring rejected locks.

### I3 — trusted public API and private deployment (T30, T31)
- [ ] Objective: SEC-01/02, API-01/02, DEL-01; AC-09–11/16 plus public AC-02/08; R-03/R-05.
- Dependencies: T20. Context: [T30/T31](workflow/context.md#t30t31--gateway-and-supported-deployment).
- T30 (gateway): first observe red via real gateway HTTP with controlled Auth/Items
  HTTP boundaries. Replace all caller account-ID headers on the shared authenticated
  Items route; reject invalid verified identity without forwarding. Complete wishlist
  error/no-store/HEAD behavior across authentication, rate-limit and upstream paths.
  Preserve existing cache, CORS, rate/timeouts, unrelated username and catalog behavior.
- T31 (deployment + integration): remove supported Compose Items host publication,
  keep gateway-to-Items service networking, and add public API acceptance using real
  Auth/gateway/Items/PostgreSQL. Trace affected development/port docs without unrelated
  port-allocation redesign. No Auth API or shared-library feature changes.
- Verification: AC-09 spoofing matrix (case, repeated values, accessor enumeration),
  Items invalid-ID matrix, malformed valid-Auth identity → 502/no upstream call;
  every AC-10 error status/type/media/header/instance/safe-detail origin; AC-11 query,
  body, UUID/case, Accept, literal routing, 204, HEAD including earlier 401/429,
  and existing OPTIONS. Exercise upstream failures over HTTP; test rate-limit paths
  with controlled state, not new production limits. Focused wrapper tests supplement
  but do not replace real forwarded-header capture.
- Public E2E: account isolation/spoof resistance, save/read/remove, persistence across
  new login, atomic product deletion and unchanged product DELETE responses. Config
  and runtime evidence must show no Items published port and successful gateway ingress.
- Pass: covered AC scenarios and module/E2E regressions green; no-store on successes
  and failures, no HEAD content and no private details. Include applicable Items
  coverage evidence and explicitly record absent-tool checks as out of scope.
  Then **stop at G1** for human evidence review before I4.

### I4 — complete customer flow and session-safe shared state (T40, T41)
- [ ] Objective: FR-01/02, UX-01–04/UI-01; AC-01/12–15; R-04.
- Dependencies: T30/T31 and explicit G1 approval. Context:
  [T40/T41](workflow/context.md#t40t41--frontend-state-and-customer-flow).
- T40 (frontend state/client): before implementation capture failing manual protocol
  schedules; add wishlist Axios service, session-first response guarding before
  interceptor side effects, exact-path wishlist 429 exception, and shared in-memory
  Zustand state. Deliver write pending/read invalidation/refresh coordination together;
  no persisted cache, auto retries or action replay.
- T41 (frontend views, after T40): integrate one shared save/remove control into card
  and detail, protected wishlist route/page and signed-in navbar link. Include loading/
  unknown/empty/retry states, feedback, current fields, responsive and accessible UI.
  Do not ship guessed membership or temporary optimistic behavior.
- Verification: manual controlled responses for AC-13–15, both earlier-GET response
  orders around a write, multiple different pending writes, refresh supersession,
  failed read after known 204, PUT 404 cleanup, 409, unknown completion and manual retry.
  Delay A's 401 until B logs in; B must retain session/data/navigation. Also test old
  success/error, logout/token change, current-session 401 login-and-return without replay,
  wishlist 429 staying signed in and unchanged non-wishlist 429 behavior.
- Manual AC-12 checks: direct deep link, empty/loading/retry, out-of-stock, keyboard,
  product labels/focus/pressed state/announcements, action not navigating card,
  320/375/414px and reduced motion. Inspect network requests for shared initial fetch,
  approved refresh triggers and no per-product fan-out/polling/persisted wishlist cache.
- Pass: schedule-by-schedule observed outcomes plus frontend lint/build; normal flow
  works against real I3 backend, not only stubs. Controlled stubs/response holds are
  test boundaries only and never production code. No new frontend unit/browser-test
  framework is proposed; manual evidence is the approved UI test level.
- Stop/continue: any old-session side effect/stale publication blocks I5; report
  insufficient scheduling control rather than assuming the safeguard works.

### I5 — assembled acceptance and rollback evidence (T50)
- [ ] Objective: DEL-02 and all AC-01–16; ensure component green is not mistaken for delivery.
- Dependencies: T41 and all earlier evidence. Context: [T50](workflow/context.md#t50--assembled-verification).
- Bounded work: rerun affected module checks and API E2E in an isolated fresh full
  stack; complete real-browser card → detail → wishlist → remove flow, new login/
  browser restart/second session persistence and two-account separation. Recheck the
  controlled UI schedules and protocol regressions against the assembled configuration.
- Verify rollback in the isolated environment by stopping new instances and using
  previous application code while leaving the additive table/data intact. Record
  catalog behavior and retained bookmarks before/after; existing volumes remain
  unsupported. Destructive rollback/cleanup of unrelated data is not authorized.
- Expected evidence: AC ledger linking each criterion to actual reports/checklists,
  revisions, environment, module/E2E results, Items coverage report, explicit
  coverage/mutation out-of-scope entries per table, deployment proof and rollback
  checklist. No PIT report is required under the inspected tooling baseline.
  Image build/startup alone cannot satisfy this step.
- Pass: every required criterion green, zero unexplained failures and no missing
  manual evidence. No performance or contract-testing stage is added for this release.
  Stop at **G2**; failures or inconclusive outcomes return to affected tasks with
  downstream finalization blocked. Any changed design goes back to specification owner.

### I6 — verified documentation and serialized finalization (T60)
- [ ] Dependencies: T50 and explicit G2 acceptance; executor task only.
- Update only affected current domain/architecture specs and implemented service/API/
  deployment guides to verified behavior; preserve incomplete coverage elsewhere and
  module independence. Validate links and accuracy against the accepted evidence.
- Obtain human feature/story ID (currently UNASSIGNED), then serialize archive
  allocation, complete folder move and global changelog publication together under
  [spec workflow](../../README.md#archive-procedure). Do not infer an ID or archive
  this unimplemented feature during planning. Documentation/link review is the relevant
  verification here; no additional runtime test tier is introduced.
- Stop on missing ID, concurrent archive integration or evidence/doc mismatch.

## Actual evidence and replanning

Only read-only repository inspection occurred during R2/R3 planning; observations and
limits are in [workflow/context.md](workflow/context.md). Prior specification/migration
reviews in review.md are historical review evidence, not delivery results. No tests,
builds, PoCs, installations, mutation checks or acceptance schedules ran here.
R3's additional inspected evidence is the reloaded policy and e2e-tests POM;
it resolves a planning blocker, not feature verification. No completed delivery
result was removed; all tasks remain unchecked.

If supplied results invalidate an assumption: record the source and distinguish
reported from directly inspected evidence; stop dependent tasks, identify affected
risks/decisions, withdraw invalid future steps and return materially changed plans to
DRAFT/BLOCKED for exact-revision approval. Do not reuse old proof for a replacement design.

## Execution handoff

Execution tracking: [workflow YAML W1](workflow/workflow.yaml) and
[YAML-derived diagram](workflow/workflow.mmd). These links do not authorize execution.

- Canonical plan: this file, **R3 APPROVED**, by explicit human selection above. Context:
  [workflow/context.md](workflow/context.md); workers must verify it against current code.
- First step: **T00**, expected proof is an input-baseline/prerequisite report with
  current tooling applicability and isolated fresh-resource ownership.
- Scope proposed: T00–T60 for the existing approved feature, no policy rewrite,
  tooling setup, new framework, destructive reset or actual execution by this planner.
- Outstanding human decision: separate execution/workflow authorization before any
  delegation. Backend-first decomposition, G1 and absent-tool scope are settled;
  no remaining plan-policy decision or tooling setup prerequisite is proposed.
- Before delegation, the orchestrator must check compatibility, directly generate
  workflow YAML and YAML-derived Mermaid, record the input baseline/approved revision,
  and obtain human workflow/subflow approval. No custom workflow tooling is required.
  No runtime state, sessions or reviewer-loop progress is created by this handoff.

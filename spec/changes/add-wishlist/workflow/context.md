# Wishlist — context map

## Purpose

Navigation for the [canonical plan](../plan.md), not requirements or delivery proof.
Workers must verify paths/symbols against current code before using them. Observations
below describe inspected code, while intended changes come only from approved contracts.

## Observation baseline

- Observed on 2026-10-31 using file reads, glob and content search only.
- Source revision: unavailable; no revision metadata or shell commands were used.
- Relevant pre-existing local changes: unknown; no clean-tree or branch claim.
  This planning task changes only `../plan.md` and this new context map.
- R3 follow-up: human reported workflow-policy updates; directly re-read planner
  instructions, testing strategy and workflow specification to confirm them. Those
  edits are external to this planning task; no broader local-change inventory known.
- Inspected: approved change package/ADRs, Items controller/deletion/error flows,
  init schema and JPA configuration, gateway authentication/header wrapper/routing/
  rate filter, frontend Axios/auth/routes/card/detail/navbar, module POMs and selected
  current tests. Compose inspected narrowly for version, init mount and host publication.
- Test bodies were sampled for existing conventions, not exhaustively audited; no
  test/build/runtime behavior was executed or verified. Recheck changed code/config
  before implementing; any subsequent delivery evidence needs its own actual revision.

## Authoritative inputs

- Instructions: root `AGENTS.md`, `Items/AGENTS.md`, `api-gateway/AGENTS.md`,
  `frontend/AGENTS.md`; [spec workflow](../../../README.md).
- Verification: [testing strategy](../../../../docs/TESTING_STRATEGY.md),
  [API design](../../../../docs/API_DESIGN.md). Central strategy explicitly allows
  evidenced expected-red test-first commits despite blanket all-green service wording.
- Approved intent: [specification](../specification.md), [requirements](../requirements.md),
  [design](../design.md), [data](../data.md), [acceptance](../acceptance.md),
  [approval/review history](../review.md), [ADR index](../specification.md#decisions).
- Canonical contracts: [HTTP](../contracts/http.openapi.yaml),
  [SQL](../contracts/database.sql), [frontend](../contracts/frontend.md).
- Verification scope: [testing strategy tooling rule](../../../../docs/TESTING_STRATEGY.md#mutation-testing-acceptance-tooling-pending),
  `.opencode/agents/planner.md:162–170`, workflow specification D21: apply coverage/
  mutation independently only where tooling exists; absent-tool checks are out of
  scope, not passing or blocking, unless setup is explicitly requested.
- Planned execution: [plan R3](../plan.md), explicitly human-approved as a handoff
  only; execution/delegation is not authorized. Prior approved
  breakdown is historical; no delivered feature is established by its approval.

## Current flow

Observed:

```mermaid
flowchart LR
  UI[React catalog/detail] --> AX[Axios token/error interceptors]
  AX --> GW[Gateway authentication and rate filters]
  GW --> AUTH[Auth validation/cache boundary]
  GW --> ROUTE[Items path rewrite]
  ROUTE --> ITEMS[Items catalog controller/use cases]
  ITEMS --> DB[Items PostgreSQL]
```

- `GatewayConfig.itemsRoute` rewrites `/items/**` to `/api/v1/items/**`.
- `AuthenticationFilter.doFilterInternal` validates login, adds user headers;
  `HeaderMapRequestWrapper` uses case-sensitive `Map.get` and merges original names.
- `ItemsController` exposes catalog methods, including UUID paths; wishlist handlers
  are absent in the inspected controller. `DeleteItemUseCase.execute` is transactional,
  deletes the product and publishes its domain events.
- `frontend/src/services/api.ts` intercepts non-public 401 and authenticated 429
  by logout/redirect. It currently has no request-session guard. `authStore` persists
  authentication, not wishlist data. Routes contain catalog/detail, not wishlist.
- Actual init schema has only products/index; production uses JPA `validate`.
  Compose mounts init scripts and publishes the Items host port.

Approved differences: account-owned bookmarks in Items, advisory-serialized writes,
FK cascade, literal wishlist endpoints with trusted identity, private Items ingress,
and a shared session-safe frontend projection. These are unimplemented intent, not
observations of an operating wishlist.

## Task navigation

### T00 — prerequisites
- Read both module POMs and the testing strategy before defining a runnable evidence
  path. Items JaCoCo `check` uses bundle LINE minimum `0.90`; gateway POM contains
  no JaCoCo/PIT plugin; neither inspected POM contains PIT. No passing score known.
- `frontend/package.json` has lint/build/screenshot scripts, no unit-test script.
  Its Playwright dependency/screenshot helper is not an automated acceptance suite.
- R-01 resolved by directly inspected policy updates. Items coverage applies;
  gateway coverage and PIT in both Java modules are out of scope. Missing tooling
  neither blocks delivery nor counts as a pass; no tooling setup requested.
- `e2e-tests/pom.xml` has no coverage/mutation plugins; frontend has no corresponding
  configured scripts/tooling. Their coverage/mutation checks are out of scope too,
  while functional verification remains required. See plan applicability table.
- Dependencies: exact plan/workflow authorization before T10, not a tooling prerequisite.

### T10/T11 — Items private API and storage
- Entry points: `Items/src/main/java/com/onlineshop/items/web/controller/ItemsController.java`
  (`getAllItems`, `getItemById`, `deleteItem`), application/usecase, domain/repository,
  infrastructure persistence and web DTO packages. Proposed new wishlist symbols are
  deliberately not invented as existing code.
- Error boundary: `Items/src/main/java/com/onlineshop/items/web/exception/GlobalExceptionHandler.java`
  uses catalog-specific error URIs and generic handlers; do not globally rewrite
  unchanged product errors while adding wishlist-specific handling.
- Storage: `Items/init-db/01-schema.sql`, `02-data.sql`,
  `Items/src/main/resources/application.yml` (`ddl-auto: validate`).
- Existing coverage: `Items/src/test/java/com/onlineshop/items/web/controller/ItemsControllerE2eTest.java`
  exercises real random-port catalog HTTP and persisted state on PostgreSQL 18;
  `Items/src/integrationTest/java/com/onlineshop/items/application/usecase/UseCaseIntegrationTest.java`
  covers use cases against PostgreSQL. Both inspected setups use create-drop.
- Gaps: actual init SQL/mapping validation, wishlist ownership/ordering/capacity/
  protocol/side effects. Preserve seed data; generated schemas alone prove neither
  installed FK cascade nor fresh-install compatibility. Links: API-01/DATA-01,
  AC-02–05/16, R-02/R-05. Depends on T00.

### T20 — concurrency and product deletion
- Entry: `Items/src/main/java/com/onlineshop/items/application/usecase/DeleteItemUseCase.java`
  (`execute`, `publishDomainEvents`); `ItemsController.deleteItem`.
- Existing coverage navigation: `Items/src/test/java/com/onlineshop/items/application/usecase/DeleteItemUseCaseTest.java`
  and the HTTP/use-case tests above. Existing catalog lifecycle coverage is not
  evidence of wishlist cascades or multi-instance races.
- Gaps: actual advisory locking/timeout/rollback and two-instance scenarios;
  controlled duplicate read/deletion schedule and exact FK failure classification.
  Use SQL fixture/transaction boundaries for timing, not production-class assertions
  in high-level acceptance or permanent production test-control endpoints.
- Links: data.md, ADR-0005, API-02, AC-06–08, R-02. Depends on T11.

### T30/T31 — gateway and supported deployment
- `api-gateway/src/main/java/com/onlineshop/gateway/filter/AuthenticationFilter.java`:
  `doFilterInternal`, `HeaderMapRequestWrapper`, auth/failed-auth-rate error writers.
- `api-gateway/src/main/java/com/onlineshop/gateway/ratelimit/RateLimitFilter.java`:
  rate-limit rejection is a separate JSON writer after authentication. HEAD/no-store/
  problem media behavior must cover both layers, not just downstream controllers.
- `api-gateway/src/main/java/com/onlineshop/gateway/config/GatewayConfig.java`:
  `itemsRoute`. Preserve existing route rewrite and unrelated infrastructure semantics.
- Existing coverage: `api-gateway/src/test/java/com/onlineshop/gateway/filter/AuthenticationFilterTest.java`
  uses mock servlet requests/services to cover auth timeout, 401 and failed-auth 429;
  `.../ratelimit/RateLimitServiceTest.java` is additional coverage navigation, not
  inspected full-stack proof. Real forwarded identity/header/method/error behavior
  still needs HTTP integration coverage.
- `api-gateway/pom.xml` has MockServer support but no explicit Failsafe setup. Ensure
  new integration test names are actually discovered by its lifecycle; a green run
  with zero intended tests is not proof. Do not add undiscovered tests by copying
  Items naming/configuration blindly.
- `docker-compose.yml`: PostgreSQL 18 Alpine, Items init-db mount, Items host publication
  using `ITEMS_PORT`, gateway upstream `http://items-service:9000`.
  `scripts/create-worktree.py` still allocates `ITEMS_PORT`; removing the service port
  need not become an unrelated allocator redesign. Review affected development docs
  for misleading supported browser-ingress instructions at delivery time.
- Links: SEC-01/02, API-01/02, AC-09–11/16, R-03/R-05. Depends on T20; G1 follows.

### T40/T41 — frontend state and customer flow
- State/HTTP boundary: `frontend/src/services/api.ts` (request/response interceptors),
  `frontend/src/store/authStore.ts` (`setAuth`, `logout`, `loadFromStorage`).
  Check response session before interceptor effects, not only in a future store.
- UI: `frontend/src/components/features/ItemCard.tsx`,
  `frontend/src/pages/ItemDetail.tsx`, `frontend/src/components/layout/Navbar.tsx`;
  routes `frontend/src/routes/index.tsx` and `ProtectedRoute.tsx`.
- Existing card's View Details remains enabled out of stock; detail shows product
  information and Continue Shopping. Avoid coupling bookmark eligibility to stock.
- `frontend/src/pages/Login.tsx` is follow-up navigation for existing login-return
  integration (not inspected in detail here); verify current handling before reuse.
- Gaps: no wishlist store/page/controls or automated UI acceptance evidence. Manual
  response schedules must cover old-session 401 before auth effects, read/write
  response order and multi-product pending refresh; lint/build cannot prove these.
- Links: UI-01, AC-01/12–15, R-04. T40 depends on T30/T31/G1; T41 depends on T40.

### T50 — assembled verification
- `e2e-tests/src/test/java/com/onlineshop/e2e/ItemsE2ETest.java` currently covers
  register/login/catalog reads plus missing/invalid login; not wishlist acceptance.
- `e2e-tests/src/test/java/com/onlineshop/e2e/BaseTest.java` is harness navigation;
  inspect its environment/cleanup/logging before extending. Use real public gateway
  protocols; do not introduce production-class coupling or destructive seed cleanup.
- Existing Testcontainers create-drop suites do not prove supported Compose starts
  fresh correctly or that old application code works with additive bookmark storage.
- Links: AC-01–16, DEL-02. Depends on T41 and all backend proof. Human G2 follows.
- T60 uses [serialized finalization rules](../../../README.md#archive-procedure)
  only after acceptance. Feature/story ID is UNASSIGNED until human supplies it.

## Unknowns and follow-up

### Facts to investigate
- T00: actual source revision/local modifications and current tooling applicability.
  Do not equate configured gates with passing evidence or require absent-tool setup.
- T20: real connection/transaction/exception behavior under controlled race schedules.
- T30: framework forwarding accessor behavior and discovery of HTTP integration tests.
- T40: current Login return handling and controllable manual request scheduling.
  These are executor checks, not facts the human must rediscover.

### Human decisions needed
- Separate execution/workflow authorization. R3 plan approval, absent-tool scope,
  backend-first delivery and G1 are settled and should not be repeatedly reopened.
  The former R-01/G0 policy blocker is resolved/withdrawn, not a test pass.
- Feature/story ID before archival only; not a delivery-design blocker.

### Proposed context enrichment
- No delegated enrichment requested now. Workers can perform the bounded T00
  revalidation under separately approved execution; no agents were delegated here.

## Subsequent evidence

R3 planning update: directly inspected reloaded policy files and e2e-tests POM;
removed R2's obsolete policy blocker without changing settled delivery choices.
Human selected “Approve R3 (Recommended)” for the planning handoff only.
No delivery reports or test results were supplied/inspected. Keep future runtime
status in orchestrator workflow YAML, not here. Preserve and mark invalidated
observations when later evidence changes this map.

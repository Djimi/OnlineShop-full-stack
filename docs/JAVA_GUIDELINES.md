# Java guidelines

Use with [coding guidelines](CODING_GUIDELINES.md). Respect each service's existing
structure; these rules do not require every service to adopt the same package tree.

## Classes and boundaries

- Controllers handle HTTP mapping; services/use cases coordinate business work;
  repositories/adapters handle database access.
- Keep API request/response DTOs separate from persistence entities. Do not serialize
  JPA entities as the public API or bind HTTP requests directly to them.
- Add a separate business/domain model when invariants, lifecycle rules or independence
  from persistence justify it. Simple CRUD does not require an extra model and mapper.
  Preserve existing approved domain boundaries.
- Where a separate domain model exists, keep JPA concerns in persistence entities
  and map at the persistence boundary. DTOs carry data, not business workflows.
- Use constructor injection for service, repository, client, clock and similar
  dependencies. Do not instantiate those dependencies inside business methods.
- Put transaction boundaries around the local business operation that must be atomic,
  not around unrelated work merely because it shares a controller.

## Design-stage scaffolding

- Create the classes/interfaces, visible method signatures, injected dependencies,
  DTOs and required exception types specified by the design so unit tests can target them.
- Do not scaffold speculative private helper methods. Leave internal method
  decomposition to implementation; this is not a ban on private methods in production code.
- Allow minimal structural code: field assignments, data accessors and exception
  constructors (including a cause where needed). Do not implement business rules,
  validation, persistence calls, recovery or exception-handling workflows yet.
- Unfinished concrete business methods throw
  `UnsupportedOperationException("Not implemented")`; never return fake success,
  `null`, empty results or no-op bodies as placeholders. This is not a business exception.
- Preserve existing working code; add only necessary declarations for changed APIs.
  Do not replace implementations with stubs or modify tests to accommodate scaffolding.
- Unit tests must later assert the intended behavior, not the placeholder exception.

## Required build without test execution

- From each affected module's root, use its wrapper:
  `./mvnw -DskipTests -DskipITs clean package`.
- Build required local dependencies first from their own module roots; use `install`
  instead of `package` when a dependent module needs their artifacts locally.
- Both flags matter: existing services configure integration-test skipping separately.
  Do not use `-Dmaven.test.skip=true`, which also skips test compilation.
- Require a successful build of production and existing test sources before handoff.
  Report the actual commands/results; missing prerequisites or compilation failures
  are blockers. Skipped test execution is not passing tests or delivered behavior.

## Example: choose the model split

- **Input:** a Java endpoint persists a record.
- **Condition:** simple CRUD with no separate domain behavior.
- **Action:** use API DTOs, a service and a persistence entity/repository; do not
  add an identical domain class solely for layering.
- **Outcome:** API and database representations remain separate without an idle layer.
- **Condition:** the record gains stock invariants or meaningful lifecycle behavior.
- **Action:** use a business/domain model to own those rules, separate from the JPA
  entity, with mapping at the persistence boundary.
- **Outcome:** business rules do not depend on HTTP or JPA representation.

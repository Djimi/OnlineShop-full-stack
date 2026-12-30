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

## Domain events

Publish events from the aggregate that recorded them. The object returned by a
repository `save` may be a rebuilt copy without any events.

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

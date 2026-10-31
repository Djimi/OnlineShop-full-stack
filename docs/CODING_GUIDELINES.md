# Coding guidelines

Keep responsibilities clear and use the smallest design that meets the contract.
These rules guide new or changed code, not automatic refactoring of existing code.
Follow service-specific boundaries and approved contracts. Surface conflicts for
a human decision rather than silently replacing the architecture.

## Responsibilities and dependencies

- Keep transport handling, business decisions and persistence access distinct.
- Make external dependencies explicit and injectable. Constructing ordinary values
  is fine; hiding a database client or service dependency inside business code is not.
- Add a class, interface or layer for a concrete responsibility or boundary, not
  merely to forward calls or satisfy a preferred pattern.
- Keep rules with the component that owns them. Avoid copying business decisions
  into controllers, persistence adapters or DTO mappers.

## State-changing flows

- Name the owner of each write and the transaction boundary.
- Describe failure outcomes where multiple writes or external effects are involved.
  Do not assume a local database transaction can roll back a remote effect.
- When retries are possible, explain how repeated requests avoid duplicate effects.

## Corner cases and failures

- For each flow, consider relevant invalid/missing input, empty results, boundary
  values, missing records, duplicate requests and concurrent changes.
- Consider dependency unavailability, timeouts and partial completion. State what
  remains changed, what rolls back and whether a retry is safe; do not invent
  fallback success or retry policies that the contract does not authorize.
- Name expected failure types, where they are raised, and where they are handled
  or translated for the caller. Distinguish business rejection from dependency failure.
- Reuse existing exceptions when their meaning fits. Add a custom exception only
  for a distinct failure callers need to recognize; preserve causes without leaking secrets.

## Example

- **Input:** an HTTP request changes stored stock.
- **Condition:** stock must never become negative.
- **Action:** transport code maps the request; business code enforces the rule;
  persistence code stores the result within the chosen transaction boundary.
- **Outcome:** success stores the valid change; rejection leaves stock unchanged.
- **Failure:** if persistence is unavailable, propagate/translate the dependency
  failure as designed; never report a successful stock change.

## Related guidance

- Java code: [Java guidelines](JAVA_GUIDELINES.md).
- HTTP contracts and observability: [API design](API_DESIGN.md), when relevant.

# MyGreeter — Use Cases

This is the index of every MyGreeter use case. Each use case has its own folder here:

- `use-case-narrative.md`: the narrative (actors, main success scenario, extensions).
- `business-rules.md`: the numbered business rules, only when the use case has rules.
- `acceptance-criteria.md`: front matter (`id`, `title`, `status`) plus Gherkin scenarios, each tagged `@UC-NNN.M`. The acceptance tests carry the same tag (`@Tag("UC-001.1")` in Java, `[Trait("tag", "UC-001.1")]` in .NET, `criteria('UC-001.1')` in TypeScript). `status: implemented` means the acceptance tests exist; `status: planned` means it is specified but not built yet, and the spec gate skips it.

## Diagram

<!-- optivem-sample:begin -->
```mermaid
graph LR
    Visitor([Visitor])
    JSONPlaceholder([JSONPlaceholder])

    Visitor --> GreetUser(UC-001 Greet User)

    GreetUser --> JSONPlaceholder
```
<!-- optivem-sample:end -->

## Use cases

<!-- optivem-sample:begin -->
| ID | Name | Primary actor | Status (spec gate) |
|---|---|---|---|
| UC-001 | [Greet User](UC-001-greet-user/use-case-narrative.md) | Visitor | implemented |
<!-- optivem-sample:end -->

## Dependencies

An acceptance test of one use case can run others, to set the scenario up (Given) or to check its outcome (Then).

<!-- optivem-sample:begin -->
Greet User runs no other use case: its tests only stage the JSONPlaceholder user (a stub in the acceptance stage, the public test instance in the E2E stage).
<!-- optivem-sample:end -->

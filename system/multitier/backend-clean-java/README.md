# Backend — Clean Architecture variant

An alternative implementation of the same backend as [`../backend-java`](../backend-java), structured
the clean-architecture way instead of the CRUD/layered way.

**Same HTTP contract. Same database schema.** Only `src/main` differs: the greeting use case, arranged the clean-architecture way.

## Running the tests

All commands run from this directory (`system/multitier/backend-clean-java`).

```bash
./gradlew build             # compile + unit tests (domain, use case, ArchUnit) + checkstyle -- no Docker
./gradlew componentTest     # in-process component tests (Postgres + WireMock)  -- Docker
./gradlew integrationTest   # narrow-integration test of the persistence adapter -- Docker
./gradlew contractTest      # contract test of the JSONPlaceholder adapter       -- no Docker needed
./gradlew checkstyleAll     # lints every source set, including the opt-in ones
```

The whole commit-stage gate:

```bash
./gradlew test componentTest integrationTest contractTest checkstyleAll
```

From the repo root, `gh optivem component-test run -c gh-optivem-multitier-clean-java.yaml` runs the
layers the way CI does. This variant has no `docker/**/systems.yaml`, so it has no system-test stack.

## The use case

`GET /api/greetings/{userId}` answers `{"message": "Hello, <name>!"}`: the same greeting as the
monolith and `../backend-java`.

| Piece | Where |
|---|---|
| Domain: `Greeting`, `UserId`, `UserName` | `domain/entities`, `domain/values` |
| Use case: `GreetUser` | `usecases/commands/greeting` |
| Port: `UserDirectory` (and `GreetingRepository`) | `domain/gateways`, `domain/repositories` |
| Adapter: `JsonPlaceholderUserDirectory` | `infrastructure/external/jsonplaceholder` |
| Persistence adapter: `GreetingRepositoryAdapter` | `infrastructure/persistence` |

Dependencies point inward only (`presentation`/`infrastructure` -> `usecases` -> `domain`), and
`ArchitectureTest` enforces it. The `domain` package has no framework imports.

Do not deploy it anywhere reachable: it is a teaching variant, not a production backend.

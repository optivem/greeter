# Guided Tour

MyGreeter is a minimal greeting system: `GET /api/greetings/{userId}` answers `Hello, <name>!` with the name of that user from JSONPlaceholder, and records the greeting in one Postgres table. It is built three times, in Java, .NET and TypeScript, as both a monolith and a multitier (React frontend + backend) system. Around it sits a full Acceptance Test-Driven Development harness and a multi-stage CI/CD pipeline that deploys to Google Cloud Run. The point of the repo is the delivery practice: the same design, tests and pipeline, kept in parity across languages and architectures. The domain is kept this small on purpose, so a project copied from it (`gh optivem init`) starts from a working pipeline rather than a working business.

**How to use this tour:** follow the guided path top to bottom (about 10 minutes) to see one use case travel from spec to production, then use the skills map to jump to anything specific.

## Guided path: Greet User, end to end

### 1. The spec

Each use case starts as plain-language docs: a narrative, business rules and acceptance criteria. When the criteria are tagged (e.g. `UC-001.1`), the same IDs are the tags the acceptance tests carry, so every test traces back to a requirement.

- [Use-case narrative](shared/specs/use-cases/UC-001-greet-user/use-case-narrative.md) · [Business rules](shared/specs/use-cases/UC-001-greet-user/business-rules.md) · [Acceptance criteria](shared/specs/use-cases/UC-001-greet-user/acceptance-criteria.md) · [All use cases](shared/specs/use-cases/README.md)

### 2. The acceptance test

Tests read as given/when/then in business language, with no HTTP, selectors or SQL. `@Channel({UI, API})` runs the same test through the browser and through the REST API, so one spec verifies both channels.

- Java: [GreetUserPositiveTest.java](../system-test/java/src/test/java/com/mycompany/mygreeter/systemtest/latest/acceptance/GreetUserPositiveTest.java), [GreetUserNegativeTest.java](../system-test/java/src/test/java/com/mycompany/mygreeter/systemtest/latest/acceptance/GreetUserNegativeTest.java)
- .NET: [GreetUserPositiveTest.cs](../system-test/dotnet/SystemTests/Latest/AcceptanceTests/GreetUserPositiveTest.cs)
- TypeScript: [greet-user-positive-test.spec.ts](../system-test/typescript/tests/latest/acceptance/greet-user-positive-test.spec.ts)
- Test levels explained: [test taxonomy](atdd/test-taxonomy.md)

### 3. The scenario DSL

The fluent `given() / when() / then()` layer that the test reads against. Port (interfaces) and core (implementation) are split so tests depend only on the vocabulary, not on how it is executed.

- Port: [ScenarioDsl.java](../system-test/java/src/main/java/com/mycompany/mygreeter/testkit/dsl/port/ScenarioDsl.java), [WhenGreet.java](../system-test/java/src/main/java/com/mycompany/mygreeter/testkit/dsl/port/when/steps/WhenGreet.java)
- Core: [given/](../system-test/java/src/main/java/com/mycompany/mygreeter/testkit/dsl/core/scenario/given/), [WhenGreetImpl.java](../system-test/java/src/main/java/com/mycompany/mygreeter/testkit/dsl/core/scenario/when/steps/WhenGreetImpl.java), [then/](../system-test/java/src/main/java/com/mycompany/mygreeter/testkit/dsl/core/scenario/then/)

### 4. The use-case DSL

One level down: one class per business action, with sensible defaults and alias resolution, so scenario steps stay short. This is where test data is generated and results are verified.

- [MyGreeterDsl.java](../system-test/java/src/main/java/com/mycompany/mygreeter/testkit/dsl/core/usecase/MyGreeterDsl.java), [Greet.java](../system-test/java/src/main/java/com/mycompany/mygreeter/testkit/dsl/core/usecase/usecases/Greet.java), [GreetVerification.java](../system-test/java/src/main/java/com/mycompany/mygreeter/testkit/dsl/core/usecase/usecases/GreetVerification.java)

### 5. The drivers (API and UI)

Both drivers implement the same driver port, so the DSL never knows which channel it is talking to. The API driver uses a typed HTTP client; the UI driver uses Playwright page objects.

- Port: [MyGreeterDriver.java](../system-test/java/src/main/java/com/mycompany/mygreeter/testkit/driver/port/MyGreeterDriver.java)
- API: [MyGreeterApiDriver.java](../system-test/java/src/main/java/com/mycompany/mygreeter/testkit/driver/adapter/api/MyGreeterApiDriver.java)
- UI: [MyGreeterUiDriver.java](../system-test/java/src/main/java/com/mycompany/mygreeter/testkit/driver/adapter/ui/MyGreeterUiDriver.java)
- .NET equivalents: [Driver.Adapter/](../system-test/dotnet/Driver.Adapter/) · TypeScript: [driver/adapter/](../system-test/typescript/src/testkit/driver/adapter/)

### 6. External systems: stub driver and contract tests

Acceptance tests control JSONPlaceholder through a WireMock stub, so they are fast and deterministic. Contract tests keep the stub honest: the same test suite runs against the stub and against the real JSONPlaceholder test instance, and fails if they disagree. Separately, the multitier frontend and backend are pinned together with consumer-driven Pact contracts.

- JSONPlaceholder drivers: [JsonPlaceholderStubDriver.java](../system-test/java/src/main/java/com/mycompany/mygreeter/testkit/driver/adapter/external/jsonplaceholder/JsonPlaceholderStubDriver.java), [JsonPlaceholderRealDriver.java](../system-test/java/src/main/java/com/mycompany/mygreeter/testkit/driver/adapter/external/jsonplaceholder/JsonPlaceholderRealDriver.java) · stub mappings: [external-systems/stubs/](../external-systems/stubs/)
- Stub-vs-real contract tests: [JsonPlaceholderBaseContractTest.java](../system-test/java/src/test/java/com/mycompany/mygreeter/systemtest/latest/contract/jsonplaceholder/JsonPlaceholderBaseContractTest.java), [JsonPlaceholderRealContractTest.java](../system-test/java/src/test/java/com/mycompany/mygreeter/systemtest/latest/contract/jsonplaceholder/JsonPlaceholderRealContractTest.java), [JsonPlaceholderStubContractTest.java](../system-test/java/src/test/java/com/mycompany/mygreeter/systemtest/latest/contract/jsonplaceholder/JsonPlaceholderStubContractTest.java)
- Pact (frontend consumer → backend provider): [contracts/](../contracts/README.md), consumer [greeting.interactions.ts](../system/multitier/frontend-react/src/test/greeting.interactions.ts), provider [BackendPactVerificationTest.java](../system/multitier/backend-java/src/contractTest/java/com/mycompany/mygreeter/backend/contract/BackendPactVerificationTest.java)

### 7. The backend implementation

The production code the tests drive: a controller, a service that calls JSONPlaceholder through a guarded HTTP client (timeout, retry, circuit breaker) and saves the greeting.

- Monolith Java: [GreetingApiController.java](../system/monolith/java/src/main/java/com/mycompany/mygreeter/api/controller/GreetingApiController.java), [GreetingService.java](../system/monolith/java/src/main/java/com/mycompany/mygreeter/core/services/GreetingService.java)
- Multitier backends: [Java](../system/multitier/backend-java/src/main/java/com/mycompany/mygreeter/backend/api/controller/GreetingApiController.java), [.NET](../system/multitier/backend-dotnet/Controllers/GreetingController.cs), [TypeScript](../system/multitier/backend-typescript/src/api/controller/greeting.controller.ts), frontend [React](../system/multitier/frontend-react/)
- Clean-architecture variant: [GreetUser.java](../system/multitier/backend-clean-java/src/main/java/com/mycompany/mygreeter/backend/usecases/commands/greeting/GreetUser.java) use case behind a [presentation controller](../system/multitier/backend-clean-java/src/main/java/com/mycompany/mygreeter/backend/presentation/controllers/GreetingController.java)

### 8. The pipeline

A change moves through commit stage (compile, lint, unit, component, Sonar, images) → acceptance stage (system tests against Docker Compose and Cloud Run) → QA → production. Meta-stages orchestrate this across all six flavors: the prerelease meta-stage tags a release candidate only when every flavor is green, and the release meta-stage promotes it to production.

- Commit stage: [monolith-java-commit-stage.yml](../.github/workflows/monolith-java-commit-stage.yml) · [docs](pipeline/commit-stage.md)
- Acceptance stage: [monolith-java-acceptance-stage.yml](../.github/workflows/monolith-java-acceptance-stage.yml), [monolith-java-acceptance-stage-docker-compose.yml](../.github/workflows/monolith-java-acceptance-stage-docker-compose.yml), shared [_acceptance-stage.yml](../.github/workflows/_acceptance-stage.yml) · [docs](pipeline/acceptance-stage.md)
- QA and production: [monolith-java-qa-stage.yml](../.github/workflows/monolith-java-qa-stage.yml), [monolith-java-prod-stage.yml](../.github/workflows/monolith-java-prod-stage.yml) · [docs](pipeline/qa-and-prod-stages.md)
- Meta-stages: [meta-prerelease-stage.yml](../.github/workflows/meta-prerelease-stage.yml) (via [_meta-prerelease-pipeline.yml](../.github/workflows/_meta-prerelease-pipeline.yml)), [meta-release-stage.yml](../.github/workflows/meta-release-stage.yml)

## Skills map

| Skill | Where to look | Notes |
|---|---|---|
| CI/CD meta-stages | [meta-prerelease-stage.yml](../.github/workflows/meta-prerelease-stage.yml), [meta-release-stage.yml](../.github/workflows/meta-release-stage.yml), [workflows/](../.github/workflows/), [pipeline docs](pipeline/) | Commit → acceptance → RC → release, across 6 flavors; reusable `_*.yml` workflows and composite [actions](../.github/actions/) |
| ATDD layers (test → DSL → driver → client) | [acceptance tests](../system-test/java/src/test/java/com/mycompany/mygreeter/systemtest/latest/acceptance/), [dsl/](../system-test/java/src/main/java/com/mycompany/mygreeter/testkit/dsl/), [driver/](../system-test/java/src/main/java/com/mycompany/mygreeter/testkit/driver/), [language equivalents](atdd/code/language-equivalents.md) | One test runs on both UI and API channels |
| Contract tests | [JSONPlaceholder contract tests](../system-test/java/src/test/java/com/mycompany/mygreeter/systemtest/latest/contract/), [Pact contracts](../contracts/README.md) | Stub-vs-real for JSONPlaceholder; consumer-driven Pact for frontend ↔ backend (opt-in, no broker) |
| Three languages | [system-test/java](../system-test/java/), [system-test/dotnet](../system-test/dotnet/), [system-test/typescript](../system-test/typescript/) | Same design and test names in Java, .NET and TypeScript |
| Monolith + multitier | [system/monolith/](../system/monolith/), [system/multitier/](../system/multitier/) | Multitier = React frontend + Java/.NET/TS backends |
| Clean architecture | [backend-clean-java/](../system/multitier/backend-clean-java/) | Use cases, ports and adapters; domain entities free of persistence ids |
| Postgres + Flyway | [system/db/](../system/db/), [migrations/](../system/db/migrations/), [schema-change doctrine](../CONTRIBUTING.md#schema-changes) | Forward-only, expand-contract migrations |
| Terraform + GCP Cloud Run | [terraform/](../terraform/README.md), [_deploy-stage.yml](../.github/workflows/_deploy-stage.yml) | Infra as code, includes a billing kill switch |
| SonarCloud | [sonar-scan action](../.github/actions/sonar-scan/action.yml) | Runs in every commit stage |
| Mutation testing (PITest, Stryker) | Java: [multitier-backend-java-mutation-nightly.yml](../.github/workflows/multitier-backend-java-mutation-nightly.yml), [build.gradle](../system/multitier/backend-java/build.gradle); .NET: [monolith](../.github/workflows/monolith-dotnet-mutation-nightly.yml), [multitier](../.github/workflows/multitier-backend-dotnet-mutation-nightly.yml) ([stryker-config.json](../system/monolith/dotnet/Tests/stryker-config.json)); TypeScript: [monolith](../.github/workflows/monolith-typescript-mutation-nightly.yml), [multitier](../.github/workflows/multitier-backend-typescript-mutation-nightly.yml) ([stryker.config.json](../system/monolith/typescript/stryker.config.json)) | Nightly and report-only in all three languages: PITest for Java, Stryker.NET and StrykerJS (jest runner) for .NET and TS. Stryker is installed by the job at a pinned version, so the projects carry no extra dependency |
| OpenAPI | Java: [monolith OpenApiConfig.java](../system/monolith/java/src/main/java/com/mycompany/mygreeter/config/OpenApiConfig.java), [multitier OpenApiConfig.java](../system/multitier/backend-java/src/main/java/com/mycompany/mygreeter/backend/config/OpenApiConfig.java); .NET: [OpenApiSetup.cs](../system/monolith/dotnet/Api/OpenApi/OpenApiSetup.cs) (monolith and multitier); TypeScript: [openapi.ts](../system/monolith/typescript/src/lib/openapi.ts) (Next.js, generated from the zod schemas, [drift test](../system/monolith/typescript/src/__tests__/openapi.spec.ts)), [openapi-document.ts](../system/multitier/backend-typescript/src/api/openapi/openapi-document.ts) (NestJS) | Code-first in every backend (springdoc, Swashbuckle, `@nestjs/swagger`, zod), served at springdoc's `/v3/api-docs` to signed-in callers |
| Docker Compose | [docker/](../docker/), e.g. [docker/java/monolith/](../docker/java/monolith/) | Local and pipeline stacks, each in stub and real JSONPlaceholder modes |
| Production deploy | [Environments](environments.md), [monolith-java-prod-stage.yml](../.github/workflows/monolith-java-prod-stage.yml) | Released via the meta-release stage |
| Supply-chain security | [dependabot.yml](../.github/dependabot.yml), [codeql.yml](../.github/workflows/codeql.yml), [supply-chain.yml](../.github/workflows/supply-chain.yml), [release-sbom.yml](../.github/workflows/release-sbom.yml) | Grouped Dependabot updates; CodeQL for Java, C#, TS and Actions; Trivy scan + CycloneDX SBOM per image (report-only, free on public GitHub); each flavour release gets a CycloneDX SBOM of its released GHCR images attached as a release asset |
| Observability | [`otel-lgtm` Compose service](../docker/java/monolith/docker-compose.local.real.yml) (same block in all 24 files, enforced by [compose-drift.yml](../.github/workflows/compose-drift.yml)), backends: [Java](../system/monolith/java/), [.NET](../system/monolith/dotnet/), [TypeScript](../system/monolith/typescript/), [how-to](observability.md) | OpenTelemetry traces frontend → backend → JSONPlaceholder, JSON logs carrying `trace_id`, one `grafana/otel-lgtm` container behind the opt-in `observability` profile (off by default, $0) |
| Resilience | Java: [GatewayHttpClient.java](../system/monolith/java/src/main/java/com/mycompany/mygreeter/core/services/external/GatewayHttpClient.java), [GlobalExceptionHandler.java](../system/monolith/java/src/main/java/com/mycompany/mygreeter/api/exception/GlobalExceptionHandler.java); .NET: [ResilienceExtensions.cs](../system/monolith/dotnet/Api/Resilience/ResilienceExtensions.cs); TypeScript: [resilience.ts](../system/monolith/typescript/src/lib/resilience.ts); acceptance tests: [GreetUserNegativeIsolatedTest.java](../system-test/java/src/test/java/com/mycompany/mygreeter/systemtest/latest/acceptance/GreetUserNegativeIsolatedTest.java) | Every JSONPlaceholder call has a 2s timeout, retries only idempotent GETs (3 attempts, backoff + jitter) and a circuit breaker per system (Resilience4j, Polly, cockatiel). A down or slow JSONPlaceholder stub makes the greeting fail fast with `503`, `Retry-After` and a problem+json message, never a guessed name; the tests assert all of that plus a fail-fast time bound, in all three languages |
| Performance (k6) | [greet-user.js](../perf/k6/greet-user.js), [load-test.yml](../.github/workflows/load-test.yml) | Greet user under load against a local stub stack; the opt-in `workflow_dispatch` workflow builds the stack on the runner and reports median/p95/p99/max per request in the job summary ($0, no hosted service) |
| Security scan (DAST) | [dast.yml](../.github/workflows/dast.yml) | OWASP ZAP baseline scan (passive rules, 1-minute spider) of one monolith stub stack built on the runner; opt-in `workflow_dispatch`, report-only: alert counts in the job summary, HTML/JSON/Markdown reports as an artifact ($0, no hosted service) |
| Frontend testing (component, axe, Lighthouse) | [screen tests](../system/multitier/frontend-react/src/test/unit/), [greeting.unit.test.tsx](../system/multitier/frontend-react/src/test/unit/greeting.unit.test.tsx) ([axe helper](../system/multitier/frontend-react/src/test/axe.ts)), [lighthouse.yml](../.github/workflows/lighthouse.yml) ([budgets](../system/multitier/frontend-react/lighthouserc.json)) | Testing Library screen tests for the greeting screen run in the frontend's default `npm test` (commit stage), each screen also checked by axe for serious/critical violations. Lighthouse CI runs nightly and on demand against a local stub stack, report-only (`warn` budgets, $0, no hosted server). The server-rendered monoliths get no component tests; the UI-channel system tests cover them, and React, with a dedicated axe assertion (`isAccessible()`) on the greeting screen ([TS UI client check](../system-test/typescript/src/testkit/driver/adapter/ui/client/MyGreeterUiClient.ts), [Java](../system-test/java/src/main/java/com/mycompany/mygreeter/testkit/driver/adapter/shared/client/playwright/PageClient.java), [.NET](../system-test/dotnet/Driver.Adapter/Shared/Client/Playwright/PageClient.cs)) |


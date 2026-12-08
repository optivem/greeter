# Test Taxonomy: System-Test Suites

MyGreeter's tests are system tests: they drive the booted system through its UI or API, with JSONPlaceholder (the one external system) either stubbed or real. The suites differ by what they ask and which JSONPlaceholder they use. The suite ids below are the `id`s in `system-test/<language>/tests.yaml`; the same suites exist in Java, .NET and TypeScript.

For the commit-stage pipeline and CI wiring see [docs/pipeline/commit-stage.md](../pipeline/commit-stage.md).

---

## The suites

| Suite (`id`) | JSONPlaceholder | Channels | What it proves |
|---|---|---|---|
| **Smoke** (`smoke-stub`, `smoke-real`) | stub / real | system and external | The system (UI, API) and JSONPlaceholder are reachable. |
| **Acceptance** (`acceptance-parallel-api`, `acceptance-parallel-ui`, `acceptance-isolated-api`, `acceptance-isolated-ui`) | stub | API, UI | The behaviour of each use-case scenario (UC-001 Greet User), against a stubbed JSONPlaceholder. The `isolated` tests take the shared stub down or make it slow, so they run on their own, never in parallel with the others. |
| **Contract** (`contract-stub`, `contract-stub-isolated`, `contract-real`) | stub / real | JSONPlaceholder driver | Our stub agrees with the real JSONPlaceholder (see below). |
| **E2E** (`e2e-api`, `e2e-ui`) | real | API, UI | The whole path works against the public JSONPlaceholder test instance. |

Acceptance tests carry the `@UC-001.N` tag of the acceptance criteria they cover (`@Tag` in Java, `[Trait("tag", ...)]` in .NET, `criteria()` in TypeScript); `gh optivem spec check` reads those tags (see [use cases](../shared/specs/use-cases/README.md)).

---

## Contract tests

JSONPlaceholder is someone else's system and will never run our verification, so there is no Pact-style contract. The agreement is pinned by running the same assertions twice, from a shared base class:

| Test (under `latest/contract/jsonplaceholder/`) | Run by suite | Against |
|---|---|---|
| `JsonPlaceholderStubContractTest` | `contract-stub` | the stub (WireMock) |
| `JsonPlaceholderStubIsolatedContractTest` (Java; `JsonPlaceholderStubContractIsolatedTest` in .NET) | `contract-stub-isolated` | the stub, made unavailable or slow |
| `JsonPlaceholderRealContractTest` | `contract-real` | the public JSONPlaceholder test instance |

(.NET has the same tests as `SystemTests/Latest/ExternalSystemContractTests/JsonPlaceholder/JsonPlaceholder*Test.cs`, TypeScript as `latest/contract/json-placeholder/json-placeholder-*-test.spec.ts`.) The stub and real tests share one base per language (Java `JsonPlaceholderBaseContractTest`, .NET and TypeScript `BaseJsonPlaceholderContractTest`), so a stub that drifts from the real system turns the real run red.

The `Stub` / `Real` split is load-bearing: the real run calls a service on the internet, so it is a suite of its own (`contract-real`) and the stub run needs no internet.

Parity is scoped to reading a user: the public test instance is read-only for practical purposes and its error responses cannot be provoked on demand. The real driver's `returns*` seeding steps are therefore deliberate no-ops (a real system cannot be configured).

---

## Which test goes where

| Question | Suite |
|---|---|
| Are the system and JSONPlaceholder up? | smoke |
| Does the system behave as a use-case scenario says, with JSONPlaceholder staged by the test? | acceptance |
| Does the stub still look like the real JSONPlaceholder? | contract |
| Does the whole path work against the real JSONPlaceholder? | e2e |

A test that stages a failure (JSONPlaceholder down or slow) is `isolated`: it changes the shared stub for everyone, so it never runs in parallel with the rest.

---

## Known gap: the demo stub mappings are unverified

`external-systems/stubs/demo-mappings/jsonplaceholder-users-*.json` is demo data for hand-driven stub stacks (the k6 load test, the ZAP scan; loaded by `load-demo-mappings.sh`). WireMock loads only `mappings/` (the health check), so no test run serves it: a call no test stubbed gets WireMock's 404. The JSONPlaceholder stub definitions (the demo mappings, `JsonPlaceholderStubDriver`'s runtime registration) agree today (same `{id, name}` shape, same 404-on-unknown), but the agreement is hand-maintained: renaming `name` in the JSON turns nothing red. This is drift risk for the demo runs only, not a live defect.

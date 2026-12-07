# 2026-12-07 07:05:28 UTC — Rebuild greeter with shop's structure and a JSONPlaceholder greeting

> 🤖 **Picked up by agent** — Valentina_Desk at 2026-12-07T07:41:28Z

**Issue:** optivem/greeter#40

## TL;DR

**Why:** `gh optivem init` copies shop, so every new student repo starts with shop's whole domain, slow tests, and a kickoff step to strip it out. Greeter comes back as the small app `init` copies instead (optivem/hq#27).
**End result:** `optivem/greeter` has exactly shop's structure (folders, languages, architectures, workflows, config) but one greeting use case calling JSONPlaceholder, and every pipeline on `main` is green.

## Outcomes

- greeter's tree mirrors shop's layout at shop `b19904c5`, with `optivem/shop` → `optivem/greeter` naming.
- One use case in every language and architecture: `GET /greetings/{userId}` → `Hello, <name>!`, name from JSONPlaceholder `GET <base>/users/{id}` (base `https://jsonplaceholder.typicode.com`, overridable by setting); unknown user and JSONPlaceholder down each give a clear error.
- External systems: JSONPlaceholder only (a stub for acceptance tests, a contract test against the real API), in every language.
- No shop domain words left; `./compile-all.sh` passes; system tests `--sample` pass per language; pipelines on `main` green.

## Decisions (settled 2026-12-07, optivem/hq#27)

- Rebuild inside the existing `optivem/greeter` (un-archived), not a new repo.
- Route: copy shop's tree, then shrink the domain (no fresh rewrite).
- External system: JSONPlaceholder.
- Work happens on branch `rebuild-from-shop`; merging into `main` needs the user's yes (a public, student-visible change).
- (2026-12-07, user) Database: keep Postgres, migrations and their pipeline steps, with one tiny table recording each greeting served.
- (2026-12-07, user) Sign-in: drop Keycloak and all sign-in code, pages, realm files and workflow vars; the greeting is public.
- (2026-12-07, user) Code placeholder name: `MyGreeter` / `com.mycompany.mygreeter` / `MyCompany.MyGreeter`; kebab `my-greeter`; deployed names `greeter-backend`, `greeter-frontend`, `greeter-monolith`, `greeter-qa`, `greeter-prod`.
- External-system id in configs: `jsonplaceholder`, real-kind `test-instance` (as shop's `crm` today); no simulator. WireMock stub prefix `/jsonplaceholder`.

## Invariants / non-goals

- Layout parity with shop: same folder names, config file names, workflow names (with `shop` → `greeter` where the name carries the repo). Never restructure.
- Language parity: java, dotnet, typescript change together.
- Follow shop's `CLAUDE.md` gate (copied into greeter): `./compile-all.sh`; .NET also `dotnet test`; system tests `--sample` per language.
- Not in scope: `gh optivem init` changes (optivem/gh-optivem#165), the old greeter-* repos (optivem/hq#28).

## ▶ Next executable step (resume here)

Step 3: rename the product tokens listed in Step 3 across every tracked file (skip `bin/`, `obj/`, `build/`, `node_modules/`), move the `com/mycompany/myshop` package folders (main and test, every Java project and system-test/java) to `mygreeter`, rename the dotnet `MyCompany.MyShop.*` csproj/sln/namespace files, and the TypeScript `my-shop-*` files. Then refresh lockfiles only if a package name changed. Gate: `./compile-all.sh` passes and `dotnet test` passes in `system/monolith/dotnet/Tests` and `system/multitier/backend-dotnet/Tests`. Unblocks Step 4.

## Findings (Step 2 inventory, 2026-12-07)

- Configs: 12 `kind: system` (monolith/multitier × java/dotnet/typescript, each + `-legacy`), 1 `kind: component` (`multitier-clean-java`). External systems today: `clock`, `erp`, `tax` (simulator) and `crm` (JSONPlaceholder `/users`, test-instance, stub only) → collapse to one `jsonplaceholder`. Path keys embed `com/mycompany/myshop`.
- `system/monolith/{java,dotnet,typescript}` (Spring+Thymeleaf / ASP.NET Razor / Next.js; Postgres, Keycloak OIDC, Flyway): API orders/products/coupons/profile/admin + `/health`; pages account, admin-coupons, cart, catalog, checkout(+confirmation), new-order, order-details, order-history, product(+not-found). Gateways Erp/Tax/Clock. → keep bootstrap, error handling, `/health`, OpenApi, observability; add `GreetingController` (`GET /api/greetings/{userId}` or shop's `/api` prefix convention), `GreetingService`, `JsonPlaceholderClient` (base URL setting, 404 → unknown user, connect/5xx → upstream unavailable, both problem-details), one greeting page (userId input + result) for the ui channel; delete the rest and auth.
- `system/multitier/backend-{java,dotnet,typescript}`: same API minus pages (+ Status controller, Component/Contract/Integration/Unit tests, Pact provider) → same shrink. `frontend-react`: 12 pages, auth/, features, services → one Greeting page + `greeting-service.ts`, delete auth/.
- `system/multitier/backend-clean-java` (306 files: Coupon/Order domain, embedded testkit, erp/clock/tax contract tests, benchmark) → clean slice `Greeting`/`UserId`/`UserName`, use case `GreetUser`, port `UserDirectory`, adapter `JsonPlaceholderUserDirectory`; keep source sets and Gradle tasks `test`, `componentTest`, `integrationTest`, `contractTest`, `checkstyleAll` (workflow depends on them).
- `system/db`: 7 migrations + `seed/demo-volume.sql` → one `init` migration with the greetings table; drop outbox/idempotency/orders/coupons/profiles and the seed (or a 1-row seed).
- `external-systems/`: `erp-images/` and `simulators/` → delete; `stubs/` (WireMock) → mappings `jsonplaceholder-health`, demo `jsonplaceholder-users-1` (Leanne Graham), `-users-404`, a fault mapping for "down"; delete erp/tax/clock mappings.
- `docker/**`: 24 compose files + `systems.yaml` per lang×arch → drop keycloak and simulator services, keep postgres/db-migrate, rename `my-shop-*` → `my-greeter-*`; health list → app, API, JSONPlaceholder stub/real. `docker/keycloak/` → delete (+ `.github/actions/deploy-keycloak`, `reconcile-sign-up.sh`). `grafana/alerting/shop-slo-alerts.yaml` → `greeter-slo-alerts.yaml`.
- `contracts/frontend-backend.json` → one interaction `GET greeting for user 1`; consumed by frontend pact tests, verified by java/dotnet/typescript providers.
- `system-test/{java,dotnet,typescript}`: suites in `tests.yaml` (11) and `tests.legacy.yaml` (27, mod02..mod11) keep their ids. Latest: acceptance 34 classes → `GreetUserPositiveTest`, `GreetUserNegativeTest`, `GreetUserNegativeIsolatedTest` (down via stub fault; isolated suites must keep ≥1 test); contract clock/erp/tax → `JsonPlaceholder{Base,Real,Stub,StubIsolated}ContractTest`; smoke → `JsonPlaceholderSmokeTest`, `MyGreeterSmokeTest`; e2e → `GreetUserPositiveTest`. Legacy mod02..mod11 (~80 files/lang) → same modNN structure, thin rewrites to the one use case. Testkit: `MyShopDriver` → `MyGreeterDriver.greet(userId)`, `external/jsonplaceholder`, delete clock/erp/identity/tax, `UserAccount`/`UserIdentity`/`ActingUserSelector`, domain values. Update `sampleTest` values and `system-test.paths`.
- Workflows (~100): select by suite id (no test names); reference ERP/Clock/Tax env vars and health checks (`cross-lang-system-verification.yml`), Keycloak vars (`_acceptance-stage*.yml` etc.), `shop-*` image names → edit pass. `perf/k6` → hit greetings; `terraform`, `spec*.yaml`, `docs/` → rename pass; delete `docs/transactional-outbox.md`.
- Risks: legacy rewrites drifting across languages; clean-java task names; removing Keycloak touches many reusable workflows at once (do it as one change); `contract-real`/`smoke-real` hit the public JSONPlaceholder (rate limits).

## Steps

- [ ] Step 3: Rename product tokens everywhere (`MyShop`→`MyGreeter`, `myshop`→`mygreeter`, `myShop`→`myGreeter`, `my-shop`→`my-greeter`, `MyCompany.MyShop`→`MyCompany.MyGreeter`, `shop-backend|frontend|monolith|qa|prod`→`greeter-…`, GHCR `shop-*`→`greeter-*`), incl. moving `myshop` package folders and renaming csproj/sln files; no behaviour change. Done when `./compile-all.sh` passes and `.NET dotnet test` passes.
- [ ] Step 4: Drop sign-in in one coordinated change: Keycloak services/realm/actions, auth code and pages in every system, testkit identity ports/adapters, workflow Keycloak vars. Done when `./compile-all.sh` passes and `--sample` passes for monolith java.
- [ ] Step 5: Shrink monolith-java to the greeting use case + JSONPlaceholder + greetings table (reference implementation), with its system tests (latest + legacy) and the stub mappings. Done when its `./gradlew build` and `system-test run --sample` (monolith java) pass.
- [ ] Step 6: Same for monolith-dotnet and monolith-typescript, matching Step 5's names and layers. Done when their gates and `--sample` runs pass.
- [ ] Step 7: Same for multitier (backends + frontend-react + Pact contract) and backend-clean-java. Done when `./compile-all.sh` passes and `--sample` passes per language.
- [ ] Step 8: External systems leftovers: configs' `external-systems:` collapsed to `jsonplaceholder`, simulators and erp-images deleted, contract tests pass against the real JSONPlaceholder in all three languages.
- [ ] Step 9: Workflows, perf, terraform, spec, README and docs describe greeter (what it is, that `gh optivem init` copies it); grep for shop's domain words (Order, Product, Coupon, Cart, Checkout, Erp, Tax, Clock, Keycloak) finds nothing outside history. Done when the grep is empty and `validate-all-gh-optivem-config.sh` passes.
- [ ] Step 10: Repo setup so pipelines can run (environments, Actions variables/secrets as shop has them). Anything only a person can do (secrets, cloud accounts) becomes a `human` sub-issue of optivem/greeter#40. Done when the commit-stage workflows run green on the branch.
- [ ] Step 11: Merge into `main` after the user's yes; every pipeline on `main` green.

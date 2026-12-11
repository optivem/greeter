# MyGreeter

[![Latest release](https://img.shields.io/github/v/release/optivem/greeter?label=release)](https://github.com/optivem/greeter/releases/latest)

MyGreeter (`greeter`) is a minimal "Hello, <name>!" system, built to be copied: a catalog of project templates organized by two independent dimensions, **system** (the application: monolith or multitier, in Java, .NET or TypeScript) and **system-test** (the test harness, in Java, .NET or TypeScript), plus the CI/CD pipelines, perf test, and cloud setup around them. Each template is self-contained and copy-paste-ready.

`gh optivem init` copies greeter as the starting point of a new project ([optivem/gh-optivem#165](https://github.com/optivem/gh-optivem/issues/165)); `gh optivem kickoff` then moves the copy from this sample to your own product.

**Interviewing or reviewing this repo?** Start with the [guided tour](docs/tour.md).

## Local prerequisites

To build and test locally, install:

- **JDK 25**, **.NET SDK 11** and **Node.js 26**: every language is built (`./compile-all.sh`, the system tests), so a missing or older SDK fails the build.
- **Docker**, running: the systems and the system tests run in containers.
- **gh CLI**, logged in (`gh auth login`), with the **gh optivem** extension (`gh extension install optivem/gh-optivem`).

Only for cloud work (`setup-gcp.sh`, `docs/operations/*`): **gcloud CLI**, **Terraform**, **neonctl** and **jq**.

Run `./check-prereqs.sh` to check them all: it prints what is missing or on the wrong version, with the install command for your OS. [CONTRIBUTING.md](CONTRIBUTING.md#prerequisites) has the install commands; the [devcontainer](.devcontainer/README.md) has every tool already installed.

## Verification

[![meta-prerelease-stage](https://github.com/optivem/greeter/actions/workflows/meta-prerelease-stage.yml/badge.svg)](https://github.com/optivem/greeter/actions/workflows/meta-prerelease-stage.yml)
[![meta-release-stage](https://github.com/optivem/greeter/actions/workflows/meta-release-stage.yml/badge.svg?event=push)](https://github.com/optivem/greeter/actions/workflows/meta-release-stage.yml)

**meta-prerelease-stage** — runs the prerelease pipeline (local → commit → Docker Compose acceptance gates) across all languages and architectures; tags the SHA as `meta-v<VERSION>-rc.<N>` on success. Does not release to production. Flavor RCs come only from the manually dispatched cloud acceptance stages (see [Acceptance Stage](docs/pipeline/acceptance-stage.md)).
**meta-release-stage** — takes a meta-rc tag, orchestrates production releases across all 6 flavor prod-stages, tags `meta-v<VERSION>`, and bumps the root meta VERSION via `bump-patch-version-meta`. Each flavor's prod-stage bumps its own per-system VERSION (`system/<arch>/<lang>/VERSION`) post-release. This is the single canonical release path.

## Cleanup

[![cleanup](https://github.com/optivem/greeter/actions/workflows/cleanup.yml/badge.svg?event=schedule)](https://github.com/optivem/greeter/actions/workflows/cleanup.yml)

Daily cleanup (23:00 UTC) of superseded deployments, prerelease git tags, GitHub releases, and Docker image tags.

## Cloud setup files

`setup-gcp.sh`, `teardown-gcp.sh`, `setup-custom-domains.sh`, `teardown-everything.sh` and `terraform/` (except `terraform/README.md`) are owned by [optivem/shop](https://github.com/optivem/shop); greeter only receives them. Never edit them here: fix them in shop, then run `scripts/sync-cloud-setup-from-shop.sh [path-to-shop-checkout]` to delete greeter's copies and re-copy them (from shop `main` when no checkout is given).

## Claude Code on the web (cloud sessions)

A Claude Code cloud session (claude.ai/code) runs in a container whose network is limited to package registries plus the hosts its environment allows. The three languages need different setup:

| Language | Works out of the box? | What to set up |
|---|---|---|
| Java | No | The image ships JDK 21, Gradle and Maven, and Maven Central is an allowed package registry, but every Java project (`system/monolith/java`, `system/multitier/backend-java`, `system-test/java`) needs a JDK 25 toolchain, which the image lacks and Gradle can't download here (`api.adoptium.net` is not allowed): CI is their compile check. |
| TypeScript | Yes | Nothing. The image ships Node 22, and npm is an allowed package registry, so `npm ci && npm run typecheck` works. |
| .NET | No | The image has no .NET SDK, and the SDK download host is not a package registry. Allow it, then install the SDK (below). NuGet restores need no extra host. |

**.NET setup**: in the environment's settings (claude.ai/code, the environment's network access), add the allowed hosts `dot.net` and `builds.dotnet.microsoft.com`. Then add this line to the environment's setup script, so every new session gets the SDK:

```bash
curl -fsSL https://dot.net/v1/dotnet-install.sh | bash -s -- --channel 11.0 --install-dir /usr/local/dotnet && ln -sf /usr/local/dotnet/dotnet /usr/local/bin/dotnet || true
```

**System tests (all languages)**: the image ships Docker, but its daemon isn't running at start; run `dockerd > /tmp/dockerd.log 2>&1 &` once per session. Docker Hub images pull out of the box.  The `gh optivem` extension isn't preinstalled either.

The full environment then looks like this: allowed hosts `dot.net`, `builds.dotnet.microsoft.com` (package registries stay allowed), and the setup script ends with the .NET line above.

## Architecture

The system under test is deliberately tiny: one use case, `GET /api/greetings/{userId}`, which answers `{ "message": "Hello, <name>!" }` with the name of that user from JSONPlaceholder. It keeps one table in Postgres (the greetings it served). The point is the pipeline and the test architecture around it, not the domain.

### Monolith

```mermaid
graph LR
    User -->|UI / API| Monolith
    Monolith -->|REST| JSONPlaceholder
    Monolith --> DB[(Postgres)]
```

### Multitier

```mermaid
graph LR
    User -->|UI| Frontend
    User -->|API| Backend
    Frontend -->|REST| Backend
    Backend -->|REST| JSONPlaceholder
    Backend --> DB[(Postgres)]
```

JSONPlaceholder is the only external system. In the E2E, QA and production stages it is the public test instance (`jsonplaceholder.typicode.com`); in the acceptance stage it is a WireMock stub (`external-systems/stubs`).

## Use Cases

There is one use case, UC-001 Greet User, with its narrative, business rules and acceptance criteria, indexed in [Use Cases](docs/shared/specs/use-cases/README.md).

```mermaid
graph LR
    Visitor([Visitor])
    JSONPlaceholder([JSONPlaceholder])

    Visitor --> GreetUser(UC-001 Greet User)
    GreetUser --> JSONPlaceholder
```

Failures are part of the use case: an invalid user id is a 422, an unknown user a 404, and JSONPlaceholder being down or slow a 503 with `Retry-After`.

## System Templates

Pick based on your architecture and language:

### Monolith

| Language | Directory | Framework | Port | SonarCloud |
|---|---|---|---|---|
| Java | `system/monolith/java/` | Spring Boot + Thymeleaf (SSR) | 8080 | [greeter-monolith-java](https://sonarcloud.io/project/overview?id=optivem_greeter-monolith-java) |
| .NET | `system/monolith/dotnet/` | ASP.NET Core Razor Pages | 8080 | [greeter-monolith-dotnet](https://sonarcloud.io/project/overview?id=optivem_greeter-monolith-dotnet) |
| TypeScript | `system/monolith/typescript/` | Next.js (SSR) | 3000 | [greeter-monolith-typescript](https://sonarcloud.io/project/overview?id=optivem_greeter-monolith-typescript) |

### Multitier

#### Frontend

| Language | Directory | Framework | Port | SonarCloud |
|---|---|---|---|---|
| TypeScript | `system/multitier/frontend-react/` | React + Nginx | 8080 | [greeter-multitier-frontend-react](https://sonarcloud.io/project/overview?id=optivem_greeter-multitier-frontend-react) |

#### Backend

| Language | Directory | Framework | Port | SonarCloud |
|---|---|---|---|---|
| Java | `system/multitier/backend-java/` | Spring Boot API | 8081 | [greeter-multitier-backend-java](https://sonarcloud.io/project/overview?id=optivem_greeter-multitier-backend-java) |
| .NET | `system/multitier/backend-dotnet/` | ASP.NET Core API | 8081 | [greeter-multitier-backend-dotnet](https://sonarcloud.io/project/overview?id=optivem_greeter-multitier-backend-dotnet) |
| TypeScript | `system/multitier/backend-typescript/` | NestJS API | 8081 | [greeter-multitier-backend-typescript](https://sonarcloud.io/project/overview?id=optivem_greeter-multitier-backend-typescript) |

## System-Test Templates

Pick based on your preferred test language (independent of system language):

| Language | Directory | Framework |
|---|---|---|
| Java | `system-test/java/` | JUnit 5 + Playwright |
| .NET | `system-test/dotnet/` | xUnit + Playwright |
| TypeScript | `system-test/typescript/` | Jest + Playwright |

Each system-test includes docker-compose files for both architectures in `local` and `pipeline` variants (e.g. `docker-compose.local.monolith.real.yml`, `docker-compose.pipeline.multitier.stub.yml`). Remove the files for the architecture you don't need.

## CI/CD Pipelines

The `.github/workflows/` directory contains runnable pipelines for all 6 matched-language combinations (system + system-test):

### Monolith Java

[![monolith-commit-stage](https://github.com/optivem/greeter/actions/workflows/monolith-java-commit-stage.yml/badge.svg?branch=main)](https://github.com/optivem/greeter/actions/workflows/monolith-java-commit-stage.yml)
[![acceptance-stage](https://github.com/optivem/greeter/actions/workflows/monolith-java-acceptance-stage.yml/badge.svg?branch=main)](https://github.com/optivem/greeter/actions/workflows/monolith-java-acceptance-stage.yml)
[![acceptance-stage-docker-compose](https://github.com/optivem/greeter/actions/workflows/monolith-java-acceptance-stage-docker-compose.yml/badge.svg?branch=main)](https://github.com/optivem/greeter/actions/workflows/monolith-java-acceptance-stage-docker-compose.yml)
[![acceptance-stage-docker-compose-legacy](https://github.com/optivem/greeter/actions/workflows/monolith-java-acceptance-stage-docker-compose-legacy.yml/badge.svg?branch=main)](https://github.com/optivem/greeter/actions/workflows/monolith-java-acceptance-stage-docker-compose-legacy.yml)
[![qa-stage](https://github.com/optivem/greeter/actions/workflows/monolith-java-qa-stage.yml/badge.svg?branch=main)](https://github.com/optivem/greeter/actions/workflows/monolith-java-qa-stage.yml)
[![qa-signoff](https://github.com/optivem/greeter/actions/workflows/monolith-java-qa-signoff.yml/badge.svg?branch=main)](https://github.com/optivem/greeter/actions/workflows/monolith-java-qa-signoff.yml)
[![prod-stage](https://github.com/optivem/greeter/actions/workflows/monolith-java-prod-stage.yml/badge.svg?branch=main)](https://github.com/optivem/greeter/actions/workflows/monolith-java-prod-stage.yml)

### Monolith .NET

[![monolith-commit-stage](https://github.com/optivem/greeter/actions/workflows/monolith-dotnet-commit-stage.yml/badge.svg?branch=main)](https://github.com/optivem/greeter/actions/workflows/monolith-dotnet-commit-stage.yml)
[![acceptance-stage](https://github.com/optivem/greeter/actions/workflows/monolith-dotnet-acceptance-stage.yml/badge.svg?branch=main)](https://github.com/optivem/greeter/actions/workflows/monolith-dotnet-acceptance-stage.yml)
[![acceptance-stage-docker-compose](https://github.com/optivem/greeter/actions/workflows/monolith-dotnet-acceptance-stage-docker-compose.yml/badge.svg?branch=main)](https://github.com/optivem/greeter/actions/workflows/monolith-dotnet-acceptance-stage-docker-compose.yml)
[![acceptance-stage-docker-compose-legacy](https://github.com/optivem/greeter/actions/workflows/monolith-dotnet-acceptance-stage-docker-compose-legacy.yml/badge.svg?branch=main)](https://github.com/optivem/greeter/actions/workflows/monolith-dotnet-acceptance-stage-docker-compose-legacy.yml)
[![qa-stage](https://github.com/optivem/greeter/actions/workflows/monolith-dotnet-qa-stage.yml/badge.svg?branch=main)](https://github.com/optivem/greeter/actions/workflows/monolith-dotnet-qa-stage.yml)
[![qa-signoff](https://github.com/optivem/greeter/actions/workflows/monolith-dotnet-qa-signoff.yml/badge.svg?branch=main)](https://github.com/optivem/greeter/actions/workflows/monolith-dotnet-qa-signoff.yml)
[![prod-stage](https://github.com/optivem/greeter/actions/workflows/monolith-dotnet-prod-stage.yml/badge.svg?branch=main)](https://github.com/optivem/greeter/actions/workflows/monolith-dotnet-prod-stage.yml)

### Monolith TypeScript

[![monolith-commit-stage](https://github.com/optivem/greeter/actions/workflows/monolith-typescript-commit-stage.yml/badge.svg?branch=main)](https://github.com/optivem/greeter/actions/workflows/monolith-typescript-commit-stage.yml)
[![acceptance-stage](https://github.com/optivem/greeter/actions/workflows/monolith-typescript-acceptance-stage.yml/badge.svg?branch=main)](https://github.com/optivem/greeter/actions/workflows/monolith-typescript-acceptance-stage.yml)
[![acceptance-stage-docker-compose](https://github.com/optivem/greeter/actions/workflows/monolith-typescript-acceptance-stage-docker-compose.yml/badge.svg?branch=main)](https://github.com/optivem/greeter/actions/workflows/monolith-typescript-acceptance-stage-docker-compose.yml)
[![acceptance-stage-docker-compose-legacy](https://github.com/optivem/greeter/actions/workflows/monolith-typescript-acceptance-stage-docker-compose-legacy.yml/badge.svg?branch=main)](https://github.com/optivem/greeter/actions/workflows/monolith-typescript-acceptance-stage-docker-compose-legacy.yml)
[![qa-stage](https://github.com/optivem/greeter/actions/workflows/monolith-typescript-qa-stage.yml/badge.svg?branch=main)](https://github.com/optivem/greeter/actions/workflows/monolith-typescript-qa-stage.yml)
[![qa-signoff](https://github.com/optivem/greeter/actions/workflows/monolith-typescript-qa-signoff.yml/badge.svg?branch=main)](https://github.com/optivem/greeter/actions/workflows/monolith-typescript-qa-signoff.yml)
[![prod-stage](https://github.com/optivem/greeter/actions/workflows/monolith-typescript-prod-stage.yml/badge.svg?branch=main)](https://github.com/optivem/greeter/actions/workflows/monolith-typescript-prod-stage.yml)

### Multitier Java

[![backend-commit-stage](https://github.com/optivem/greeter/actions/workflows/multitier-backend-java-commit-stage.yml/badge.svg?branch=main)](https://github.com/optivem/greeter/actions/workflows/multitier-backend-java-commit-stage.yml)
[![frontend-commit-stage](https://github.com/optivem/greeter/actions/workflows/multitier-frontend-react-commit-stage.yml/badge.svg?branch=main)](https://github.com/optivem/greeter/actions/workflows/multitier-frontend-react-commit-stage.yml)
[![acceptance-stage](https://github.com/optivem/greeter/actions/workflows/multitier-java-acceptance-stage.yml/badge.svg?branch=main)](https://github.com/optivem/greeter/actions/workflows/multitier-java-acceptance-stage.yml)
[![acceptance-stage-docker-compose](https://github.com/optivem/greeter/actions/workflows/multitier-java-acceptance-stage-docker-compose.yml/badge.svg?branch=main)](https://github.com/optivem/greeter/actions/workflows/multitier-java-acceptance-stage-docker-compose.yml)
[![acceptance-stage-docker-compose-legacy](https://github.com/optivem/greeter/actions/workflows/multitier-java-acceptance-stage-docker-compose-legacy.yml/badge.svg?branch=main)](https://github.com/optivem/greeter/actions/workflows/multitier-java-acceptance-stage-docker-compose-legacy.yml)
[![qa-stage](https://github.com/optivem/greeter/actions/workflows/multitier-java-qa-stage.yml/badge.svg?branch=main)](https://github.com/optivem/greeter/actions/workflows/multitier-java-qa-stage.yml)
[![qa-signoff](https://github.com/optivem/greeter/actions/workflows/multitier-java-qa-signoff.yml/badge.svg?branch=main)](https://github.com/optivem/greeter/actions/workflows/multitier-java-qa-signoff.yml)
[![prod-stage](https://github.com/optivem/greeter/actions/workflows/multitier-java-prod-stage.yml/badge.svg?branch=main)](https://github.com/optivem/greeter/actions/workflows/multitier-java-prod-stage.yml)

### Multitier .NET

[![backend-commit-stage](https://github.com/optivem/greeter/actions/workflows/multitier-backend-dotnet-commit-stage.yml/badge.svg?branch=main)](https://github.com/optivem/greeter/actions/workflows/multitier-backend-dotnet-commit-stage.yml)
[![frontend-commit-stage](https://github.com/optivem/greeter/actions/workflows/multitier-frontend-react-commit-stage.yml/badge.svg?branch=main)](https://github.com/optivem/greeter/actions/workflows/multitier-frontend-react-commit-stage.yml)
[![acceptance-stage](https://github.com/optivem/greeter/actions/workflows/multitier-dotnet-acceptance-stage.yml/badge.svg?branch=main)](https://github.com/optivem/greeter/actions/workflows/multitier-dotnet-acceptance-stage.yml)
[![acceptance-stage-docker-compose](https://github.com/optivem/greeter/actions/workflows/multitier-dotnet-acceptance-stage-docker-compose.yml/badge.svg?branch=main)](https://github.com/optivem/greeter/actions/workflows/multitier-dotnet-acceptance-stage-docker-compose.yml)
[![acceptance-stage-docker-compose-legacy](https://github.com/optivem/greeter/actions/workflows/multitier-dotnet-acceptance-stage-docker-compose-legacy.yml/badge.svg?branch=main)](https://github.com/optivem/greeter/actions/workflows/multitier-dotnet-acceptance-stage-docker-compose-legacy.yml)
[![qa-stage](https://github.com/optivem/greeter/actions/workflows/multitier-dotnet-qa-stage.yml/badge.svg?branch=main)](https://github.com/optivem/greeter/actions/workflows/multitier-dotnet-qa-stage.yml)
[![qa-signoff](https://github.com/optivem/greeter/actions/workflows/multitier-dotnet-qa-signoff.yml/badge.svg?branch=main)](https://github.com/optivem/greeter/actions/workflows/multitier-dotnet-qa-signoff.yml)
[![prod-stage](https://github.com/optivem/greeter/actions/workflows/multitier-dotnet-prod-stage.yml/badge.svg?branch=main)](https://github.com/optivem/greeter/actions/workflows/multitier-dotnet-prod-stage.yml)

### Multitier TypeScript

[![backend-commit-stage](https://github.com/optivem/greeter/actions/workflows/multitier-backend-typescript-commit-stage.yml/badge.svg?branch=main)](https://github.com/optivem/greeter/actions/workflows/multitier-backend-typescript-commit-stage.yml)
[![frontend-commit-stage](https://github.com/optivem/greeter/actions/workflows/multitier-frontend-react-commit-stage.yml/badge.svg?branch=main)](https://github.com/optivem/greeter/actions/workflows/multitier-frontend-react-commit-stage.yml)
[![acceptance-stage](https://github.com/optivem/greeter/actions/workflows/multitier-typescript-acceptance-stage.yml/badge.svg?branch=main)](https://github.com/optivem/greeter/actions/workflows/multitier-typescript-acceptance-stage.yml)
[![acceptance-stage-docker-compose](https://github.com/optivem/greeter/actions/workflows/multitier-typescript-acceptance-stage-docker-compose.yml/badge.svg?branch=main)](https://github.com/optivem/greeter/actions/workflows/multitier-typescript-acceptance-stage-docker-compose.yml)
[![acceptance-stage-docker-compose-legacy](https://github.com/optivem/greeter/actions/workflows/multitier-typescript-acceptance-stage-docker-compose-legacy.yml/badge.svg?branch=main)](https://github.com/optivem/greeter/actions/workflows/multitier-typescript-acceptance-stage-docker-compose-legacy.yml)
[![qa-stage](https://github.com/optivem/greeter/actions/workflows/multitier-typescript-qa-stage.yml/badge.svg?branch=main)](https://github.com/optivem/greeter/actions/workflows/multitier-typescript-qa-stage.yml)
[![qa-signoff](https://github.com/optivem/greeter/actions/workflows/multitier-typescript-qa-signoff.yml/badge.svg?branch=main)](https://github.com/optivem/greeter/actions/workflows/multitier-typescript-qa-signoff.yml)
[![prod-stage](https://github.com/optivem/greeter/actions/workflows/multitier-typescript-prod-stage.yml/badge.svg?branch=main)](https://github.com/optivem/greeter/actions/workflows/multitier-typescript-prod-stage.yml)

- **Commit stages** trigger automatically on push via path filters
- **Docker Compose acceptance gates** (`acceptance-stage-docker-compose`, `-legacy`) run in every prerelease pipeline run, on the GitHub runner. They are free and tag nothing
- **Cloud acceptance stage** (`acceptance-stage`, Cloud Run) is manual; run it on a commit that passed both gates. It is the only workflow that creates release candidates
- **QA, QA sign-off and production stages** are manual and deploy to Cloud Run; each has a commented-out Docker Compose alternative, which is only a zero-cost stand-in

Details: [Commit Stage](docs/pipeline/commit-stage.md), [Acceptance Stage](docs/pipeline/acceptance-stage.md) (including why legacy is a separate, deletable workflow), [QA and Production Stages](docs/pipeline/qa-and-prod-stages.md), the [Environments](docs/environments.md) (acceptance, E2E, QA, production) and their URLs, the cloud setup and [cost model](terraform/README.md#cost), the opt-in [edge rate limiting](docs/operations/edge-rate-limiting.md), and the operations runbooks: [deploy](docs/operations/deploy.md), [rollback](docs/operations/rollback.md), [DB restore](docs/operations/db-restore.md), [dependency outage](docs/operations/dependency-outage.md), [SLOs and alerts](docs/operations/slos.md).

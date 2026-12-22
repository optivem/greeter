# MyGreeter

[![Latest release](https://img.shields.io/github/v/release/optivem/greeter?label=release)](https://github.com/optivem/greeter/releases/latest)

MyGreeter (`greeter`) is a minimal "Hello, <name>!" system, built to be copied: a catalog of project templates organized by two independent dimensions, **system** (the application: monolith or multitier, in Java, .NET or TypeScript) and **system-test** (the test harness, in Java, .NET or TypeScript), plus the CI/CD pipelines and cloud setup around them. Each template is self-contained and copy-paste-ready.

`gh optivem init` copies greeter as the starting point of a new project ([optivem/gh-optivem#165](https://github.com/optivem/gh-optivem/issues/165)); `gh optivem kickoff` then moves the copy from this sample to your own product.

## Local prerequisites

To build and test locally, install:

- **JDK**, **.NET SDK** and **Node.js**: every language is built (`gh optivem compile --all-configs`, the system tests), so a missing or older SDK fails the build.
- **Docker**, running: the systems and the system tests run in containers.
- **gh CLI**, logged in (`gh auth login`), with the **gh optivem** extension (`gh extension install optivem/gh-optivem`).

`gh optivem environment verify` checks the tools and credentials gh-optivem needs, against the toolchain versions in [template.yaml](template.yaml). `gh optivem cloud setup` checks the cloud tools itself before it starts. [CONTRIBUTING.md](CONTRIBUTING.md#prerequisites) has the setup commands; the [devcontainer](.devcontainer/README.md) has every tool already installed.

## Architecture

The two architecture diagrams are [monolith](docs/design/monolith/architecture.md) and [multitier](docs/design/multitier/architecture.md). JSONPlaceholder is the only external system.

## Use Cases

<!-- optivem-sample:begin -->
There is one use case, UC-001 Greet User, with its narrative, business rules and acceptance criteria, indexed in [Use Cases](docs/use-cases/README.md).

```mermaid
graph LR
    Visitor([Visitor])
    JSONPlaceholder([JSONPlaceholder])

    Visitor --> GreetUser(UC-001 Greet User)
    GreetUser --> JSONPlaceholder
```

Failures are part of the use case: an invalid user id is a 422, an unknown user a 404, and JSONPlaceholder being down or slow a 503.
<!-- optivem-sample:end -->

## Where things are

- `system/` - the application (monolith and multitier, in Java, .NET and TypeScript); each folder has a README with its build-and-run steps
- `system-test/` - the acceptance tests (Java, .NET, TypeScript); each folder has a README with how to run them
- `docs/use-cases/` - the use-case documentation

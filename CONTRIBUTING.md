# Contributing

How to build and verify changes locally.

- [Prerequisites](#prerequisites)
- [Running system tests](#running-system-tests)

## Prerequisites

Install these tools locally, matching the versions CI uses. `gh optivem compile --all-configs` and the system tests build every language, so a missing SDK fails the build.

| Toolchain | Version | Install (Windows) |
|---|---|---|
| .NET SDK | 11 | `winget install Microsoft.DotNet.SDK.11` |
| JDK | 25 | `winget install Microsoft.OpenJDK.25` |
| Node.js | 26 | `winget install OpenJS.NodeJS.LTS` |
| Docker | — | Docker Desktop |
| gh CLI | — | `winget install --id GitHub.cli -e`, then `gh auth login` |
| gh optivem extension | — | `gh extension install optivem/gh-optivem` (after the gh CLI) |

A .NET SDK older than 11 fails with `NETSDK1045` ("does not support targeting .NET 11.0").

Run `gh optivem environment verify` to check the tools and credentials gh-optivem needs (`gh optivem environment setup` installs what is missing). The cloud tools are checked by `gh optivem cloud setup` itself before it starts; see gh-optivem's [cloud setup guide](https://github.com/optivem/gh-optivem/blob/main/docs/cloud-setup.md). The [devcontainer](.devcontainer/README.md) has every tool pre-installed.

## Running the system locally — `gh optivem system start --system real`

To click through a change in the browser, without tests:

```bash
export GH_OPTIVEM_CONFIG=gh-optivem-multitier-typescript.yaml
gh optivem system start --system real --ui-dev   # stack in Docker + hot-reloading frontend dev server (best for UI work)
gh optivem system start --system real            # whole stack in Docker, built from your working copy (http://localhost:3311)
gh optivem system stop                           # stop it
```

Any `gh-optivem-<architecture>-<language>.yaml` works (`--ui-dev` is multitier only).
`--system real` starts only the `real` stack; for tests use `gh optivem system start` below.

## Running system tests

The `gh optivem` CLI extension (`gh extension install optivem/gh-optivem`) orchestrates the docker-compose stacks and runs the test suites.

### All variants at once — `gh optivem test --all-configs`

From the repo root:

```bash
gh optivem test --all-configs --restart
```

Runs every `gh-optivem-*.yaml` (both architectures, all three languages) and every suite of each, **latest** and
**legacy** included, with one system start/stop per config and suite. It prints one summary and
exits non-zero on any failure. `--restart` rebuilds changed services. For a subset, run one config at a time
with `-c gh-optivem-<architecture>-<language>.yaml`.

### Single language — `gh optivem system-test run`

Point `GH_OPTIVEM_CONFIG` at the variant yaml at the repo root, then run the
commands without per-flag overrides. Substitute `<language>` ∈ {java, dotnet,
typescript} and `<architecture>` ∈ {monolith, multitier}:

```pwsh
$env:GH_OPTIVEM_CONFIG = "gh-optivem-<architecture>-<language>.yaml"

# Bring up the docker-compose stacks
gh optivem system start

# Prepare the test harness (npm ci / gradle compile / dotnet build, depending on language)
gh optivem system-test setup

# Run the latest suites
gh optivem system-test run

# Or a fast smoke (one sample per suite)
gh optivem system-test run --sample

# Stop when done
gh optivem system stop
```

For the legacy suites, select the `legacy` suite of the same config and re-run setup (legacy has its own setupCommands block):

```pwsh
gh optivem system-test setup --suite legacy
gh optivem system-test run --suite legacy
```

Where `gh-optivem-<architecture>-<language>-legacy.yaml` still exists (monolith-dotnet, monolith-typescript, multitier-dotnet: their legacy `dsl-core` path differs, so `gh optivem config migrate` cannot merge them), point `GH_OPTIVEM_CONFIG` at that file instead and drop `--suite legacy`.

Use this when iterating on a single language, or for the `--sample`
pre-commit verification described in [CLAUDE.md](CLAUDE.md).

Do **not** substitute `./gradlew test`, `mvn test`, `dotnet test`, or `npm
test` — these wrappers manage Docker containers and per-suite environment
variables that the raw toolchain does not.

## Line endings

The root [`.gitattributes`](.gitattributes) is the single source of truth: LF everywhere, CRLF for `*.bat` and `*.cmd`, and binary types declared explicitly. Don't add nested `.gitattributes` files. When you add a new binary type, declare it in the root file. The `check-line-endings` workflow fails otherwise.

On Windows, clone inside WSL or the dev container rather than on the Windows filesystem, so scripts keep their LF endings and run in Linux.

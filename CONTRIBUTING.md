# Contributing

How to build and verify changes locally.

- [Prerequisites](#prerequisites)
- [Running system tests](#running-system-tests)

## Prerequisites

Install these tools locally, matching the versions CI uses. `./compile-all.sh` and the system tests build every language, so a missing SDK fails the build.

| Toolchain | Version | Install (Windows) |
|---|---|---|
| .NET SDK | 11 | `winget install Microsoft.DotNet.SDK.11` |
| JDK | 25 | `winget install Microsoft.OpenJDK.25` |
| Node.js | 26 | `winget install OpenJS.NodeJS.LTS` |
| Docker | — | Docker Desktop |
| gh CLI | — | `winget install --id GitHub.cli -e`, then `gh auth login` |
| gh optivem extension | — | `gh extension install optivem/gh-optivem` (after the gh CLI) |

A .NET SDK older than 11 fails with `NETSDK1045` ("does not support targeting .NET 11.0").

For cloud work (`setup-gcp.sh`, reading Cloud Run logs) you also need these optional tools:

| Tool | Install (Windows) | Then |
|---|---|---|
| gcloud CLI | `winget install --id Google.CloudSDK -e` | `gcloud auth login` |
| Terraform | `winget install --id Hashicorp.Terraform -e` | |
| neonctl | `npm i -g neonctl` | `neonctl auth` |
| jq | `winget install --id jqlang.jq -e` | |

Run `./check-prereqs.sh` to check all of the above at once: it prints the version of each tool it finds, the install command for anything missing or on the wrong version, and the login/start command for anything installed but not ready, and exits non-zero only when a required tool is missing. `./check-prereqs.sh --cloud` checks only the cloud tools, all as required (`setup-gcp.sh` runs it). The [devcontainer](.devcontainer/README.md) has every tool pre-installed.

## Running the system locally — `run-local.sh`

To click through a change in the browser, without tests:

```bash
./run-local.sh dev     # stack in Docker + hot-reloading frontend on http://localhost:5173 (best for UI work)
./run-local.sh         # whole stack in Docker, built from your working copy (http://localhost:3311)
./run-local.sh down    # stop it
```

Both take an optional `<architecture> <language>` (default `multitier typescript`, e.g. `./run-local.sh up monolith java`).
Only the `real` stack is started; for tests use `gh optivem system start` below.

## Running system tests

The `gh optivem` CLI extension orchestrates the docker-compose stacks and runs
the test suites. Greeter keeps system tests only: the `system/**` projects have no unit,
component, integration or Pact contract tests (optivem/greeter#85), so there is no
`dotnet test` / `./gradlew test` / `npm test` step for them. Install it once with:

```bash
gh extension install optivem/gh-optivem
```

### All languages at once — `test-all.sh`

From the repo root:

```bash
./test-all.sh -a monolith
```

Runs both **latest** and **legacy** suites across all three languages (.NET,
Java, TypeScript) sequentially, prints a per-language / per-phase summary, and
exits non-zero on any failure.

Useful flags:

- `-l dotnet,java` — run only a subset of languages
- `-a multitier` — run against the multitier architecture instead of monolith
- `--restart` — pass `--restart` through to `gh optivem system start`, so
  changed services are rebuilt/recreated instead of reusing possibly stale
  images (opt-in; the default is a plain `system start`)

Before the first phase the script stops the other architecture's stacks (all
three languages), since monolith and multitier use the same host ports; so
switching between `-a monolith` and `-a multitier` needs no manual
`docker compose down`.

After each phase (latest, then legacy, per language) the script runs
`gh optivem system stop` with that phase's config, so stacks don't pile up and
eat memory. A trap does the same if the run is cut off (Ctrl+C / SIGTERM), and
the script's exit code is preserved.

This is the preferred entry point for verifying cross-language changes.

**Low memory / running from Claude Code.** `./test-all.sh -a multitier` can be
killed partway through by Claude Code's background-shell memory reaper (seen
twice, even starting with ~7.6 GB free; `-a monolith` finishes). Any one of
these avoids it:

- run multitier one language at a time: `./test-all.sh -a multitier -l <lang>`
- run it from a terminal outside Claude Code
- start Claude Code with `CLAUDE_CODE_DISABLE_BG_SHELL_PRESSURE_REAP=1`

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

For the legacy suites, switch the env var to the `-legacy` sibling and re-run setup (legacy has its own setupCommands block):

```pwsh
$env:GH_OPTIVEM_CONFIG = "gh-optivem-<architecture>-<language>-legacy.yaml"
gh optivem system-test setup
gh optivem system-test run
```

Use this when iterating on a single language, or for the `--sample`
pre-commit verification described in [CLAUDE.md](CLAUDE.md).

Do **not** substitute `./gradlew test`, `mvn test`, `dotnet test`, or `npm
test` — these wrappers manage Docker containers and per-suite environment
variables that the raw toolchain does not.

### Resetting local stack data

Local stacks keep their Postgres data between runs, also across
`gh optivem system start --restart`: it lives in the named docker volumes
`my-greeter-stub_postgres-data` and `my-greeter-real_postgres-data`, and every
language and architecture shares the same two (the compose project names are
`my-greeter-stub` / `my-greeter-real` everywhere). Over many runs they fill up with
greetings recorded by test runs, so a local run differs from CI, where every
runner starts empty.

To start from an empty database:

```bash
gh optivem system stop                     # compose down
docker ps --filter name=my-greeter            # must print no containers
docker volume rm my-greeter-stub_postgres-data my-greeter-real_postgres-data
gh optivem system start --restart          # db-migrate re-creates the schema
```

`docker volume rm` refuses while a container still uses the volume; stop every
stack first (each `GH_OPTIVEM_CONFIG` you started). Nothing else needs a
reset: the WireMock stubs and simulators keep their state in memory only.

## Line endings

The root [`.gitattributes`](.gitattributes) is the single source of truth: LF everywhere, CRLF for `*.bat` and `*.cmd`, and binary types declared explicitly. Don't add nested `.gitattributes` files. When you add a new binary type, declare it in the root file. The `check-line-endings` workflow fails otherwise.

On Windows, clone inside WSL or the dev container rather than on the Windows filesystem, so scripts keep their LF endings and run in Linux.

`git status` can't show line-ending drift, because with `eol=lf` a CRLF file on disk counts as unmodified. Check with `git ls-files --eol` instead:

```bash
git ls-files --eol | grep -E 'w/crlf.*eol=lf|w/lf.*eol=crlf'
```

To recover a stale checkout, first commit or stash your work, because this discards local changes. Then rewrite every file:

```bash
git rm --cached -r -q . && git reset --hard
```

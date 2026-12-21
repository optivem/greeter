# Contributing

How to build and verify changes locally.

- [Prerequisites](#prerequisites)
- [Running system tests](#running-system-tests)
- [Sample markers and manifest](#sample-markers-and-manifest)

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
pre-commit verification described in [AGENTS.md](AGENTS.md).

Do **not** substitute `./gradlew test`, `mvn test`, `dotnet test`, or `npm
test` — these wrappers manage Docker containers and per-suite environment
variables that the raw toolchain does not.

## Sample markers and manifest

The greeting use case (UC-001) is a sample: `gh optivem kickoff remove-sample` deletes it so a student starts from an empty system that still builds. Greeter marks what belongs only to the sample in two ways. Removal deletes every path in the manifest, then strips every marked region, then the build must still pass.

### Markers

A marked region is a begin-marker line, the sample-only lines, and an end-marker line. Stripping deletes every line from the begin-marker line through the end-marker line, both included. The token is always `optivem-sample:begin` / `optivem-sample:end`; only the comment syntax changes with the file type:

| Comment style | Files | Begin line | End line |
|---|---|---|---|
| `//` | C#, Java, TypeScript, JavaScript, Gradle | `// optivem-sample:begin` | `// optivem-sample:end` |
| `#` | YAML, shell, Dockerfile, `.properties`, `.env` | `# optivem-sample:begin` | `# optivem-sample:end` |
| `<!-- -->` | Markdown, HTML, XML (`.csproj`, `pom.xml`) | `<!-- optivem-sample:begin -->` | `<!-- optivem-sample:end -->` |
| `--` | SQL | `-- optivem-sample:begin` | `-- optivem-sample:end` |
| `/* */` | CSS | `/* optivem-sample:begin */` | `/* optivem-sample:end */` |
| `{/* */}` | TSX/JSX inside markup | `{/* optivem-sample:begin */}` | `{/* optivem-sample:end */}` |

Rules:

- A marker is the only content of its line, apart from leading whitespace and the comment syntax. A line that holds anything else is not a marker.
- Pairs don't nest, and every begin has its end in the same file.
- After the strip the file must still compile and lint: put the markers around whole statements, members, imports or blocks, never inside an expression.
- In Markdown, a marker line inside a table or a list breaks it: wrap the whole table or list, or the paragraph.
- File types without comments (e.g. JSON) can't hold markers: such a file is either wholly in the manifest or must not reference the sample.
- A file that belongs only to the sample goes in the manifest, not between markers.

### Manifest

[`sample-manifest.yaml`](sample-manifest.yaml) at the repo root (fixed path) lists the sample-only paths. It is a plain YAML subset, parseable line by line:

```yaml
# docs
files:
  # one comment per build unit, for grouping
  - docs/use-cases/UC-001-greet-user
  - system/monolith/java/src/main/java/com/mycompany/mygreeter/controllers/web/GreetingController.java
```

- One `files:` line, then one `  - <path>` line per path: relative to the repo root, no quotes, no inline comment. A path is a file or a directory (a directory means its whole tree).
- Blank lines and `#` comment lines are allowed anywhere. `files:` with no items is an empty manifest.

### Check

`bash scripts/check-sample-markers.sh` checks the manifest and the markers of every tracked file: it fails, naming the file and line, when a manifest path doesn't exist, a manifest line is malformed, or a marker pair is unbalanced or nested. Its tests are `bash scripts/tests/check-sample-markers.test.sh`. The `check-sample-markers` workflow runs both on every push to `main` and every pull request.

### Dry-run

`bash scripts/dry-run-sample-removal.sh --build all` does the removal on a scratch copy: it deletes the manifest paths, strips the marked regions, fails on any `greet` or `UC-001` left outside [`scripts/dry-run-sample-removal.allow`](scripts/dry-run-sample-removal.allow) (each allowed pattern or path with its reason), then compiles and lints every build unit and lists each system-test kit's tests. Its tests are `bash scripts/tests/dry-run-sample-removal.test.sh`. The `sample-removal-dry-run` workflow runs it per language on every push to `main` and every pull request.

## Line endings

The root [`.gitattributes`](.gitattributes) is the single source of truth: LF everywhere, CRLF for `*.bat` and `*.cmd`, and binary types declared explicitly. Don't add nested `.gitattributes` files. When you add a new binary type, declare it in the root file. The `check-line-endings` workflow fails otherwise.

On Windows, clone inside WSL or the dev container rather than on the Windows filesystem, so scripts keep their LF endings and run in Linux.

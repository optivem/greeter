# Agent Guidelines

This file is the one rules file every coding agent reads (Claude Code, Opencode, Codex, Cursor). Sections marked **Greeter repo only** apply to the greeter repo itself, not to a product scaffolded from it.

## Rehearsal branches: keep permanently — NEVER delete (Greeter repo only)

`rehearsal/*` branches (`rehearsal/<issue>-<slug>`) are kept **permanently** because they are used for student demos. Never delete them — not on the remote, not locally — and never propose them for cleanup, even when they look stale (months old, unmerged, far behind `main`). This applies to branch cleanups, stale-branch audits, and any helper script that prunes branches.

## Documentation: No GitHub Pages

Never enable GitHub Pages on this repo or on repos scaffolded from it. Docs live as plain markdown under `docs/`; link to them from the README using relative paths (e.g. `[Use Cases](docs/use-cases/README.md)`). GitHub renders markdown and Mermaid natively on github.com, which is sufficient for the dev audience and avoids the Pages workflow, `id-token: write` permissions, and deploy-time failures.

If you find yourself proposing a `pages.yml` workflow, a `build_type=workflow` Pages API call, or any `*.github.io` URL, stop and reconsider — the answer is always README + `docs/*.md` links.

## Pre-Commit Verification

Before committing any code changes, always verify compilation locally. The default is to run `gh optivem compile --all-configs` from the repo root — it fans out over the `gh-optivem-*.yaml` configs in the repo root and compiles every project those configs declare, across all three languages, then prints a pass/fail summary. Never commit code that does not compile.

`gh optivem hooks install --pre-commit` installs a git pre-commit hook that compiles and lints the projects your staged files touch, over every `gh-optivem-*.yaml` config.

Coverage is enforced, not assumed: before compiling anything, the command enumerates the project directories under `system/`, `system-test/`, and `external-systems/` and fails if any of them is claimed by no config — and fails equally if a config declares a path that no longer exists. So a green run really does mean every project in the repo compiled. A project with no system under test is not exempt: it registers with its own `kind: component` config, which the script's glob picks up like any other.

If you only touched a single project, you can run that project's compile command directly instead of the full sweep:

Greeter keeps **system tests only**: the unit, component, integration and Pact contract tests under `system/**` were deleted (optivem/greeter#85), so the system projects carry no test sources or test projects, and the gate for them is compile + lint.

- **Java** (monolith/multitier backend): `./gradlew build` in the project directory (compiles, runs checkstyle; there are no tests to run). For `system-test/java` the gate is `./gradlew testClasses` (its `./gradlew build` runs the whole system suite against a booted stack); add the optional `--sample` run below.
- **TypeScript** (monolith / multitier backend / frontend-react): `npm run typecheck` in the project directory - this is what CI runs. Never substitute `npx tsc --noEmit`: in frontend-react the script is `tsc -b` (project references, stricter config), and `tsc --noEmit` passes code that CI rejects.
- **.NET** (monolith/multitier): `dotnet build` in the project directory. `gh optivem compile --all-configs` runs the same compile; there is no `dotnet test` step for the system projects.

### System Test Verification

After compilation passes, check that the stack boots for each affected language: every health check must come up ready. From the repo root, substituting `<language>` ∈ {java, dotnet, typescript} and `<arch>` ∈ {monolith, multitier}:

```pwsh
$env:GH_OPTIVEM_CONFIG = "gh-optivem-<arch>-<language>.yaml"
gh optivem system start
gh optivem system stop
```

This catches docker wiring, env var and health-probe mistakes that compile misses.

**`--sample` is optional.** It runs one test per system-test suite (smoke, acceptance, contract, e2e) against the booted stack. Run it when you changed `system-test/**`, since those tests only execute against a stack; otherwise skip it. Between `start` and `stop`:

```pwsh
gh optivem system-test setup
gh optivem system-test run --sample
```

The full system-test suites run in CI's acceptance stage either way.

To check the configs themselves, run `gh optivem config validate --all-configs` (schema) and `gh optivem config migrate --all-configs` (upgrade to the current schema; merges a latest/legacy pair into one config with a `legacy` suite). `gh optivem environment verify` checks the local tools and credentials.

For full-suite runs across all three languages (latest + legacy), use `gh optivem test --all-configs --restart` from the repo root — see [CONTRIBUTING.md](CONTRIBUTING.md#running-system-tests).

## Fixing Failing Workflows

> **Greeter repo only:** the `meta-prerelease-stage.yml` / `meta-release-stage.yml` checks and the pipeline-first priority below describe the greeter repo's own CI. For a scaffolded product, apply the reproduce / check all languages / test / commit sequence to its own workflows.

**Pipeline failures come first.** A failed optivem/greeter workflow run is the highest-priority work: it pre-empts whatever else is in flight (meta-plan units, plan work, feature work). During long runs, check `gh run list` for failures between units, and triage any failure before starting the next unit. Fix it autonomously (diagnose, fix, commit via the commit skill, push, re-dispatch) without asking per step; still stop for destructive or third-party-visible actions. A transient failure (network reset, runner hiccup) gets one rerun of the failed jobs; a real defect goes through the sequence below.

**Always check the verification workflows explicitly.** `meta-prerelease-stage.yml` and `meta-release-stage.yml` run on a schedule or by dispatch, so their failures quickly fall out of a plain `gh run list -L N`. Every pipeline check (between units, at session start, before reporting "no failures") must include the latest run of each by name:

```bash
for w in meta-prerelease-stage.yml meta-release-stage.yml; do gh run list -w "$w" -L 1 --json databaseId,conclusion,headSha,createdAt; done
```

A latest run that is `failure` counts as a red pipeline even if it is days old. Drill into its inner runs (`gh run view <id> --log-failed`, then the `run <id>) completed with conclusion` lines) down to the failing job. Never dispatch into a workflow's concurrency group while a meta run is using it: that cancels the meta run's inner run and shows up as a false failure.

Before treating a red inner run as "the fix didn't work", check which commit it really tested: read its `commit-sha:` or `HEAD is now at` log line (or the `[sha:...]` in its run name). The `headSha` that `gh run list` shows is the dispatch ref, not the tested SHA, so an inner run dispatched after a fix landed can still be testing the commit the meta run started on.

When fixing a failing CI workflow, always follow this sequence:

1. **Reproduce locally first**: Before making any code changes, run `gh optivem system-test run` locally with the appropriate flags to reproduce the failure. Report whether the failure was reproduced or not.
2. **Check all languages for the same issue**: The greeter repo has parallel implementations in .NET, Java, and TypeScript. When a test fails in one language, check the equivalent test in the other languages for the same problem or inconsistency. Fix all affected languages, not just the one that failed.
3. **Test locally after fixing**: After applying the fix, run `gh optivem system-test run` again locally to verify the fix works.
4. **Then commit**: Only commit and push after local verification passes.

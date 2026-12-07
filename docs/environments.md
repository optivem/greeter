# Environments

Every cloud environment runs on Cloud Run in the project that `setup-gcp.sh` creates. Each is a set of
permanent services with stable names. A run deploys a new revision of the same services and never deletes
them, so an environment's URLs stay the same between runs. Services scale to zero (min-instances 0): an
environment that has been idle answers its first request after a cold start, and costs nothing while idle.

| Environment | Used by | Stack | Reference-variant URL (multitier-typescript) |
|---|---|---|---|
| Acceptance | acceptance suites in the cloud acceptance stage | `stub`: system + stubs | `https://greeter-acc.optivem.com` (custom domain, opt-in) |
| E2E | e2e suites in the cloud acceptance stage | `real`: system + the public JSONPlaceholder test instance | `https://greeter-e2e.optivem.com` (custom domain, opt-in) |
| QA | QA stage and QA sign-off | system + the public JSONPlaceholder test instance | `https://greeter-qa.optivem.com` (custom domain, opt-in) |
| Production | production stage | system + the public JSONPlaceholder test instance | `https://greeter.optivem.com` (custom domain, opt-in) |

**JSONPlaceholder.** Only the `stub` stacks (Acceptance, and the local and pipeline `stub` compose stacks) get user
names from the WireMock stub, so tests can stage any user, an outage or a slow answer. Every other stack runs
`EXTERNAL_SYSTEM_MODE=real` (a system-test setting), where the system's `JSONPLACEHOLDER_API_URL` points at the public
JSONPlaceholder test instance (`https://jsonplaceholder.typicode.com`) directly; there is no simulator.

Service names, with `<system>` from the `SYSTEM_NAME` repo variable and `<flavor>` as `<architecture>-<language>`:

| Environment | Monolith | Multitier |
|---|---|---|
| Acceptance | `<system>-<flavor>-stub` | `<system>-<flavor>-stub-frontend`, `-stub-backend` |
| E2E | `<system>-<flavor>-real` | `<system>-<flavor>-real-frontend`, `-real-backend` |
| QA | `<system>-<flavor>-qa` | `<system>-<flavor>-qa-frontend`, `-qa-backend` |
| Production | `<system>-<flavor>-production` | `<system>-<flavor>-production-frontend`, `-production-backend` |

Each has the `run.app` URL `https://<service>-<project-number>.<region>.run.app`.

## Quick deploy

`quick-deploy-multitier-typescript.yml` puts a change on the reference variant's **real production**
(`https://greeter.optivem.com`) in minutes, for checking small UI changes live without going through commit,
acceptance, QA and prod:

```bash
gh workflow run quick-deploy-multitier-typescript.yml -f ref=main
```

It builds `multitier-backend-typescript` and `multitier-frontend-react` from `ref`, tagged `quick-<sha>`,
runs the DB migrations from that commit, and swaps the image of the existing production backend and
frontend (`gcloud run services update`, so they keep their settings). Their dependencies come along: the
stubs are built from that commit when they changed. A
production must already exist (one regular prod-stage run).

- **Only what changed.** It compares `ref` with what production serves now and builds and deploys only the
  parts that changed: the frontend if `system/multitier/frontend-react` changed, the backend if
  `system/multitier/backend-typescript` changed, the migrations if `system/db` changed, the stubs if
  `external-systems` changed (the JSONPlaceholder stub mappings).
  A UI-only change is frontend only. Anything it cannot determine is deployed; `-f deploy-all=true` forces
  all of them.
- **Untested.** No test of any kind runs: no commit-stage, acceptance, QA or smoke suite.
- **No release.** It never touches `VERSION`, release or RC tags, RC images or GitHub releases.
- **Refuses during a release.** It fails ("a release is in progress, try later") while any
  `multitier-typescript-prod-stage.yml` run is queued or running, and its deploy job shares that stage's
  concurrency group, so it never races or replaces a prod-stage run.
- **Temporary.** The next regular prod release overwrites it. If that release fails, its rollback
  restores the revisions that served before it, which is then the quick-deploy revision.

## Custom domains

Only the reference variant (multitier-typescript) gets custom domains. Only its frontend is mapped; the
backend stays on `run.app`, and the frontend proxies `/api` to it. The other five flavors, and repos
scaffolded from this one, stay on `run.app` until you opt in.

The domains are opt-in through four repo variables, which `setup-custom-domains.sh` sets:

| Variable | Example | Maps |
|---|---|---|
| `ACC_DOMAIN` | `greeter-acc.optivem.com` | `<system>-multitier-typescript-stub-frontend` |
| `E2E_DOMAIN` | `greeter-e2e.optivem.com` | `<system>-multitier-typescript-real-frontend` |
| `QA_DOMAIN` | `greeter-qa.optivem.com` | `<system>-multitier-typescript-qa-frontend` |
| `PROD_DOMAIN` | `greeter.optivem.com` | `<system>-multitier-typescript-production-frontend` |

If a variable is set, the stage workflow passes it on: `multitier-typescript-acceptance-stage.yml` (acc, E2E) to
`_acceptance-stage.yml`, and `multitier-typescript-qa-stage.yml` / `multitier-typescript-prod-stage.yml` (QA, production)
through `_qa-stage.yml` / `_prod-stage.yml` to `_deploy-stage.yml`. That stage:

- adds the domain to the backend's `ALLOWED_ORIGINS`,
- waits for `https://<domain>/` after the deploy, which checks TLS and the mapping,
- points the UI tests (acceptance) or smoke tests (QA, production) at `https://<domain>`.

If a variable is unset, the stage behaves exactly as it did before: everything stays on `run.app`.

### One-time setup (domain owner)

The workflow doesn't create the mapping, because Cloud Run only maps a domain for a verified owner of
it, and the CI deployer service account isn't one. You create the mapping once with your own gcloud
account, and it stays in place across redeploys.

1. **Verify the domain.** In [Search Console](https://search.google.com/search-console), verify the parent
   domain (e.g. `optivem.com`) for the Google account that gcloud uses (a TXT record at your DNS provider).
   Check it with `gcloud domains list-user-verified --project=<project>`.
2. **Add the DNS records.** Add a CNAME for each subdomain, pointing to `ghs.googlehosted.com`
   (e.g. `greeter-acc`, `greeter-e2e`, `greeter-qa`, `greeter`).
3. **Deploy once.** Run the acceptance, QA and production stages of multitier-typescript once, so the services to map exist.
4. **Map and set the variables:**

   ```bash
   ACC_DOMAIN=greeter-acc.optivem.com E2E_DOMAIN=greeter-e2e.optivem.com \
   QA_DOMAIN=greeter-qa.optivem.com PROD_DOMAIN=greeter.optivem.com ./setup-custom-domains.sh
   ```

   The script creates the domain mappings (it needs the gcloud `beta` component). It sets each
   variable only once that domain's mapping is ready and its certificate is issued, usually 15 to 60
   minutes after the CNAME resolves. Re-run the script until it reports all of them as ready. `setup-gcp.sh`
   runs it too when any of the four variables is set.

To opt out, delete the variables (e.g. `gh variable delete QA_DOMAIN`).
The mappings can stay; the `run.app` URLs keep working. `teardown-gcp.sh` removes the variables, and
the mappings go with the project.

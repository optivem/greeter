# Runbook: a dependency is down

What greeter depends on in production, what the user sees when it fails, and what to do.

| Dependency | What greeter does when it fails | What you do |
|---|---|---|
| **JSONPlaceholder** (the public test instance in the cloud stages; the WireMock stub in acceptance) | Every call has a 2 s timeout; GETs retry 3 times with backoff and jitter; a circuit breaker per system opens after repeated failures. Greeting fails fast with `503`, `Retry-After` and a problem+json message, never a guessed name ([tour](../tour.md), Resilience). | Check that the dependency answers (`https://jsonplaceholder.typicode.com/users/1`). Wait for it; it is a public service we do not operate. The breakers close on their own once calls succeed again; no app restart is needed. |
| **Neon Postgres** | `/readyz` turns non-200 (readiness checks the database; `/livez` stays 200), and requests that touch the database return `500` problem+json with a `traceId`. The Cloud Run services have no readiness probe configured, so traffic still reaches them. | Check [Neon status](https://neonstatus.com) and the project in the console. A free-plan compute suspends when idle and wakes on the next connection (a few seconds); a hard outage is Neon's to fix. If data is wrong rather than unreachable: [DB restore](db-restore.md). |
| **GHCR** (image pulls) | Running revisions keep running; only a new deploy or a scale-out cold start that needs to pull fails. | Wait for [GitHub status](https://www.githubstatus.com). Don't dispatch deploys meanwhile. |
| **Secret Manager** | Only a deploy or a new revision reads it; running instances are unaffected. A deploy fails and the prod stage rolls back. | Wait; re-dispatch the deploy afterwards. |

## Triage order

1. `/livez` and `/readyz` on the production URL: `/livez` failing means the app itself is down (look at Cloud Run logs); `/readyz` failing with `/livez` fine means a dependency.
2. Cloud Run logs for the service, filtered on `severity>=ERROR`. Every log line is JSON with `trace_id`, and every error response carries the same id as `traceId`, so a user's error report leads to its log lines.
3. The table above for the dependency in question.

Locally, the same failures can be reproduced with the stub stacks (stop the `jsonplaceholder` stub container and request a greeting) and watched in Grafana with the `observability` profile ([observability](../observability.md), [SLOs and alerts](slos.md)).

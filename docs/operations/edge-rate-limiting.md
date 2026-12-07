# Edge rate limiting (opt-in, not deployed by default)

## What the default deploy protects

There is no sign-in, so there is no login to rate-limit.

**What this does not cover (a deliberate shortcut):** the API endpoints themselves have no request limit. A client can call `GET /api/greetings/1` as often as it likes, and Cloud Run scales out to absorb it (up to the service's `--max-instances`). Limiting that belongs at the edge, in front of the app. The default deploy has no edge, to keep it at $0.

## Option A: Cloud Armor rate-based rule (GCP)

Cloud Armor attaches to an external Application Load Balancer, not to Cloud Run directly. So this means putting a global load balancer with a serverless NEG in front of each service you want to protect.

**Monthly cost (approximate, check current GCP pricing):** about $18 for the load balancer's forwarding rule, plus about $5 for the Cloud Armor policy and $1 per rule, plus per-request and data-processing charges that are cents at greeter's traffic. **That is far above the project's billing kill-switch (about $5, see [terraform/README.md](../../terraform/README.md#cost)):** raise `BILLING_KILL_SWITCH_AMOUNT` before turning this on, or the kill-switch unlinks billing and every Cloud Run service stops.

Sketch, once the load balancer and its backend service (`greeter-edge-backend`) exist:

```bash
gcloud compute security-policies create greeter-edge --project "$PROJECT"
gcloud compute security-policies rules create 1000 --project "$PROJECT" \
  --security-policy greeter-edge --expression "true" \
  --action rate-based-ban --rate-limit-threshold-count 300 --rate-limit-threshold-interval-sec 60 \
  --ban-duration-sec 600 --conform-action allow --exceed-action deny-429 --enforce-on-key IP
gcloud compute backend-services update greeter-edge-backend --global --project "$PROJECT" \
  --security-policy greeter-edge
```

That allows 300 requests a minute per client IP and answers `429` for 10 minutes once a client goes over. Then set the Cloud Run service's ingress to `internal-and-cloud-load-balancing`, so nobody can reach the `run.app` URL around the limit.

## Option B: a free fronting proxy

A CDN or proxy on a free plan in front of the custom domain (for example, Cloudflare's free plan includes a basic rate-limiting rule) costs $0. It needs the domain's DNS on that provider, and it protects only the custom domain: the `run.app` URLs stay reachable directly unless ingress is restricted, which the free proxy cannot do for you on Cloud Run.

**Monthly cost:** $0 on the free plan; paid plans are needed for finer rules.

## Recommendation

Keep the default (no edge limiting) for the course and for forks: it costs nothing. Turn on Option A only for a real deployment that takes public traffic and has a budget for it. Option B is the cheap middle ground when the custom domain is what people use.

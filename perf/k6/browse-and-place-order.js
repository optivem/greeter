// k6 load test: a customer browses the catalog, views a product and places an order.
//
// Runs against a local docker stack in stub mode, with the stubs' demo data (products, promotion, tax rates,
// clock time) loaded, since the stubs serve none on their own. Start one first, e.g. the Java monolith:
//
//   docker compose -f docker/java/monolith/docker-compose.local.stub.yml up -d --build --wait
//   external-systems/stubs/load-demo-mappings.sh http://localhost:9112
//   k6 run perf/k6/browse-and-place-order.js
//
// Without a local k6, run it from the pinned image (as load-test.yml does). On Linux use --network host.
// On Docker Desktop (Windows/macOS) map localhost to the host gateway instead:
//
//   echo '{"hosts":{"localhost":"'$(docker run --rm alpine getent hosts host.docker.internal | cut -d' ' -f1)'"}}' > k6-hosts.json
//   docker run --rm -v "$PWD/perf/k6:/scripts:ro" -v "$PWD/k6-hosts.json:/k6-hosts.json:ro" -e VUS=1 -e DURATION=10s \
//     -e SUMMARY_DIR=/tmp grafana/k6:1.0.0 run --config /k6-hosts.json /scripts/browse-and-place-order.js
//
// Defaults target the Java monolith stub stack (API 8112). For the others set
// BASE_URL: .NET 8212, TypeScript 8312 (see docker/<language>/monolith).
//
// Env vars (all optional):
//   BASE_URL      backend API base URL                 (default http://localhost:8112)
//   SKU           product to view and order            (default HP-15, a demo stub product)
//   COUNTRY       Quick order tax country              (default DE, a demo stub country)
//   VUS           concurrent virtual users             (default 5)
//   DURATION      how long to hold the load            (default 1m)
//   SUMMARY_DIR   where handleSummary writes its files (default the current directory)
//
// Thresholds are deliberately loose: this is a latency report (p95/p99 per request), not a gate.
// Only a broken system (errors) or a pathological slowdown fails the run.

import http from 'k6/http';
import { check, group, sleep } from 'k6';

const BASE_URL = (__ENV.BASE_URL || 'http://localhost:8112').replace(/\/+$/, '');
const SKU = __ENV.SKU || 'HP-15';
const COUNTRY = __ENV.COUNTRY || 'DE';
const SUMMARY_DIR = (__ENV.SUMMARY_DIR || '.').replace(/\/+$/, '');

const REQUESTS = ['browse_catalog', 'view_product', 'place_order'];

export const options = {
  scenarios: {
    shopper: {
      executor: 'constant-vus',
      vus: Number(__ENV.VUS || 5),
      duration: __ENV.DURATION || '1m',
    },
  },
  summaryTrendStats: ['avg', 'min', 'med', 'max', 'p(90)', 'p(95)', 'p(99)'],
  thresholds: {
    http_req_failed: ['rate<0.01'],
    // One sub-metric per request, so the summary reports p95/p99 for each of them.
    ...Object.fromEntries(REQUESTS.map((name) => [`http_req_duration{name:${name}}`, ['p(95)<2000', 'p(99)<5000']])),
  },
};

export function setup() {
  const health = http.get(`${BASE_URL}/api/products/${SKU}`, { tags: { name: 'preflight' } });
  if (health.status !== 200) {
    throw new Error(`Preflight failed: GET ${BASE_URL}/api/products/${SKU} answered HTTP ${health.status}; is the stub stack up?`);
  }
}

export default function () {
  group('browse', () => {
    const catalog = http.get(`${BASE_URL}/api/products`, { tags: { name: 'browse_catalog' } });
    check(catalog, { 'catalog is 200': (r) => r.status === 200 });

    const product = http.get(`${BASE_URL}/api/products/${SKU}`, { tags: { name: 'view_product' } });
    check(product, { 'product is 200': (r) => r.status === 200 });
  });

  sleep(1);

  group('place order', () => {
    const order = http.post(
      `${BASE_URL}/api/orders`,
      JSON.stringify({ sku: SKU, quantity: 1, country: COUNTRY }),
      {
        headers: {
          'Content-Type': 'application/json',
          // Unique per request, so a client-side retry could never place a duplicate order.
          'Idempotency-Key': `k6-${__VU}-${__ITER}-${Date.now()}`,
        },
        tags: { name: 'place_order' },
      },
    );
    check(order, { 'order is 201': (r) => r.status === 201 });
  });

  sleep(1);
}

function metricValue(data, name, stat) {
  const metric = data.metrics[`http_req_duration{name:${name}}`];
  const value = metric && metric.values[stat];
  return value === undefined ? 'n/a' : value.toFixed(1);
}

// Writes a markdown latency table (for $GITHUB_STEP_SUMMARY) and the raw JSON next to the console summary.
export function handleSummary(data) {
  const rows = REQUESTS.map(
    (name) => `| ${name} | ${metricValue(data, name, 'med')} | ${metricValue(data, name, 'p(95)')} | ${metricValue(data, name, 'p(99)')} | ${metricValue(data, name, 'max')} |`,
  );
  const failed = data.metrics.http_req_failed ? (data.metrics.http_req_failed.values.rate * 100).toFixed(2) : 'n/a';
  const requests = data.metrics.http_reqs ? data.metrics.http_reqs.values.count : 'n/a';
  const markdown = [
    `## k6 latency (${BASE_URL})`,
    '',
    `${requests} requests, ${failed}% failed.`,
    '',
    '| Request | median (ms) | p95 (ms) | p99 (ms) | max (ms) |',
    '|---|---|---|---|---|',
    ...rows,
    '',
  ].join('\n');
  return {
    stdout: `${markdown}\n`,
    [`${SUMMARY_DIR}/k6-summary.md`]: markdown,
    [`${SUMMARY_DIR}/k6-summary.json`]: JSON.stringify(data, null, 2),
  };
}

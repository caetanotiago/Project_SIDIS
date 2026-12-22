// Load test of the Maintenance service (SIDIS Assignment 3, WP5: SLIs/SLOs verified under load).
// Run:  k6 run -e BASE=http://localhost:8082 code/maintenance/loadtest/maintenance-k6.js
// (Kubernetes: kubectl -n aisafe port-forward svc/maintenance 8082:8082). The thresholds are the SLOs of
// docs/3-components/maintenance/Maintenance-Assignment3.md, section 7.
import http from 'k6/http';
import { check, sleep } from 'k6';

const BASE = __ENV.BASE || 'http://localhost:8082';
const AIRCRAFT = (__ENV.AIRCRAFT || 'CS-TUA,CS-TUB,CS-TUC').split(',');

export const options = {
  scenarios: {
    reads: {
      executor: 'ramping-vus',
      startVUs: 1,
      stages: [
        { duration: '30s', target: 10 },
        { duration: '1m', target: 30 },
        { duration: '30s', target: 0 },
      ],
    },
  },
  thresholds: {
    http_req_failed: ['rate<0.005'],
    'http_req_duration{kind:query}': ['p(95)<300'],
    'http_req_duration{kind:window}': ['p(95)<500'],
  },
};

function token(role) {
  const res = http.post(`${BASE}/auth/dev-token`, JSON.stringify({ username: `k6-${role}`, roles: [role] }),
    { headers: { 'Content-Type': 'application/json' } });
  return res.json('token');
}

export function setup() {
  return { tech: token('MAINTENANCE_TECHNICIAN'), sup: token('MAINTENANCE_SUPERVISOR'), planner: token('FLIGHT_PLANNER') };
}

export default function (t) {
  const reg = AIRCRAFT[Math.floor(Math.random() * AIRCRAFT.length)];
  const auth = (tok, kind) => ({ headers: { Authorization: `Bearer ${tok}` }, tags: { kind } });

  const page = http.get(`${BASE}/api/maintenance-records/aircraft/${reg}?page=0&size=10`, auth(t.tech, 'query'));
  check(page, { 'records 200': (r) => r.status === 200 });

  const ongoing = http.get(`${BASE}/api/maintenance-records/ongoing?size=50`, auth(t.sup, 'query'));
  check(ongoing, { 'ongoing 200': (r) => r.status === 200 });

  const start = new Date(Date.now() + 86400000);
  const end = new Date(start.getTime() + 2 * 3600000);
  const window = http.get(`${BASE}/api/v3/maintenance-windows/${reg}?from=${start.toISOString()}&to=${end.toISOString()}`,
    auth(t.planner, 'window'));
  check(window, { 'window 200': (r) => r.status === 200 });

  sleep(Math.random() * 0.5 + 0.2);
}

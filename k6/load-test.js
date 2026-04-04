import http from 'k6/http';
import { check, sleep } from 'k6';

export const options = {
  stages: [
    { duration: '15s', target: 100  },  // ramp up a 100 usuarios
    { duration: '30s', target: 1000 },  // sube a 1000 usuarios
    { duration: '30s', target: 1000 },  // mantiene 1000 usuarios
    { duration: '15s', target: 0    },  // ramp down
  ],
  thresholds: {
    http_req_duration: ['p(95)<500'],   // el 95% debe responder bajo 500ms
    http_req_failed:   ['rate<0.01'],   // menos del 1% de errores
  },
};


const BASE_URL = __ENV.BASE_URL || 'http://localhost:8080/api-demo-client-sbif';

export default function () {
  const res = http.get(`${BASE_URL}/api/hello`);

  check(res, {
    'status es 200':        (r) => r.status === 200,
    'responde bajo 500ms':  (r) => r.timings.duration < 500,
    'body tiene mensaje':   (r) => JSON.parse(r.body).mensaje !== undefined,
  });

  sleep(1);
}
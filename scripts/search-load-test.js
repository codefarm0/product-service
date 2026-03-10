import http from 'k6/http';
import { check, sleep } from 'k6';

export const options = {
  scenarios: {
    search_load: {
      executor: 'constant-vus',
      vus: 50,            // concurrent users
      duration: '2m',     // adjust as needed
    },
  },
  thresholds: {
    http_req_failed: ['rate<0.01'],
    http_req_duration: [
      'p(90)<500',
      'p(95)<800',
      'p(99)<1200',
    ],
  },
};

const BASE_URL = 'http://localhost:8080/product/search/keyword';

const keywords = [
  'headphones',
  'wireless',
  'premium',
  'electronics',
  'model',
  'quality',
  'durable',
  'sport',
];

function randomKeyword() {
  return keywords[Math.floor(Math.random() * keywords.length)];
}

export default function () {
  const keyword = randomKeyword();

  const url = `${BASE_URL}?q=${encodeURIComponent(keyword)}`;

  const res = http.get(url);

  check(res, {
    'status is 200': (r) => r.status === 200,
    'has results': (r) => {
      try {
        const body = JSON.parse(r.body);
        return Array.isArray(body) || body.content || body.items;
      } catch (e) {
        return false;
      }
    },
  });

  sleep(0.05); // simulate user think time
}

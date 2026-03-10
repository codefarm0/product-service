import http from 'k6/http';
import { check, sleep } from 'k6';

export const options = {
  scenarios: {
    ingest_products: {
      executor: 'constant-vus',
      vus: 20,                 // parallel users
      duration: '1m',          // adjust to hit 10k+
    },
  },
  thresholds: {
    http_req_failed: ['rate<0.01'],
    http_req_duration: ['p(95)<1500'],
  },
};

const BASE_URL = 'http://localhost:8080/product';

const categories = [
  'electronics',
  'fashion',
  'home',
  'books',
  'sports',
  'accessories',
];

function randomItem(arr) {
  return arr[Math.floor(Math.random() * arr.length)];
}

function randomPrice() {
  return Number((Math.random() * 500 + 10).toFixed(2));
}

function randomText(prefix, id) {
  return `${prefix} ${id} – high quality product designed for everyday use with durable materials and modern styling.`;
}

export default function () {
  const id = __VU * 100000 + __ITER;

  const payload = JSON.stringify({
    title: `Wireless Headphones Model ${id}`,
    price: randomPrice(),
    description: randomText('Premium wireless headphones', id),
    category: randomItem(categories),
    image: `https://picsum.photos/seed/${id}/300/300`,
  });

  const headers = {
    'Content-Type': 'application/json',
  };

  const res = http.post(BASE_URL, payload, { headers });

  check(res, {
    'status is 201 or 200': (r) => r.status === 201 || r.status === 200,
  });

  // tiny pause to avoid overwhelming DB connections
  sleep(0.1);
}

import http from 'k6/http';
import { check, sleep } from 'k6';
import { Trend } from 'k6/metrics';

// Custom metrics
let mysqlTrend = new Trend('mysql_search_duration');
let esTrend = new Trend('es_search_duration');

export const options = {
    stages: [
        { duration: '30s', target: 50 },   // ramp up
        { duration: '1m', target: 50 },    // steady load
        { duration: '20s', target: 0 },    // ramp down
    ],
    thresholds: {
        http_req_failed: ['rate<0.01'],   // <1% errors
        mysql_search_duration: ['p(95)<800'],
        es_search_duration: ['p(95)<400'],
    },
};

const BASE_URL = 'http://localhost:8080/product';

export default function () {

    let keyword = 'bag';

    // MySQL Search
    let mysqlRes = http.get(`${BASE_URL}/search/keyword?q=${keyword}`);
    check(mysqlRes, {
        'MySQL status 200': (r) => r.status === 200,
    });
    mysqlTrend.add(mysqlRes.timings.duration);

    // Elasticsearch Search
    let esRes = http.get(`${BASE_URL}/search/es?q=${keyword}`);
    check(esRes, {
        'ES status 200': (r) => r.status === 200,
    });
    esTrend.add(esRes.timings.duration);

    sleep(1);
}

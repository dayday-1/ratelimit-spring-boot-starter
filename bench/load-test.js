import http from 'k6/http';
import { check } from 'k6';

export const options = {
    vus: 50,
    duration: '30s',
    summaryTrendStats: ['avg', 'p(90)', 'p(95)', 'p(99)', 'max'],
};

const target = __ENV.TARGET || 'limited';

export default function () {
    const user = 'user' + Math.floor(Math.random() * 1000);
    const res = http.get(`http://localhost:8080/${target}?userId=${user}`);
    check(res, { 'status is 200': (r) => r.status === 200 });
}
import http from 'k6/http';
import { check, sleep } from 'k6';
import { Rate } from 'k6/metrics';

const errorRate = new Rate('errors');

export const options = {
  stages: [
    { duration: '1m', target: 100 }, 
    { duration: '2m', target: 200 }, 
    { duration: '3m', target: 200 }, 
    { duration: '1m', target: 300 }, 
    { duration: '2m', target: 300 }, 
    { duration: '1m', target: 0 },   
  ],
  thresholds: {
    http_req_duration: ['p(95)<1000'],
    http_req_failed: ['rate<0.05'],   
  },
};

const BASE_URL = __ENV.BASE_URL || 'http://localhost:4000';

const endpoints = [
  '/api/finance/data/latest_idr_rates',
  '/api/finance/data/historical_idr_usd',
  '/api/finance/data/supported_currencies',
];

export default function () {
  const endpoint = endpoints[Math.floor(Math.random() * endpoints.length)];
  
  const res = http.get(`${BASE_URL}${endpoint}`);
  
  const success = check(res, {
    'status is 200': (r) => r.status === 200,
    'response time < 1s': (r) => r.timings.duration < 1000,
  });
  
  errorRate.add(!success);
  
  sleep(0.5);
}

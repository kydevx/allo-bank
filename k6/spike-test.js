import http from 'k6/http';
import { check } from 'k6';

export const options = {
  stages: [
    { duration: '10s', target: 10 },   
    { duration: '10s', target: 500 },  
    { duration: '30s', target: 500 },  
    { duration: '10s', target: 10 },   
    { duration: '10s', target: 0 },    
  ],
  thresholds: {
    http_req_duration: ['p(95)<2000'], 
    http_req_failed: ['rate<0.1'],     
  },
};

const BASE_URL = __ENV.BASE_URL || 'http://localhost:4000';

export default function () {
  const endpoints = [
    '/api/finance/data/latest_idr_rates',
    '/api/finance/data/historical_idr_usd',
    '/api/finance/data/supported_currencies',
  ];
  
  const endpoint = endpoints[Math.floor(Math.random() * endpoints.length)];
  const res = http.get(`${BASE_URL}${endpoint}`);
  
  check(res, {
    'status is 200': (r) => r.status === 200,
  });
}

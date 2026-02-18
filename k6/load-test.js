import http from 'k6/http';
import { check, sleep } from 'k6';
import { Rate } from 'k6/metrics';


const errorRate = new Rate('errors');


export const options = {
  stages: [
    { duration: '30s', target: 20 },  
    { duration: '1m', target: 50 },   
    { duration: '2m', target: 50 },   
    { duration: '30s', target: 0 },   
  ],
  thresholds: {
    http_req_duration: ['p(95)<500'], 
    http_req_failed: ['rate<0.01'],   
    errors: ['rate<0.01'],
  },
};

const BASE_URL = __ENV.BASE_URL || 'http://localhost:4000'

const endpoints = [
  '/api/finance/data/latest_idr_rates',
  '/api/finance/data/historical_idr_usd',
  '/api/finance/data/supported_currencies',
];

export default function () {
  
  endpoints.forEach((endpoint) => {
    const res = http.get(`${BASE_URL}${endpoint}`);
    
    const success = check(res, {
      'status is 200': (r) => r.status === 200,
      'response time < 500ms': (r) => r.timings.duration < 500,
      'response has body': (r) => r.body.length > 0,
      'content-type is JSON': (r) => r.headers['Content-Type']?.includes('application/json'),
    });
    
    errorRate.add(!success);
    
    
    if (res.status === 200) {
      const body = JSON.parse(res.body);
      
      if (endpoint.includes('latest_idr_rates')) {
        check(body, {
          'has base field': (b) => b.base === 'IDR',
          'has rates field': (b) => b.rates !== undefined,
          'has USD_BuySpread_IDR': (b) => b.USD_BuySpread_IDR !== undefined,
          'has spread_factor': (b) => b.spread_factor === 0.00836,
          'has github_username': (b) => b.github_username === 'kenedynopriansyah',
        });
      } else if (endpoint.includes('historical_idr_usd')) {
        check(body, {
          'is array': (b) => Array.isArray(b),
          'has data': (b) => b.length > 0,
          'first item has date': (b) => b[0]?.date !== undefined,
        });
      } else if (endpoint.includes('supported_currencies')) {
        check(body, {
          'is array': (b) => Array.isArray(b),
          'has currencies': (b) => b.length > 0,
          'first item has code': (b) => b[0]?.code !== undefined,
          'first item has name': (b) => b[0]?.name !== undefined,
        });
      }
    }
  });
  
  
  sleep(1);
}

export function handleSummary(data) {
  return {
    'k6/results/summary.json': JSON.stringify(data),
    stdout: textSummary(data, { indent: ' ', enableColors: true }),
  };
}

function textSummary(data, options) {
  const indent = options.indent || '';
  const enableColors = options.enableColors || false;
  
  let summary = '\n';
  summary += `${indent}✓ checks.........................: ${(data.metrics.checks.values.passes / data.metrics.checks.values.fails * 100).toFixed(2)}% ✓ ${data.metrics.checks.values.passes} ✗ ${data.metrics.checks.values.fails}\n`;
  summary += `${indent}  data_received..................: ${(data.metrics.data_received.values.count / 1024 / 1024).toFixed(2)} MB\n`;
  summary += `${indent}  data_sent......................: ${(data.metrics.data_sent.values.count / 1024).toFixed(2)} KB\n`;
  summary += `${indent}  http_req_duration..............: avg=${data.metrics.http_req_duration.values.avg.toFixed(2)}ms min=${data.metrics.http_req_duration.values.min.toFixed(2)}ms med=${data.metrics.http_req_duration.values.med.toFixed(2)}ms max=${data.metrics.http_req_duration.values.max.toFixed(2)}ms p(95)=${data.metrics.http_req_duration.values['p(95)'].toFixed(2)}ms\n`;
  summary += `${indent}  http_reqs......................: ${data.metrics.http_reqs.values.count} ${(data.metrics.http_reqs.values.rate).toFixed(2)}/s\n`;
  summary += `${indent}  iteration_duration.............: avg=${data.metrics.iteration_duration.values.avg.toFixed(2)}ms\n`;
  summary += `${indent}  iterations.....................: ${data.metrics.iterations.values.count}\n`;
  summary += `${indent}  vus............................: ${data.metrics.vus.values.value} min=${data.metrics.vus.values.min} max=${data.metrics.vus.values.max}\n`;
  
  return summary;
}

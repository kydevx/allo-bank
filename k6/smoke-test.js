import http from 'k6/http';
import { check, group } from 'k6';

export const options = {
  vus: 1,
  duration: '30s',
  thresholds: {
    http_req_failed: ['rate<0.01'],
    http_req_duration: ['p(95)<1000'],
  },
};

const BASE_URL = __ENV.BASE_URL || 'http://localhost:4000';

export default function () {
  group('Latest IDR Rates', () => {
    const res = http.get(`${BASE_URL}/api/finance/data/latest_idr_rates`);
    
    check(res, {
      'status is 200': (r) => r.status === 200,
      'has base field': (r) => JSON.parse(r.body).base === 'IDR',
      'has USD_BuySpread_IDR': (r) => JSON.parse(r.body).USD_BuySpread_IDR !== undefined,
      'spread_factor is 0.00836': (r) => JSON.parse(r.body).spread_factor === 0.00836,
      'github_username is correct': (r) => JSON.parse(r.body).github_username === 'kenedynopriansyah',
    });
  });
  
  group('Historical IDR to USD', () => {
    const res = http.get(`${BASE_URL}/api/finance/data/historical_idr_usd`);
    
    check(res, {
      'status is 200': (r) => r.status === 200,
      'response is array': (r) => Array.isArray(JSON.parse(r.body)),
      'has historical data': (r) => JSON.parse(r.body).length > 0,
    });
  });
  
  group('Supported Currencies', () => {
    const res = http.get(`${BASE_URL}/api/finance/data/supported_currencies`);
    
    check(res, {
      'status is 200': (r) => r.status === 200,
      'response is array': (r) => Array.isArray(JSON.parse(r.body)),
      'has currencies': (r) => JSON.parse(r.body).length > 0,
    });
  });
  
  group('Invalid Resource Type', () => {
    const res = http.get(`${BASE_URL}/api/finance/data/invalid_type`);
    
    check(res, {
      'status is 400': (r) => r.status === 400,
      'has error message': (r) => JSON.parse(r.body).error !== undefined,
      'has supported_types': (r) => JSON.parse(r.body).supported_types !== undefined,
    });
  });
}

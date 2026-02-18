import http from 'k6/http';
import { check } from 'k6';

export const options = {
  scenarios: {
    latest_rates: {
      executor: 'constant-vus',
      vus: 50,
      duration: '1m',
      exec: 'testLatestRates',
    },
    historical_data: {
      executor: 'constant-vus',
      vus: 50,
      duration: '1m',
      exec: 'testHistoricalData',
    },
    currencies: {
      executor: 'constant-vus',
      vus: 50,
      duration: '1m',
      exec: 'testCurrencies',
    },
  },
  thresholds: {
    http_req_duration: ['p(95)<500'],
    http_req_failed: ['rate<0.01'],
    checks: ['rate>0.99'],
  },
};

const BASE_URL = __ENV.BASE_URL || 'http://localhost:4000';

export function testLatestRates() {
  const res = http.get(`${BASE_URL}/api/finance/data/latest_idr_rates`);
  
  check(res, {
    'status is 200': (r) => r.status === 200,
    'has consistent spread_factor': (r) => {
      const body = JSON.parse(r.body);
      return body.spread_factor === 0.00836;
    },
    'has consistent github_username': (r) => {
      const body = JSON.parse(r.body);
      return body.github_username === 'kenedynopriansyah';
    },
    'USD_BuySpread_IDR is calculated': (r) => {
      const body = JSON.parse(r.body);
      return body.USD_BuySpread_IDR !== undefined && body.USD_BuySpread_IDR > 0;
    },
  });
}

export function testHistoricalData() {
  const res = http.get(`${BASE_URL}/api/finance/data/historical_idr_usd`);
  
  check(res, {
    'status is 200': (r) => r.status === 200,
    'is array': (r) => Array.isArray(JSON.parse(r.body)),
    'has consistent data': (r) => {
      const body = JSON.parse(r.body);
      return body.length > 0 && body[0].base === 'IDR';
    },
  });
}

export function testCurrencies() {
  const res = http.get(`${BASE_URL}/api/finance/data/supported_currencies`);
  
  check(res, {
    'status is 200': (r) => r.status === 200,
    'is array': (r) => Array.isArray(JSON.parse(r.body)),
    'has consistent data': (r) => {
      const body = JSON.parse(r.body);
      return body.length > 0 && body[0].code !== undefined;
    },
  });
}

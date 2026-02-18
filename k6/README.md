# K6 Performance Testing

This directory contains k6 load testing scripts to verify the API's performance, thread safety, and scalability.

## Prerequisites

### Install k6

**macOS:**
```bash
brew install k6
```

**Linux (Debian/Ubuntu):**
```bash
sudo gpg -k
sudo gpg --no-default-keyring --keyring /usr/share/keyrings/k6-archive-keyring.gpg --keyserver hkp://keyserver.ubuntu.com:80 --recv-keys C5AD17C747E3415A3642D57D77C6C491D6AC1D69
echo "deb [signed-by=/usr/share/keyrings/k6-archive-keyring.gpg] https://dl.k6.io/deb stable main" | sudo tee /etc/apt/sources.list.d/k6.list
sudo apt-get update
sudo apt-get install k6
```

**Windows:**
```bash
choco install k6
```

Or download from: https://k6.io/docs/getting-started/installation/

## Test Scenarios

### 1. Smoke Test (`smoke-test.js`)
**Purpose:** Verify basic functionality with minimal load

**Configuration:**
- 1 virtual user
- 30 seconds duration
- Tests all endpoints and validates response structure

**Run:**
```bash
k6 run k6/smoke-test.js
```

**What it tests:**
- All three endpoints return 200 OK
- Response structure is correct
- Spread factor calculation is accurate (0.00836)
- GitHub username is correct
- Invalid resource type returns 400

---

### 2. Load Test (`load-test.js`)
**Purpose:** Test normal production load

**Configuration:**
- Ramps from 0 to 50 users over 1.5 minutes
- Maintains 50 users for 2 minutes
- Ramps down to 0 over 30 seconds

**Thresholds:**
- 95% of requests < 500ms
- Error rate < 1%

**Run:**
```bash
k6 run k6/load-test.js
```

**What it tests:**
- Response times under normal load
- Data consistency across requests
- All endpoints handle concurrent requests
- Validates spread factor remains constant

---

### 3. Concurrency Test (`concurrency-test.js`)
**Purpose:** Verify thread-safe data access

**Configuration:**
- 3 scenarios running simultaneously
- 50 virtual users per scenario (150 total)
- 1 minute duration

**Thresholds:**
- 95% of requests < 500ms
- Error rate < 1%
- Check success rate > 99%

**Run:**
```bash
k6 run k6/concurrency-test.js
```

**What it tests:**
- Thread-safe access to in-memory data
- No data corruption under concurrent load
- Consistent spread factor across all requests
- All three endpoints handle parallel access

---

### 4. Stress Test (`stress-test.js`)
**Purpose:** Push system beyond normal capacity

**Configuration:**
- Ramps from 0 to 300 users over 7 minutes
- Maintains peak load for 2 minutes
- Tests breaking point

**Thresholds:**
- 95% of requests < 1s
- Error rate < 5%

**Run:**
```bash
k6 run k6/stress-test.js
```

**What it tests:**
- System behavior under extreme load
- Graceful degradation
- Recovery after stress

---

### 5. Spike Test (`spike-test.js`)
**Purpose:** Test sudden traffic bursts

**Configuration:**
- Sudden spike from 10 to 500 users
- Maintains spike for 30 seconds
- Returns to normal load

**Thresholds:**
- 95% of requests < 2s (allows higher latency)
- Error rate < 10%

**Run:**
```bash
k6 run k6/spike-test.js
```

**What it tests:**
- Handling sudden traffic spikes
- System stability during rapid scaling
- Recovery after spike

---

## Running Tests

### Start the Application
```bash
cd allo-bank-test
./mvnw spring-boot:run
```

Wait for: "Data initialization completed successfully!"

### Run Individual Test
```bash
cd allo-bank-test
k6 run k6/smoke-test.js
```

### Run All Tests
```bash
cd allo-bank-test
chmod +x k6/run-all-tests.sh
./k6/run-all-tests.sh
```

### Run with Custom Base URL
```bash
k6 run --env BASE_URL=http://localhost:4000 k6/load-test.js
```

### Run with HTML Report (requires k6-reporter)
```bash
k6 run --out json=k6/results/results.json k6/load-test.js
```

## Understanding Results

### Key Metrics

**http_req_duration:** Response time
- `avg`: Average response time
- `p(95)`: 95th percentile (95% of requests faster than this)
- `max`: Slowest request

**http_reqs:** Total requests and requests per second

**checks:** Validation checks passed/failed

**iterations:** Number of complete test iterations

**vus:** Virtual users (concurrent users)

### Success Criteria

✅ **Good Performance:**
- p(95) < 500ms for normal load
- Error rate < 1%
- All checks passing
- Consistent data across requests

⚠️ **Acceptable Under Stress:**
- p(95) < 1s for stress test
- Error rate < 5%
- System recovers after load

❌ **Issues:**
- High error rates (>5%)
- Inconsistent data (thread safety issues)
- Response times > 2s
- System doesn't recover

## Expected Results

Given the architecture (in-memory cache, no external API calls):

1. **Very fast response times** (< 50ms typical)
2. **Linear scalability** up to hundreds of concurrent users
3. **Zero data inconsistency** (thread-safe implementation)
4. **No external API failures** (data loaded at startup)
5. **Consistent spread factor** (0.00836) across all requests

## Troubleshooting

### Application Not Running
```
Error: Connection refused
```
**Solution:** Start the application first
```bash
./mvnw spring-boot:run
```

### Wrong Directory
```
Error: moduleSpecifier "k6/smoke-test.js" couldn't be found
```
**Solution:** Make sure you're in the `allo-bank-test` directory
```bash
cd allo-bank-test
k6 run k6/smoke-test.js
```

### High Response Times
**Possible causes:**
- JVM warming up (run longer tests)
- System resource constraints
- Other processes consuming CPU/memory

### Failed Checks
**Possible causes:**
- Application not fully initialized
- Data not loaded at startup
- Configuration issues

**See [TROUBLESHOOTING.md](TROUBLESHOOTING.md) for detailed solutions to common issues.**

## Architecture Validation

These tests specifically validate:

1. **Thread Safety:** Concurrency test verifies ConcurrentHashMap works correctly
2. **Immutability:** Data remains consistent across all requests
3. **Performance:** In-memory cache provides fast response times
4. **Scalability:** System handles high concurrent load
5. **Strategy Pattern:** All three resource types work correctly under load

## CI/CD Integration

Add to your CI/CD pipeline:

```bash
# Start application in background
./mvnw spring-boot:run &
APP_PID=$!

# Wait for startup
sleep 30

# Run smoke test
k6 run --quiet k6/smoke-test.js

# Cleanup
kill $APP_PID
```

## Additional Resources

- [k6 Documentation](https://k6.io/docs/)
- [k6 Test Types](https://k6.io/docs/test-types/introduction/)
- [k6 Metrics](https://k6.io/docs/using-k6/metrics/)
- [k6 Thresholds](https://k6.io/docs/using-k6/thresholds/)

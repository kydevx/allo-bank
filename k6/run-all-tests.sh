#!/bin/bash

# Script to run all k6 performance tests
# Can be run from allo-bank-test directory or k6 directory

BASE_URL="${1:-http://localhost:4000}"

# Detect if we're in the k6 directory and change to parent
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
if [[ "$SCRIPT_DIR" == */k6 ]]; then
    cd "$SCRIPT_DIR/.."
fi

echo "=========================================="
echo "K6 Performance Test Suite"
echo "=========================================="
echo "Base URL: $BASE_URL"
echo "Working directory: $(pwd)"
echo ""

# Check if k6 is installed
if ! command -v k6 &> /dev/null; then
    echo "❌ k6 is not installed!"
    echo ""
    echo "Install k6:"
    echo "  macOS:   brew install k6"
    echo "  Linux:   sudo apt-get install k6"
    echo "  Windows: choco install k6"
    echo ""
    echo "Or download from: https://k6.io/docs/getting-started/installation/"
    exit 1
fi

# Check if we're in the right directory
if [ ! -d "k6" ] || [ ! -f "pom.xml" ]; then
    echo "❌ Error: Must be run from allo-bank-test directory"
    echo ""
    echo "Current directory: $(pwd)"
    echo ""
    echo "Please run:"
    echo "  cd allo-bank-test"
    echo "  ./k6/run-all-tests.sh"
    echo ""
    echo "Or:"
    echo "  cd allo-bank-test"
    echo "  bash k6/run-all-tests.sh"
    exit 1
fi

# Check if application is running
echo "Checking if application is running..."
if ! curl -s -f "$BASE_URL/api/finance/data/latest_idr_rates" > /dev/null 2>&1; then
    echo "❌ Application is not running at $BASE_URL"
    echo ""
    echo "Start the application first:"
    echo "  ./mvnw spring-boot:run"
    exit 1
fi

echo "✅ Application is running"
echo ""

# Create results directory
mkdir -p k6/results

# Run tests
echo "=========================================="
echo "1. Smoke Test (Basic Functionality)"
echo "=========================================="
k6 run --env BASE_URL="$BASE_URL" k6/smoke-test.js
echo ""

echo "=========================================="
echo "2. Load Test (Normal Load)"
echo "=========================================="
k6 run --env BASE_URL="$BASE_URL" k6/load-test.js
echo ""

echo "=========================================="
echo "3. Concurrency Test (Thread Safety)"
echo "=========================================="
k6 run --env BASE_URL="$BASE_URL" k6/concurrency-test.js
echo ""

echo "=========================================="
echo "4. Stress Test (High Load)"
echo "=========================================="
k6 run --env BASE_URL="$BASE_URL" k6/stress-test.js
echo ""

echo "=========================================="
echo "5. Spike Test (Sudden Traffic Burst)"
echo "=========================================="
k6 run --env BASE_URL="$BASE_URL" k6/spike-test.js
echo ""

echo "=========================================="
echo "All tests completed!"
echo "=========================================="
echo ""
echo "Results saved in: k6/results/"

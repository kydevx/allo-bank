#!/bin/bash

# Simple k6 test runner - run from allo-bank-test directory
# Usage: ./run-k6-tests.sh [test-name]
# Example: ./run-k6-tests.sh smoke
# Or: ./run-k6-tests.sh all

BASE_URL="${BASE_URL:-http://localhost:4000}"

# Check if k6 is installed
if ! command -v k6 &> /dev/null; then
    echo "❌ k6 is not installed!"
    echo ""
    echo "Install k6:"
    echo "  macOS:   brew install k6"
    echo "  Linux:   sudo apt-get install k6"
    echo "  Windows: choco install k6"
    exit 1
fi

# Check if application is running
echo "Checking if application is running at $BASE_URL..."
if ! curl -s -f "$BASE_URL/api/finance/data/latest_idr_rates" > /dev/null 2>&1; then
    echo "❌ Application is not running at $BASE_URL"
    echo ""
    echo "Start the application first:"
    echo "  ./mvnw spring-boot:run"
    exit 1
fi

echo "✅ Application is running"
echo ""

TEST_NAME="${1:-smoke}"

case "$TEST_NAME" in
    smoke)
        echo "Running Smoke Test..."
        k6 run k6/smoke-test.js
        ;;
    load)
        echo "Running Load Test..."
        k6 run k6/load-test.js
        ;;
    concurrency)
        echo "Running Concurrency Test..."
        k6 run k6/concurrency-test.js
        ;;
    stress)
        echo "Running Stress Test..."
        k6 run k6/stress-test.js
        ;;
    spike)
        echo "Running Spike Test..."
        k6 run k6/spike-test.js
        ;;
    all)
        echo "Running All Tests..."
        echo ""
        echo "1/5 Smoke Test"
        k6 run k6/smoke-test.js
        echo ""
        echo "2/5 Load Test"
        k6 run k6/load-test.js
        echo ""
        echo "3/5 Concurrency Test"
        k6 run k6/concurrency-test.js
        echo ""
        echo "4/5 Stress Test"
        k6 run k6/stress-test.js
        echo ""
        echo "5/5 Spike Test"
        k6 run k6/spike-test.js
        echo ""
        echo "✅ All tests completed!"
        ;;
    *)
        echo "❌ Unknown test: $TEST_NAME"
        echo ""
        echo "Usage: ./run-k6-tests.sh [test-name]"
        echo ""
        echo "Available tests:"
        echo "  smoke       - Basic functionality (30s)"
        echo "  load        - Normal load (4 min)"
        echo "  concurrency - Thread safety (1 min)"
        echo "  stress      - High load (10 min)"
        echo "  spike       - Traffic burst (1 min)"
        echo "  all         - Run all tests (~16 min)"
        echo ""
        echo "Example:"
        echo "  ./run-k6-tests.sh smoke"
        echo "  ./run-k6-tests.sh all"
        exit 1
        ;;
esac

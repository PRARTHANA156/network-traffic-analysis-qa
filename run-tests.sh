#!/usr/bin/env bash
# =============================================================================
# run-tests.sh — Network Traffic Analysis QA Test Runner
# =============================================================================
# Usage:
#   ./run-tests.sh [SUITE] [OPTIONS]
#
# Suites:
#   all        Run all tests (default)
#   filter     Display filter tests only
#   visual     Traffic visualization tests only
#   wireless   Wireless capture tests only
#   protocol   Protocol analysis tests only
#   regression Run only tests tagged @Tag("regression")
#
# Options:
#   --headless     Run browser in headless mode
#   --browser=X    chrome (default) or firefox
#   --url=X        Override base URL (default: http://localhost:8080)
#   --report       Generate Allure HTML report after run
# =============================================================================

set -euo pipefail

SUITE="${1:-all}"
HEADLESS="false"
BROWSER="chrome"
BASE_URL="http://localhost:8080"
GENERATE_REPORT="false"

# Parse optional flags
for arg in "$@"; do
  case $arg in
    --headless)       HEADLESS="true" ;;
    --browser=*)      BROWSER="${arg#*=}" ;;
    --url=*)          BASE_URL="${arg#*=}" ;;
    --report)         GENERATE_REPORT="true" ;;
  esac
done

echo "=============================================="
echo " Network Traffic Analysis — QA Test Runner   "
echo "=============================================="
echo " Suite   : $SUITE"
echo " Browser : $BROWSER"
echo " Headless: $HEADLESS"
echo " Base URL: $BASE_URL"
echo "=============================================="

# Build the Maven test filter expression
case "$SUITE" in
  filter)   TEST_PATTERN="DisplayFilterTest" ;;
  visual)   TEST_PATTERN="TrafficVisualizationTest" ;;
  wireless) TEST_PATTERN="WirelessCaptureTest" ;;
  protocol) TEST_PATTERN="ProtocolAnalysisTest" ;;
  all)      TEST_PATTERN="*Test" ;;
  *)
    echo "Unknown suite: $SUITE"
    exit 1
    ;;
esac

# Run Maven Surefire tests
mvn test \
  -Dtest="$TEST_PATTERN" \
  -Dbrowser="$BROWSER" \
  -Dheadless="$HEADLESS" \
  -Dapp.url="$BASE_URL" \
  --no-transfer-progress

EXIT_CODE=$?

echo ""
echo "=============================================="
if [ $EXIT_CODE -eq 0 ]; then
  echo " ✅  Tests completed successfully."
else
  echo " ❌  Some tests failed. Review surefire-reports."
fi

# Optional: generate Allure report
if [ "$GENERATE_REPORT" = "true" ]; then
  echo " Generating Allure HTML report..."
  mvn allure:report --no-transfer-progress
  echo " Report: target/site/allure-maven/index.html"
fi

echo "=============================================="
exit $EXIT_CODE

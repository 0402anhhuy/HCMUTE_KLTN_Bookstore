#!/usr/bin/env bash
# Backend Unit Testing configuration.
# Paths are resolved by run_backend_unit_tests.sh from the repository root.

BACKEND_DIR="${REPO_ROOT}/bookstore_be"

# 0 = run tests; 1 = summarize existing Surefire XML without running Maven.
SKIP_TESTS=0

# Keep this exclusion list aligned with .github/workflows/ci-quality.yml.
# These are not part of the isolated unit-test run:
# - BookstoreBeApplicationTests: @SpringBootTest context integration test
# - PerformanceSlaBenchmarkTest: SLA benchmark
SUREFIRE_EXCLUDES="!BookstoreBeApplicationTests,!PerformanceSlaBenchmarkTest"

LOG_DIR="logs"
RESULT_DIR="results"
SUREFIRE_REPORT_DIR="target/surefire-reports"

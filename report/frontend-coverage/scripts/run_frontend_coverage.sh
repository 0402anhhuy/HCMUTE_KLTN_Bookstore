#!/usr/bin/env bash

set -uo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
REPORT_ROOT="$(cd "$SCRIPT_DIR/.." && pwd)"
REPO_ROOT="$(cd "$REPORT_ROOT/../.." && pwd)"
CONFIG_FILE="$REPORT_ROOT/config/coverage.conf"

if [[ -f "$CONFIG_FILE" ]]; then
    source "$CONFIG_FILE"
fi

FRONTEND_DIR="${FRONTEND_DIR:-$REPO_ROOT/bookstore_fe}"
export FRONTEND_DIR

RESULTS_DIR="$REPORT_ROOT/results"
LOGS_DIR="$REPORT_ROOT/logs"
mkdir -p "$RESULTS_DIR" "$LOGS_DIR"

"$SCRIPT_DIR/check_frontend_coverage.sh"
RUN_STATUS=$?

LATEST_TIMESTAMP="$(find "$FRONTEND_DIR/coverage" -maxdepth 1 -type f -name 'frontend-logic-coverage-*.md' -printf '%T@ %p\n' |
    sort -nr |
    head -n 1 |
    cut -d' ' -f2-)"

if [[ -n "$LATEST_TIMESTAMP" ]]; then
    BASE_NAME="$(basename "$LATEST_TIMESTAMP" .md)"
    cp -f "$LATEST_TIMESTAMP" "$RESULTS_DIR/$BASE_NAME.md"

    if [[ -f "$FRONTEND_DIR/coverage/$BASE_NAME.csv" ]]; then
        cp -f "$FRONTEND_DIR/coverage/$BASE_NAME.csv" "$RESULTS_DIR/$BASE_NAME.csv"
    fi
    if [[ -f "$FRONTEND_DIR/coverage/$BASE_NAME.log" ]]; then
        cp -f "$FRONTEND_DIR/coverage/$BASE_NAME.log" "$LOGS_DIR/$BASE_NAME.log"
    fi
fi

exit "$RUN_STATUS"

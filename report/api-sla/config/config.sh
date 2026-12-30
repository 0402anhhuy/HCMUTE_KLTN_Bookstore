#!/usr/bin/env bash
# API Performance / SLA configuration.
# Do not put real credentials in this file.

# Backend origin (NOT the Vercel frontend URL).
API_BASE_URL="${API_BASE_URL:-https://hcmute-kltn-bookstore.onrender.com}"

# Resolve paths relative to this config file/project folder.
PROJECT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
ENDPOINTS_FILE="${ENDPOINTS_FILE:-$PROJECT_DIR/endpoints.txt}"
RESULTS_DIR="${RESULTS_DIR:-$PROJECT_DIR/results}"
LOGS_DIR="${LOGS_DIR:-$PROJECT_DIR/logs}"

RUNS="${RUNS:-3}"
SLA_MS="${SLA_MS:-3000}"
CONNECT_TIMEOUT="${CONNECT_TIMEOUT:-10}"
REQUEST_TIMEOUT="${REQUEST_TIMEOUT:-45}"

# Safe by default: only GET, HEAD and OPTIONS are executed.
# Set to 1 only against a dedicated test environment and known-safe test data.
ALLOW_MUTATING_REQUESTS="${ALLOW_MUTATING_REQUESTS:-0}"

# Optional bearer token. Export AUTH_TOKEN before running; never commit it.
AUTH_TOKEN="${AUTH_TOKEN:-}"

REPORT_FILE="${REPORT_FILE:-$RESULTS_DIR/api-sla-report.md}"
LOG_FILE="${LOG_FILE:-$LOGS_DIR/api-sla-$(date +%Y%m%d_%H%M%S).log}"

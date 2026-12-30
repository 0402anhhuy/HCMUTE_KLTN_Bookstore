#!/usr/bin/env bash
# Sequential API response-time and availability check.
# Endpoint format: METHOD|/path|name|optional JSON body

set -uo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_DIR="$(cd "$SCRIPT_DIR/.." && pwd)"
CONFIG_FILE="$PROJECT_DIR/config/config.sh"

if [[ ! -f "$CONFIG_FILE" ]]; then
  echo "[ERROR] Missing config: $CONFIG_FILE" >&2
  exit 1
fi

# shellcheck source=/dev/null
source "$CONFIG_FILE"

mkdir -p "$RESULTS_DIR" "$LOGS_DIR" "$(dirname "$REPORT_FILE")" "$(dirname "$LOG_FILE")"

for cmd in curl awk date sort; do
  if ! command -v "$cmd" >/dev/null 2>&1; then
    echo "[ERROR] Required command not found: $cmd" >&2
    exit 1
  fi
done

if [[ ! -f "$ENDPOINTS_FILE" ]]; then
  echo "[ERROR] Endpoint file not found: $ENDPOINTS_FILE" >&2
  exit 1
fi

if ! [[ "$RUNS" =~ ^[1-9][0-9]*$ ]]; then
  echo "[ERROR] RUNS must be a positive integer (current: $RUNS)" >&2
  exit 1
fi

if ! [[ "$SLA_MS" =~ ^[0-9]+([.][0-9]+)?$ ]]; then
  echo "[ERROR] SLA_MS must be a non-negative number (current: $SLA_MS)" >&2
  exit 1
fi

BASE_URL="${API_BASE_URL%/}"
STARTED_AT="$(date '+%Y-%m-%d %H:%M:%S %z')"
TOTAL_ENDPOINTS=0
PASSED_ENDPOINTS=0
FAILED_ENDPOINTS=0
SKIPPED_ENDPOINTS=0

log() {
  local message="$1"
  printf '[%s] %s\n' "$(date '+%Y-%m-%d %H:%M:%S')" "$message" | tee -a "$LOG_FILE"
}

percentile() {
  local percentile="$1"
  shift
  local values=("$@")
  local count="${#values[@]}"
  (( count > 0 )) || { printf '0'; return; }
  local index
  index="$(awk -v n="$count" -v p="$percentile" 'BEGIN { i=int((p/100)*n); if (i<1) i=1; if (i>n) i=n; print i }')"
  printf '%s\n' "${values[@]}" | sort -n | awk -v i="$index" 'NR==i {printf "%.2f", $1; exit}'
}

escape_md() {
  local value="$1"
  value="${value//|/\\|}"
  value="${value//$'\n'/ }"
  printf '%s' "$value"
}

{
  echo "# API Performance / SLA Report"
  echo
  echo "- **Target:** $BASE_URL"
  echo "- **Started:** $STARTED_AT"
  echo "- **Runs per endpoint:** $RUNS"
  echo "- **Average latency SLA:** ${SLA_MS} ms"
  echo "- **Mutating requests allowed:** $ALLOW_MUTATING_REQUESTS"
  echo
  echo "| Endpoint | Method | Requests | Success | Success rate | Avg (ms) | Min (ms) | Max (ms) | P95 (ms) | P99 (ms) | Result |"
  echo "|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---|"
} > "$REPORT_FILE"

log "Starting API SLA check: $BASE_URL"

while IFS= read -r raw_line || [[ -n "$raw_line" ]]; do
  line="${raw_line%$'\r'}"
  [[ -z "${line//[[:space:]]/}" ]] && continue
  [[ "$line" =~ ^[[:space:]]*# ]] && continue

  IFS='|' read -r method path name body extra <<< "$line"
  method="$(printf '%s' "${method:-}" | tr '[:lower:]' '[:upper:]' | xargs)"
  path="$(printf '%s' "${path:-}" | xargs)"
  name="$(printf '%s' "${name:-$path}" | xargs)"
  body="${body:-}"

  if [[ -z "$method" || -z "$path" || -z "$name" || -n "${extra:-}" ]]; then
    log "SKIP invalid endpoint row: $line"
    ((SKIPPED_ENDPOINTS+=1))
    continue
  fi

  if [[ "$path" != /* ]]; then
    path="/$path"
  fi

  if [[ "$method" =~ ^(POST|PUT|PATCH|DELETE)$ && "$ALLOW_MUTATING_REQUESTS" != "1" ]]; then
    log "SKIP mutating endpoint (safe mode): $method $path"
    ((SKIPPED_ENDPOINTS+=1))
    continue
  fi

  if [[ ! "$method" =~ ^(GET|HEAD|OPTIONS|POST|PUT|PATCH|DELETE)$ ]]; then
    log "SKIP unsupported method: $method $path"
    ((SKIPPED_ENDPOINTS+=1))
    continue
  fi

  ((TOTAL_ENDPOINTS+=1))
  success=0
  latencies=()
  status_summary=""
  log "Checking $name [$method $path]"

  for ((run=1; run<=RUNS; run++)); do
    response_file="$(mktemp)"
    curl_args=(
      --silent --show-error
      --connect-timeout "$CONNECT_TIMEOUT"
      --max-time "$REQUEST_TIMEOUT"
      --max-redirs 5
      --output "$response_file"
      --write-out '%{http_code}|%{time_total}'
      --request "$method"
    )

    if [[ -n "$AUTH_TOKEN" ]]; then
      curl_args+=(--header "Authorization: Bearer $AUTH_TOKEN")
    fi

    if [[ -n "$body" ]]; then
      curl_args+=(--header 'Content-Type: application/json' --data "$body")
    fi

    curl_output="$(curl "${curl_args[@]}" "${BASE_URL}${path}" 2>>"$LOG_FILE")"
    curl_exit=$?
    http_code="${curl_output%%|*}"
    time_seconds="${curl_output#*|}"

    if [[ "$curl_output" == *"|"* && "$time_seconds" =~ ^[0-9]+([.][0-9]+)?$ ]]; then
      latency_ms="$(awk -v t="$time_seconds" 'BEGIN {printf "%.2f", t*1000}')"
      latencies+=("$latency_ms")
    else
      latency_ms="N/A"
    fi

    if [[ "$curl_exit" -eq 0 && "$http_code" =~ ^2[0-9][0-9]$ ]]; then
      ((success+=1))
      log "  Run $run/$RUNS: HTTP $http_code, ${latency_ms} ms"
    else
      [[ -n "$http_code" ]] || http_code="000"
      log "  Run $run/$RUNS: FAILED (curl=$curl_exit, HTTP $http_code, ${latency_ms} ms)"
    fi

    if [[ -z "$status_summary" ]]; then
      status_summary="$http_code"
    elif [[ ",$status_summary," != *",$http_code,"* ]]; then
      status_summary="$status_summary, $http_code"
    fi

    rm -f "$response_file"
  done

  measured="${#latencies[@]}"
  avg="0.00"; min="0.00"; max="0.00"; p95="0.00"; p99="0.00"
  if (( measured > 0 )); then
    stats="$(printf '%s\n' "${latencies[@]}" | awk '
      { sum += $1; if (NR==1 || $1<min) min=$1; if (NR==1 || $1>max) max=$1 }
      END { printf "%.2f %.2f %.2f", sum/NR, min, max }
    ')"
    read -r avg min max <<< "$stats"
    p95="$(percentile 95 "${latencies[@]}")"
    p99="$(percentile 99 "${latencies[@]}")"
  fi

  success_rate="$(awk -v s="$success" -v r="$RUNS" 'BEGIN {printf "%.2f", (s/r)*100}')"
  result="PASS"
  if (( success != RUNS || measured != RUNS )) || awk -v a="$avg" -v sla="$SLA_MS" 'BEGIN {exit !(a>sla)}'; then
    result="FAIL"
    ((FAILED_ENDPOINTS+=1))
  else
    ((PASSED_ENDPOINTS+=1))
  fi

  safe_name="$(escape_md "$name")"
  printf '| %s | %s | %s | %s | %s%% | %s | %s | %s | %s | %s | **%s** (HTTP %s) |\n' \
    "$safe_name" "$method" "$RUNS" "$success" "$success_rate" "$avg" "$min" "$max" "$p95" "$p99" "$result" "$status_summary" >> "$REPORT_FILE"

done < "$ENDPOINTS_FILE"

FINISHED_AT="$(date '+%Y-%m-%d %H:%M:%S %z')"
{
  echo
  echo "## Summary"
  echo
  echo "- **Finished:** $FINISHED_AT"
  echo "- **Executed endpoints:** $TOTAL_ENDPOINTS"
  echo "- **Passed:** $PASSED_ENDPOINTS"
  echo "- **Failed:** $FAILED_ENDPOINTS"
  echo "- **Skipped:** $SKIPPED_ENDPOINTS"
  echo "- **Log:** \`$LOG_FILE\`"
  echo
  echo "> This is a sequential response-time/availability check, not a concurrent load test. P95/P99 are calculated from the measured samples for each endpoint."
} >> "$REPORT_FILE"

log "Completed. Passed=$PASSED_ENDPOINTS Failed=$FAILED_ENDPOINTS Skipped=$SKIPPED_ENDPOINTS"
log "Report: $REPORT_FILE"

if (( FAILED_ENDPOINTS > 0 )); then
  exit 1
fi
exit 0

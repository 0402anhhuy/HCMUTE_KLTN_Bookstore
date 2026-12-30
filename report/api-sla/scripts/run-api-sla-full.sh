#!/usr/bin/env bash
# Run api-sla against the FULL endpoints.txt list (all rows, placeholders replaced
# from input.txt). Mutating requests only when ALLOW_MUTATING_REQUESTS=1 AND
# CONFIRM_ALLOW_DATA_MUTATION=YES in input.txt.
# Usage: bash report/api-sla/scripts/run-api-sla-full.sh
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
API_DIR="$(cd "$SCRIPT_DIR/.." && pwd)"
INPUT_FILE="$API_DIR/input.txt"

getval() {
  local key="$1"
  local val
  val="$(grep -E "^${key}=" "$INPUT_FILE" 2>/dev/null | head -n 1 | cut -d= -f2- | tr -d '\r' | sed -e 's/[[:space:]]*$//' || true)"
  printf '%s' "$val"
}

API_BASE_URL_IN="$(getval API_BASE_URL)"
ALLOW_MUTATING_IN="$(getval ALLOW_MUTATING_REQUESTS)"
CONFIRM_IN="$(getval CONFIRM_ALLOW_DATA_MUTATION)"
AUTH_EMAIL="$(getval AUTH_EMAIL_ADMIN)"
AUTH_PASSWORD="$(getval AUTH_PASSWORD_ADMIN)"
AUTH_TOKEN_IN="$(getval AUTH_TOKEN)"

if [[ -z "$API_BASE_URL_IN" || "$API_BASE_URL_IN" == "NONE" ]]; then
  API_BASE_URL_IN="https://hcmute-kltn-bookstore.onrender.com"
fi

MUTATING_EFFECTIVE=0
if [[ "${ALLOW_MUTATING_IN^^}" == "1" && "${CONFIRM_IN^^}" == "YES" ]]; then
  MUTATING_EFFECTIVE=1
fi

# Build endpoints.full.txt from endpoints.txt (all rows, placeholders replaced)
node "$SCRIPT_DIR/build-full-endpoints.js"

# Validate token from input.txt via /users/profile; if expired, login again.
if [[ -n "$AUTH_TOKEN_IN" && "$AUTH_TOKEN_IN" != "NONE" ]]; then
  PROBE_CODE="$(curl -s -o /dev/null -w '%{http_code}' -H "Authorization: Bearer $AUTH_TOKEN_IN" "$API_BASE_URL_IN/api/v1/users/profile" || echo 000)"
  if [[ "$PROBE_CODE" != "200" ]]; then
    echo "[WARN] AUTH_TOKEN trong input.txt tra HTTP $PROBE_CODE -> se login lai bang tai khoan admin."
    AUTH_TOKEN_IN=""
  fi
fi

TOKEN="${AUTH_TOKEN_IN:-}"
if [[ -z "$TOKEN" ]]; then
  LOGIN_BODY="$(printf '{"email":"%s","password":"%s"}' "$AUTH_EMAIL" "$AUTH_PASSWORD")"
  LOGIN_RESP="$(curl -s -X POST "$API_BASE_URL_IN/api/v1/auth/login" -H 'Content-Type: application/json' -d "$LOGIN_BODY")"
  TOKEN="$(printf '%s' "$LOGIN_RESP" | node -e "let d='';process.stdin.on('data',c=>d+=c).on('end',()=>{try{const j=JSON.parse(d);console.log(j.token||'')}catch(e){console.log('')}})")"
fi
if [[ -z "$TOKEN" ]]; then
  echo "[ERROR] Khong co token hop le. Kiem tra input.txt." >&2
  exit 1
fi

export API_BASE_URL="$API_BASE_URL_IN"
export ALLOW_MUTATING_REQUESTS="$MUTATING_EFFECTIVE"
export AUTH_TOKEN="$TOKEN"
export ENDPOINTS_FILE="$API_DIR/endpoints.full.txt"

echo "============================================================"
echo "API SLA FULL run"
echo "API_BASE_URL : $API_BASE_URL"
echo "ENDPOINTS    : $ENDPOINTS_FILE"
echo "ALLOW_MUTATE : $ALLOW_MUTATING_REQUESTS"
echo "============================================================"

bash "$SCRIPT_DIR/check_api_sla.sh"
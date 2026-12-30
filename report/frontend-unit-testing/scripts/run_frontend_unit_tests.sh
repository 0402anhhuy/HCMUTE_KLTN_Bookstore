
#!/usr/bin/env bash

# ============================================================
# FRONTEND UNIT TESTING REPORT
# Repository: HCMUTE_KLTN_Bookstore
#
# Responsibilities:
# 1. Discover all frontend *.test.js files.
# 2. Execute Node.js Test Runner.
# 3. Capture TAP output.
# 4. Extract test summary.
# 5. Generate Markdown and CSV reports.
# 6. Record Git and runtime information.
#
# Does not run ESLint or Coverage.
# Does not modify application source code.
# ============================================================

set -uo pipefail

# ------------------------------------------------------------
# 1. Locate directories
# ------------------------------------------------------------

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
TOOL_ROOT="$(cd "$SCRIPT_DIR/.." && pwd)"
REPO_ROOT="$(cd "$TOOL_ROOT/../.." && pwd)"

CONFIG_FILE="$TOOL_ROOT/config/frontend-unit-testing.conf"

if [[ ! -f "$CONFIG_FILE" ]]; then
    echo "ERROR: Khong tim thay config: $CONFIG_FILE" >&2
    exit 1
fi

# ------------------------------------------------------------
# 2. Load configuration
# ------------------------------------------------------------

source "$CONFIG_FILE"

FRONTEND_PATH="$FRONTEND_DIR"

if [[ "$FRONTEND_PATH" != /* && ! "$FRONTEND_PATH" =~ ^[A-Za-z]: ]]; then
    FRONTEND_PATH="$REPO_ROOT/$FRONTEND_PATH"
fi

if [[ ! -d "$FRONTEND_PATH" ]]; then
    echo "ERROR: Frontend directory khong ton tai: $FRONTEND_PATH" >&2
    exit 1
fi

FRONTEND_ROOT="$(cd "$FRONTEND_PATH" && pwd)"

if [[ ! -f "$FRONTEND_ROOT/package.json" ]]; then
    echo "ERROR: Khong tim thay package.json." >&2
    exit 1
fi

TEST_ROOT_PATH="$FRONTEND_ROOT/$TEST_ROOT"

if [[ ! -d "$TEST_ROOT_PATH" ]]; then
    echo "ERROR: Test directory khong ton tai: $TEST_ROOT_PATH" >&2
    exit 1
fi

# ------------------------------------------------------------
# 3. Validate Node.js
# ------------------------------------------------------------

if ! command -v node >/dev/null 2>&1; then
    echo "ERROR: Node.js chua duoc cai dat hoac khong co trong PATH." >&2
    exit 1
fi

NODE_VERSION="$(node -p 'process.versions.node')"
NODE_MAJOR="${NODE_VERSION%%.*}"

if (( NODE_MAJOR < MIN_NODE_MAJOR )); then
    echo "ERROR: Can Node.js >= $MIN_NODE_MAJOR." >&2
    echo "Current: $NODE_VERSION" >&2
    exit 1
fi

if command -v npm >/dev/null 2>&1; then
    NPM_VERSION="$(npm --version)"
else
    NPM_VERSION="Not available"
fi

# ------------------------------------------------------------
# 4. Git information
# ------------------------------------------------------------

if git -C "$REPO_ROOT" rev-parse --is-inside-work-tree >/dev/null 2>&1; then
    GIT_BRANCH="$(git -C "$REPO_ROOT" branch --show-current)"
    GIT_COMMIT="$(git -C "$REPO_ROOT" rev-parse HEAD)"
    GIT_SHORT_COMMIT="$(git -C "$REPO_ROOT" rev-parse --short HEAD)"
    GIT_COMMIT_DATE="$(git -C "$REPO_ROOT" log -1 --format='%cI')"
    GIT_COMMIT_MESSAGE="$(git -C "$REPO_ROOT" log -1 --format='%s')"

    if [[ -n "$(git -C "$REPO_ROOT" status --porcelain)" ]]; then
        GIT_WORKTREE="DIRTY"
    else
        GIT_WORKTREE="CLEAN"
    fi
else
    GIT_BRANCH="UNKNOWN"
    GIT_COMMIT="UNKNOWN"
    GIT_SHORT_COMMIT="UNKNOWN"
    GIT_COMMIT_DATE="UNKNOWN"
    GIT_COMMIT_MESSAGE="UNKNOWN"
    GIT_WORKTREE="UNKNOWN"
fi

# ------------------------------------------------------------
# 5. Discover test files
# ------------------------------------------------------------

TEST_FILES=()

while IFS= read -r -d '' file; do
    TEST_FILES+=("${file#"$FRONTEND_ROOT/"}")
done < <(
    find "$TEST_ROOT_PATH" \
        -type f \
        -name "$TEST_PATTERN" \
        -print0 |
        sort -z
)

TEST_FILE_COUNT="${#TEST_FILES[@]}"

if [[ "$TEST_FILE_COUNT" -eq 0 && "$FAIL_ON_NO_TESTS" -eq 1 ]]; then
    echo "ERROR: Khong tim thay test file: $TEST_PATTERN" >&2
    echo "Search directory: $TEST_ROOT_PATH" >&2
    exit 1
fi


# ------------------------------------------------------------
# 6. Prepare output
# ------------------------------------------------------------

LOG_ROOT="$TOOL_ROOT/$LOG_DIR"
RESULT_ROOT="$TOOL_ROOT/$RESULT_DIR"

mkdir -p "$LOG_ROOT" "$RESULT_ROOT"

RUN_DATE="$(date '+%Y-%m-%d %H:%M:%S %z')"

TEST_LOG="$LOG_ROOT/frontend-unit-test.tap"
TEST_FILES_REPORT="$LOG_ROOT/test-files.txt"

REPORT_FILE="$RESULT_ROOT/frontend-unit-testing-report.md"
CSV_FILE="$RESULT_ROOT/frontend-unit-test-summary.csv"


# ------------------------------------------------------------
# 7. Display execution information
# ------------------------------------------------------------

echo "============================================================"
echo "FRONTEND UNIT TESTING"
echo "============================================================"
echo "Repository       : $REPO_ROOT"
echo "Frontend         : $FRONTEND_ROOT"
echo "Branch           : $GIT_BRANCH"
echo "Commit           : $GIT_SHORT_COMMIT"
echo "Working tree     : $GIT_WORKTREE"
echo "Node.js          : $NODE_VERSION"
echo "npm              : $NPM_VERSION"
echo "CI Node.js       : $CI_NODE_MAJOR"
echo "Test directory   : $TEST_ROOT"
echo "Test pattern     : $TEST_PATTERN"
echo "Test files       : $TEST_FILE_COUNT"
echo "============================================================"

if [[ "$NODE_MAJOR" -ne "$CI_NODE_MAJOR" ]]; then
    echo "WARNING: Local Node.js differs from CI Node.js."
    echo "Local: $NODE_VERSION | CI major: $CI_NODE_MAJOR"
fi

# ------------------------------------------------------------
# 8. Execute tests
# ------------------------------------------------------------

TEST_STATUS=0

if [[ "$TEST_FILE_COUNT" -gt 0 ]]; then
    echo
    echo "[RUN] node --test --test-reporter=tap"

    cd "$FRONTEND_ROOT"

    if node --test --test-reporter=tap "${TEST_FILES[@]}" \
        > "$TEST_LOG" 2>&1; then
        TEST_STATUS=0
    else
        TEST_STATUS=$?
    fi
else
    : > "$TEST_LOG"
    TEST_STATUS=1
fi

# ------------------------------------------------------------
# 9. Extract TAP summary
# ------------------------------------------------------------

extract_tap_value() {
    local key="$1"

    awk -v key="$key" '
        $1 == "#" && $2 == key {
            value = $3
        }
        END {
            if (value != "") {
                print value
            }
        }
    ' "$TEST_LOG"
}

TEST_COUNT="$(extract_tap_value tests)"
PASS_COUNT="$(extract_tap_value pass)"
FAIL_COUNT="$(extract_tap_value fail)"
CANCELLED_COUNT="$(extract_tap_value cancelled)"
SKIP_COUNT="$(extract_tap_value skipped)"
TODO_COUNT="$(extract_tap_value todo)"
DURATION_MS="$(extract_tap_value duration_ms)"

TEST_COUNT="${TEST_COUNT:-UNKNOWN}"
PASS_COUNT="${PASS_COUNT:-UNKNOWN}"
FAIL_COUNT="${FAIL_COUNT:-UNKNOWN}"
CANCELLED_COUNT="${CANCELLED_COUNT:-UNKNOWN}"
SKIP_COUNT="${SKIP_COUNT:-UNKNOWN}"
TODO_COUNT="${TODO_COUNT:-UNKNOWN}"
DURATION_MS="${DURATION_MS:-UNKNOWN}"

# ------------------------------------------------------------
# 10. Validate parsed summary
# ------------------------------------------------------------

SUMMARY_PARSED=1

for value in \
    "$TEST_COUNT" \
    "$PASS_COUNT" \
    "$FAIL_COUNT" \
    "$CANCELLED_COUNT" \
    "$SKIP_COUNT" \
    "$TODO_COUNT" \
    "$DURATION_MS"
do
    if [[ "$value" == "UNKNOWN" ]]; then
        SUMMARY_PARSED=0
        break
    fi
done

if [[ "$SUMMARY_PARSED" -eq 1 ]]; then
    if (( TEST_COUNT != PASS_COUNT + FAIL_COUNT )); then
        SUMMARY_PARSED=0
    fi
fi

# ------------------------------------------------------------
# 11. Determine final status
# ------------------------------------------------------------

if [[ "$TEST_STATUS" -eq 0 &&
      "$SUMMARY_PARSED" -eq 1 &&
      "$FAIL_COUNT" -eq 0 &&
      "$CANCELLED_COUNT" -eq 0 ]]; then
    FINAL_STATUS="PASS"
else
    FINAL_STATUS="FAIL"
fi

if [[ "$TEST_COUNT" != "UNKNOWN" && "$TEST_COUNT" -gt 0 ]]; then
    PASS_RATE="$(awk -v p="$PASS_COUNT" -v t="$TEST_COUNT" \
        'BEGIN { printf "%.2f", (p/t)*100 }')"
else
    PASS_RATE="UNKNOWN"
fi

# ------------------------------------------------------------
# 12. Generate CSV
# ------------------------------------------------------------

{
    echo "Metric,Value"
    echo "Test Files,$TEST_FILE_COUNT"
    echo "Tests,$TEST_COUNT"
    echo "Passed,$PASS_COUNT"
    echo "Failed,$FAIL_COUNT"
    echo "Cancelled,$CANCELLED_COUNT"
    echo "Skipped,$SKIP_COUNT"
    echo "Todo,$TODO_COUNT"
    echo "Pass Rate (%),$PASS_RATE"
    echo "Duration (ms),$DURATION_MS"
    echo "Exit Code,$TEST_STATUS"
    echo "Final Status,$FINAL_STATUS"
} > "$CSV_FILE"

# ------------------------------------------------------------
# 13. Generate Markdown report
# ------------------------------------------------------------

{
    echo "# Frontend Automated Unit Testing Report"
    echo
    echo "## 1. Run information"
    echo
    echo "- **Date:** $RUN_DATE"
    echo "- **Repository:** HCMUTE_KLTN_Bookstore"
    echo "- **Branch:** $GIT_BRANCH"
    echo "- **Commit:** \`$GIT_COMMIT\`"
    echo "- **Commit date:** $GIT_COMMIT_DATE"
    echo "- **Commit message:** $GIT_COMMIT_MESSAGE"
    echo "- **Working tree:** $GIT_WORKTREE"
    echo "- **Frontend:** \`bookstore_fe\`"
    echo "- **Runtime:** Node.js $NODE_VERSION"
    echo "- **npm:** $NPM_VERSION"
    echo "- **CI runtime:** Node.js $CI_NODE_MAJOR"
    echo "- **Test runner:** Node.js Test Runner"
    echo "- **Reporter:** TAP"
    echo
    echo "## 2. Test configuration"
    echo
    echo "- **Test directory:** \`$TEST_ROOT\`"
    echo "- **File pattern:** \`$TEST_PATTERN\`"
    echo "- **Test files discovered:** $TEST_FILE_COUNT"
    echo "- **Command:** \`node --test --test-reporter=tap <test-files>\`"
    echo
    echo "## 3. Test execution summary"
    echo
    echo "| Metric | Result |"
    echo "|---|---:|"
    echo "| Test files | $TEST_FILE_COUNT |"
    echo "| Tests | $TEST_COUNT |"
    echo "| Passed | $PASS_COUNT |"
    echo "| Failed | $FAIL_COUNT |"
    echo "| Cancelled | $CANCELLED_COUNT |"
    echo "| Skipped | $SKIP_COUNT |"
    echo "| Todo | $TODO_COUNT |"
    echo "| Pass rate | $PASS_RATE% |"
    echo "| Duration | $DURATION_MS ms |"
    echo "| Node exit code | $TEST_STATUS |"
    echo
    echo "## 4. Result"
    echo
    echo "**$FINAL_STATUS**"
    echo
    if [[ "$FINAL_STATUS" == "PASS" ]]; then
        echo "All discovered frontend unit tests completed successfully."
    else
        echo "Frontend unit testing did not complete successfully."
        echo "Inspect the raw TAP log for details."
    fi
    echo
    echo "## 5. GitHub Actions CI comparison"
    echo
    echo "The repository CI uses Node.js $CI_NODE_MAJOR and executes all"
    echo "\`src/**/*.test.js\` files through Node.js Test Runner."
    echo
    if [[ "$NODE_MAJOR" -eq "$CI_NODE_MAJOR" ]]; then
        echo "The local Node.js major version matches the configured CI major version."
    else
        echo "The local Node.js major version differs from CI."
        echo "For an equivalent runtime comparison, rerun with Node.js $CI_NODE_MAJOR."
    fi
    echo
    echo "## 6. Test files"
    echo
    if [[ "$TEST_FILE_COUNT" -gt 0 ]]; then
        while IFS= read -r test_file; do
            [[ -n "$test_file" ]] && echo "- \`$test_file\`"
        done < "$TEST_FILES_REPORT"
    else
        echo "No test files discovered."
    fi
    echo
    echo "## 7. Generated artifacts"
    echo
    echo "- Raw TAP log: \`frontend-unit-test.tap\`"
    echo "- Test file inventory: \`test-files.txt\`"
    echo "- CSV summary: \`frontend-unit-test-summary.csv\`"
    echo
    echo "## 8. Scope and limitations"
    echo
    echo "- This report covers automated frontend unit tests only."
    echo "- It does not represent frontend code coverage."
    echo "- It does not execute ESLint or production build."
    echo "- It does not represent manual/system test execution."
    echo "- Test files are discovered dynamically from the configured directory."
} > "$REPORT_FILE"

# ------------------------------------------------------------
# 14. Display final summary
# ------------------------------------------------------------

echo
echo "============================================================"
echo "FRONTEND UNIT TEST RESULT"
echo "============================================================"
echo "Test files  : $TEST_FILE_COUNT"
echo "Tests       : $TEST_COUNT"
echo "Passed      : $PASS_COUNT"
echo "Failed      : $FAIL_COUNT"
echo "Cancelled   : $CANCELLED_COUNT"
echo "Skipped     : $SKIP_COUNT"
echo "Todo        : $TODO_COUNT"
echo "Pass rate   : $PASS_RATE%"
echo "Duration    : $DURATION_MS ms"
echo "Status      : $FINAL_STATUS"
echo "============================================================"
echo "TAP log     : $TEST_LOG"
echo "Test files  : $TEST_FILES_REPORT"
echo "Markdown    : $REPORT_FILE"
echo "CSV         : $CSV_FILE"
echo "============================================================"

if [[ "$FINAL_STATUS" != "PASS" ]]; then
    echo "FAIL: Frontend Unit Testing did not pass." >&2
    exit 1
fi

echo "PASS: Frontend Unit Testing completed successfully."
exit 0

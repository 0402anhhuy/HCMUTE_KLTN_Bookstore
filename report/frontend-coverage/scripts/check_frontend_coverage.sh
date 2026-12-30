
#!/usr/bin/env bash
# Measure coverage for the 8 selected frontend logic modules.
# Run all frontend tests, but include only selected source modules in coverage.

set -uo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"

# ------------------------------------------------------------
# 1. Locate repository and frontend
# ------------------------------------------------------------

if [[ -n "${FRONTEND_DIR:-}" ]]; then
    FRONTEND_ROOT="$(cd "$FRONTEND_DIR" 2>/dev/null && pwd)" || {
        echo "FRONTEND_DIR khong ton tai: $FRONTEND_DIR" >&2
        exit 1
    }
    REPO_ROOT="$(cd "$FRONTEND_ROOT/.." && pwd)"
else
    SEARCH_DIR="$SCRIPT_DIR"
    REPO_ROOT=""

    while [[ "$SEARCH_DIR" != "/" ]]; do
        if [[ -f "$SEARCH_DIR/bookstore_fe/package.json" ]]; then
            REPO_ROOT="$SEARCH_DIR"
            break
        fi
        SEARCH_DIR="$(dirname "$SEARCH_DIR")"
    done

    if [[ -z "$REPO_ROOT" ]]; then
        echo "Khong tim thay bookstore_fe/package.json." >&2
        echo "Hay dat FRONTEND_DIR roi chay lai." >&2
        exit 1
    fi

    FRONTEND_ROOT="$REPO_ROOT/bookstore_fe"
fi

if [[ ! -f "$FRONTEND_ROOT/package.json" ]]; then
    echo "Khong tim thay package.json: $FRONTEND_ROOT" >&2
    exit 1
fi

if [[ ! -d "$FRONTEND_ROOT/src" ]]; then
    echo "Khong tim thay thu muc src: $FRONTEND_ROOT/src" >&2
    exit 1
fi

cd "$FRONTEND_ROOT"

# ------------------------------------------------------------
# 2. Check Node.js
# ------------------------------------------------------------

if ! command -v node >/dev/null 2>&1; then
    echo "Khong tim thay Node.js trong PATH." >&2
    exit 1
fi

NODE_VERSION="$(node -p 'process.versions.node')"

if ! node -e '
const [major, minor] = process.versions.node.split(".").map(Number);
process.exit(major > 22 || (major === 22 && minor >= 5) ? 0 : 1);
'; then
    echo "Can Node.js >= 22.5.0 de su dung --test-coverage-include." >&2
    echo "Node hien tai: $NODE_VERSION" >&2
    exit 1
fi

# ------------------------------------------------------------
# 3. Git metadata
# ------------------------------------------------------------

if git -C "$REPO_ROOT" rev-parse --is-inside-work-tree >/dev/null 2>&1; then
    GIT_BRANCH="$(git -C "$REPO_ROOT" branch --show-current)"
    GIT_COMMIT="$(git -C "$REPO_ROOT" rev-parse HEAD)"
    GIT_SHORT_COMMIT="$(git -C "$REPO_ROOT" rev-parse --short HEAD)"

    [[ -n "$GIT_BRANCH" ]] || GIT_BRANCH="DETACHED_HEAD"
else
    GIT_BRANCH="UNKNOWN"
    GIT_COMMIT="UNKNOWN"
    GIT_SHORT_COMMIT="UNKNOWN"
fi

# ------------------------------------------------------------
# 4. Selected source modules
# ------------------------------------------------------------

MODULE_PATHS=(
    "src/components/common/BookCard/bookCardPricing.js"
    "src/components/user/home/Home/catalogFilterUrl.js"
    "src/components/user/products/ProductDetail/productReviews.js"
    "src/context/notificationRealtime.js"
    "src/utils/couponDiscount.js"
    "src/utils/pagination.js"
    "src/utils/productImages.js"
    "src/utils/productPricing.js"
)

MODULE_NAMES=(
    "bookCardPricing.js"
    "catalogFilterUrl.js"
    "productReviews.js"
    "notificationRealtime.js"
    "couponDiscount.js"
    "pagination.js"
    "productImages.js"
    "productPricing.js"
)

for module in "${MODULE_PATHS[@]}"; do
    if [[ ! -f "$FRONTEND_ROOT/$module" ]]; then
        echo "Khong tim thay module: $module" >&2
        exit 1
    fi
done

# ------------------------------------------------------------
# 5. Discover all frontend tests
# ------------------------------------------------------------

TEST_FILES=()

while IFS= read -r -d '' file; do
    TEST_FILES+=("${file#"$FRONTEND_ROOT/"}")
done < <(
    find "$FRONTEND_ROOT/src" -type f -name '*.test.js' -print0 |
        sort -z
)

if [[ "${#TEST_FILES[@]}" -eq 0 ]]; then
    echo "Khong tim thay file *.test.js." >&2
    exit 1
fi

# ------------------------------------------------------------
# 6. Prepare output
# ------------------------------------------------------------

# Structure:
# frontend-coverage/
#   logs/
#   results/
#   scripts/

TOOL_ROOT="$(cd "$SCRIPT_DIR/.." && pwd)"

LOG_DIR="$TOOL_ROOT/logs"
RESULT_DIR="$TOOL_ROOT/results"

# Backward compatibility for remaining COVERAGE_DIR references.
COVERAGE_DIR="$RESULT_DIR"

mkdir -p "$LOG_DIR" "$RESULT_DIR"

TIMESTAMP="$(date '+%Y%m%d_%H%M%S')"
RUN_DATE="$(date '+%Y-%m-%d %H:%M:%S %z')"

LOG_FILE="$LOG_DIR/frontend-logic-coverage-${TIMESTAMP}.log"
REPORT_FILE="$RESULT_DIR/frontend-logic-coverage-${TIMESTAMP}.md"
CSV_FILE="$RESULT_DIR/frontend-logic-coverage-${TIMESTAMP}.csv"
DATA_FILE="$RESULT_DIR/.frontend-logic-${TIMESTAMP}.tsv"


# ------------------------------------------------------------
# 7. Build Node.js coverage arguments
# ------------------------------------------------------------

COVERAGE_ARGS=(
    "--experimental-test-coverage"
    "--test-reporter=spec"
)

for module in "${MODULE_PATHS[@]}"; do
    COVERAGE_ARGS+=("--test-coverage-include=$module")
done

# ------------------------------------------------------------
# 8. Execute all tests with selected coverage scope
# ------------------------------------------------------------

echo "=================================================="
echo "FRONTEND LOGIC COVERAGE"
echo "=================================================="
echo "Repository : $REPO_ROOT"
echo "Frontend   : $FRONTEND_ROOT"
echo "Branch     : $GIT_BRANCH"
echo "Commit     : $GIT_SHORT_COMMIT"
echo "Node.js    : $NODE_VERSION"
echo "Test files : ${#TEST_FILES[@]}"
echo "Modules    : ${#MODULE_PATHS[@]}"
echo "=================================================="

if node "${COVERAGE_ARGS[@]}" --test "${TEST_FILES[@]}" \
    > "$LOG_FILE" 2>&1; then
    TEST_STATUS=0
else
    TEST_STATUS=$?
fi


# ------------------------------------------------------------
# 9. Extract coverage table
# ------------------------------------------------------------

# Node.js Test Runner displays basename in the coverage table,
# not necessarily the complete source path.
TARGETS="$(IFS=,; echo "${MODULE_NAMES[*]}")"
DATA_FILE="$COVERAGE_DIR/.frontend-logic-${TIMESTAMP}.tsv"

if ! awk -F'|' -v targets="$TARGETS" '
BEGIN {
    count = split(targets, target, ",");
    found_aggregate = 0;
    found_modules = 0;
    invalid = 0;
}

{
    path = $1;
    gsub(/^[[:space:]]+|[[:space:]]+$/, "", path);

    # Remove Node.js reporter prefix.
    sub(/^ℹ[[:space:]]*/, "", path);
    gsub(/^[[:space:]]+|[[:space:]]+$/, "", path);

    line = $2;
    branch = $3;
    funcs = $4;

    gsub(/[%[:space:]]/, "", line);
    gsub(/[%[:space:]]/, "", branch);
    gsub(/[%[:space:]]/, "", funcs);

    # Aggregate row.
    if (path == "all files") {
        if (line ~ /^[0-9]+([.][0-9]+)?$/ &&
            branch ~ /^[0-9]+([.][0-9]+)?$/ &&
            funcs ~ /^[0-9]+([.][0-9]+)?$/) {
            printf "AGG\t%s\t%s\t%s\n", line, branch, funcs;
            found_aggregate++;
        }
    }

    # Selected modules: match exact filename.
    for (i = 1; i <= count; i++) {
        if (path == target[i]) {
            if (line ~ /^[0-9]+([.][0-9]+)?$/ &&
                branch ~ /^[0-9]+([.][0-9]+)?$/ &&
                funcs ~ /^[0-9]+([.][0-9]+)?$/) {
                printf "MODULE\t%s\t%s\t%s\t%s\n",
                    target[i], line, branch, funcs;
                found_modules++;
            } else {
                invalid++;
            }
        }
    }
}

END {
    if (found_aggregate != 1 ||
        found_modules != count ||
        invalid > 0) {
        printf "Coverage parser diagnostic: expected %d modules, found %d; aggregate rows: %d; invalid rows: %d\n",
            count, found_modules, found_aggregate, invalid > "/dev/stderr";
        exit 1;
    }
}
' "$LOG_FILE" > "$DATA_FILE"; then
    echo "Khong the doc day du coverage table." >&2
    echo "Hay kiem tra log: $LOG_FILE" >&2
    rm -f "$DATA_FILE"
    exit 1
fi

LINE_COV="$(awk -F'\t' '$1=="AGG"{print $2}' "$DATA_FILE")"
BRANCH_COV="$(awk -F'\t' '$1=="AGG"{print $3}' "$DATA_FILE")"
FUNCTION_COV="$(awk -F'\t' '$1=="AGG"{print $4}' "$DATA_FILE")"

if [[ -z "$LINE_COV" || -z "$BRANCH_COV" || -z "$FUNCTION_COV" ]]; then
    echo "Coverage aggregate khong hop le." >&2
    rm -f "$DATA_FILE"
    exit 1
fi

# ------------------------------------------------------------
# 10. Extract test summary
# ------------------------------------------------------------

extract_count() {
    local label="$1"

    awk -v label="$label" '
    $2 == label {
        value = $3
    }
    END {
        if (value != "") {
            print value
        }
    }
    ' "$LOG_FILE"
}

TEST_COUNT="$(extract_count tests)"
PASS_COUNT="$(extract_count pass)"
FAIL_COUNT="$(extract_count fail)"
SKIP_COUNT="$(extract_count skipped)"

TEST_COUNT="${TEST_COUNT:-UNKNOWN}"
PASS_COUNT="${PASS_COUNT:-UNKNOWN}"
FAIL_COUNT="${FAIL_COUNT:-UNKNOWN}"
SKIP_COUNT="${SKIP_COUNT:-UNKNOWN}"

# ------------------------------------------------------------
# 11. Generate CSV
# ------------------------------------------------------------

{
    echo "Module,Line Coverage (%),Branch Coverage (%),Function Coverage (%)"

    awk -F'\t' '$1=="MODULE" {
        name=$2;
        sub(/^.*\//, "", name);
        printf "\"%s\",%s,%s,%s\n", name, $3, $4, $5;
    }' "$DATA_FILE"

    printf '"ALL SELECTED MODULES",%s,%s,%s\n' \
        "$LINE_COV" "$BRANCH_COV" "$FUNCTION_COV"
} > "$CSV_FILE"

# ------------------------------------------------------------
# 12. Generate Markdown report
# ------------------------------------------------------------

{
    echo "# Frontend Logic Coverage Report"
    echo
    echo "- **Run date:** $RUN_DATE"
    echo "- **Repository:** HCMUTE_KLTN_Bookstore"
    echo "- **Branch:** $GIT_BRANCH"
    echo "- **Commit:** \`$GIT_COMMIT\`"
    echo "- **Node.js:** $NODE_VERSION"
    echo "- **Test runner:** Node.js Test Runner"
    echo "- **Coverage scope:** 8 selected logic modules"
    echo "- **Test files executed:** ${#TEST_FILES[@]}"
    echo
    echo "## Test execution"
    echo
    echo "| Metric | Result |"
    echo "|---|---:|"
    echo "| Tests | $TEST_COUNT |"
    echo "| Passed | $PASS_COUNT |"
    echo "| Failed | $FAIL_COUNT |"
    echo "| Skipped | $SKIP_COUNT |"
    echo
    echo "## Coverage summary"
    echo
    echo "| Scope | Line (%) | Branch (%) | Function (%) |"
    echo "|---|---:|---:|---:|"

    awk -F'\t' '$1=="MODULE" {
        name=$2;
        sub(/^.*\//, "", name);
        printf "| %s | %s | %s | %s |\n", name, $3, $4, $5;
    }' "$DATA_FILE"

    echo "| **All selected modules** | **$LINE_COV** | **$BRANCH_COV** | **$FUNCTION_COV** |"
    echo
    echo "## Quality gate"
    echo
    echo "- Required Line Coverage: **>= 70%**"
    echo "- Branch Coverage: Informational"
    echo "- Function Coverage: Informational"
    echo
    echo "## Execution artifacts"
    echo
    echo "- Raw log: \`$(basename "$LOG_FILE")\`"
    echo "- CSV: \`$(basename "$CSV_FILE")\`"
    echo
    echo "## Notes"
    echo
    echo "- All discovered frontend \`*.test.js\` files are executed."
    echo "- Coverage includes only the 8 selected source modules."
    echo "- This report is not the overall frontend source coverage report."
    echo "- Coverage values are produced by the Node.js Test Runner."
} > "$REPORT_FILE"

# ------------------------------------------------------------
# 13. Evaluate quality gate
# ------------------------------------------------------------

echo
echo "=================================================="
echo "COVERAGE RESULT"
echo "=================================================="
echo "Line Coverage     : $LINE_COV%"
echo "Branch Coverage   : $BRANCH_COV%"
echo "Function Coverage : $FUNCTION_COV%"
echo "Tests             : $TEST_COUNT"
echo "Passed            : $PASS_COUNT"
echo "Failed            : $FAIL_COUNT"
echo "Skipped           : $SKIP_COUNT"
echo "=================================================="
echo "Markdown : $REPORT_FILE"
echo "CSV      : $CSV_FILE"
echo "Log      : $LOG_FILE"
echo "=================================================="

rm -f "$DATA_FILE"

if [[ "$TEST_STATUS" -ne 0 ]]; then
    echo "FAIL: Frontend tests failed. Check the log." >&2
    exit "$TEST_STATUS"
fi

if ! awk -v coverage="$LINE_COV" \
    'BEGIN { exit !(coverage + 0 >= 70) }'; then
    echo "FAIL: Line Coverage is below 70%." >&2
    exit 1
fi

echo "PASS: Frontend Logic Line Coverage >= 70%."
exit 0

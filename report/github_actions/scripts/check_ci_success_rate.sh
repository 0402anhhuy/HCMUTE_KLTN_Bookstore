
#!/usr/bin/env bash
set -Eeuo pipefail

# ============================================================
# GitHub Actions CI/CD Audit Report v2
# - Fetches workflow runs through GitHub REST API pagination
# - Filters completed runs and optional date range
# - Classifies workflows into CI/CD categories
# - Generates Markdown report
# ============================================================

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
GITHUB_ACTIONS_DIR="$(cd "$SCRIPT_DIR/.." && pwd)"
PROJECT_ROOT="$(cd "$GITHUB_ACTIONS_DIR/../.." && pwd)"
CONFIG_FILE="$GITHUB_ACTIONS_DIR/config/config.sh"

if [[ ! -f "$CONFIG_FILE" ]]; then
    echo "[ERROR] Missing config: $CONFIG_FILE"
    exit 1
fi

source "$CONFIG_FILE"

# ----------------------------
# Configuration defaults
# ----------------------------

REPO="${REPO:-}"
CI_WORKFLOWS_REGEX="${CI_WORKFLOWS_REGEX:-.*}"

QUALITY_REGEX="${QUALITY_REGEX:-Code Quality}"
SECRET_REGEX="${SECRET_REGEX:-Secret Scan}"
VERCEL_REGEX="${VERCEL_REGEX:-Vercel}"
RENDER_REGEX="${RENDER_REGEX:-Render|Docker}"

# Optional date filters: YYYY-MM-DD
SINCE_DATE="${SINCE_DATE:-}"
UNTIL_DATE="${UNTIL_DATE:-}"

# Default report location is report/github_actions/results/.
REPORT_FILE="${REPORT_FILE:-$GITHUB_ACTIONS_DIR/results/github-actions-report.md}"

# Resolve relative report paths from the repository root, not the caller's cwd.
case "$REPORT_FILE" in
    /*|[A-Za-z]:/*) ;;
    *) REPORT_FILE="$PROJECT_ROOT/$REPORT_FILE" ;;
esac

mkdir -p "$(dirname "$REPORT_FILE")"

# ----------------------------
# Validation
# ----------------------------

if [[ -z "$REPO" ]]; then
    echo "[ERROR] REPO is empty in config.sh"
    exit 1
fi

if ! command -v gh >/dev/null 2>&1; then
    echo "[ERROR] GitHub CLI (gh) is not installed."
    exit 1
fi

if ! command -v jq >/dev/null 2>&1; then
    echo "[ERROR] jq is not installed."
    exit 1
fi

if ! gh auth status >/dev/null 2>&1; then
    echo "[ERROR] GitHub CLI is not authenticated."
    echo "Run: gh auth login"
    exit 1
fi

if [[ -n "$SINCE_DATE" && ! "$SINCE_DATE" =~ ^[0-9]{4}-[0-9]{2}-[0-9]{2}$ ]]; then
    echo "[ERROR] SINCE_DATE must use YYYY-MM-DD format."
    exit 1
fi

if [[ -n "$UNTIL_DATE" && ! "$UNTIL_DATE" =~ ^[0-9]{4}-[0-9]{2}-[0-9]{2}$ ]]; then
    echo "[ERROR] UNTIL_DATE must use YYYY-MM-DD format."
    exit 1
fi

# ----------------------------
# Temporary files
# ----------------------------

TMP_DIR="$(mktemp -d)"
trap 'rm -rf "$TMP_DIR"' EXIT

RAW_FILE="$TMP_DIR/raw-pages.json"
ALL_RUNS_FILE="$TMP_DIR/all-runs.json"
FILTERED_FILE="$TMP_DIR/filtered-runs.json"

# ----------------------------
# Git information
# ----------------------------

BRANCH="N/A"
COMMIT="N/A"

if git -C "$SCRIPT_DIR" rev-parse --is-inside-work-tree >/dev/null 2>&1; then
    BRANCH="$(git -C "$SCRIPT_DIR" branch --show-current 2>/dev/null || echo N/A)"
    COMMIT="$(git -C "$SCRIPT_DIR" rev-parse --short HEAD 2>/dev/null || echo N/A)"
fi

GENERATED_AT="$(date '+%Y-%m-%d %H:%M:%S %z')"

# ----------------------------
# Fetch all available pages
# ----------------------------

echo "============================================================"
echo " GitHub Actions CI/CD Audit Report v2"
echo "============================================================"
echo "Repository : $REPO"
echo "Fetching workflow runs using GitHub API pagination..."
echo

if ! gh api --paginate --slurp \
    "repos/$REPO/actions/runs?per_page=100" > "$RAW_FILE"; then
    echo "[ERROR] Failed to retrieve GitHub Actions runs."
    exit 1
fi

# Flatten paginated API responses into one array.
jq '[.[] | .workflow_runs[]?]' "$RAW_FILE" > "$ALL_RUNS_FILE"

TOTAL_FETCHED="$(jq 'length' "$ALL_RUNS_FILE")"

echo "[INFO] Retrieved $TOTAL_FETCHED workflow runs from API."

# ----------------------------
# Apply filters
# ----------------------------

export CI_WORKFLOWS_REGEX SINCE_DATE UNTIL_DATE

if ! jq \
    --arg workflow_regex "$CI_WORKFLOWS_REGEX" \
    --arg since "$SINCE_DATE" \
    --arg until "$UNTIL_DATE" \
    '
    [
        .[]
        | select(.status == "completed")
        | select((.name // "") | test($workflow_regex; "i"))
        | select(
            $since == ""
            or ((.created_at // "")[0:10] >= $since)
        )
        | select(
            $until == ""
            or ((.created_at // "")[0:10] <= $until)
        )
    ]
    ' "$ALL_RUNS_FILE" > "$FILTERED_FILE"; then
    echo "[ERROR] Invalid workflow regex or failed to filter runs."
    exit 1
fi

# ----------------------------
# Summary metrics
# ----------------------------

TOTAL="$(jq 'length' "$FILTERED_FILE")"

SUCCESS="$(jq '[.[] | select(.conclusion == "success")] | length' "$FILTERED_FILE")"

FAILURE="$(jq '[.[] | select(.conclusion == "failure")] | length' "$FILTERED_FILE")"

CANCELLED="$(jq '[.[] | select(.conclusion == "cancelled")] | length' "$FILTERED_FILE")"

OTHER="$(jq '[.[] | select(
    .conclusion != "success"
    and .conclusion != "failure"
    and .conclusion != "cancelled"
)] | length' "$FILTERED_FILE")"

if (( TOTAL > 0 )); then
    SUCCESS_RATE="$(awk -v s="$SUCCESS" -v t="$TOTAL" \
        'BEGIN { printf "%.2f", (s/t)*100 }')"
else
    SUCCESS_RATE="0.00"
fi

# ----------------------------
# Category metrics
# ----------------------------

get_category_metrics() {
    local category="$1"
    local regex="$2"

    jq -r \
        --arg regex "$regex" \
        --arg category "$category" \
        '
        [
            .[]
            | select((.name // "") | test($regex; "i"))
        ] as $runs
        |
        [
            $category,
            ($runs | length | tostring),
            ([$runs[] | select(.conclusion == "success")] | length | tostring),
            ([$runs[] | select(.conclusion == "failure")] | length | tostring),
            ([$runs[] | select(.conclusion == "cancelled")] | length | tostring),
            (
                if ($runs | length) > 0 then
                    (
                        ([$runs[] | select(.conclusion == "success")] | length)
                        / ($runs | length) * 100
                    )
                    | . * 100 | round / 100 | tostring
                else
                    "0.00"
                end
            )
        ]
        | @tsv
        ' "$FILTERED_FILE"
}

QUALITY_METRICS="$(get_category_metrics "Code Quality" "$QUALITY_REGEX")"
SECRET_METRICS="$(get_category_metrics "Secret Scan" "$SECRET_REGEX")"
VERCEL_METRICS="$(get_category_metrics "Vercel" "$VERCEL_REGEX")"
RENDER_METRICS="$(get_category_metrics "Render / Docker" "$RENDER_REGEX")"

# ----------------------------
# Workflow breakdown
# ----------------------------

WORKFLOW_TABLE="$(
    jq -r '
    group_by(.name // "Unknown")
    | sort_by(.[0].name // "Unknown")
    | .[]
    | . as $group
    | [
        ($group[0].name // "Unknown"),
        ($group | length | tostring),
        ([$group[] | select(.conclusion == "success")] | length | tostring),
        ([$group[] | select(.conclusion == "failure")] | length | tostring),
        ([$group[] | select(.conclusion == "cancelled")] | length | tostring)
      ]
    | @tsv
    ' "$FILTERED_FILE"
)"

# ----------------------------
# Non-success runs
# ----------------------------

NON_SUCCESS_TABLE="$(
    jq -r '
    [
        .[]
        | select(.conclusion != "success")
    ]
    | sort_by(.created_at)
    | reverse
    | .[]
    | [
        (.name // "Unknown"),
        (.conclusion // "unknown"),
        ((.created_at // "N/A")[0:10]),
        (.head_branch // "N/A"),
        (.html_url // "")
      ]
    | @tsv
    ' "$FILTERED_FILE"
)"

# ----------------------------
# Conclusion
# ----------------------------

if (( TOTAL == 0 )); then
    OVERALL_STATUS="NO DATA"
elif (( FAILURE > 0 || CANCELLED > 0 || OTHER > 0 )); then
    OVERALL_STATUS="NEED REVIEW"
else
    OVERALL_STATUS="PASS"
fi

# ----------------------------
# Markdown report
# ----------------------------

{
    echo "# GitHub Actions CI/CD Audit Report"
    echo
    echo "## 1. Project Information"
    echo
    echo "| Field | Value |"
    echo "|---|---|"
    echo "| Repository | \`$REPO\` |"
    echo "| Branch | \`$BRANCH\` |"
    echo "| Commit | \`$COMMIT\` |"
    echo "| Generated at | $GENERATED_AT |"
    echo "| API runs retrieved | $TOTAL_FETCHED |"
    echo "| Completed runs analyzed | $TOTAL |"
    echo "| Date range | ${SINCE_DATE:-All available dates} to ${UNTIL_DATE:-Present} |"
    echo
    echo "## 2. Overall Summary"
    echo
    echo "| Metric | Count |"
    echo "|---|---:|"
    echo "| Total completed runs | $TOTAL |"
    echo "| Successful | $SUCCESS |"
    echo "| Failed | $FAILURE |"
    echo "| Cancelled | $CANCELLED |"
    echo "| Other conclusions | $OTHER |"
    echo "| Success rate | ${SUCCESS_RATE}% |"
    echo "| Overall status | **$OVERALL_STATUS** |"
    echo
    echo "## 3. CI/CD Category Statistics"
    echo
    echo "| Category | Total | Success | Failed | Cancelled | Success rate |"
    echo "|---|---:|---:|---:|---:|---:|"

    while IFS=$'\t' read -r name total success failed cancelled rate; do
        [[ -z "${name:-}" ]] && continue
        echo "| $name | $total | $success | $failed | $cancelled | ${rate}% |"
    done <<EOF
$QUALITY_METRICS
$SECRET_METRICS
$VERCEL_METRICS
$RENDER_METRICS
EOF

    echo
    echo "> Category counts are based on workflow names matching the configured regular expressions. A workflow may match more than one category, so category totals may overlap."
    echo
    echo "## 4. Workflow Breakdown"
    echo
    echo "| Workflow | Total | Success | Failed | Cancelled |"
    echo "|---|---:|---:|---:|---:|"

    if [[ -n "$WORKFLOW_TABLE" ]]; then
        while IFS=$'\t' read -r name total success failed cancelled; do
            echo "| $name | $total | $success | $failed | $cancelled |"
        done <<< "$WORKFLOW_TABLE"
    else
        echo "| No data | 0 | 0 | 0 | 0 |"
    fi

    echo
    echo "## 5. Non-success Workflow Runs"
    echo
    echo "| Workflow | Conclusion | Date | Branch | Run URL |"
    echo "|---|---|---|---|---|"

    if [[ -n "$NON_SUCCESS_TABLE" ]]; then
        while IFS=$'\t' read -r name conclusion date branch url; do
            echo "| $name | $conclusion | $date | $branch | [View run]($url) |"
        done <<< "$NON_SUCCESS_TABLE"
    else
        echo "| None | - | - | - | - |"
    fi

    echo
    echo "## 6. Evaluation"
    echo

    if [[ "$OVERALL_STATUS" == "PASS" ]]; then
        echo "All analyzed completed workflow runs succeeded."
    elif [[ "$OVERALL_STATUS" == "NEED REVIEW" ]]; then
        echo "There are unsuccessful or non-standard workflow conclusions. Review the run details above."
    else
        echo "No completed workflow runs matched the configured filters."
    fi

    echo
    echo "## 7. How to Run"
    echo
    echo "### Requirements"
    echo
    echo "- GitHub CLI (\`gh\`)"
    echo "- jq"
    echo "- Authenticated GitHub account with permission to read repository Actions."
    echo
    echo "### Execute"
    echo
    echo '```bash'
    echo "gh auth login"
    echo "bash ./report/github_actions/scripts/check_ci_success_rate.sh"
    echo '```'
    echo
    echo "### Configuration"
    echo
    echo "Edit \`report/github_actions/config/config.sh\` to set the repository, workflow filters, and optional date range."
    echo
    echo "## 8. Scope and Limitations"
    echo
    echo "- This report counts completed GitHub Actions workflow runs, not individual jobs or steps."
    echo "- API pagination retrieves the available workflow-run records accessible to the authenticated account."
    echo "- Results depend on GitHub run retention, repository permissions, and the configured filters."
    echo "- Category statistics are based on workflow names and may overlap."
    echo "- A successful workflow named Render or Docker does not independently prove that the external production service is healthy."
    echo "- External Render deployment status and production health checks require separate verification."
    echo
} > "$REPORT_FILE"

# ----------------------------
# Terminal output
# ----------------------------

echo
echo "==================== SUMMARY ===================="
echo "Repository       : $REPO"
echo "API runs fetched : $TOTAL_FETCHED"
echo "Completed runs   : $TOTAL"
echo "Success          : $SUCCESS"
echo "Failed           : $FAILURE"
echo "Cancelled        : $CANCELLED"
echo "Other            : $OTHER"
echo "Success rate     : ${SUCCESS_RATE}%"
echo "Status           : $OVERALL_STATUS"
echo "=================================================="
echo
echo "[INFO] Report generated:"
echo "$REPORT_FILE"

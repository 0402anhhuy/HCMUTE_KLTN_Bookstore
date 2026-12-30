
# ====== GITHUB ACTIONS CI/CD AUDIT CONFIG ======

# GitHub repository
: "${REPO:=0402anhhuy/HCMUTE_KLTN_Bookstore}"

# Analyze all workflows
: "${CI_WORKFLOWS_REGEX:=.*}"

# CI/CD category filters
: "${QUALITY_REGEX:=Code Quality}"
: "${SECRET_REGEX:=Secret Scan}"
: "${VERCEL_REGEX:=Vercel}"
: "${RENDER_REGEX:=Render|Docker}"

# Optional date filters (YYYY-MM-DD)
# Empty means all available workflow runs
: "${SINCE_DATE:=}"
: "${UNTIL_DATE:=}"

# Output report
: "${REPORT_FILE:=report/github_actions/results/github-actions-report.md}"

# ==============================================

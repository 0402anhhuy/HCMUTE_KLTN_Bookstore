# ====== GITHUB ACTIONS CI/CD AUDIT CONFIG ======

# GitHub repository: OWNER/REPOSITORY
: "${REPO:=0402anhhuy/HCMUTE_KLTN_Bookstore}"

# Workflow filter
: "${CI_WORKFLOWS_REGEX:=.*}"

# CI/CD category filters
: "${QUALITY_REGEX:=Code Quality}"
: "${SECRET_REGEX:=Secret Scan}"
: "${VERCEL_REGEX:=Vercel}"
: "${RENDER_REGEX:=Render|Docker}"

# Optional date filters (YYYY-MM-DD)
# Empty = all available dates
: "${SINCE_DATE:=}"
: "${UNTIL_DATE:=}"

# Output report
: "${REPORT_FILE:=github-actions-report.md}"


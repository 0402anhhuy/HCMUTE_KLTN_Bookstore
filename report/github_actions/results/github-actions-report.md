# GitHub Actions CI/CD Audit Report

## 1. Project Information

| Field | Value |
|---|---|
| Repository | `0402anhhuy/HCMUTE_KLTN_Bookstore` |
| Branch | `TranAnhHuy` |
| Commit | `264d5c5` |
| Generated at | 2026-12-30 00:39:49 +0700 |
| API runs retrieved | 260 |
| Completed runs analyzed | 90 |
| Date range | All available dates to Present |

## 2. Overall Summary

| Metric | Count |
|---|---:|
| Total completed runs | 90 |
| Successful | 82 |
| Failed | 8 |
| Cancelled | 0 |
| Other conclusions | 0 |
| Success rate | 91.11% |
| Overall status | **NEED REVIEW** |

## 3. CI/CD Category Statistics

| Category | Total | Success | Failed | Cancelled | Success rate |
|---|---:|---:|---:|---:|---:|
| Code Quality | 90 | 82 | 8 | 0 | 91.11% |
| Secret Scan | 90 | 82 | 8 | 0 | 91.11% |
| Vercel | 0 | 0 | 0 | 0 | 0.00% |
| Render / Docker | 0 | 0 | 0 | 0 | 0.00% |

> Category counts are based on workflow names matching the configured regular expressions. A workflow may match more than one category, so category totals may overlap.

## 4. Workflow Breakdown

| Workflow | Total | Success | Failed | Cancelled |
|---|---:|---:|---:|---:|
| Code Quality & Secret Scan | 90 | 82 | 8 | 0 |

## 5. Non-success Workflow Runs

| Workflow | Conclusion | Date | Branch | Run URL |
|---|---|---|---|---|
| Code Quality & Secret Scan | failure | 2026-12-29 | main | [View run](https://github.com/0402anhhuy/HCMUTE_KLTN_Bookstore/actions/runs/52571961133) |
| Code Quality & Secret Scan | failure | 2026-12-29 | chore/gitignore-local-docs | [View run](https://github.com/0402anhhuy/HCMUTE_KLTN_Bookstore/actions/runs/52569221738) |
| Code Quality & Secret Scan | failure | 2026-12-29 | main | [View run](https://github.com/0402anhhuy/HCMUTE_KLTN_Bookstore/actions/runs/52567843034) |
| Code Quality & Secret Scan | failure | 2026-12-29 | main | [View run](https://github.com/0402anhhuy/HCMUTE_KLTN_Bookstore/actions/runs/52546636650) |
| Code Quality & Secret Scan | failure | 2026-12-29 | TranAnhHuy | [View run](https://github.com/0402anhhuy/HCMUTE_KLTN_Bookstore/actions/runs/52546354749) |
| Code Quality & Secret Scan | failure | 2026-12-29 | main | [View run](https://github.com/0402anhhuy/HCMUTE_KLTN_Bookstore/actions/runs/52535395970) |
| Code Quality & Secret Scan | failure | 2026-11-30 | fix/manager-edit-rejected-product | [View run](https://github.com/0402anhhuy/HCMUTE_KLTN_Bookstore/actions/runs/46457457910) |
| Code Quality & Secret Scan | failure | 2026-11-26 | fix/be-spotbugs-secret-hygiene-and-ci | [View run](https://github.com/0402anhhuy/HCMUTE_KLTN_Bookstore/actions/runs/45835995259) |

## 6. Evaluation

There are unsuccessful or non-standard workflow conclusions. Review the run details above.

## 7. How to Run

### Requirements

- GitHub CLI (`gh`)
- jq
- Authenticated GitHub account with permission to read repository Actions.

### Execute

```bash
gh auth login
bash check_github_actions.sh
```

### Configuration

Edit `config.sh` to set the repository, workflow filters, and optional date range.

## 8. Scope and Limitations

- This report counts completed GitHub Actions workflow runs, not individual jobs or steps.
- API pagination retrieves the available workflow-run records accessible to the authenticated account.
- Results depend on GitHub run retention, repository permissions, and the configured filters.
- Category statistics are based on workflow names and may overlap.
- A successful workflow named Render or Docker does not independently prove that the external production service is healthy.
- External Render deployment status and production health checks require separate verification.


# Frontend Automated Unit Testing Report

## 1. Run information

- **Date:** 2026-12-30 09:50:16 +0700
- **Repository:** HCMUTE_KLTN_Bookstore
- **Branch:** TranAnhHuy
- **Commit:** `0e765120d96b9011c56e88f43f4a5dabac4e5b11`
- **Commit date:** 2026-12-30T02:19:38+07:00
- **Commit message:** Merge pull request #239 from 0402anhhuy/main
- **Working tree:** DIRTY
- **Frontend:** `bookstore_fe`
- **Runtime:** Node.js 25.9.0
- **npm:** 11.12.1
- **CI runtime:** Node.js 22
- **Test runner:** Node.js Test Runner
- **Reporter:** TAP

## 2. Test configuration

- **Test directory:** `src`
- **File pattern:** `*.test.js`
- **Test files discovered:** 13
- **Command:** `node --test --test-reporter=tap <test-files>`

## 3. Test execution summary

| Metric | Result |
|---|---:|
| Test files | 13 |
| Tests | 48 |
| Passed | 48 |
| Failed | 0 |
| Cancelled | 0 |
| Skipped | 0 |
| Todo | 0 |
| Pass rate | 100.00% |
| Duration | 505.6963 ms |
| Node exit code | 0 |

## 4. Result

**PASS**

All discovered frontend unit tests completed successfully.

## 5. GitHub Actions CI comparison

The repository CI uses Node.js 22 and executes all
`src/**/*.test.js` files through Node.js Test Runner.

The local Node.js major version differs from CI.
For an equivalent runtime comparison, rerun with Node.js 22.

## 6. Test files

- `src/components/admin/auditLogs/AdminAuditLogs/useAdminAuditLogs.test.js`
- `src/components/admin/users/AdminEditUser/adminEditUserForm.test.js`
- `src/components/common/BookCard/bookCardPricing.test.js`
- `src/components/manager/managerProductForm.test.js`
- `src/components/user/home/Home/catalogFilterUrl.test.js`
- `src/components/user/order/OrderHistory/returnUpload.test.js`
- `src/components/user/products/ProductDetail/productReviews.test.js`
- `src/components/user/profile/Profile/profileForm.test.js`
- `src/context/notificationRealtime.test.js`
- `src/utils/couponDiscount.test.js`
- `src/utils/pagination.test.js`
- `src/utils/productImages.test.js`
- `src/utils/productPricing.test.js`

## 7. Generated artifacts

- Raw TAP log: `frontend-unit-test.tap`
- Test file inventory: `test-files.txt`
- CSV summary: `frontend-unit-test-summary.csv`

## 8. Scope and limitations

- This report covers automated frontend unit tests only.
- It does not represent frontend code coverage.
- It does not execute ESLint or production build.
- It does not represent manual/system test execution.
- Test files are discovered dynamically from the configured directory.

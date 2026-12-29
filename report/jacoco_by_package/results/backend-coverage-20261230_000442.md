# Backend JaCoCo Coverage Report

| Thông tin | Giá trị |
|---|---|
| Thời gian chạy | 2026-12-30 00:04:42 +07:00 |
| Git commit | `4037ae1ea9fbffa3ed3ed49579f2a316d57426cc` |
| Chế độ chạy | Maven verify + JaCoCo |
| Backend directory | `D:\AnhHuy\Code\Project\BookStore\bookstore_be` |
| JaCoCo CSV | `D:\AnhHuy\Code\Project\BookStore\bookstore_be\target\site\jacoco\jacoco.csv` |

## 1. Tổng quan coverage

| Chỉ số | Covered | Total | Coverage |
|---|---:|---:|---:|
| Line | 2737 | 3254 | 84.11% |
| Branch | 904 | 1457 | 62.05% |
| Method | 344 | 414 | 83.09% |
| Instruction | 12782 | 15074 | 84.80% |

## 2. Thống kê class

- Tổng số class: 88
- Line coverage threshold: 70%

**Kết quả: ĐẠT ngưỡng line coverage >= 70%.**

## 3. Coverage theo package

| Package | Classes | Line Covered | Line Total | Line % | Branch % | Method % | Instruction % |
|---|---:|---:|---:|---:|---:|---:|---:|
| com.kltn.bookstore_be | 1 | 19 | 28 | 67.86% | 100.00% | 60.00% | 63.97% |
| com.kltn.bookstore_be.audit.application | 1 | 20 | 20 | 100.00% | 100.00% | 100.00% | 100.00% |
| com.kltn.bookstore_be.audit.domain | 1 | 2 | 2 | 100.00% | n/a | 100.00% | 100.00% |
| com.kltn.bookstore_be.audit.presentation | 1 | 3 | 3 | 100.00% | n/a | 100.00% | 100.00% |
| com.kltn.bookstore_be.catalog.application | 4 | 324 | 365 | 88.77% | 68.22% | 84.75% | 88.53% |
| com.kltn.bookstore_be.catalog.domain | 8 | 23 | 59 | 38.98% | 40.00% | 50.00% | 60.25% |
| com.kltn.bookstore_be.catalog.infrastructure | 1 | 498 | 498 | 100.00% | 98.33% | 100.00% | 100.00% |
| com.kltn.bookstore_be.catalog.presentation | 3 | 59 | 129 | 45.74% | 22.73% | 70.37% | 48.33% |
| com.kltn.bookstore_be.common | 11 | 181 | 219 | 82.65% | 59.63% | 82.93% | 85.34% |
| com.kltn.bookstore_be.config | 1 | 5 | 7 | 71.43% | n/a | 100.00% | 66.67% |
| com.kltn.bookstore_be.identity.application | 3 | 143 | 196 | 72.96% | 53.26% | 73.08% | 69.97% |
| com.kltn.bookstore_be.identity.domain | 5 | 19 | 20 | 95.00% | 50.00% | 100.00% | 96.63% |
| com.kltn.bookstore_be.identity.infrastructure | 4 | 95 | 98 | 96.94% | 75.00% | 95.24% | 96.14% |
| com.kltn.bookstore_be.identity.presentation | 3 | 113 | 113 | 100.00% | 92.31% | 100.00% | 99.81% |
| com.kltn.bookstore_be.notification.application | 2 | 43 | 49 | 87.76% | 64.29% | 77.78% | 87.73% |
| com.kltn.bookstore_be.notification.domain | 2 | 2 | 5 | 40.00% | n/a | 50.00% | 82.50% |
| com.kltn.bookstore_be.notification.infrastructure | 2 | 7 | 17 | 41.18% | 25.00% | 66.67% | 52.31% |
| com.kltn.bookstore_be.ordering.application | 6 | 698 | 881 | 79.23% | 55.59% | 84.85% | 79.75% |
| com.kltn.bookstore_be.ordering.domain | 14 | 16 | 47 | 34.04% | 0.00% | 57.14% | 69.57% |
| com.kltn.bookstore_be.ordering.presentation | 6 | 230 | 232 | 99.14% | 84.04% | 100.00% | 99.32% |
| com.kltn.bookstore_be.payment.application | 1 | 63 | 79 | 79.75% | 50.00% | 60.00% | 74.47% |
| com.kltn.bookstore_be.payment.domain | 2 | 4 | 4 | 100.00% | n/a | 100.00% | 100.00% |
| com.kltn.bookstore_be.payment.infrastructure | 1 | 64 | 70 | 91.43% | 88.00% | 87.50% | 96.26% |
| com.kltn.bookstore_be.payment.presentation | 1 | 5 | 8 | 62.50% | 50.00% | 100.00% | 52.50% |
| com.kltn.bookstore_be.review.application | 1 | 68 | 68 | 100.00% | 90.00% | 80.00% | 96.13% |
| com.kltn.bookstore_be.review.domain | 2 | 2 | 6 | 33.33% | 0.00% | 50.00% | 60.00% |
| com.kltn.bookstore_be.review.presentation | 1 | 31 | 31 | 100.00% | 100.00% | 100.00% | 100.00% |

## 4. File báo cáo

- Markdown: `backend-coverage-20261230_000442.md`
- Package CSV: `backend-coverage-packages-20261230_000442.csv`
- JaCoCo HTML: `D:\AnhHuy\Code\Project\BookStore\bookstore_be\target\site\jacoco\index.html`

---
*Generated automatically by jacoco-by-package.ps1 (port tu 11_jacoco_by_package.sh)*

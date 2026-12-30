# Backend Unit Testing Report

## 1. Thông tin lần chạy

| Thông tin | Giá trị |
|---|---|
| Thời điểm | 2026-12-30 09:58:06 +0700 |
| Chế độ | Chạy Maven mới (clean test) |
| Git branch | `TranAnhHuy` |
| Git commit | `0e765120d96b9011c56e88f43f4a5dabac4e5b11` |
| Java | `java version "21.0.9" 2025-10-21 LTS` |
| Maven exit code | `0` |
| Surefire reports | `D:/AnhHuy/Code/Project/BookStore/bookstore_be/target/surefire-reports` |
| Maven log | `D:/AnhHuy/Code/Project/BookStore/report/backend-unit-testing/logs/maven-test.log` |

## 2. Phạm vi kiểm thử

Lệnh Maven tương đương:

```bash
bash ./mvnw -B clean test \
  '-Dtest=!BookstoreBeApplicationTests,!PerformanceSlaBenchmarkTest' \
  -DfailIfNoTests=true
```

Hai lớp bị loại khỏi Unit Test run:

- `BookstoreBeApplicationTests`: Spring Application Context (`@SpringBootTest`).
- `PerformanceSlaBenchmarkTest`: SLA benchmark.

Phạm vi này đồng bộ với bước Backend Unit Tests trong `.github/workflows/ci-quality.yml`.

## 3. Kết quả tổng hợp

| Chỉ số | Kết quả |
|---|---:|
| Test suites | 36 |
| Tổng số test | 263 |
| Passed | 263 |
| Failures | 0 |
| Errors | 0 |
| Skipped | 0 |
| Pass rate | 100.00% |
| Tổng thời gian theo Surefire | 9.868s |
| Trạng thái | **PASSED** |

> Pass rate được tính bằng Passed / tổng số test. Test skipped không được tính là passed.

## 4. Chi tiết theo test suite

| # | Test suite | Tests | Passed | Failures | Errors | Skipped | Time (s) |
|---:|---|---:|---:|---:|---:|---:|---:|
| 1 | `com.kltn.bookstore_be.audit.application.AuditLogServiceTest` | 2 | 2 | 0 | 0 | 0 | 1.351 |
| 2 | `com.kltn.bookstore_be.catalog.application.ProductServiceTest` | 32 | 32 | 0 | 0 | 0 | 0.848 |
| 3 | `com.kltn.bookstore_be.catalog.application.PublisherServiceTest` | 4 | 4 | 0 | 0 | 0 | 0.037 |
| 4 | `com.kltn.bookstore_be.catalog.infrastructure.DataSeederTest` | 9 | 9 | 0 | 0 | 0 | 0.641 |
| 5 | `com.kltn.bookstore_be.catalog.presentation.ProductControllerApprovalTest` | 1 | 1 | 0 | 0 | 0 | 3.913 |
| 6 | `com.kltn.bookstore_be.catalog.presentation.PublisherCategoryControllerTest` | 4 | 4 | 0 | 0 | 0 | 0.020 |
| 7 | `com.kltn.bookstore_be.common.CloudinaryConfigTest` | 2 | 2 | 0 | 0 | 0 | 0.025 |
| 8 | `com.kltn.bookstore_be.common.CloudinaryServiceTest` | 1 | 1 | 0 | 0 | 0 | 0.092 |
| 9 | `com.kltn.bookstore_be.common.CommonControllersTest` | 5 | 5 | 0 | 0 | 0 | 0.073 |
| 10 | `com.kltn.bookstore_be.common.GlobalExceptionHandlerTest` | 1 | 1 | 0 | 0 | 0 | 0.006 |
| 11 | `com.kltn.bookstore_be.common.GlobalExceptionHandlerTest2` | 10 | 10 | 0 | 0 | 0 | 0.066 |
| 12 | `com.kltn.bookstore_be.common.MailServiceTest` | 6 | 6 | 0 | 0 | 0 | 0.174 |
| 13 | `com.kltn.bookstore_be.common.UploadControllerTest` | 7 | 7 | 0 | 0 | 0 | 0.048 |
| 14 | `com.kltn.bookstore_be.identity.application.OtpServiceTest` | 6 | 6 | 0 | 0 | 0 | 0.102 |
| 15 | `com.kltn.bookstore_be.identity.application.UserServiceTest` | 20 | 20 | 0 | 0 | 0 | 0.327 |
| 16 | `com.kltn.bookstore_be.identity.infrastructure.JwtTokenProviderTest` | 2 | 2 | 0 | 0 | 0 | 0.298 |
| 17 | `com.kltn.bookstore_be.identity.infrastructure.SecurityConfigUploadAuthTest` | 2 | 2 | 0 | 0 | 0 | 0.794 |
| 18 | `com.kltn.bookstore_be.identity.presentation.AdminUserControllerTest` | 4 | 4 | 0 | 0 | 0 | 0.016 |
| 19 | `com.kltn.bookstore_be.identity.presentation.AuthControllerTest` | 6 | 6 | 0 | 0 | 0 | 0.118 |
| 20 | `com.kltn.bookstore_be.identity.presentation.UserControllerTest` | 9 | 9 | 0 | 0 | 0 | 0.026 |
| 21 | `com.kltn.bookstore_be.notification.application.NotificationServiceTest` | 8 | 8 | 0 | 0 | 0 | 0.039 |
| 22 | `com.kltn.bookstore_be.ordering.application.CartServiceTest` | 14 | 14 | 0 | 0 | 0 | 0.106 |
| 23 | `com.kltn.bookstore_be.ordering.application.CouponServiceTest` | 5 | 5 | 0 | 0 | 0 | 0.029 |
| 24 | `com.kltn.bookstore_be.ordering.application.OrderServiceTest` | 31 | 31 | 0 | 0 | 0 | 0.328 |
| 25 | `com.kltn.bookstore_be.ordering.application.PromotionServiceBranchesTest` | 6 | 6 | 0 | 0 | 0 | 0.036 |
| 26 | `com.kltn.bookstore_be.ordering.application.PromotionServiceTest` | 4 | 4 | 0 | 0 | 0 | 0.012 |
| 27 | `com.kltn.bookstore_be.ordering.presentation.AdminPromotionControllerTest` | 5 | 5 | 0 | 0 | 0 | 0.046 |
| 28 | `com.kltn.bookstore_be.ordering.presentation.CartControllerTest` | 5 | 5 | 0 | 0 | 0 | 0.018 |
| 29 | `com.kltn.bookstore_be.ordering.presentation.CouponControllerTest` | 4 | 4 | 0 | 0 | 0 | 0.051 |
| 30 | `com.kltn.bookstore_be.ordering.presentation.OrderControllerTest` | 10 | 10 | 0 | 0 | 0 | 0.067 |
| 31 | `com.kltn.bookstore_be.ordering.presentation.PromotionControllerTest` | 1 | 1 | 0 | 0 | 0 | 0.002 |
| 32 | `com.kltn.bookstore_be.ordering.presentation.ShipperControllerTest` | 6 | 6 | 0 | 0 | 0 | 0.010 |
| 33 | `com.kltn.bookstore_be.payment.application.PaymentServiceTest` | 7 | 7 | 0 | 0 | 0 | 0.035 |
| 34 | `com.kltn.bookstore_be.payment.infrastructure.VNPayUtilTest` | 7 | 7 | 0 | 0 | 0 | 0.008 |
| 35 | `com.kltn.bookstore_be.review.application.ReviewServiceTest` | 12 | 12 | 0 | 0 | 0 | 0.049 |
| 36 | `com.kltn.bookstore_be.review.presentation.ReviewControllerTest` | 5 | 5 | 0 | 0 | 0 | 0.057 |

## 5. Lỗi đọc báo cáo

Không có lỗi parse XML.

## 6. Ghi chú

- Đây là báo cáo Unit Testing, không phải báo cáo JaCoCo Code Coverage.
- Script chạy `clean test` để xóa Surefire XML cũ trước khi thực thi, tránh cộng nhầm kết quả của lần chạy trước.
- Chế độ `SKIP_TESTS=1` chỉ đọc XML hiện có; kết quả có thể không phản ánh source code hiện tại.
- Lần chạy mặc định loại trừ hai lớp Spring Context và SLA.
- Nếu Maven thất bại, xem log đầy đủ trong `logs/maven-test.log`.

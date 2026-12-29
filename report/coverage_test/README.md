# Báo cáo chạy kiểm thử backend (coverage_test)

## 4.3 Kết quả kiểm thử, 34 bộ (suite)

Thực hiện lại toàn bộ kiểm thử backend trên mã nguồn hiện tại (HEAD) với MySQL local `bookstore_test`, đối chiếu với yêu cầu đã ghi trong bảng 4.3.

| Thông tin                    | Giá trị                                                                                                 |
| ---------------------------- | ------------------------------------------------------------------------------------------------------- |
| Ngày chạy                    | 2026-12-29                                                                                              |
| Thời gian bắt đầu – kết thúc | 21:03:19 – 21:04:43 (+07:00)                                                                            |
| Thời gian chạy (Maven)       | 01:22 min                                                                                               |
| Git commit (HEAD)            | `5c6ad75ac205ae35ee562d1ce6d3b47b96f8de24` (`feat: update test coverage BE`, 2026-12-22 17:43:38 +0700) |
| Lệnh chạy                    | `.\mvnw.cmd clean test` trong `bookstore_be`                                                            |
| Môi trường                   | Apache Maven 3.9.16, Java 21.0.9, MySQL 8.0.45 (local)                                                  |
| Cơ sở dữ liệu                | `jdbc:mysql://localhost:3306/bookstore_test` (`useSSL=false`)                                           |
| Profile kích hoạt            | `test` (`application-test.properties`, override bằng biến môi trường)                                   |

### Kết quả tổng hợp

| Chỉ số              | Giá trị |
| ------------------- | ------: |
| Bộ kiểm thử (suite) |      34 |
| Tổng số test        |     322 |
| Passed              |     322 |
| Failures            |       0 |
| Errors              |       0 |
| Skipped             |       0 |
| BUILD               | SUCCESS |

Kết luận: **322/322 kiểm thử pass trên 34 bộ test, 0 lỗi, 0 bỏ qua** — khớp với số liệu yêu cầu ở cột 4.3 (322/322, 34 bộ). Các bộ đều chạy được 100% với MySQL local `bookstore_test` (không còn tình trạng 80 lỗi thiếu MySQL).

### Chi tiết từng bộ kiểm thử

| #   | Test suite                                                                   | Tests | Failures | Errors | Skipped | Time (s) |
| --- | ---------------------------------------------------------------------------- | ----: | -------: | -----: | ------: | -------: |
| 1   | `com.kltn.bookstore_be.audit.application.AuditLogServiceTest`                |     2 |        0 |      0 |       0 |    3.469 |
| 2   | `com.kltn.bookstore_be.BookstoreBeApplicationTests`                          |     1 |        0 |      0 |       0 |   29.491 |
| 3   | `com.kltn.bookstore_be.catalog.application.ProductServiceTest`               |    32 |        0 |      0 |       0 |    1.918 |
| 4   | `com.kltn.bookstore_be.catalog.application.PublisherServiceTest`             |     4 |        0 |      0 |       0 |    0.048 |
| 5   | `com.kltn.bookstore_be.catalog.infrastructure.DataSeederTest`                |     9 |        0 |      0 |       0 |    1.301 |
| 6   | `com.kltn.bookstore_be.catalog.presentation.ProductControllerApprovalTest`   |     1 |        0 |      0 |       0 |    5.222 |
| 7   | `com.kltn.bookstore_be.catalog.presentation.PublisherCategoryControllerTest` |     4 |        0 |      0 |       0 |    0.061 |
| 8   | `com.kltn.bookstore_be.common.CloudinaryConfigTest`                          |     2 |        0 |      0 |       0 |    0.080 |
| 9   | `com.kltn.bookstore_be.common.CommonControllersTest`                         |     5 |        0 |      0 |       0 |    0.226 |
| 10  | `com.kltn.bookstore_be.common.GlobalExceptionHandlerTest`                    |     1 |        0 |      0 |       0 |    0.007 |
| 11  | `com.kltn.bookstore_be.common.MailServiceTest`                               |     6 |        0 |      0 |       0 |    0.713 |
| 12  | `com.kltn.bookstore_be.identity.application.OtpServiceTest`                  |     6 |        0 |      0 |       0 |    0.446 |
| 13  | `com.kltn.bookstore_be.identity.application.UserServiceTest`                 |    20 |        0 |      0 |       0 |    1.326 |
| 14  | `com.kltn.bookstore_be.identity.infrastructure.JwtTokenProviderTest`         |     2 |        0 |      0 |       0 |    0.683 |
| 15  | `com.kltn.bookstore_be.identity.presentation.AdminUserControllerTest`        |     4 |        0 |      0 |       0 |    0.031 |
| 16  | `com.kltn.bookstore_be.identity.presentation.AuthControllerTest`             |     6 |        0 |      0 |       0 |    0.393 |
| 17  | `com.kltn.bookstore_be.identity.presentation.UserControllerTest`             |     9 |        0 |      0 |       0 |    0.048 |
| 18  | `com.kltn.bookstore_be.notification.application.NotificationServiceTest`     |     7 |        0 |      0 |       0 |    0.109 |
| 19  | `com.kltn.bookstore_be.ordering.application.CartServiceTest`                 |    14 |        0 |      0 |       0 |    0.348 |
| 20  | `com.kltn.bookstore_be.ordering.application.CouponServiceTest`               |     5 |        0 |      0 |       0 |    0.078 |
| 21  | `com.kltn.bookstore_be.ordering.application.OrderServiceTest`                |    31 |        0 |      0 |       0 |    1.134 |
| 22  | `com.kltn.bookstore_be.ordering.application.PromotionServiceBranchesTest`    |     6 |        0 |      0 |       0 |    0.071 |
| 23  | `com.kltn.bookstore_be.ordering.application.PromotionServiceTest`            |     4 |        0 |      0 |       0 |    0.069 |
| 24  | `com.kltn.bookstore_be.ordering.presentation.AdminPromotionControllerTest`   |     5 |        0 |      0 |       0 |    0.193 |
| 25  | `com.kltn.bookstore_be.ordering.presentation.CartControllerTest`             |     5 |        0 |      0 |       0 |    0.054 |
| 26  | `com.kltn.bookstore_be.ordering.presentation.CouponControllerTest`           |     4 |        0 |      0 |       0 |    0.189 |
| 27  | `com.kltn.bookstore_be.ordering.presentation.OrderControllerTest`            |    10 |        0 |      0 |       0 |    0.312 |
| 28  | `com.kltn.bookstore_be.ordering.presentation.PromotionControllerTest`        |     1 |        0 |      0 |       0 |    0.009 |
| 29  | `com.kltn.bookstore_be.ordering.presentation.ShipperControllerTest`          |     6 |        0 |      0 |       0 |    0.042 |
| 30  | `com.kltn.bookstore_be.payment.application.PaymentServiceTest`               |     7 |        0 |      0 |       0 |    0.090 |
| 31  | `com.kltn.bookstore_be.payment.infrastructure.VNPayUtilTest`                 |     7 |        0 |      0 |       0 |    0.041 |
| 32  | `com.kltn.bookstore_be.PerformanceSlaBenchmarkTest`                          |    79 |        0 |      0 |       0 |    5.782 |
| 33  | `com.kltn.bookstore_be.review.application.ReviewServiceTest`                 |    12 |        0 |      0 |       0 |    0.140 |
| 34  | `com.kltn.bookstore_be.review.presentation.ReviewControllerTest`             |     5 |        0 |      0 |       0 |    0.160 |

Chi tiết bảng trên lấy từ 34 tệp `TEST-*.xml` của Surefire (bản sao trong `results/surefire-reports/` và `results/test-summary.csv`).

### Nhóm test theo thành phần

| Nhóm                                          | Số test |
| --------------------------------------------- | ------: |
| Unit/application (Mockito, JUnit 5)           |     150 |
| Controller / API slice (presentation)         |      60 |
| Infrastructure / common / data seeder         |      32 |
| SLA benchmark (`PerformanceSlaBenchmarkTest`) |      79 |
| Context test (`BookstoreBeApplicationTests`)  |       1 |
| **Tổng**                                      | **322** |

> Ghi chú: 79 test SLA + 1 context test + 242 test còn lại (unit/controller/infrastructure…) = 322.

## Đối chiếu SHA `6dfb5a5`

Yêu cầu gốc có câu: "6dfb5a5 có 231 @Test, 16 lớp — `git grep -hwE '@Test|@ParameterizedTest' 6dfb5a5 -- '*.java' | wc -l`". Kết quả đối chiếu trên repository hiện tại:

| Thông tin            | Giá trị                                                                                                                 |
| -------------------- | ----------------------------------------------------------------------------------------------------------------------- |
| Commit được kiểm tra | `6dfb5a5642197872b3c5a704c57e81a0a61dd9c3` — "Merge pull request #219 from 0402anhhuy/main" (2026-12-12 23:01:20 +0700) |
| Lệnh tương đương     | `git grep -hwE '@Test\|@ParameterizedTest' 6dfb5a5 -- '*.java' \| wc -l`                                                |
| Kết quả lệnh         | **230 dòng** (`@Test` 230, `@ParameterizedTest` 0)                                                                      |
| Số lớp/file test     | 16 lớp, tất cả trong `bookstore_be/src/test/java`                                                                       |
| Số test class        | 16 test class (1 context + 1 SLA + 14 unit/controller)                                                                  |

Kết luận: số liệu yêu cầu ghi "231 @Test" nhưng khi chạy lại lệnh trên commit `6dfb5a5` của repo này cho kết quả **230** (không có `@ParameterizedTest`). Chênh lệch 1 annotation có thể do phiên bản/lịch sử commit mà báo cáo gốc tham chiếu; số liệu chuẩn nên dùng là kết quả chạy thực tế ở trên (322 test trên 34 bộ tại HEAD `5c6ad75`).

## SLA benchmark (79 tính năng CN1–CN79)

| Chỉ số                        |             Giá trị |
| ----------------------------- | ------------------: |
| Số tính năng                  |                  79 |
| Đạt SLA (<= 3.000 ms)         |        79/79 (100%) |
| Thời gian phản hồi trung bình |            54,90 ms |
| Nhanh nhất                    |                4 ms |
| Lâu nhất                      |              714 ms |
| Thời điểm đo                  | 2026-12-29 21:04:40 |

Dữ liệu: `bookstore_be/docs/benchmark_sla_data.csv` (bản sao: `results/sla/benchmark_sla_data.csv`).

## Lưu ý về thay đổi số liệu cũ

Báo cáo cũ trong `docs/BANG_6_3_KET_QUA_KIEM_THU.md` ghi các số liệu SLA cũ (trung bình 527,65 ms, lâu nhất 2.378 ms - chạy 22/12/2026). Lần chạy 2026-12-29 trên MySQL local `bookstore_test` cho kết quả nhanh hơn (trung bình 54,90 ms, lâu nhất 714 ms). Nếu nộp báo cáo cần cập nhật lại số liệu SLA và ngày chạy cho thống nhất.

## Tệp trong thư mục này

```
report/coverage_test/
├── README.md                            (file này)
├── config/
│   ├── application-test.properties              (bản gốc repo đã lọc mật khẩu + chuyển DB sang MySQL local)
│   └── application-test.local-mysql.properties  (cấu hình MySQL local bookstore_test)
├── scripts/
│   └── run-mvn-clean-test.cmd                   (script chạy lại với MySQL local)
├── logs/
│   └── mvn-clean-test.log               (log đầy đủ Maven clean test, 322/322)
└── results/
    ├── test-summary.csv                 (tổng hợp 34 bộ từ Surefire XML)
    ├── surefire-reports/TEST-*.xml      (34 tệp Surefire XML)
    └── sla/
        ├── benchmark_sla_data.csv
        └── BENCHMARK_SLA_REPORT.md
```

## Cách chạy lại

1. Đảm bảo MySQL 8.0 đang chạy với database `bookstore_test` (đã có dữ liệu seed: user/manager/admin, sản phẩm…).
2. Nếu mật khẩu root khác mặc định, set biến môi trường:

```powershell
$env:TEST_DB_URL      = 'jdbc:mysql://localhost:3306/bookstore_test?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true'
$env:TEST_DB_USERNAME = 'root'
$env:TEST_DB_PASSWORD = '<mat khau MySQL cua ban>'
$env:TEST_DB_DRIVER   = 'com.mysql.cj.jdbc.Driver'
```

3. Chạy:

```powershell
cd bookstore_be
.\mvnw.cmd clean test
```

Hoặc trên CMD: `report\coverage_test\scripts\run-mvn-clean-test.cmd`.

Lưu ý bảo mật: không commit mật khẩu thật vào script/config khi đẩy lên git; dùng biến môi trường hoặc thay bằng placeholder trước khi push. Các tệp trong `config/` và `scripts/` đã được lọc bỏ mật khẩu thật.

---

_Tổng hợp tự động từ Surefire XML ngày 2026-12-29._

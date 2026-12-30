# SpotBugs Static Analysis Report

## 1. Thông tin lần chạy

| Thông tin | Giá trị |
|---|---|
| Thời gian chạy script | 2026-12-30 11:36:02 +07:00 |
| Thời gian phân tích (XML analysisTimestamp) | 2026-12-30 04:36:12 +00:00 |
| Git branch | TranAnhHuy |
| Git commit | 0e765120d96b9011c56e88f43f4a5dabac4e5b11 |
| Backend | bookstore_be |
| Lệnh phân tích | mvnw.cmd -B com.github.spotbugs:spotbugs-maven-plugin:4.8.6.6:spotbugs |
| Plugin / engine | SpotBugs Maven Plugin **4.8.6.6** (engine SpotBugs 4.8.6) |
| Java | java version "21.0.9" 2025-10-21 LTS |
| SpotBugs XML | target/spotbugsXml.xml |
| SpotBugs HTML | target/spotbugs.html |
| Chế độ | Chạy Maven spotbugs mới |
| Log Maven | `report/spotbugs/logs/spotbugs.log` |

## 2. Tổng hợp kết quả

| Chỉ số | Giá trị |
|---|---:|
| Tổng BugInstance | **165** |
| Priority 1 (High) | **0** |
| Priority 2 (Normal) | **165** |
| Priority 3 (Low) | **0** |
| Blocking = non-MALICIOUS_CODE OR Priority 1 (giống CI) | **0** |
| Số class có phát hiện | 60 |
| Số package có phát hiện | 19 |

**Kết luận:** Đạt ngưỡng CI — **0 phát hiện blocking**, 165 phát hiện toàn bộ nằm trong nhóm MALICIOUS_CODE / Priority 2 (cảnh báo EI_EXPOSE_REP + EI_EXPOSE_REP2).

> Quy tắc CI (.github/workflows/ci-quality.yml, bước "Verify zero non-EI SpotBugs findings"): blocking = category != MALICIOUS_CODE OR priority == 1. bookstore_be/spotbugs-exclude.xml hiện loại EI_EXPOSE_REP, EI_EXPOSE_REP2 khỏi mục tiêu spotbugs:check.

## 3. Phân bố theo loại phát hiện

| # | Bug type | Category | Priority | Count |
|---:|---|---|---|---:|
| 1 | `EI_EXPOSE_REP2` | MALICIOUS_CODE | P2 | 131 |
| 2 | `EI_EXPOSE_REP` | MALICIOUS_CODE | P2 | 34 |

- Tổng theo category: `MALICIOUS_CODE` = 165
- Ghi chú: EI_EXPOSE_REP là cảnh báo lộ tham chiếu field khi trả ra ngoài (trả về trực tiếp object/collection mutable); EI_EXPOSE_REP2 là gán tham chiếu object từ ngoài vào field. Cả hai đều thuộc nhóm MALICIOUS_CODE nhưng Priority 2 nên CI không chặn.

## 4. Phân bố theo package

| # | Package | Classes | EI_EXPOSE_REP | EI_EXPOSE_REP2 | Total |
|---:|---|---:|---:|---:|---:|
| 1 | `com.kltn.bookstore_be.ordering.domain` | 14 | 13 | 39 | 52 |
| 2 | `com.kltn.bookstore_be.catalog.domain` | 8 | 9 | 27 | 36 |
| 3 | `com.kltn.bookstore_be.ordering.application` | 8 | 5 | 15 | 20 |
| 4 | `com.kltn.bookstore_be.review.domain` | 2 | 3 | 9 | 12 |
| 5 | `com.kltn.bookstore_be.ordering.presentation` | 6 | 0 | 8 | 8 |
| 6 | `com.kltn.bookstore_be.identity.application` | 2 | 0 | 5 | 5 |
| 7 | `com.kltn.bookstore_be.audit.domain` | 2 | 1 | 3 | 4 |
| 8 | `com.kltn.bookstore_be.catalog.presentation` | 2 | 0 | 4 | 4 |
| 9 | `com.kltn.bookstore_be.identity.domain` | 2 | 1 | 3 | 4 |
| 10 | `com.kltn.bookstore_be.notification.domain` | 2 | 1 | 3 | 4 |
| 11 | `com.kltn.bookstore_be.payment.domain` | 2 | 1 | 3 | 4 |
| 12 | `com.kltn.bookstore_be.identity.presentation` | 3 | 0 | 3 | 3 |
| 13 | `com.kltn.bookstore_be.payment.application` | 1 | 0 | 2 | 2 |
| 14 | `com.kltn.bookstore_be.review.presentation` | 1 | 0 | 2 | 2 |
| 15 | `com.kltn.bookstore_be.audit.application` | 1 | 0 | 1 | 1 |
| 16 | `com.kltn.bookstore_be.catalog.infrastructure` | 1 | 0 | 1 | 1 |
| 17 | `com.kltn.bookstore_be.common` | 1 | 0 | 1 | 1 |
| 18 | `com.kltn.bookstore_be.identity.infrastructure` | 1 | 0 | 1 | 1 |
| 19 | `com.kltn.bookstore_be.notification.application` | 1 | 0 | 1 | 1 |

## 5. Chi tiết theo class

| # | Class | EI_EXPOSE_REP | EI_EXPOSE_REP2 | Total |
|---:|---|---:|---:|---:|
| 1 | `com.kltn.bookstore_be.ordering.domain.Order` | 4 | 8 | 12 |
| 2 | `com.kltn.bookstore_be.catalog.domain.Product` | 3 | 6 | 9 |
| 3 | `com.kltn.bookstore_be.review.domain.ProductReview` | 3 | 6 | 9 |
| 4 | `com.kltn.bookstore_be.catalog.domain.Category` | 2 | 4 | 6 |
| 5 | `com.kltn.bookstore_be.catalog.domain.FavoriteProduct` | 2 | 4 | 6 |
| 6 | `com.kltn.bookstore_be.catalog.domain.StockMovement` | 2 | 4 | 6 |
| 7 | `com.kltn.bookstore_be.ordering.application.PromotionReportResponse` | 2 | 4 | 6 |
| 8 | `com.kltn.bookstore_be.ordering.domain.CartItem` | 2 | 4 | 6 |
| 9 | `com.kltn.bookstore_be.ordering.domain.OrderItem` | 2 | 4 | 6 |
| 10 | `com.kltn.bookstore_be.ordering.domain.ReturnRequest` | 2 | 4 | 6 |
| 11 | `com.kltn.bookstore_be.identity.application.UserService` | 0 | 4 | 4 |
| 12 | `com.kltn.bookstore_be.ordering.application.CheckoutRequest` | 2 | 2 | 4 |
| 13 | `com.kltn.bookstore_be.ordering.domain.Order$OrderBuilder` | 0 | 4 | 4 |
| 14 | `com.kltn.bookstore_be.audit.domain.AuditLog` | 1 | 2 | 3 |
| 15 | `com.kltn.bookstore_be.catalog.domain.Product$ProductBuilder` | 0 | 3 | 3 |
| 16 | `com.kltn.bookstore_be.catalog.presentation.ProductController` | 0 | 3 | 3 |
| 17 | `com.kltn.bookstore_be.identity.domain.OtpToken` | 1 | 2 | 3 |
| 18 | `com.kltn.bookstore_be.notification.domain.Notification` | 1 | 2 | 3 |
| 19 | `com.kltn.bookstore_be.ordering.domain.Cart` | 1 | 2 | 3 |
| 20 | `com.kltn.bookstore_be.ordering.domain.Coupon` | 1 | 2 | 3 |
| 21 | `com.kltn.bookstore_be.ordering.domain.Promotion` | 1 | 2 | 3 |
| 22 | `com.kltn.bookstore_be.payment.domain.Payment` | 1 | 2 | 3 |
| 23 | `com.kltn.bookstore_be.review.domain.ProductReview$ProductReviewBuilder` | 0 | 3 | 3 |
| 24 | `com.kltn.bookstore_be.catalog.domain.Category$CategoryBuilder` | 0 | 2 | 2 |
| 25 | `com.kltn.bookstore_be.catalog.domain.FavoriteProduct$FavoriteProductBuilder` | 0 | 2 | 2 |
| 26 | `com.kltn.bookstore_be.catalog.domain.StockMovement$StockMovementBuilder` | 0 | 2 | 2 |
| 27 | `com.kltn.bookstore_be.ordering.application.AdminCreatePromotionRequest` | 1 | 1 | 2 |
| 28 | `com.kltn.bookstore_be.ordering.application.CartService` | 0 | 2 | 2 |
| 29 | `com.kltn.bookstore_be.ordering.application.OrderService` | 0 | 2 | 2 |
| 30 | `com.kltn.bookstore_be.ordering.application.PromotionReportResponse$PromotionReportResponseBuilder` | 0 | 2 | 2 |
| 31 | `com.kltn.bookstore_be.ordering.domain.CartItem$CartItemBuilder` | 0 | 2 | 2 |
| 32 | `com.kltn.bookstore_be.ordering.domain.OrderItem$OrderItemBuilder` | 0 | 2 | 2 |
| 33 | `com.kltn.bookstore_be.ordering.domain.ReturnRequest$ReturnRequestBuilder` | 0 | 2 | 2 |
| 34 | `com.kltn.bookstore_be.ordering.presentation.CartController` | 0 | 2 | 2 |
| 35 | `com.kltn.bookstore_be.ordering.presentation.CouponController` | 0 | 2 | 2 |
| 36 | `com.kltn.bookstore_be.payment.application.PaymentService` | 0 | 2 | 2 |
| 37 | `com.kltn.bookstore_be.review.presentation.ReviewController` | 0 | 2 | 2 |
| 38 | `com.kltn.bookstore_be.audit.application.AuditLogService` | 0 | 1 | 1 |
| 39 | `com.kltn.bookstore_be.audit.domain.AuditLog$AuditLogBuilder` | 0 | 1 | 1 |
| 40 | `com.kltn.bookstore_be.catalog.infrastructure.DataSeeder` | 0 | 1 | 1 |
| 41 | `com.kltn.bookstore_be.catalog.presentation.CategoryController` | 0 | 1 | 1 |
| 42 | `com.kltn.bookstore_be.common.CloudinaryService` | 0 | 1 | 1 |
| 43 | `com.kltn.bookstore_be.identity.application.OtpService` | 0 | 1 | 1 |
| 44 | `com.kltn.bookstore_be.identity.domain.OtpToken$OtpTokenBuilder` | 0 | 1 | 1 |
| 45 | `com.kltn.bookstore_be.identity.infrastructure.SecurityConfig` | 0 | 1 | 1 |
| 46 | `com.kltn.bookstore_be.identity.presentation.AdminUserController` | 0 | 1 | 1 |
| 47 | `com.kltn.bookstore_be.identity.presentation.AuthController` | 0 | 1 | 1 |
| 48 | `com.kltn.bookstore_be.identity.presentation.UserController` | 0 | 1 | 1 |
| 49 | `com.kltn.bookstore_be.notification.application.NotificationService` | 0 | 1 | 1 |
| 50 | `com.kltn.bookstore_be.notification.domain.Notification$NotificationBuilder` | 0 | 1 | 1 |
| 51 | `com.kltn.bookstore_be.ordering.application.CouponService` | 0 | 1 | 1 |
| 52 | `com.kltn.bookstore_be.ordering.application.PromotionService` | 0 | 1 | 1 |
| 53 | `com.kltn.bookstore_be.ordering.domain.Cart$CartBuilder` | 0 | 1 | 1 |
| 54 | `com.kltn.bookstore_be.ordering.domain.Coupon$CouponBuilder` | 0 | 1 | 1 |
| 55 | `com.kltn.bookstore_be.ordering.domain.Promotion$PromotionBuilder` | 0 | 1 | 1 |
| 56 | `com.kltn.bookstore_be.ordering.presentation.AdminPromotionController` | 0 | 1 | 1 |
| 57 | `com.kltn.bookstore_be.ordering.presentation.OrderController` | 0 | 1 | 1 |
| 58 | `com.kltn.bookstore_be.ordering.presentation.PromotionController` | 0 | 1 | 1 |
| 59 | `com.kltn.bookstore_be.ordering.presentation.ShipperController` | 0 | 1 | 1 |
| 60 | `com.kltn.bookstore_be.payment.domain.Payment$PaymentBuilder` | 0 | 1 | 1 |

## 6. Danh sách phát hiện blocking (non-EI / Priority 1)



## 7. Tệp kết quả

| Tệp | Mô tả |
|---|---|
| `report/spotbugs/results/spotbugs-report.md` | Báo cáo Markdown này |
| `report/spotbugs/results/spotbugs-report.csv` | Toàn bộ BugInstance (Class, Type, Category, Priority, Package) |
| `report/spotbugs/logs/spotbugs.log` | Log Maven SpotBugs |
| `bookstore_be/target/spotbugsXml.xml` | SpotBugs XML gốc (do plugin sinh) |
| `bookstore_be/target/spotbugs.html` | SpotBugs HTML do plugin sinh (nếu có) |

## 8. Cách chạy lại

`powershell
# Chạy SpotBugs qua Maven rồi sinh lại báo cáo (không cần MySQL)
.\report\spotbugs\scripts\run-spotbugs.ps1

# Chỉ đọc bookstore_be\target\spotbugsXml.xml có sẵn
.\report\spotbugs\scripts\run-spotbugs.ps1 -SkipRun 1
`

Hoặc trên CMD: `report\spotbugs\scripts\run-spotbugs.cmd` (thêm `skip` để chỉ đọc XML).

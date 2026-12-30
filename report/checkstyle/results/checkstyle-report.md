# Checkstyle Report (Google Checks 9.3)

## 1. Thông tin lần chạy

| Thông tin | Giá trị |
|---|---|
| Thời gian chạy | 2026-12-30 14:39:27 +07:00 |
| Repo | D:\AnhHuy\Code\Project\BookStore |
| Branch | TranAnhHuy |
| HEAD commit | `0e765120d96b9011c56e88f43f4a5dabac4e5b11` (0e76512 2026-12-30 02:19:38 +0700 Merge pull request #239 from 0402anhhuy/main) |
| Cấu hình | `report/checkstyle/config/google_checks.xml` (Google Checks 9.3) |
| Maven plugin | `org.apache.maven.plugins:maven-checkstyle-plugin:3.6.0:check` |
| Phạm vi | `bookstore_be/src/main/java (chỉ main)` |
| XML gốc | `bookstore_be/target/checkstyle-result.xml` |

## 2. Tổng hợp kết quả

| Chỉ số | Giá trị |
|---|---:|
| **Tổng cảnh báo** | **5912** |
| Severity error | 0 |
| Severity warning | 5912 |
| Số file được kiểm tra | 103 |
| File có cảnh báo | 103 |
| File sạch (0 cảnh báo) | 0 |
| Cảnh báo ở `src/main/java` | 5912 (103 file) |
| Cảnh báo ở `src/test/java` | 0 (0 file) |

> So sánh: Word ghi **5.810 cảnh báo** (scan 15/12/2026). Lần chạy mới ngày 2026-12-30 có **5912 cảnh báo** (toàn bộ severity=warning, 0 error). Phạm vi chỉ `src/main/java` (theo tiêu chí KIEM_KE_CHAT_LUONG_MA_NGUON.md — lệnh mvnw check không bật includeTestSourceDirectory; đặt INCLUDE_TEST_SOURCE=1 trong config để quét cả test).

## 3. Phân bố theo loại check

| # | Check | Số cảnh báo | Tỷ lệ |
|---:|---|---:|---:|
| 1 | `IndentationCheck` | 4013 | 67.88% |
| 2 | `CustomImportOrderCheck` | 633 | 10.71% |
| 3 | `AvoidStarImportCheck` | 370 | 6.26% |
| 4 | `LineLengthCheck` | 341 | 5.77% |
| 5 | `MissingJavadocMethodCheck` | 175 | 2.96% |
| 6 | `MissingJavadocTypeCheck` | 124 | 2.10% |
| 7 | `PackageNameCheck` | 103 | 1.74% |
| 8 | `FileTabCharacterCheck` | 38 | 0.64% |
| 9 | `EmptyLineSeparatorCheck` | 35 | 0.59% |
| 10 | `OperatorWrapCheck` | 32 | 0.54% |
| 11 | `AbbreviationAsWordInNameCheck` | 11 | 0.19% |
| 12 | `NeedBracesCheck` | 10 | 0.17% |
| 13 | `LocalVariableNameCheck` | 10 | 0.17% |
| 14 | `VariableDeclarationUsageDistanceCheck` | 6 | 0.10% |
| 15 | `MemberNameCheck` | 5 | 0.08% |
| 16 | `RightCurlySame` | 3 | 0.05% |
| 17 | `AnnotationLocationMostCases` | 1 | 0.02% |
| 18 | `OverloadMethodsDeclarationOrderCheck` | 1 | 0.02% |
| 19 | `CommentsIndentationCheck` | 1 | 0.02% |

### Tên đầy đủ các check

- `com.puppycrawl.tools.checkstyle.checks.indentation.IndentationCheck` — 4013
- `com.puppycrawl.tools.checkstyle.checks.imports.CustomImportOrderCheck` — 633
- `com.puppycrawl.tools.checkstyle.checks.imports.AvoidStarImportCheck` — 370
- `com.puppycrawl.tools.checkstyle.checks.sizes.LineLengthCheck` — 341
- `com.puppycrawl.tools.checkstyle.checks.javadoc.MissingJavadocMethodCheck` — 175
- `com.puppycrawl.tools.checkstyle.checks.javadoc.MissingJavadocTypeCheck` — 124
- `com.puppycrawl.tools.checkstyle.checks.naming.PackageNameCheck` — 103
- `com.puppycrawl.tools.checkstyle.checks.whitespace.FileTabCharacterCheck` — 38
- `com.puppycrawl.tools.checkstyle.checks.whitespace.EmptyLineSeparatorCheck` — 35
- `com.puppycrawl.tools.checkstyle.checks.whitespace.OperatorWrapCheck` — 32
- `com.puppycrawl.tools.checkstyle.checks.naming.AbbreviationAsWordInNameCheck` — 11
- `com.puppycrawl.tools.checkstyle.checks.blocks.NeedBracesCheck` — 10
- `com.puppycrawl.tools.checkstyle.checks.naming.LocalVariableNameCheck` — 10
- `com.puppycrawl.tools.checkstyle.checks.coding.VariableDeclarationUsageDistanceCheck` — 6
- `com.puppycrawl.tools.checkstyle.checks.naming.MemberNameCheck` — 5
- `RightCurlySame` — 3
- `AnnotationLocationMostCases` — 1
- `com.puppycrawl.tools.checkstyle.checks.coding.OverloadMethodsDeclarationOrderCheck` — 1
- `com.puppycrawl.tools.checkstyle.checks.indentation.CommentsIndentationCheck` — 1

## 4. Phân bố theo file (top 30)

| # | File | Cảnh báo |
|---:|---|---:|
| 1 | `bookstore_be/src/main/java/com/kltn/bookstore_be/ordering/application/OrderService.java` | 802 |
| 2 | `bookstore_be/src/main/java/com/kltn/bookstore_be/catalog/application/ProductService.java` | 414 |
| 3 | `bookstore_be/src/main/java/com/kltn/bookstore_be/identity/application/UserService.java` | 265 |
| 4 | `bookstore_be/src/main/java/com/kltn/bookstore_be/ordering/application/PromotionService.java` | 233 |
| 5 | `bookstore_be/src/main/java/com/kltn/bookstore_be/catalog/infrastructure/DataSeeder.java` | 228 |
| 6 | `bookstore_be/src/main/java/com/kltn/bookstore_be/catalog/presentation/ProductController.java` | 221 |
| 7 | `bookstore_be/src/main/java/com/kltn/bookstore_be/ordering/presentation/OrderController.java` | 203 |
| 8 | `bookstore_be/src/main/java/com/kltn/bookstore_be/payment/application/PaymentService.java` | 157 |
| 9 | `bookstore_be/src/main/java/com/kltn/bookstore_be/review/application/ReviewService.java` | 140 |
| 10 | `bookstore_be/src/main/java/com/kltn/bookstore_be/catalog/application/PublisherService.java` | 139 |
| 11 | `bookstore_be/src/main/java/com/kltn/bookstore_be/payment/infrastructure/VNPayUtil.java` | 138 |
| 12 | `bookstore_be/src/main/java/com/kltn/bookstore_be/identity/presentation/AuthController.java` | 124 |
| 13 | `bookstore_be/src/main/java/com/kltn/bookstore_be/ordering/application/CartService.java` | 119 |
| 14 | `bookstore_be/src/main/java/com/kltn/bookstore_be/catalog/domain/Product.java` | 118 |
| 15 | `bookstore_be/src/main/java/com/kltn/bookstore_be/BookstoreBeApplication.java` | 114 |
| 16 | `bookstore_be/src/main/java/com/kltn/bookstore_be/ordering/presentation/ShipperController.java` | 113 |
| 17 | `bookstore_be/src/main/java/com/kltn/bookstore_be/common/UploadController.java` | 101 |
| 18 | `bookstore_be/src/main/java/com/kltn/bookstore_be/identity/presentation/UserController.java` | 99 |
| 19 | `bookstore_be/src/main/java/com/kltn/bookstore_be/ordering/application/CouponService.java` | 91 |
| 20 | `bookstore_be/src/main/java/com/kltn/bookstore_be/ordering/presentation/CartController.java` | 82 |
| 21 | `bookstore_be/src/main/java/com/kltn/bookstore_be/common/MailService.java` | 79 |
| 22 | `bookstore_be/src/main/java/com/kltn/bookstore_be/common/GlobalExceptionHandler.java` | 78 |
| 23 | `bookstore_be/src/main/java/com/kltn/bookstore_be/notification/application/NotificationService.java` | 76 |
| 24 | `bookstore_be/src/main/java/com/kltn/bookstore_be/ordering/presentation/CouponController.java` | 76 |
| 25 | `bookstore_be/src/main/java/com/kltn/bookstore_be/review/presentation/ReviewController.java` | 76 |
| 26 | `bookstore_be/src/main/java/com/kltn/bookstore_be/identity/infrastructure/JwtTokenProvider.java` | 74 |
| 27 | `bookstore_be/src/main/java/com/kltn/bookstore_be/identity/infrastructure/SecurityConfig.java` | 71 |
| 28 | `bookstore_be/src/main/java/com/kltn/bookstore_be/identity/application/OtpService.java` | 64 |
| 29 | `bookstore_be/src/main/java/com/kltn/bookstore_be/identity/infrastructure/JwtAuthenticationFilter.java` | 62 |
| 30 | `bookstore_be/src/main/java/com/kltn/bookstore_be/audit/application/AuditLogService.java` | 56 |

> Danh sách đầy đủ 103 file: xem `checkstyle-report.csv` (từng cảnh báo) hoặc chạy lại script.

## 5. Các cảnh báo phổ biến nhất (mẫu)

| Check | Số cảnh báo | Message mẫu |
|---|---:|---|
| `IndentationCheck` | 4013 | 'member def modifier' has incorrect indentation level 4, expected level should be 2. |
| `CustomImportOrderCheck` | 633 | Extra separation in import group before 'java.time.LocalDateTime' |
| `AvoidStarImportCheck` | 370 | Using the '.*' form of import should be avoided - com.kltn.bookstore_be.identity.domain.*. |
| `LineLengthCheck` | 341 | Line is longer than 100 characters (found 110). |
| `MissingJavadocMethodCheck` | 175 | Missing a Javadoc comment. |
| `MissingJavadocTypeCheck` | 124 | Missing a Javadoc comment. |
| `PackageNameCheck` | 103 | Package name 'com.kltn.bookstore_be.audit.application' must match pattern '^[a-z]+(\.[a-z][a-z0-9]*)*$'. |
| `FileTabCharacterCheck` | 38 | Line contains a tab character. |

## 6. Tệp kết quả

| Tệp | Mô tả |
|---|---|
| `report/checkstyle/results/checkstyle-report.md` | Báo cáo Markdown này |
| `report/checkstyle/results/checkstyle-report.csv` | Toàn bộ 5912 cảnh báo (File, Line, Column, Severity, Source, Message) |
| `report/checkstyle/results/checkstyle-report-by-check.csv` | Tổng hợp theo loại check |
| `report/checkstyle/logs/checkstyle.log` | Log Maven Checkstyle |
| `bookstore_be/target/checkstyle-result.xml` | XML gốc do plugin sinh |
| `report/checkstyle/config/google_checks.xml` | Cấu hình Google Checks 9.3 |

## 7. Cách chạy lại

```powershell
# Chạy Maven Checkstyle (Google Checks 9.3) rồi sinh lại báo cáo
.\report\checkstyle\scripts\run-checkstyle.ps1

# Chỉ đọc bookstore_be\target\checkstyle-result.xml có sẵn
.\report\checkstyle\scripts\run-checkstyle.ps1 -SkipRun 1
```

Hoặc trên CMD: `report\checkstyle\scripts\run-checkstyle.cmd` (thêm `skip` để chỉ đọc XML).

### Ghi chú

- Script **không cần MySQL/DB** — chỉ chạy Checkstyle trên mã nguồn Java.
- Cấu hình `google_checks.xml` là bản Google Checks 9.3 (khớp Checkstyle engine 9.3 mà Maven Checkstyle Plugin 3.6.0 dùng mặc định).
- Toàn bộ cảnh báo ở mức `warning` (0 `error`) — không làm fail build.

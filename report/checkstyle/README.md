# Báo cáo Checkstyle — Google Checks 9.3 (mục 55)

## 1. Thông tin lần chạy

| Thông tin         | Giá trị                                                                                                                         |
| ----------------- | ------------------------------------------------------------------------------------------------------------------------------- |
| Ngày chạy         | **2026-12-30** (14:38:36 +07:00)                                                                                                |
| Git branch / HEAD | `TranAnhHuy` / `0e765120d96b9011c56e88f43f4a5dabac4e5b11` (`0e76512`, 2026-12-30 02:19:38 +0700 — Merge pull request #239)      |
| Cấu hình          | `report/checkstyle/config/google_checks.xml` — **Google Checks 9.3**                                                            |
| Maven plugin      | `org.apache.maven.plugins:maven-checkstyle-plugin:3.6.0:check`                                                                  |
| Phạm vi           | `bookstore_be/src/main/java` (103 file; không gồm `src/test/java` — giống tiêu chí lệnh trong `KIEM_KE_CHAT_LUONG_MA_NGUON.md`) |
| XML gốc           | `bookstore_be/target/checkstyle-result.xml`                                                                                     |
| Môi trường        | Không cần MySQL/DB                                                                                                              |

## 2. Tổng hợp kết quả

| Chỉ số                 |  Giá trị |
| ---------------------- | -------: |
| **Tổng cảnh báo**      | **5912** |
| Severity error         |        0 |
| Severity warning       |     5912 |
| Số file được kiểm tra  |      103 |
| File có cảnh báo       |      103 |
| File sạch (0 cảnh báo) |        0 |

> So với số liệu cũ trong Word (**5.810 cảnh báo**, scan 15/12/2026): lần chạy mới ngày 2026-12-30 có **5.912 cảnh báo** (+102). Toàn bộ ở mức `warning` (0 `error`) → không làm fail build.
> Phạm vi là `src/main/java` (theo tiêu chí `KIEM_KE_CHAT_LUONG_MA_NGUON.md` — lệnh `mvnw check` không bật `includeTestSourceDirectory`). Nếu đặt `INCLUDE_TEST_SOURCE=1` trong `config/checkstyle.config` để quét thêm `src/test/java` thì tổng là **10.686 cảnh báo** (141 file).

## 3. Phân bố theo loại check

|   # | Check                                   | Số cảnh báo |    Tỷ lệ |
| --: | --------------------------------------- | ----------: | -------: |
|   1 | `IndentationCheck`                      |        4013 |   67.88% |
|   2 | `CustomImportOrderCheck`                |         633 |   10.71% |
|   3 | `AvoidStarImportCheck`                  |         370 |    6.26% |
|   4 | `LineLengthCheck`                       |         341 |    5.77% |
|   5 | `MissingJavadocMethodCheck`             |         175 |    2.96% |
|   6 | `MissingJavadocTypeCheck`               |         124 |    2.10% |
|   7 | `PackageNameCheck`                      |         103 |    1.74% |
|   8 | `FileTabCharacterCheck`                 |          38 |    0.64% |
|   9 | `EmptyLineSeparatorCheck`               |          35 |    0.59% |
|  10 | `OperatorWrapCheck`                     |          32 |    0.54% |
|  11 | `AbbreviationAsWordInNameCheck`         |          11 |    0.19% |
|  12 | `NeedBracesCheck`                       |          10 |    0.17% |
|  13 | `LocalVariableNameCheck`                |          10 |    0.17% |
|  14 | `VariableDeclarationUsageDistanceCheck` |           6 |    0.10% |
|  15 | `MemberNameCheck`                       |           5 |    0.08% |
|  16 | `RightCurlySame`                        |           3 |    0.05% |
|  17 | `AnnotationLocationMostCases`           |           1 |    0.02% |
|  18 | `OverloadMethodsDeclarationOrderCheck`  |           1 |    0.02% |
|  19 | `CommentsIndentationCheck`              |           1 |    0.02% |
|     | **Tổng**                                |    **5912** | **100%** |

### Nhận xét nhanh

- **IndentationCheck (4.013, 68%)** — code dùng indentation kiểu IDE (tab/4 space) trong khi Google Checks yêu cầu 2 space → chiếm gần 2/3 tổng số cảnh báo.
- **CustomImportOrderCheck (633) + AvoidStarImportCheck (370)** — thứ tự import/theo nhóm và `import ...*`.
- **LineLengthCheck (341)** — dòng > 100 ký tự.
- **MissingJavadocMethodCheck (175) + MissingJavadocTypeCheck (124)** — thiếu Javadoc.
- **PackageNameCheck (103)** — 1 cảnh báo/file: tên package `com.kltn.bookstore_be.*` chứa `_` (Google pattern `^[a-z]+(\.[a-z][a-z0-9]*)*$` không cho phép dấu gạch dưới).
- **FileTabCharacterCheck (38)** — có ký tự tab.

## 4. Top file nhiều cảnh báo nhất

|   # | File                                                                                           | Cảnh báo |
| --: | ---------------------------------------------------------------------------------------------- | -------: |
|   1 | `bookstore_be/src/main/java/com/kltn/bookstore_be/ordering/application/OrderService.java`      |      802 |
|   2 | `bookstore_be/src/main/java/com/kltn/bookstore_be/catalog/application/ProductService.java`     |      414 |
|   3 | `bookstore_be/src/main/java/com/kltn/bookstore_be/identity/application/UserService.java`       |      265 |
|   4 | `bookstore_be/src/main/java/com/kltn/bookstore_be/ordering/application/PromotionService.java`  |      233 |
|   5 | `bookstore_be/src/main/java/com/kltn/bookstore_be/catalog/infrastructure/DataSeeder.java`      |      228 |
|   6 | `bookstore_be/src/main/java/com/kltn/bookstore_be/catalog/presentation/ProductController.java` |      221 |
|   7 | `bookstore_be/src/main/java/com/kltn/bookstore_be/ordering/presentation/OrderController.java`  |      203 |
|   8 | `bookstore_be/src/main/java/com/kltn/bookstore_be/payment/application/PaymentService.java`     |      157 |
|   9 | `bookstore_be/src/main/java/com/kltn/bookstore_be/review/application/ReviewService.java`       |      140 |
|  10 | `bookstore_be/src/main/java/com/kltn/bookstore_be/catalog/application/PublisherService.java`   |      139 |

> Danh sách đầy đủ 103 file & 5.912 cảnh báo chi tiết (file/line/column/message): `results/checkstyle-report.csv` và `results/checkstyle-report.md` (mục 4).

## 5. Tệp trong thư mục này

```
report/checkstyle/
├── README.md                          (file này — báo cáo tổng hợp)
├── config/
│   ├── checkstyle.config              (BACKEND_DIR, CHECKSTYLE_GOAL, INCLUDE_TEST_SOURCE, ...)
│   └── google_checks.xml              (Google Checks 9.3 — bản gốc của Checkstyle 9.3)
├── logs/
│   └── checkstyle.log                 (log Maven Checkstyle)
├── results/
│   ├── checkstyle-report.md           (báo cáo Markdown tự sinh — bản mới nhất)
│   ├── checkstyle-report.csv          (Toàn bộ 5912 cảnh báo: File, Line, Column, Severity, Source, Message)
│   ├── checkstyle-report-by-check.csv (tổng hợp theo loại check)
│   └── checkstyle-report-<timestamp>.{md,csv}, checkstyle-report-by-check-<timestamp>.csv (bản sao mỗi lần chạy)
└── scripts/
    ├── run-checkstyle.ps1             (chạy Maven Checkstyle + tổng hợp MD/CSV qua Node)
    ├── analyze-checkstyle.js          (parse XML → Markdown + CSV)
    └── run-checkstyle.cmd             (wrapper CMD: mặc định chạy Maven; `skip` để chỉ đọc XML)
```

## 6. Cách chạy lại

```powershell
# Chạy Maven Checkstyle (Google Checks 9.3) rồi sinh lại báo cáo
.\report\checkstyle\scripts\run-checkstyle.ps1

# Chỉ đọc bookstore_be\target\checkstyle-result.xml có sẵn (không chạy Maven)
.\report\checkstyle\scripts\run-checkstyle.ps1 -SkipRun 1
```

Hoặc trên CMD:

```cmd
report\checkstyle\scripts\run-checkstyle.cmd
report\checkstyle\scripts\run-checkstyle.cmd skip
```

### Tham số

| Tham số       | Mặc định                    | Ý nghĩa                                                             |
| ------------- | --------------------------- | ------------------------------------------------------------------- |
| `-SkipRun`    | `0`                         | `0` chạy Maven Checkstyle; `1` chỉ đọc XML có sẵn                   |
| `-RepoDir`    | gốc repo                    | thư mục repo                                                        |
| `-OutDir`     | `report\checkstyle\results` | nơi ghi MD/CSV                                                      |
| `-ReportName` | `checkstyle-report`         | tên file kết quả (`<name>.md`, `<name>.csv`, `<name>-by-check.csv`) |

### Ghi chú

- **Script không cần MySQL/DB** — chỉ chạy Checkstyle trên mã nguồn Java.
- `run-checkstyle.ps1` tạo **POM tạm** (`bookstore_be/pom-checkstyle-tmp.xml`, xoá sau khi chạy) vì `maven-checkstyle-plugin:3.6.0` không nhận `-Dcheckstyle.output.file` / `-Dcheckstyle.consoleOutput` / `-Dcheckstyle.includeTestSourceDirectory` từ CLI. `bookstore_be/pom.xml` **không bị sửa**.
- Đặt `INCLUDE_TEST_SOURCE=1` trong `config/checkstyle.config` để quét thêm `src/test/java` (kết quả **10.686 cảnh báo**, 141 file).
- Toàn bộ cảnh báo ở mức `warning` (0 `error`) → build không fail; `failOnViolation=false`, `violationSeverity=error`.
- Cần Node.js để sinh Markdown/CSV (`analyze-checkstyle.js`); đã có sẵn `google_checks.xml` trong `config/` (không cần tải mạng khi chạy lại).

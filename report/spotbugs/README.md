# Báo cáo SpotBugs (Static Analysis) — 30/12/2026

## 1. Thông tin lần chạy

| Thông tin                                     | Giá trị                                                                       |
| --------------------------------------------- | ----------------------------------------------------------------------------- |
| Ngày chạy                                     | **2026-12-30** (11:28:06 +07:00)                                              |
| Thời gian phân tích (XML `analysisTimestamp`) | 2026-12-30 04:28:16 UTC (= 11:28:16 +07:00)                                   |
| Git branch / commit                           | `TranAnhHuy` / `0e765120d96b9011c56e88f43f4a5dabac4e5b11`                     |
| Backend                                       | `bookstore_be`                                                                |
| Lệnh phân tích                                | `mvnw.cmd -B com.github.spotbugs:spotbugs-maven-plugin:4.8.6.6:spotbugs`      |
| Plugin / engine                               | SpotBugs Maven Plugin **4.8.6.6** (engine SpotBugs 4.8.6)                     |
| Java                                          | java version "21.0.9" 2025-10-21 LTS                                          |
| XML gốc                                       | `bookstore_be/target/spotbugsXml.xml`                                         |
| HTML                                          | `bookstore_be/target/spotbugs.html` (bản sao: `results/spotbugs-report.html`) |
| Môi trường                                    | Không cần DB/MySQL (phân tích bytecode tĩnh)                                  |

## 2. Tổng hợp kết quả

| Chỉ số                                                 |               Giá trị |
| ------------------------------------------------------ | --------------------: |
| **Tổng `BugInstance`**                                 |               **165** |
| **Priority 1 (High)**                                  |                 **0** |
| Priority 2 (Normal)                                    |                   165 |
| Priority 3 (Low)                                       |                     0 |
| Blocking (non-`MALICIOUS_CODE` OR Priority 1, theo CI) |                 **0** |
| Số class có phát hiện                                  |                    60 |
| Số package có phát hiện                                |                    19 |
| Kết quả CI                                             | **PASS** (0 blocking) |

> So với số liệu cũ trong Word (161 BugInstance, Priority 1 = 0, scan ngày 17/12/2026), lần chạy mới 30/12/2026 có **165 BugInstance** (+4) và Priority 1 vẫn **0**. Toàn bộ 165 phát hiện thuộc nhóm `MALICIOUS_CODE` / Priority 2 (cảnh báo `EI_EXPOSE_REP` + `EI_EXPOSE_REP2`) — nhóm được `bookstore_be/spotbugs-exclude.xml` loại khỏi mục tiêu `spotbugs:check`, và quy tắc CI "Verify zero non-EI SpotBugs findings" (`.github/workflows/ci-quality.yml`) không chặn.

## 3. Phân bố theo loại phát hiện

|   # | Bug type         | Category       | Priority | Count |
| --: | ---------------- | -------------- | -------- | ----: |
|   1 | `EI_EXPOSE_REP2` | MALICIOUS_CODE | P2       |   131 |
|   2 | `EI_EXPOSE_REP`  | MALICIOUS_CODE | P2       |    34 |

- `EI_EXPOSE_REP`: trả trực tiếp tham chiếu object/collection mutable ra ngoài (getter/field public).
- `EI_EXPOSE_REP2`: gán tham chiếu object từ ngoài vào field (constructor/setter lưu thẳng tham chiếu).
- Cả hai đều là cảnh báo thiết kế (defensive copy) — **không phải lỗi bảo mật/crash**.

## 4. Phân bố theo package

|   # | Package                                          | Classes | EI_EXPOSE_REP | EI_EXPOSE_REP2 |   Total |
| --: | ------------------------------------------------ | ------: | ------------: | -------------: | ------: |
|   1 | `com.kltn.bookstore_be.ordering.domain`          |      14 |            13 |             39 |      52 |
|   2 | `com.kltn.bookstore_be.catalog.domain`           |       8 |             9 |             27 |      36 |
|   3 | `com.kltn.bookstore_be.ordering.application`     |       8 |             5 |             15 |      20 |
|   4 | `com.kltn.bookstore_be.review.domain`            |       2 |             3 |              9 |      12 |
|   5 | `com.kltn.bookstore_be.ordering.presentation`    |       6 |             0 |              8 |       8 |
|   6 | `com.kltn.bookstore_be.identity.application`     |       2 |             0 |              5 |       5 |
|   7 | `com.kltn.bookstore_be.audit.domain`             |       2 |             1 |              3 |       4 |
|   8 | `com.kltn.bookstore_be.catalog.presentation`     |       2 |             0 |              4 |       4 |
|   9 | `com.kltn.bookstore_be.identity.domain`          |       2 |             1 |              3 |       4 |
|  10 | `com.kltn.bookstore_be.notification.domain`      |       2 |             1 |              3 |       4 |
|  11 | `com.kltn.bookstore_be.payment.domain`           |       2 |             1 |              3 |       4 |
|  12 | `com.kltn.bookstore_be.identity.presentation`    |       3 |             0 |              3 |       3 |
|  13 | `com.kltn.bookstore_be.payment.application`      |       1 |             0 |              2 |       2 |
|  14 | `com.kltn.bookstore_be.review.presentation`      |       1 |             0 |              2 |       2 |
|  15 | `com.kltn.bookstore_be.audit.application`        |       1 |             0 |              1 |       1 |
|  16 | `com.kltn.bookstore_be.catalog.infrastructure`   |       1 |             0 |              1 |       1 |
|  17 | `com.kltn.bookstore_be.common`                   |       1 |             0 |              1 |       1 |
|  18 | `com.kltn.bookstore_be.identity.infrastructure`  |       1 |             0 |              1 |       1 |
|  19 | `com.kltn.bookstore_be.notification.application` |       1 |             0 |              1 |       1 |
|     | **Tổng**                                         |  **60** |        **34** |        **131** | **165** |

## 5. Top class có nhiều phát hiện nhất

|   # | Class                                                                | EI_EXPOSE_REP | EI_EXPOSE_REP2 | Total |
| --: | -------------------------------------------------------------------- | ------------: | -------------: | ----: |
|   1 | `com.kltn.bookstore_be.ordering.domain.Order`                        |             4 |              8 |    12 |
|   2 | `com.kltn.bookstore_be.catalog.domain.Product`                       |             3 |              6 |     9 |
|   3 | `com.kltn.bookstore_be.review.domain.ProductReview`                  |             3 |              6 |     9 |
|   4 | `com.kltn.bookstore_be.catalog.domain.Category`                      |             2 |              4 |     6 |
|   5 | `com.kltn.bookstore_be.catalog.domain.FavoriteProduct`               |             2 |              4 |     6 |
|   6 | `com.kltn.bookstore_be.catalog.domain.StockMovement`                 |             2 |              4 |     6 |
|   7 | `com.kltn.bookstore_be.ordering.application.PromotionReportResponse` |             2 |              4 |     6 |
|   8 | `com.kltn.bookstore_be.ordering.domain.CartItem`                     |             2 |              4 |     6 |
|   9 | `com.kltn.bookstore_be.ordering.domain.OrderItem`                    |             2 |              4 |     6 |
|  10 | `com.kltn.bookstore_be.ordering.domain.ReturnRequest`                |             2 |              4 |     6 |

Danh sách đầy đủ 60 class: xem `results/spotbugs-report.md` mục 5, và toàn bộ 165 `BugInstance` chi tiết trong `results/spotbugs-report.csv`.

## 6. Danh sách blocking (non-EI / Priority 1)

**Không có** — 0 phát hiện blocking. Tất cả 165 phát hiện là `EI_EXPOSE_REP`/`EI_EXPOSE_REP2` (Priority 2, `MALICIOUS_CODE`).

## 7. Tệp trong thư mục này

```
report/spotbugs/
├── README.md                         (file này — báo cáo tổng hợp)
├── config/
│   └── spotbugs.config               (BACKEND_DIR, SPOTBUGS_GOAL, SPOTBUGS_XML/HTML, ngưỡng blocking)
├── logs/
│   ├── spotbugs.log                  (log Maven SpotBugs đầy đủ)
│   └── run-20261230.log              (log console của script)
├── results/
│   ├── spotbugs-report.md            (báo cáo Markdown tự sinh — bảng package/class/type, bản mới nhất)
│   ├── spotbugs-report-<timestamp>.md (bản sao theo từng lần chạy)
│   ├── spotbugs-report.csv           (165 BugInstance: Class, Type, Category, Priority, Package)
│   └── spotbugs-report-<timestamp>.csv
└── scripts/
    ├── run-spotbugs.ps1              (chạy Maven spotbugs + tổng hợp MD/CSV)
    └── run-spotbugs.cmd              (wrapper CMD; thêm `skip` để chỉ đọc XML có sẵn)
```

## 8. Cách chạy lại

```powershell
# Chạy SpotBugs qua Maven rồi sinh lại báo cáo (không cần MySQL)
.\report\spotbugs\scripts\run-spotbugs.ps1

# Chỉ đọc bookstore_be\target\spotbugsXml.xml có sẵn (không chạy Maven)
.\report\spotbugs\scripts\run-spotbugs.ps1 -SkipRun 1
```

Hoặc trên CMD:

```cmd
report\spotbugs\scripts\run-spotbugs.cmd
report\spotbugs\scripts\run-spotbugs.cmd skip
```

### Tham số

| Tham số       | Mặc định                  | Ý nghĩa                                                     |
| ------------- | ------------------------- | ----------------------------------------------------------- |
| `-SkipRun`    | `0`                       | `0` chạy Maven `spotbugs:spotbugs`; `1` chỉ đọc XML sẵn có  |
| `-OutDir`     | `report\spotbugs\results` | Nơi ghi MD + CSV + HTML                                     |
| `-ReportName` | `spotbugs-report`         | Tên file kết quả (`<name>.md`, `<name>.csv`, `<name>.html`) |

### Exit code

- `0` — không có phát hiện blocking (non-`MALICIOUS_CODE` hoặc Priority 1).
- `1` — có phát hiện blocking (giống quy tắc CI) hoặc Maven thất bại.

### Ghi chú

- Script **không cần MySQL/DB** — chỉ chạy SpotBugs trên bytecode đã compile (`mvnw` tự compile nếu cần).
- Plugin version trong `config/spotbugs.config` (`4.8.6.6`) khớp với bước SpotBugs trong `.github/workflows/ci-quality.yml`.
- Nếu chạy lần đầu, Maven sẽ tải plugin về `~/.m2` (cần mạng).

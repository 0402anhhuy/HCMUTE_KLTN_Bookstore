# Báo cáo JaCoCo theo package (jacoco_by_package)

Bản port PowerShell của `11_jacoco_by_package.sh`: chạy Maven `verify` + JaCoCo (`prepare-agent` → `verify` → `report`), tổng hợp **line / branch / method / instruction** theo từng Java package, xuất Markdown + CSV và kiểm tra ngưỡng line coverage ≥ 70%.

## 0. Thông tin lần chạy

| Thông tin | Giá trị |
|---|---|
| Thời gian chạy | **2026-12-30 00:04:42 +07:00** (log Maven: 2026-12-30 00:03:31 → 00:04:41, 01:10 min) |
| Git commit | `4037ae1ea9fbffa3ed3ed49579f2a316d57426cc` |
| Chế độ chạy | Maven verify + JaCoCo |
| Lệnh Maven | `mvnw -B org.jacoco:jacoco-maven-plugin:0.8.12:prepare-agent verify org.jacoco:jacoco-maven-plugin:0.8.12:report` |
| Môi trường DB | MySQL local `jdbc:mysql://localhost:3306/bookstore_test` |
| Tests | `Tests run: 332, Failures: 0, Errors: 0, Skipped: 0` — BUILD SUCCESS |
| Ngưỡng line coverage | 70% |

## 1. Tổng quan coverage

| Chỉ số | Covered | Total | Coverage |
|---|---:|---:|---:|
| Line | 2.737 | 3.254 | **84,11 %** |
| Branch | 904 | 1.457 | 62,05 % |
| Method | 344 | 414 | 83,09 % |
| Instruction | 12.782 | 15.074 | 84,80 % |

- Tổng số class: **88**
- **Kết quả: ĐẠT ngưỡng line coverage >= 70 %.**

## 2. Coverage theo package (27 package)

| Package | Classes | Line Covered | Line Total | Line % | Branch % | Method % | Instruction % |
|---|---:|---:|---:|---:|---:|---:|---:|
| `com.kltn.bookstore_be` | 1 | 19 | 28 | 67,86% | 100,00% | 60,00% | 63,97% |
| `com.kltn.bookstore_be.audit.application` | 1 | 20 | 20 | 100,00% | 100,00% | 100,00% | 100,00% |
| `com.kltn.bookstore_be.audit.domain` | 1 | 2 | 2 | 100,00% | n/a | 100,00% | 100,00% |
| `com.kltn.bookstore_be.audit.presentation` | 1 | 3 | 3 | 100,00% | n/a | 100,00% | 100,00% |
| `com.kltn.bookstore_be.catalog.application` | 4 | 324 | 365 | 88,77% | 68,22% | 84,75% | 88,53% |
| `com.kltn.bookstore_be.catalog.domain` | 8 | 23 | 59 | 38,98% | 40,00% | 50,00% | 60,25% |
| `com.kltn.bookstore_be.catalog.infrastructure` | 1 | 498 | 498 | 100,00% | 98,33% | 100,00% | 100,00% |
| `com.kltn.bookstore_be.catalog.presentation` | 3 | 59 | 129 | 45,74% | 22,73% | 70,37% | 48,33% |
| `com.kltn.bookstore_be.common` | 11 | 181 | 219 | 82,65% | 59,63% | 82,93% | 85,34% |
| `com.kltn.bookstore_be.config` | 1 | 5 | 7 | 71,43% | n/a | 100,00% | 66,67% |
| `com.kltn.bookstore_be.identity.application` | 3 | 143 | 196 | 72,96% | 53,26% | 73,08% | 69,97% |
| `com.kltn.bookstore_be.identity.domain` | 5 | 19 | 20 | 95,00% | 50,00% | 100,00% | 96,63% |
| `com.kltn.bookstore_be.identity.infrastructure` | 4 | 95 | 98 | 96,94% | 75,00% | 95,24% | 96,14% |
| `com.kltn.bookstore_be.identity.presentation` | 3 | 113 | 113 | 100,00% | 92,31% | 100,00% | 99,81% |
| `com.kltn.bookstore_be.notification.application` | 2 | 43 | 49 | 87,76% | 64,29% | 77,78% | 87,73% |
| `com.kltn.bookstore_be.notification.domain` | 2 | 2 | 5 | 40,00% | n/a | 50,00% | 82,50% |
| `com.kltn.bookstore_be.notification.infrastructure` | 2 | 7 | 17 | 41,18% | 25,00% | 66,67% | 52,31% |
| `com.kltn.bookstore_be.ordering.application` | 6 | 698 | 881 | 79,23% | 55,59% | 84,85% | 79,75% |
| `com.kltn.bookstore_be.ordering.domain` | 14 | 16 | 47 | 34,04% | 0,00% | 57,14% | 69,57% |
| `com.kltn.bookstore_be.ordering.presentation` | 6 | 230 | 232 | 99,14% | 84,04% | 100,00% | 99,32% |
| `com.kltn.bookstore_be.payment.application` | 1 | 63 | 79 | 79,75% | 50,00% | 60,00% | 74,47% |
| `com.kltn.bookstore_be.payment.domain` | 2 | 4 | 4 | 100,00% | n/a | 100,00% | 100,00% |
| `com.kltn.bookstore_be.payment.infrastructure` | 1 | 64 | 70 | 91,43% | 88,00% | 87,50% | 96,26% |
| `com.kltn.bookstore_be.payment.presentation` | 1 | 5 | 8 | 62,50% | 50,00% | 100,00% | 52,50% |
| `com.kltn.bookstore_be.review.application` | 1 | 68 | 68 | 100,00% | 90,00% | 80,00% | 96,13% |
| `com.kltn.bookstore_be.review.domain` | 2 | 2 | 6 | 33,33% | 0,00% | 50,00% | 60,00% |
| `com.kltn.bookstore_be.review.presentation` | 1 | 31 | 31 | 100,00% | 100,00% | 100,00% | 100,00% |

## 3. Tệp kết quả

| Tệp                                                     | Mô tả                                                                                                                              |
| ------------------------------------------------------- | ---------------------------------------------------------------------------------------------------------------------------------- |
| `results/backend-coverage-20261230_000442.md`           | Báo cáo Markdown sinh tự động (4 mục: tổng quan, thống kê class, coverage theo package, file báo cáo)                              |
| `results/backend-coverage-packages-20261230_000442.csv` | CSV 27 package (Package, Classes, Line_Covered, Line_Total, Line_Coverage, Branch_Coverage, Method_Coverage, Instruction_Coverage) |
| `logs/jacoco-by-package.log`                            | Log Maven verify + JaCoCo đầy đủ (332 test, BUILD SUCCESS)                                                                         |
| `bookstore_be/target/site/jacoco/index.html`            | Báo cáo HTML JaCoCo (sinh bởi plugin, không copy vào report)                                                                       |

## 4. Tệp trong `report/jacoco_by_package/`

```
report/jacoco_by_package/
├── README.md                                    (báo cáo này)
├── config/
│   └── jacoco-by-package.config                 (cấu hình: BACKEND_DIR, SKIP_TESTS, DB local, ngưỡng 70%)
├── logs/
│   └── jacoco-by-package.log                    (log Maven verify + JaCoCo)
├── results/
│   ├── backend-coverage-20261230_000442.md      (Markdown report)
│   └── backend-coverage-packages-20261230_000442.csv (package CSV)
└── scripts/
    ├── jacoco-by-package.ps1                    (port PowerShell của 11_jacoco_by_package.sh)
    └── jacoco-by-package.cmd                    (wrapper CMD: mặc định chạy test; `skip` để chỉ đọc jacoco.csv)
```

## 5. Cách chạy lại

```powershell
# Mặc định: chạy Maven verify + JaCoCo rồi tổng hợp (cần MySQL bookstore_test)
$env:TEST_DB_PASSWORD = '<mat khau MySQL cua ban>'
.\report\jacoco_by_package\scripts\jacoco-by-package.ps1

# Chỉ tổng hợp lại từ target/site/jacoco/jacoco.csv có sẵn (không chạy test)
.\report\jacoco_by_package\scripts\jacoco-by-package.ps1 -SkipTests 1
```

Hoặc trên CMD: `report\jacoco_by_package\scripts\jacoco-by-package.cmd` (thêm `skip` để bỏ qua test).

### Tham số

| Tham số                                                | Mặc định                                                                      | Ý nghĩa                                                           |
| ------------------------------------------------------ | ----------------------------------------------------------------------------- | ----------------------------------------------------------------- |
| `-SkipTests`                                           | `0`                                                                           | `0` chạy Maven `verify` + JaCoCo; `1` chỉ đọc `jacoco.csv` sẵn có |
| `-DbUrl` / `-DbUsername` / `-DbPassword` / `-DbDriver` | local MySQL `bookstore_test` / `root` / env `TEST_DB_PASSWORD` / MySQL driver | Ghi đè kết nối test DB                                            |
| `-OutDir`                                              | `report\jacoco_by_package\results`                                            | Nơi ghi MD + CSV                                                  |
| `-TestMode`                                            | tự suy ra                                                                     | Chuỗi mô tả chế độ chạy trong báo cáo                             |

### Hành vi tương ứng bản bash gốc

| Bản bash (`11_jacoco_by_package.sh`)                                                 | Bản PowerShell                                    |
| ------------------------------------------------------------------------------------ | ------------------------------------------------- |
| `source config.sh` (`BACKEND_DIR`, `SKIP_TESTS`)                                     | tham số + `config/jacoco-by-package.config`       |
| Maven: `prepare-agent`, `verify`, `report` (0.8.12)                                  | giống hệt                                         |
| Validate thư mục backend + `pom.xml` + `SKIP_TESTS` ∈ {0,1}                          | giống hệt                                         |
| Đọc `target/site/jacoco/jacoco.csv`, kiểm tra cột bắt buộc, tổng hợp package         | giống hệt (dùng `Import-Csv` thay `awk`)          |
| In bảng console theo package + TỔNG                                                  | giống hệt                                         |
| Xuất `backend-coverage-<timestamp>.md` + `backend-coverage-packages-<timestamp>.csv` | giống hệt (cùng format tên tệp, vẫn ở `results/`) |
| Exit 1 nếu line coverage < 70%                                                       | giống hệt                                         |

## 6. Ghi chú

- Hệ thống Windows nên script cần **UTF-8 BOM** để PowerShell 5.1 đọc đúng tiếng Việt — đã lưu file `.ps1` với BOM. Nếu chỉnh sửa file bằng editor khác, hãy giữ UTF-8 BOM.
- Không lưu mật khẩu trong script/config; `TEST_DB_PASSWORD` được đọc từ biến môi trường (hoặc truyền `-DbPassword`).
- Nếu `bookstore_be/target` bị xoá, `-SkipTests 1` sẽ báo thiếu `jacoco.csv` (giống thông báo bản bash).

---

_Báo cáo lập từ lần chạy 2026-12-30 00:04:42 +07:00; commit `4037ae1ea9fbffa3ed3ed49579f2a316d57426cc`._
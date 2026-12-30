# Gitleaks Secret Scan Report

## 1. Thông tin lần chạy

| Thông tin | Giá trị |
|---|---|
| Thời gian chạy | 2026-12-30 12:47:21 +07:00 |
| Mode | history (scan toàn bộ lịch sử git (gitleaks git --log-opts=--all)) |
| Repo | D:\AnhHuy\Code\Project\BookStore |
| Branch | TranAnhHuy |
| HEAD commit | `0e765120d96b9011c56e88f43f4a5dabac4e5b11` (0e76512 2026-12-30 02:19:38 +0700 Merge pull request #239 from 0402anhhuy/main) |
| Gitleaks | 8.30.1 |
| Lệnh | `gitleaks git . --log-opts="--all" --report-format json --report-path <json>` |
| Log | `report/gitleaks/logs/gitleaks.log` |

> **Lưu ý quan trọng:** đây là kết quả scan thực tế lúc chạy script (ngày 2026-12-30).
> Word cũ ghi "0 secret (scan ngày 21/12/2026)" — cần cập nhật lại số liệu sau lần scan này.

## 2. Tổng hợp kết quả

| Chỉ số | Giá trị |
|---|---:|
| **Secret phát hiện (mode history)** | **25** |
| Số rule match | 2 |
| Số file có secret | 6 |
| Số commit liên quan | 16 |
| Khoảng thời gian commit chứa secret | 2026-07-06 → 2026-12-29 |
| Kết quả | **NOT CLEAN — 25 secret cần xử lý** |

## 3. Danh sách phát hiện

| # | RuleID | File | Line | Commit | Date (UTC) | Author | Entropy | Match (đã che) |
|---:|---|---|---:|---|---|---|---:|---|
| 1 | `generic-api-key` | `bookstore_be/src/main/resources/application.properties` | 31 | `995e19ca` | 2026-07-06 | David | 3.88 | `vnpa...7890` |
| 2 | `generic-api-key` | `bookstore_be/src/main/resources/application.properties` | 31 | `0cdc6fb1` | 2026-07-07 | David | 4.04 | `vnpa...KM4U` |
| 3 | `generic-api-key` | `bookstore_be/src/main/resources/application.properties` | 31 | `5e2c4a9d` | 2026-07-09 | TranAnhHuy | 4.04 | `vnpa...KM4U` |
| 4 | `generic-api-key` | `README.md` | 71 | `b6d5ae78` | 2026-07-19 | David | 4.04 | `vnpa...KM4U` |
| 5 | `generic-api-key` | `bookstore_be/src/main/resources/application.properties` | 38 | `1d8392e5` | 2026-08-01 | TranAnhHuy | 4.38 | `clou...IeDQ` |
| 6 | `generic-api-key` | `bookstore_be/src/test/resources/application-test.properties` | 5 | `74f6feb9` | 2026-09-24 | David | 3.63 | `spri...2i0m` |
| 7 | `generic-api-key` | `.env` | 4 | `938413ca` | 2026-11-08 | TranAnhHuy | 4.38 | `CLOU...IeDQ` |
| 8 | `jwt` | `.env` | 1 | `938413ca` | 2026-11-08 | TranAnhHuy | 5.56 | `eyJh...uYAd` |
| 9 | `generic-api-key` | `bookstore_be/src/test/resources/application-test.properties` | 5 | `938413ca` | 2026-11-08 | TranAnhHuy | 3.63 | `spri...2i0m` |
| 10 | `jwt` | `.env` | 1 | `4a2bb683` | 2026-12-04 | TranAnhHuy | 5.56 | `eyJh...uYAd` |
| 11 | `generic-api-key` | `.env` | 4 | `4a2bb683` | 2026-12-04 | TranAnhHuy | 4.38 | `CLOU...IeDQ` |
| 12 | `generic-api-key` | `.env` | 4 | `333e8fe2` | 2026-12-06 | TranAnhHuy | 4.38 | `CLOU...IeDQ` |
| 13 | `jwt` | `.env` | 1 | `333e8fe2` | 2026-12-06 | TranAnhHuy | 5.56 | `eyJh...uYAd` |
| 14 | `generic-api-key` | `.env` | 4 | `b71935ea` | 2026-12-08 | TranAnhHuy | 4.38 | `CLOU...IeDQ` |
| 15 | `jwt` | `.env` | 1 | `b71935ea` | 2026-12-08 | TranAnhHuy | 5.56 | `eyJh...uYAd` |
| 16 | `generic-api-key` | `.env` | 4 | `37f7a8fa` | 2026-12-08 | TranAnhHuy | 4.38 | `CLOU...IeDQ` |
| 17 | `jwt` | `.env` | 1 | `37f7a8fa` | 2026-12-08 | TranAnhHuy | 5.56 | `eyJh...uYAd` |
| 18 | `generic-api-key` | `.env` | 4 | `65320814` | 2026-12-09 | TranAnhHuy | 4.38 | `CLOU...IeDQ` |
| 19 | `jwt` | `.env` | 1 | `65320814` | 2026-12-09 | TranAnhHuy | 5.56 | `eyJh...uYAd` |
| 20 | `generic-api-key` | `.env` | 4 | `3f342d56` | 2026-12-09 | TranAnhHuy | 4.38 | `CLOU...IeDQ` |
| 21 | `jwt` | `.env` | 1 | `3f342d56` | 2026-12-09 | TranAnhHuy | 5.56 | `eyJh...uYAd` |
| 22 | `generic-api-key` | `.env` | 4 | `76e3f906` | 2026-12-11 | TranAnhHuy | 4.38 | `CLOU...IeDQ` |
| 23 | `jwt` | `.env` | 1 | `76e3f906` | 2026-12-11 | TranAnhHuy | 5.56 | `eyJh...uYAd` |
| 24 | `generic-api-key` | `report/coverage_test/logs/mvn-test.log` | 194 | `f9bd1f77` | 2026-12-29 | TranAnhHuy | 3.64 | `pass...3169` |
| 25 | `generic-api-key` | `report/manual_test/logs/backend-mvn-test.log` | 194 | `17ca934f` | 2026-12-29 | TranAnhHuy | 3.77 | `pass...1c98` |

## 4. Theo rule

| # | RuleID | Số phát hiện | File bị ảnh hưởng |
|---:|---|---:|---|
| 1 | `generic-api-key` | 17 | `bookstore_be/src/main/resources/application.properties`, `README.md`, `bookstore_be/src/test/resources/application-test.properties`, `.env`, `report/coverage_test/logs/mvn-test.log`, `report/manual_test/logs/backend-mvn-test.log` |
| 2 | `jwt` | 8 | `.env` |

## 5. Theo file

| # | File | Số phát hiện | Rule | Commit |
|---:|---|---:|---|---|
| 1 | `.env` | 16 | `generic-api-key`, `jwt` | `938413ca`, `4a2bb683`, `333e8fe2`, `b71935ea`, `37f7a8fa`, `65320814`, `3f342d56`, `76e3f906` |
| 2 | `bookstore_be/src/main/resources/application.properties` | 4 | `generic-api-key` | `995e19ca`, `0cdc6fb1`, `5e2c4a9d`, `1d8392e5` |
| 3 | `bookstore_be/src/test/resources/application-test.properties` | 2 | `generic-api-key` | `74f6feb9`, `938413ca` |
| 4 | `README.md` | 1 | `generic-api-key` | `b6d5ae78` |
| 5 | `report/coverage_test/logs/mvn-test.log` | 1 | `generic-api-key` | `f9bd1f77` |
| 6 | `report/manual_test/logs/backend-mvn-test.log` | 1 | `generic-api-key` | `17ca934f` |

## 6. Tệp kết quả

| Tệp | Mô tả |
|---|---|
| `report/gitleaks/results/gitleaks-report.md` | Báo cáo Markdown này |
| `report/gitleaks/results/gitleaks-report.csv` | Bảng tóm tắt (Match đã che) |
| `report/gitleaks/results/gitleaks-report.json` | Output JSON gốc của gitleaks (bao gồm Secret đầy đủ — **không commit**) |
| `report/gitleaks/logs/gitleaks.log` | Log gitleaks |
| `report/gitleaks/config/gitleaks.config` | Config (GITLEAKS_BIN, MODE, REPORT_NAME) |

## 7. Cách chạy lại

```powershell
# Scan snapshot code tại commit HEAD (giống mục 54 Word: "Secret phát hiện tại HEAD")
.\report\gitleaks\scripts\run-gitleaks.ps1

# Scan toàn bộ lịch sử git (gồm cả secret đã từng commit rồi bị xoá)
.\report\gitleaks\scripts\run-gitleaks.ps1 -Mode history

# Scan working tree hiện tại (gồm cả file chưa commit)
.\report\gitleaks\scripts\run-gitleaks.ps1 -Mode worktree
```

Hoặc trên CMD: `report\gitleaks\scripts\run-gitleaks.cmd` (thêm `history`/`worktree` để đổi mode).

### Ghi chú

- **Mode `head`** (`gitleaks dir` trên snapshot `git archive HEAD`): đo đúng nghĩa *secret phát hiện tại HEAD* — code hiện tại trên HEAD có chứa secret hay không.
- **Mode `history`** (`gitleaks git . --log-opts=--all`): quét toàn bộ lịch sử git — sẽ thấy cả secret đã từng commit rồi bị xoá ở commit sau.
- **Mode `worktree`** (`gitleaks dir .`): quét working tree hiện tại — gồm cả file chưa commit (`.env`, `scripts_cloudinary/`, `report/...`).
- `gitleaks` exit code 1 nghĩa là **có finding** (không phải crash).
- Secret trong báo cáo được **che** (4 ký tự đầu ... 4 ký tự cuối); chi tiết đầy đủ chỉ nằm trong file JSON local (không push git).

# Gitleaks Secret Scan Report

## 1. Thông tin lần chạy

| Thông tin | Giá trị |
|---|---|
| Thời gian chạy | 2026-12-30 12:47:07 +07:00 |
| Mode | head (scan snapshot code tại commit HEAD (git archive HEAD -> gitleaks dir)) |
| Repo | D:\AnhHuy\Code\Project\BookStore |
| Branch | TranAnhHuy |
| HEAD commit | `0e765120d96b9011c56e88f43f4a5dabac4e5b11` (0e76512 2026-12-30 02:19:38 +0700 Merge pull request #239 from 0402anhhuy/main) |
| Gitleaks | 8.30.1 |
| Lệnh | `gitleaks dir <snapshot HEAD> --report-format json --report-path <json>` |
| Log | `report/gitleaks/logs/gitleaks.log` |

> **Lưu ý quan trọng:** đây là kết quả scan thực tế lúc chạy script (ngày 2026-12-30).
> Word cũ ghi "0 secret (scan ngày 21/12/2026)" — cần cập nhật lại số liệu sau lần scan này.

## 2. Tổng hợp kết quả

| Chỉ số | Giá trị |
|---|---:|
| **Secret phát hiện (mode head)** | **2** |
| Số rule match | 1 |
| Số file có secret | 2 |
| Số commit liên quan | — (quét snapshot code, không gắn commit) |
| Kết quả | **NOT CLEAN — 2 secret cần xử lý** |

## 3. Danh sách phát hiện

*Mode `head` quét code hiện tại nên không có `Commit/Date/Author` (chỉ có ở mode `history`).*

| # | RuleID | File | Line | Commit | Date (UTC) | Author | Entropy | Match (đã che) |
|---:|---|---|---:|---|---|---|---:|---|
| 1 | `generic-api-key` | `report/coverage_test/logs/mvn-test.log` | 194 | `` |  |  | 3.64 | `pass...169 ` |
| 2 | `generic-api-key` | `report/manual_test/logs/backend-mvn-test.log` | 194 | `` |  |  | 3.77 | `pass...c98 ` |

## 4. Theo rule

| # | RuleID | Số phát hiện | File bị ảnh hưởng |
|---:|---|---:|---|
| 1 | `generic-api-key` | 2 | `report/coverage_test/logs/mvn-test.log`, `report/manual_test/logs/backend-mvn-test.log` |

## 5. Theo file

| # | File | Số phát hiện | Rule | Commit |
|---:|---|---:|---|---|
| 1 | `report/coverage_test/logs/mvn-test.log` | 1 | `generic-api-key` |  |
| 2 | `report/manual_test/logs/backend-mvn-test.log` | 1 | `generic-api-key` |  |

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

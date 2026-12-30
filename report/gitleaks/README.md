# Báo cáo Gitleaks — Secret Scan (mục 54)

## 1. Thông tin lần chạy

| Thông tin             | Giá trị                                                                                                                                                       |
| --------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| Ngày chạy             | **2026-12-30** (12:41:45 +07:00)                                                                                                                              |
| Git branch / HEAD     | `TranAnhHuy` / `0e765120d96b9011c56e88f43f4a5dabac4e5b11` (`0e76512`, 2026-12-30 02:19:38 +0700 — Merge pull request #239)                                    |
| Gitleaks              | 8.30.1                                                                                                                                                        |
| Lệnh (mode `head`)    | `gitleaks dir <snapshot code tại HEAD> --report-format json --report-path report/gitleaks/results/gitleaks-report.json` (`git archive HEAD` → extract → scan) |
| Lệnh (mode `history`) | `gitleaks git . --log-opts="--all" --report-format json --report-path report/gitleaks/results/gitleaks-history.json`                                          |
| Môi trường            | Không cần MySQL/DB                                                                                                                                            |

## 2. Tổng hợp kết quả

### 2.1. Secret phát hiện tại HEAD (mục 54 — `mode head`)

| Chỉ số                        |                                                   Giá trị |
| ----------------------------- | --------------------------------------------------------: |
| **Secret phát hiện tại HEAD** |                                                     **2** |
| Số rule match                 |                                     1 (`generic-api-key`) |
| Số file có secret             |                                                         2 |
| Kết quả                       | **NOT CLEAN — 2 secret (đều là false positive, xem 2.3)** |

### 2.2. Secret trong toàn bộ lịch sử git (`mode history`, để tham khảo)

| Chỉ số                              |                                                                         Giá trị |
| ----------------------------------- | ------------------------------------------------------------------------------: |
| **Secret phát hiện trong lịch sử**  |                                                                          **25** |
| Số rule match                       |                                               2 (`generic-api-key` 17, `jwt` 8) |
| Số file có secret (qua các commit)  |                                                                               6 |
| Số commit liên quan                 |                                                                              16 |
| Khoảng thời gian commit chứa secret |                                                         2026-07-06 → 2026-12-29 |
| Kết quả                             | **NOT CLEAN** (chỉ tính lịch sử; code hiện tại ở HEAD chỉ còn 2 false positive) |

> So với số liệu cũ trong Word ("0 secret, scan ngày 21/12/2026"):
>
> - **Tại HEAD** (mode `head`): 2 finding — nhưng cả hai là **false positive** (xem mục 3).
> - **Toàn bộ lịch sử git** (mode `history`): 25 finding — hầu hết là `.env` từng bị commit (JWT, Cloudinary secret) và `application.properties` từng chứa `vnpay`/`cloudinary` secret. Các file đó **không còn** trong HEAD nhưng vẫn nằm trong lịch sử git.

### 2.3. Các finding tại HEAD — false positive

|   # | Rule              | File                                           | Dòng | Match (đã che) | Giải thích                                                                                                                                 |
| --: | ----------------- | ---------------------------------------------- | ---: | -------------- | ------------------------------------------------------------------------------------------------------------------------------------------ |
|   1 | `generic-api-key` | `report/coverage_test/logs/mvn-test.log`       |  194 | `pass...3169`  | Log Spring Boot: `Using generated security password: a553710b-...` — mật khẩu **random sinh tự động mỗi lần boot**, không phải secret thật |
|   2 | `generic-api-key` | `report/manual_test/logs/backend-mvn-test.log` |  194 | `pass...c98`   | Tương tự: `Using generated security password: bea39489-...`                                                                                |

→ **Không có secret thật nào trong code tại HEAD.** 2 finding là false positive từ log Spring Security (Spring Boot tự sinh password tạm).
→ Cộng với quyết định trước đó (đã bỏ `report/*/logs/` khỏi git ở `.gitignore`), 2 log này sẽ không còn bị track — sau khi commit, scan HEAD sẽ về **0**.

### 2.4. Lịch sử git — các secret từng bị commit (cần xử lý)

| File                                                          | Rule                     | Số lần | Ghi chú                                                                                                                                                                       |
| ------------------------------------------------------------- | ------------------------ | -----: | ----------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| `.env`                                                        | `jwt`, `generic-api-key` |     16 | Từng bị commit ở các commit `938413ca`, `4a2bb683`, `333e8fe2`, `b71935ea`, `37f7a8fa`, `65320814`, `3f342d56`, `76e3f906` (2026-11-08 → 2026-12-11). Hiện đã bị `.gitignore` |
| `bookstore_be/src/main/resources/application.properties`      | `generic-api-key`        |      4 | Secret `vnpay` (2026-07), `cloudinary` (2026-08) — hiện trong HEAD không còn (đã chuyển sang env)                                                                             |
| `bookstore_be/src/test/resources/application-test.properties` | `generic-api-key`        |      2 | Password TiDB cũ (2026-09, 2026-11)                                                                                                                                           |
| `README.md`                                                   | `generic-api-key`        |      1 | `vnpay` secret từng nằm trong README (2026-07-19)                                                                                                                             |
| `report/coverage_test/logs/mvn-test.log`                      | `generic-api-key`        |      1 | False positive (generated password)                                                                                                                                           |
| `report/manual_test/logs/backend-mvn-test.log`                | `generic-api-key`        |      1 | False positive (generated password)                                                                                                                                           |

> **Khuyến nghị:**
>
> 1. Các secret trong lịch sử (`.env` JWT/Cloudinary API secret, VNPay hash secret, TiDB password cũ…) nên được **rotate** (đổi mới) nếu repo từng public / bị clone.
> 2. Nếu cần làm sạch lịch sử: dùng `git filter-repo` hoặc BFG để xoá các file/secret khỏi toàn bộ history, rồi force-push (cần phối hợp team).
> 3. Mình **không tự động xoá/sửa lịch sử git**.

## 3. Tệp trong thư mục này

```
report/gitleaks/
├── README.md                          (file này — báo cáo tổng hợp)
├── config/
│   └── gitleaks.config                (GITLEAKS_BIN, MODE, REPORT_NAME)
├── logs/
│   └── gitleaks.log                   (log gitleaks)
├── results/
│   ├── gitleaks-report.md             (mode head — bản mới nhất)
│   ├── gitleaks-report.csv            (mode head — CSV: Match đã che)
│   ├── gitleaks-report.json           (mode head — JSON gốc, có Secret đầy đủ, KHÔNG commit)
│   ├── gitleaks-report-<timestamp>.{md,csv,json}  (bản sao mỗi lần chạy)
│   ├── gitleaks-history.md            (mode history — toàn bộ lịch sử git)
│   ├── gitleaks-history.csv
│   ├── gitleaks-history.json          (KHÔNG commit)
│   └── gitleaks-history-<timestamp>.{md,csv,json}
└── scripts/
    ├── run-gitleaks.ps1               (chạy gitleaks + tổng hợp MD/CSV qua Node)
    ├── analyze-gitleaks.js            (parse JSON gitleaks → Markdown + CSV)
    └── run-gitleaks.cmd               (wrapper CMD: mặc định head; `history` / `worktree`)
```

## 4. Cách chạy lại

```powershell
# Mode head: scan snapshot code tại commit HEAD (giống mục 54 Word "Secret phát hiện tại HEAD")
.\report\gitleaks\scripts\run-gitleaks.ps1

# Mode history: scan toàn bộ lịch sử git (gitleaks git --log-opts=--all)
.\report\gitleaks\scripts\run-gitleaks.ps1 -Mode history -ReportName gitleaks-history

# Mode worktree: scan working tree hiện tại (gồm cả file chưa commit)
.\report\gitleaks\scripts\run-gitleaks.ps1 -Mode worktree
```

Hoặc trên CMD:

```cmd
report\gitleaks\scripts\run-gitleaks.cmd
report\gitleaks\scripts\run-gitleaks.cmd history
report\gitleaks\scripts\run-gitleaks.cmd worktree
```

### Tham số

| Tham số       | Mặc định                  | Ý nghĩa                                                                                                                                                                                     |
| ------------- | ------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| `-Mode`       | `head`                    | `head` = snapshot code tại HEAD (`git archive HEAD` → `gitleaks dir`); `history` = toàn bộ lịch sử (`gitleaks git --log-opts=--all`); `worktree` = working tree hiện tại (`gitleaks dir .`) |
| `-RepoDir`    | gốc repo                  | thư mục repo                                                                                                                                                                                |
| `-OutDir`     | `report\gitleaks\results` | nơi ghi MD/CSV/JSON                                                                                                                                                                         |
| `-ReportName` | `gitleaks-report`         | tên file kết quả (`<name>.md/.csv/.json`)                                                                                                                                                   |

### Exit code

- Script luôn `exit 0` khi đã ghi xong báo cáo (vì `gitleaks` exit 1 = "có finding", không phải lỗi).
- Chỉ `exit` khác 0 khi gitleaks crash thật sự hoặc thiếu tool.

### Ghi chú

- **Mode `head`** dùng `git archive HEAD` → extract ra temp dir → `gitleaks dir` trên snapshot đó, cho đúng nghĩa "secret tại HEAD" (không tính lịch sử). Đường dẫn file được chuẩn hoá lại thành đường dẫn tương đối trong repo.
- **Mode `history`** (`gitleaks git . --log-opts="--all"`) quét toàn bộ commit trong lịch sử — sẽ thấy cả secret đã từng commit rồi bị xoá ở commit sau.
- **Mode `worktree`** (`gitleaks dir .`) quét working tree hiện tại — gồm cả file chưa commit (`.env`, `scripts_cloudinary/.env`, `report/...`), nhiều kết quả là file local/report không push lên git.
- Secret trong MD/CSV được **che** (4 ký tự đầu ... 4 ký tự cuối); chi tiết đầy đủ chỉ nằm trong file JSON local (không push git).
- Cài gitleaks nếu chưa có: `winget install zricethezav.gitleaks` hoặc `scoop install gitleaks`.
- Cần Node.js để sinh Markdown/CSV (`analyze-gitleaks.js`).

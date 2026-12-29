# Báo cáo Frontend Quality (ESLint + React Hooks + Logout test + Frontend tests)

Bản port PowerShell của `17_frontend_ai_lint_logout.sh`. Báo cáo gồm 4 bước: (1) ESLint, (2) phân tích rules of interest (react-hooks…), (3) dò test file có từ khoá Logout, (4) chạy frontend automated tests (node --test), kèm thông tin git và xuất Markdown/JSON/CSV.

## 0. Thông tin lần chạy

| Thông tin               | Giá trị                                                                                                  |
| ----------------------- | -------------------------------------------------------------------------------------------------------- |
| Thời gian chạy          | **2026-12-30 00:20:01 +07:00** (kết thúc 00:20:23 +07:00)                                                |
| Commit                  | `4037ae1ea9fbffa3ed3ed49579f2a316d57426cc` (nhánh `TranAnhHuy`), commit date `2026-12-29T21:53:41+07:00` |
| Working tree            | DIRTY (có thay đổi chưa commit trong repo — xem `git-info.txt`)                                          |
| Frontend dir            | `bookstore_fe`                                                                                           |
| Lệnh lint               | `npm run lint` → `eslint .`                                                                              |
| Node / npm              | Node v25.9.0, npm 11.12.1                                                                                |
| Versions | `react` ^19.2.7, `react-dom` ^19.2.7, `eslint` ^10.15.0, `eslint-plugin-react-hooks` ^7.1.1 |
| ESLint exit code        | **0**                                                                                                    |
| Frontend test exit code | **0**                                                                                                    |
| Kết quả cuối            | **COMPLETED** (exit 0)                                                                                   |

## 1. ESLint

| Chỉ số            | Giá trị |
| ----------------- | ------: |
| Files analyzed    |     157 |
| Files with issues |       1 |
| Total issues      |       1 |
| Errors            |       0 |
| Warnings          |       1 |
| Fatal errors      |       0 |

| Rule                          | Errors | Warnings |
| ----------------------------- | -----: | -------: |
| `react-hooks/exhaustive-deps` |      0 |        1 |

### Rules of interest (react-hooks / no-undef / …)

| Severity | Rule                          | Vị trí                                                                   | Message                                                                                                    |
| -------- | ----------------------------- | ------------------------------------------------------------------------ | ---------------------------------------------------------------------------------------------------------- |
| WARNING  | `react-hooks/exhaustive-deps` | `bookstore_fe/src/components/common/CustomSelect/CustomSelect.jsx:163:9` | React Hook useCallback has a missing dependency: 'name'. Either include it or remove the dependency array. |

> Lưu ý: ESLint exit code 0 **không** đồng nghĩa không có warning; ở đây còn 1 warning `react-hooks/exhaustive-deps` tại `CustomSelect.jsx:163` — nên xem xét thêm `name` vào dependency array hoặc xử lý thực tế của `useCallback`.

## 2. Logout test detection

| Trường                | Giá trị                                                                   |
| --------------------- | ------------------------------------------------------------------------- |
| Detection status      | **NOT_FOUND**                                                             |
| Files detected        | 0                                                                         |
| Các extension đã quét | `*.test.js/jsx/mjs/cjs`, `*.spec.js/jsx/mjs/cjs` trong `bookstore_fe/src` |
| Từ khoá tìm           | `logout`, `log out`, `log-out`, `sign out`, `dang xuat`, `đăng xuất`      |

Kết luận: **không có test file nào trong `bookstore_fe/src` chứa từ khoá Logout** — cần bổ sung test logout (xem chi tiết và gợi ý trong `results/<timestamp>/logout-test-report.md`, phần Interpretation).

## 3. Frontend automated tests

| Chỉ số                     |                                                                Giá trị |
| -------------------------- | ---------------------------------------------------------------------: |
| Tệp test                   |                            13 tệp `*.test.js` trong `bookstore_fe/src` |
| Tests                      |                                                                 **47** |
| Pass                       |                                                                 **47** |
| Fail                       |                                                                      0 |
| Cancelled / Skipped / Todo |                                                              0 / 0 / 0 |
| Duration                   |                                                              502,56 ms |
| Log                        |                                `results/<timestamp>/frontend-test.log` |
| TAP                        | `results/<timestamp>/frontend-test.tap` (10.802 bytes, TAP version 13) |

## 4. Git information

Xem `results/<timestamp>/git-info.txt`: repo root `D:/AnhHuy/Code/Project/BookStore`, branch `TranAnhHuy`, commit `4037ae1ea9fbffa3ed3ed49579f2a316d57426cc`, working tree **DIRTY** (có các file chưa commit trong repo gốc — liệt kê đầy đủ trong file).

## 5. Tệp kết quả (thư mục `results/20261230_002001/`)

| Tệp                          | Mô tả                                                                                                            |
| ---------------------------- | ---------------------------------------------------------------------------------------------------------------- |
| `frontend-quality-report.md` | Báo cáo cuối do script sinh (tổng quan ESLint, bảng rule, rules of interest, interpretation, danh sách artifact) |
| `eslint-report.json`         | Kết quả ESLint JSON gốc (157 file)                                                                               |
| `eslint-summary.json`        | Tổng hợp: stats + ruleStats + selectedMessages + allMessages                                                     |
| `eslint-summary.csv`         | Danh sách toàn bộ issue (file, line, column, rule, severity, message)                                            |
| `eslint.log`                 | Output + exit code của lệnh lint                                                                                 |
| `logout-test-report.md`      | Báo cáo dò test Logout (NOT_FOUND)                                                                               |
| `logout-test-files.txt`      | Danh sách file phát hiện (rỗng)                                                                                  |
| `frontend-test.log`          | Log node --test (47 pass)                                                                                        |
| `frontend-test.tap`          | TAP report (nếu có)                                                                                              |
| `git-info.txt`               | Thông tin git tại thời điểm chạy                                                                                 |

## 6. Tệp trong `report/frontend-quality/`

```
report/frontend-quality/
├── README.md                                   (báo cáo này)
├── config/
│   └── frontend-quality.config                 (FRONTEND_DIR, LINT_CMD, RULES_OF_INTEREST)
├── scripts/
│   ├── frontend-quality.ps1                    (port PowerShell của 17_frontend_ai_lint_logout.sh)
│   └── frontend-quality.cmd                    (wrapper CMD)
└── results/
    └── 20261230_002001/                        (một thư mục cho mỗi lần chạy: timestamp yyyyMMdd_HHmmss)
        ├── eslint-report.json
        ├── eslint-summary.json
        ├── eslint-summary.csv
        ├── eslint.log
        ├── logout-test-report.md
        ├── logout-test-files.txt
        ├── frontend-test.log
        ├── frontend-test.tap
        ├── git-info.txt
        └── frontend-quality-report.md
```

## 7. Cách chạy lại

```powershell
# PowerShell, mặc định đọc bookstore_fe + npm run lint + rules of interest trong param
.\report\frontend-quality\scripts\frontend-quality.ps1

# Tuỳ chọn: đổi thư mục frontend / lệnh lint / rules of interest / thư mục kết quả
.\report\frontend-quality\scripts\frontend-quality.ps1 -FrontendDir bookstore_fe -LintCmd 'npm run lint' `
  -RulesOfInterest 'react-hooks/set-state-in-effect|react-hooks/exhaustive-deps' -ReportRoot report\frontend-quality\results
```

Hoặc trên CMD: `report\frontend-quality\scripts\frontend-quality.cmd`.

## 8. Hành vi tương ứng bản bash gốc

| Bản bash (`17_frontend_ai_lint_logout.sh`)                                                                                                                                                           | Bản PowerShell                                                                         |
| ---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | -------------------------------------------------------------------------------------- |
| Validate `FRONTEND_DIR`, `LINT_CMD`, `node`, `npm`, `package.json`                                                                                                                                   | tương đương                                                                            |
| `source config.sh` (`FRONTEND_DIR`, `LINT_CMD`, `RULES_OF_INTEREST`)                                                                                                                                 | tham số của script + `config/frontend-quality.config` (tham chiếu)                     |
| Tạo `reports/frontend-quality/<timestamp>/`                                                                                                                                                          | tạo `report/frontend-quality/results/<timestamp>/`                                     |
| Đọc version React/ReactDOM/ESLint/eslint-plugin-react-hooks từ package.json                                                                                                                          | tương đương (in ra console)                                                            |
| Chạy `npm run lint -- --format json --output-file eslint-report.json`, ghi `eslint.log`                                                                                                              | tương đương (exit code ESLint lấy từ cmd)                                              |
| Phân tích ESLint JSON: tổng errors/warnings/fatal, filesWithIssues, ruleStats, selectedMessages, allMessages → `eslint-summary.json` + `eslint-summary.csv`, in top 15 rules + selected rule details | tương đương (bản port bằng PowerShell, không dùng node cho bước phân tích)             |
| Dò test file logout theo regex trong `src/` → `logout-test-files.txt`, `logout-test-report.md`                                                                                                       | tương đương (đường dẫn relative)                                                       |
| Chạy frontend tests (`check_frontend_tests.sh`) → `frontend-test.log`, sao TAP                                                                                                                       | chạy trực tiếp `node --test` trên danh sách file `*.test.js`, ghi log + sao TAP nếu có |
| Ghi `git-info.txt` (root, branch, commit, commit date, message, working tree)                                                                                                                        | tương đương                                                                            |
| Sinh `frontend-quality-report.md` (tổng hợp ESLint, bảng rule, rules of interest, interpretation, artifacts)                                                                                         | tương đương                                                                            |
| Exit 1 nếu lint hoặc frontend test lỗi                                                                                                                                                               | tương đương                                                                            |

## 9. Ghi chú

- Script `.ps1` phải lưu ở dạng UTF-8 **có BOM** để PowerShell 5.1 trên Windows đọc đúng tiếng Việt — file hiện đã có BOM.
- File chạy lần đầu trước khi sửa parameter collision (`$rulesOfInterest` trùng tên param `$RulesOfInterest`, khiến JSON summary lưu chuỗi thay vì mảng) đã bị loại bỏ khỏi `results/`; chỉ giữ lần chạy sau khi sửa.
- Cần `node` + `npm` và đã `npm install` trong `bookstore_fe` (ESLint, react-hooks plugin).
- Kết quả trên là lần chạy lại ngày 2026-12-30 trên commit `4037ae1` — không phải dữ liệu báo cáo cũ.

---

_Báo cáo lập từ lần chạy 2026-12-30 00:20:01 +07:00; commit `4037ae1ea9fbffa3ed3ed49579f2a316d57426cc`._

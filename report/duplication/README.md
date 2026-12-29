# Báo cáo mục 4.8 — Phân tích trùng lặp mã nguồn bằng jscpd (Phụ lục I)

## 0. Thông tin lần đo

| Thông tin    | Giá trị                                                                                                                                                                          |
| ------------ | -------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **Ngày đo**  | **2026-12-29** (23:01:27 – 23:01:28, +07:00; chạy lại qua script lúc 23:07 cho cùng kết quả)                                                                                                                                     |
| Commit đã đo | `4037ae1ea9fbffa3ed3ed49579f2a316d57426cc` (HEAD, nhánh `TranAnhHuy`)                                                                                                            |
| Working tree | DIRTY (62 mục chưa commit — gồm các thay đổi test/config của các mục 4.3–4.6)                                                                                                    |
| Công cụ      | jscpd 5.4.4 (`bookstore_fe/node_modules/.bin/jscpd`)                                                                                                                             |
| Lệnh đo      | Xem mục 2 (hoặc chạy `report\duplication\scripts\run-jscpd.ps1` / `.cmd`)                                                                                                        |
| Kết quả JSON | `results/jscpd-report.json`                                                                                                                                                      |
| Kết quả HTML | `results/jscpd-report.html`                                                                                                                                                      |
| Log chạy     | `logs/jscpd.log`                                                                                                                                                                 |
| Cấu hình     | `config/jscpd-config.json` (min-tokens 50, min-lines 5, format java/javascript/jsx/typescript/tsx; ignore node_modules, target, build, dist, coverage, CSS, Markdown, min.js, `*.test.js`) |

## 1. Kết luận đối chiếu yêu cầu gốc

| Nội dung yêu cầu                                 | Kết quả đối chiếu                                                                                                                                        |
| ------------------------------------------------ | -------------------------------------------------------------------------------------------------------------------------------------------------------- |
| `git log --all --oneline -G'jscpd'`              | **Không có commit nào** chứa từ `jscpd` trong lịch sử git (cấu hình và file kết quả chưa từng được commit)                                               |
| "Không có cấu hình hay file kết quả, chỉ có ảnh" | Có bản chạy cũ trên đĩa tại `reports/duplication/20261222_020250/` (JSON/HTML/MD, 22/12/2026, commit `6dfb5a5`) nhưng **untracked** — không có trong git |
| Chạy lại `npx jscpd` trên thư mục mã nguồn       | **Đã chạy ngày 2026-12-29** trên HEAD `4037ae1` — kết quả ở mục 3                                                                                        |

## 2. Lệnh đo (tái lập được)

Chạy từ thư mục gốc repo (PowerShell):

```powershell
$root = (Get-Location).Path
.\bookstore_fe\node_modules\.bin\jscpd `
  "$root\bookstore_be\src\main\java" `
  "$root\bookstore_fe\src" `
  --min-tokens 50 --min-lines 5 `
  --reporters "json,html,console" `
  --output "$root\report\duplication\results" `
  --ignore "**/node_modules/**,**/target/**,**/build/**,**/dist/**,**/coverage/**,**/*.css,**/*.md,**/*.min.js,**/*.test.js" `
  --format "java,javascript,jsx,typescript,tsx" `
  --absolute > ".\report\duplication\logs\jscpd.log" 2>&1
```

Tương đương `npx jscpd` (nếu chưa cài local: `cd bookstore_fe && npm install --save-dev jscpd`).

## 3. Kết quả lần đo 2026-12-29

### 3.1. Tổng hợp

| Chỉ số                    |    Giá trị |
| ------------------------- | ---------: |
| Files analyzed            |        219 |
| Clones found              |        214 |
| Duplicated lines          |      2.895 |
| Duplicated tokens         |     20.678 |
| Total lines               |     45.618 |
| Total tokens              |    254.137 |
| **Duplication % (lines)** | **6,35 %** |
| Duplication % (tokens)    |     8,14 % |
| Thời gian chạy            |     597 ms |

### 3.2. Theo format

| Format     | Files analyzed | Total lines | Total tokens |  Clones | Duplicated lines | Duplicated % | Duplicated tokens |    Token % |
| ---------- | -------------: | ----------: | -----------: | ------: | ---------------: | -----------: | ----------------: | ---------: |
| java       |            102 |       9.201 |       61.149 |      83 |              899 |       9,77 % |             8.799 |    14,39 % |
| javascript |             58 |       8.908 |       47.366 |      25 |              556 |       6,24 % |             2.808 |     5,93 % |
| jsx        |             59 |      27.509 |      145.622 |     106 |            1.440 |       5,23 % |             9.071 |     6,23 % |
| **Tổng**   |        **219** |  **45.618** |  **254.137** | **214** |        **2.895** |   **6,35 %** |        **20.678** | **8,14 %** |

### 3.3. Phạm vi phân tích

| Nguồn                                                        | Số file phát hiện |
| ------------------------------------------------------------ | ----------------: |
| Backend Java (`bookstore_be/src/main/java`)                  |               103 |
| Frontend JS/JSX/TS/TSX (`bookstore_fe/src`, trừ `*.test.js`) |               141 |
| Tổng file nguồn                                              |               244 |
| File jscpd thực sự phân tích (sau khi áp dụng format/ignore) |               219 |

### 3.4. Top 10 clone nặng nhất

|   # | Format     | Lines | Tokens | File A                                                                                           | File B                                                                                             |
| --: | ---------- | ----: | -----: | ------------------------------------------------------------------------------------------------ | -------------------------------------------------------------------------------------------------- |
|   1 | javascript |   120 |    296 | `bookstore_fe/src/components/user/cart/Cart/useCart.js:187-306`                                  | `bookstore_fe/src/components/user/checkout/Checkout/useCheckout.js:272-391`                        |
|   2 | javascript |    65 |    342 | `bookstore_fe/src/components/admin/promotions/AdminAddPromotion/useAdminAddPromotion.js:115-179` | `bookstore_fe/src/components/admin/promotions/AdminEditPromotion/useAdminEditPromotion.js:137-201` |
|   3 | javascript |    54 |    300 | `bookstore_fe/src/components/admin/promotions/AdminAddPromotion/useAdminAddPromotion.js:46-99`   | `bookstore_fe/src/components/admin/promotions/AdminEditPromotion/useAdminEditPromotion.js:67-120`  |
|   4 | jsx        |    42 |    416 | `bookstore_fe/src/components/manager/ManagerShippers.jsx:825-866`                                | `bookstore_fe/src/components/manager/ManagerShippers.jsx:934-975`                                  |
|   5 | javascript |    35 |     69 | `bookstore_fe/src/components/admin/promotions/AdminAddPromotion/useAdminAddPromotion.js:247-281` | `bookstore_fe/src/components/admin/promotions/AdminEditPromotion/useAdminEditPromotion.js:229-263` |
|   6 | jsx        |    34 |    138 | `bookstore_fe/src/components/admin/promotions/AdminAddPromotion/AdminAddPromotion.jsx:338-371`   | `bookstore_fe/src/components/admin/promotions/AdminEditPromotion/AdminEditPromotion.jsx:338-371`   |
|   7 | jsx        |    32 |     71 | `bookstore_fe/src/components/admin/promotions/AdminAddPromotion/AdminAddPromotion.jsx:16-47`     | `bookstore_fe/src/components/admin/promotions/AdminEditPromotion/AdminEditPromotion.jsx:16-47`     |
|   8 | jsx        |    31 |    337 | `bookstore_fe/src/components/manager/ManagerProducts.jsx:1153-1183`                              | `bookstore_fe/src/components/manager/ManagerProducts.jsx:1463-1493`                                |
|   9 | jsx        |    26 |    126 | `bookstore_fe/src/components/manager/ManagerProducts.jsx:647-672`                                | `bookstore_fe/src/components/manager/ManagerReviews.jsx:312-337`                                   |
|  10 | java       |    26 |    147 | `bookstore_be/src/main/java/com/kltn/bookstore_be/ordering/domain/Coupon.java:33-58`             | `bookstore_be/src/main/java/com/kltn/bookstore_be/ordering/domain/Promotion.java:30-55`            |

Danh sách đầy đủ 214 clone: `results/jscpd-report.json` (mục `duplicates`) và `results/jscpd-report.html`.

## 4. So sánh với bản đo cũ (22/12/2026, commit `6dfb5a5`)

| Chỉ số                | 22/12/2026 (`6dfb5a5`) | 29/12/2026 (`4037ae1`) |   Chênh lệch |
| --------------------- | ---------------------: | ---------------------: | -----------: |
| Files analyzed        |                    219 |                    219 |            0 |
| Clones                |                    214 |                    214 |            0 |
| Duplicated lines      |                  2.895 |                  2.895 |            0 |
| Total lines           |                 45.515 |                 45.618 |         +103 |
| Duplication % (lines) |                 6,36 % |                 6,35 % | −0,01 điểm % |
| Duplicated tokens     |                 20.678 |                 20.678 |            0 |
| Token %               |                 8,17 % |                 8,14 % | −0,03 điểm % |

Kết quả gần như giống hệt bản 22/12 — mã nguồn chính không đổi nhiều; khác biệt nhỏ đến từ vài dòng thêm trong `src/main` giữa 2 commit.

## 5. Kết luận

- Tỷ lệ trùng lặp đo được ngày **2026-12-29**: **6,35 % theo dòng** (2.895 / 45.618), **8,14 % theo token** (20.678 / 254.137).
- Phần lớn clone nằm ở frontend (jsx 106 clone, javascript 25 clone); backend java 83 clone, 9,77 % dòng trùng — chủ yếu là import/header giống nhau giữa các class (jscpd tính cả import).
- Đây là kết quả đo độ tương đồng nội bộ bằng jscpd, không phải kết luận về đạo văn; ngưỡng chấp nhận cần theo quy định của Khoa.
- **Lưu ý về git**: cả bản cũ `reports/duplication/20261222_020250/` lẫn bản mới `report/duplication/` đều **chưa được commit** — nếu cần bằng chứng trong git history, cần `git add` + commit thư mục này (và/hoặc `reports/duplication/`).

## 6. Tệp trong `report/duplication/`

```
report/duplication/
├── README.md                          (báo cáo này)
├── config/
│   └── jscpd-config.json              (cấu hình chạy: min-tokens, min-lines, format, ignore)
├── logs/
│   └── jscpd.log                      (log chạy jscpd đầy đủ, 214 clone)
├── results/
│   ├── jscpd-report.json              (kết quả JSON — 214 clone, statistics)
│   └── jscpd-report.html              (kết quả HTML xem trực quan)
└── scripts/
    ├── run-jscpd.ps1                  (chạy lại đo, PowerShell)
    └── run-jscpd.cmd                  (chạy lại đo, CMD)
```

## 7. Cách chạy lại

```powershell
# PowerShell
.\report\duplication\scripts\run-jscpd.ps1
# hoặc CMD
report\duplication\scripts\run-jscpd.cmd
```

Script tự dùng `bookstore_fe/node_modules/.bin/jscpd` nếu có, nếu không sẽ dùng `npx jscpd`; ghi lại `logs/jscpd.log`, `results/jscpd-report.json`, `results/jscpd-report.html`.

---

_Báo cáo lập ngày 2026-12-29 từ jscpd 5.4.4; commit `4037ae1ea9fbffa3ed3ed49579f2a316d57426cc`._

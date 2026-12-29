# Báo cáo mục 4.6 — Kiểm thử thủ công 215 kịch bản & 24 lỗi

## 0. Tóm tắt kết luận từ yêu cầu đối chiếu

| Nội dung                                  | Kết quả đối chiếu                                                                                                                                                                                                                            |
| ----------------------------------------- | -------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| 215 kịch bản thủ công, 24 lỗi             | **Không có trong kho lịch sử git** — `git log --all --oneline -- '*MANUAL_TEST_DEFECT_REPORT.md' '*BANG_6_3_KET_QUA_KIEM_THU.md'` trả **0 commit** (2 file chưa từng được commit)                                                            |
| Lệnh đã chạy                              | `git log --all --oneline -- '*MANUAL_TEST_DEFECT_REPORT.md' '*BANG_6_3_KET_QUA_KIEM_THU.md'` → (trống)                                                                                                                                       |
| 2 tệp hiện có trên đĩa (untracked)        | `bookstore_be/docs/MANUAL_TEST_DEFECT_REPORT.md`, `docs/BANG_6_3_KET_QUA_KIEM_THU.md`                                                                                                                                                        |
| Kết luận                                  | Theo chính báo cáo `MANUAL_TEST_DEFECT_REPORT.md` (trong repo thao tác hiện tại): **"Not verified from the available repository evidence"** — không có execution register/defect-tracker export nào để chứng minh 215/215 TC và 24/24 defect |
| Bằng chứng nào có thể tìm được trong repo | Danh sách 24 defect _có commit sửa_ (17 commit có mã TC trong commit message) — liệt kê ở mục 3; danh sách 215 kịch bản chỉ được nêu là "lưu trên Google Sheets ngoài repo" (`PHU_LUC_E_K_SO_LIEU.md` mục F.2–F.4)                           |

> Ghi chú ngày đo: lần chạy lại dữ liệu vào ngày **2026-12-29**, commit `4037ae1ea9fbffa3ed3ed49579f2a316d57426cc`; kiểm tra history của 2 file vào cùng ngày.

## 1. Lệnh đối chiếu

```powershell
git log --all --oneline -- '*MANUAL_TEST_DEFECT_REPORT.md' '*BANG_6_3_KET_QUA_KIEM_THU.md'
```

Kết quả: **rỗng** (không commit nào từng chạm 2 tệp này). Hai tệp nằm trong `bookstore_be/docs/` (bị `.gitignore` bỏ qua bởi mục `bookstore_be/docs/`) và `docs/` (tệp chưa track).

## 2. Kiểm tra 2 tệp trên đĩa

### 2.1. `bookstore_be/docs/MANUAL_TEST_DEFECT_REPORT.md`

- Trạng thái theo văn bản: **"Not verified from the available repository evidence."**
- Ghi rõ: **"The reported 215/215 manual test cases and 24/24 fixed defects cannot be confirmed from automated unit-test output. No manual execution register or defect-tracker export was available for this report."**
- Các yêu cầu bằng chứng: execution record + defect tracker/export cho từng test case (ID, expected, actual, execution date, pass/fail) và từng defect (ID, severity, fix reference, retest, closure).

### 2.2. `docs/BANG_6_3_KET_QUA_KIEM_THU.md`

- Bảng 6.3 ghi: **tỷ lệ khắc phục defect trong bộ 215 test case thủ công = 100% (24/24 defect phát hiện ban đầu đã vá lỗi; đạt 215/215 TC sau khắc phục)**.
- Dòng kiểm thử System/Functional: **"215/215 TC đạt sau khắc phục; 24/24 defect phát hiện ban đầu đã vá (thực hiện thủ công, 0% tự động)"**.
- File này cũng chưa từng có trong git history → số liệu 215/24 chỉ là số liệu báo cáo, không có bằng chứng lưu trữ trong repo.

### 2.3. `PHU_LUC_E_K_SO_LIEU.md` (untracked)

- Mục F.2: nhắc **"test thủ công 215 kịch bản TC01–TC215 được lưu trên Google Sheets ngoài repo"** (không có bản export trong repo).
- Mục F.4: liệt kê 17 defect có commit sửa kèm mã TC (DF-001…DF-017), 1 lỗi ESLint (DF-018), còn lại (DF-019) ghi chung "24 defect không gắn mã TC" không chi tiết.

## 3. Defect có bằng chứng commit sửa (17/24 — verify ngày 2026-12-29)

Các hash dưới đây đã kiểm tra tồn tại bằng `git cat-file -t` và xem `git show -s`:

| Mã     | TC    | Mô tả lỗi                                               | Mức    | Commit sửa (kiểm tra tồn tại) |      Ngày commit |
| ------ | ----- | ------------------------------------------------------- | ------ | ----------------------------- | ---------------: |
| DF-001 | TC129 | Không cho chọn/đổi shipper khi đơn đang giao (shipping) | Medium | `f614063`                     | 2026-10-16 13:32 |
| DF-002 | TC131 | Không đổi được shipper khi đơn đã giao (delivered)      | Medium | `65fbf20`                     | 2026-10-16 13:37 |
| DF-003 | TC133 | Không đổi được shipper khi đơn đã hủy (cancelled)       | Medium | `eca250a`                     | 2026-10-16 20:55 |
| DF-004 | TC142 | Độ dài tối thiểu SĐT khi Admin thêm người dùng          | Medium | `711341b`                     | 2026-10-16 21:26 |
| DF-005 | TC143 | Độ dài tối đa SĐT khi tạo user                          | Medium | `ee58626`                     | 2026-10-16 21:47 |
| DF-006 | TC144 | Chặn SĐT chứa khoảng trắng (tạo user)                   | Medium | `20cae6c`                     | 2026-10-16 23:05 |
| DF-007 | TC145 | Chặn SĐT chứa ký tự đặc biệt (tạo user)                 | Medium | `d6e13d0`                     | 2026-10-16 23:15 |
| DF-008 | TC146 | Chặn tạo user trùng SĐT                                 | High   | `96d3ec5`                     | 2026-10-21 20:25 |
| DF-009 | TC152 | Chặn tạo user mật khẩu chứa khoảng trắng                | Medium | `474c755`                     | 2026-10-21 20:30 |
| DF-010 | TC163 | Độ dài tối thiểu SĐT khi Admin cập nhật user            | Medium | `aa3b97a`                     | 2026-10-21 20:37 |
| DF-011 | TC164 | Độ dài tối đa SĐT khi cập nhật user                     | Medium | `3a613fd`                     | 2026-10-21 20:52 |
| DF-012 | TC165 | Chặn SĐT chứa chữ cái khi cập nhật user                 | Medium | `6a4f3bc`                     | 2026-10-21 21:08 |
| DF-013 | TC166 | Chặn SĐT chứa ký tự đặc biệt khi cập nhật user          | Medium | `ea31831`                     | 2026-10-21 23:06 |
| DF-014 | TC167 | Chặn SĐT chứa khoảng trắng khi cập nhật user            | Medium | `bf4026d`                     | 2026-10-21 23:08 |
| DF-015 | TC168 | Chặn cập nhật user trùng SĐT                            | High   | `92993bd`                     | 2026-10-21 23:23 |
| DF-016 | TC182 | Chặn chương trình KM có thời gian bắt đầu trong quá khứ | Medium | `a2a72e8`                     | 2026-10-22 00:52 |
| DF-017 | TC183 | Chặn giá trị giảm giá KM vượt quá giá trị sản phẩm      | High   | `aaeba3d`                     | 2026-10-22 02:31 |

**Ghi chú:** 17 defect có commit sửa (kèm message `fix(...)` + mã TC); báo cáo ghi 24/24. **7 defect còn lại không có commit sửa nào chứa mã TC** trong lịch sử — không đối chiếu được. Không tìm thấy bản export Google Sheets / execution record / defect tracker trong repo hoặc trên máy.

## 4. Chạy lại phần kiểm thử _tự động_ liên quan (minh chứng kèm ngày 2026-12-29)

Các bộ test tự động không thay thế được kịch bản thủ công nhưng là bằng chứng chạy lại được trên cùng commit:

| Bộ                           | Lệnh                                                      | Kết quả                                                                                             | Log                           |
| ---------------------------- | --------------------------------------------------------- | --------------------------------------------------------------------------------------------------- | ----------------------------- |
| Backend (JUnit 5 + Surefire) | `.\mvnw.cmd -B clean test` (MySQL local `bookstore_test`) | **332/332 pass, 0 failures, 0 errors, 0 skipped**; 37 bộ; BUILD SUCCESS (58,344 s, 22:48:08 +07:00) | `logs/backend-mvn-test.log`   |
| Frontend (Node Test Runner)  | `node --test src/**/*.test.js` trong `bookstore_fe`       | **47/47 pass**, 0 fail/cancel/skip, 463,96 ms                                                       | `logs/frontend-node-test.log` |

- Backend: `Database JDBC URL [jdbc:mysql://localhost:3306/bookstore_test?useSSL=false&...]`.
- Frontend: Node v25.9.0, npm 11.12.1.

> Đây là số liệu kèm ngày chạy, không phải kết quả của bộ 215 kịch bản thủ công (thiếu execution record).

## 5. Bằng chứng còn thiếu (cần bổ sung để ĐẠT)

1. **File kịch bản TC01–TC215** dạng có thể commit được (CSV/Markdown export từ Google Sheets) — hiện chỉ tham chiếu ngoài repo.
2. **Danh sách lỗi 24 defect** đầy đủ (đủ 24, có ID/mức/ngày/fix/retest/đóng) — hiện chỉ 17 defect đối chiếu được bằng commit.
3. **Ảnh chụp hoặc log thực thi gốc** của từng kịch bản thủ công (screenshot trình duyệt, log server...) — hiện không có ảnh/log nào trong `report/`/`uploads/`.
4. Bản export defect tracker (Jira/GitHub Issues/Sheets) đối chiếu 24/24 và 215/215.

## 6. Tệp trong `report/manual_test/`

```
report/manual_test/
├── README.md                         (báo cáo này)
├── logs/
│   ├── backend-mvn-test.log         (log Maven clean test, 332/332)
│   └── frontend-node-test.log       (log Node test runner, 47/47)
└── scripts/
    ├── check-manual-test-evidence.ps1  (đối chiếu git history + evidence)
    └── run-all-tests.cmd               (chạy lại BE + FE tests)
```

## 7. Cách chạy lại

```powershell
# 1. Đối chiếu bằng chứng: check git history 2 file, có/không record, resolve defect commits
.\report\manual_test\scripts\check-manual-test-evidence.ps1

# 2. Chạy lại backend + frontend tests (cùng lệnh đã dùng cho mục 4.6)
$env:TEST_DB_PASSWORD = '<mat khau MySQL>'
.\report\manual_test\scripts\run-all-tests.cmd
```

## 8. Kết luận cho mục 4.6

- Số **215 kịch bản / 24 lỗi** hiện **chưa có bằng chứng trong git** (2 tệp báo cáo chưa từng được commit, không có execution record, không có ảnh/log thực thi gốc).
- Các con số chỉ xuất hiện ở báo cáo tĩnh; chỉ **17/24** defect đối chiếu được bằng commit sửa đã được xác minh tồn tại.
- Để báo cáo đạt yêu cầu, cần bổ sung nguồn dữ liệu Google Sheets (TC01–TC215) + defect tracker + screenshot/log thực thi gốc vào repo.

---

_Báo cáo lập ngày 2026-12-29; commit `4037ae1ea9fbffa3ed3ed49579f2a316d57426cc`._

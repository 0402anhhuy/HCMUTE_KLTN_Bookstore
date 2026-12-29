# Báo cáo mục 4.5 — Bằng chứng SLA (Luồng 79 tính năng)

## 0. Thông tin lần đo mới

| Thông tin                   | Giá trị                                                                                                                                                                   |
| --------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **Ngày đo** | **2026-12-29** (23:12:28 – 23:13:06, +07:00) |
| Commit đã đo                | `4037ae1ea9fbffa3ed3ed49579f2a316d57426cc` (HEAD `TranAnhHuy`, merge 2026-12-29 21:53:41)                                                                                 |
| Lệnh chạy                   | `.\mvnw.cmd -B test -Dtest=PerformanceSlaBenchmarkTest` (trong `bookstore_be`)                                                                                            |
| Môi trường đo               | Apache Maven 3.9.16, Java 21, JUnit 5, MySQL 8.0.45 **local** — `jdbc:mysql://localhost:3306/bookstore_test?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true` |
| Cấu hình test               | `bookstore_be/src/test/resources/application-test.properties` (override bằng biến `TEST_DB_URL/USERNAME/PASSWORD/DRIVER`)                                                 |
| Thời gian build             | 37,804 s (test elapsed 24,11 s)                                                                                                                                           |
| **Kết quả**                 | `Tests run: 79, Failures: 0, Errors: 0, Skipped: 0` — **BUILD SUCCESS**                                                                                                   |
| Tỷ lệ đạt SLA (<= 3.000 ms) | **79/79 (100 %)**                                                                                                                                                         |
| Trung bình                  | **39,35 ms**                                                                                                                                                              |
| Nhanh nhất / lâu nhất       | **4 ms / 726 ms**                                                                                                                                                         |
| Ngưỡng cam kết              | 3000 ms cho cả 79 CN (cột "Cam kết SLA (ms)" = 3000 trong CSV)                                                                                                            |

### Tệp bằng chứng mới

| Tệp                                                                  | Mô tả                                                                        |
| -------------------------------------------------------------------- | ---------------------------------------------------------------------------- |
| `logs/sla-benchmark-test.log`                                        | Log Maven đầy đủ (79 test, BUILD SUCCESS, JDBC URL local)                    |
| `results/TEST-com.kltn.bookstore_be.PerformanceSlaBenchmarkTest.xml` | Surefire XML của lần chạy (79 testcase, 0 fail)                              |
| `results/benchmark_sla_data.csv`                                     | Bảng 79 CN sinh bởi test lần này (giá trị phản hồi tương ứng)                |
| `results/BENCHMARK_SLA_REPORT.md`                                    | Báo cáo Markdown do test sinh kèm (thời điểm kiểm chuẩn 2026-12-29 23:13:03) |

## 1. Đối chiếu tình trạng cũ (theo yêu cầu gốc)

| Nội dung                                                                          | Kết quả đối chiếu                                                                                                                                                                                                                                                                                                                                                                       |
| --------------------------------------------------------------------------------- | --------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| `git show cb6aa46 --stat`                                                         | Commit `cb6aa46` (2026-11-18, "Performance test …") **xóa 2 tệp** `docs/BENCHMARK_SLA_REPORT.md` (delete mode) và `docs/benchmark_sla_data.csv` (delete mode), đồng thời sửa `PerformanceSlaBenchmarkTest.java`; commit cha `f9bd1f7` ("restore performance test") khôi phục lại `docs/BENCHMARK_SLA_REPORT.md`, `benchmark_sla_data.csv`, `PerformanceSlaBenchmarkTest.java` cùng ngày |
| `git log --all --oneline -- '*BENCHMARK_SLA_REPORT.md' '*benchmark_sla_data.csv'` | 3 commit: `cb6aa46` (xóa), `f9bd1f7` (restore), `4067ed7` (xóa lần nữa) — 2 tệp hiện **không còn trong git HEAD** và chỉ tồn tại untracked ở `bookstore_be/docs/` (chưa từng được commit lại)                                                                                                                                                                                           |
| Bằng chứng cũ còn khôi phục được                                                  | 2 tệp bản **trước khi xóa ngày 18/11** lấy từ `cb6aa46^`: `results/original-cb6aa46-pre-delete_BENCHMARK_SLA_REPORT.md` và `results/original-cb6aa46-pre-delete_benchmark_sla_data.csv` (bản số liệu cũ: 79 CN, trung bình 238,52 ms, nhanh nhất 0 ms, lâu nhất 1008 ms)                                                                                                                |
| Test cần MySQL                                                                    | `PerformanceSlaBenchmarkTest` dùng Spring Boot test (boot lên context, gọi API thật trong bộ test) → chạy được khi MySQL local `bookstore_test` sẵn sàng (lần trước thiếu MySQL là 80 lỗi)                                                                                                                                                                                              |

## 2. So sánh số liệu: bản cũ 18/11 vs bản mới 29/12

| Chỉ số                               | Cũ (cb6aa46^, 18/11/2026) |            Mới (HEAD `4037ae1`, 29/12/2026) |
| ------------------------------------ | ------------------------: | ------------------------------------------: |
| Số CN đo được                        |                        79 |                                          79 |
| Trung bình                           |                 238,52 ms |                                    39,35 ms |
| Nhanh nhất                           |                      0 ms |                                        4 ms |
| Lâu nhất                             |                   1008 ms |                                      726 ms |
| Đạt SLA <= 3000 ms                   |                     79/79 |                                       79/79 |
| Số dòng dữ liệu khác nhau (CN1–CN79) |                         — | 76/79 giá trị ms thay đổi |

> Trên máy đo lại ngày 29/12, toàn bộ 79 CN đều nhanh hơn ngưỡng rất lớn (toàn bộ <= 726 ms); các thay đổi so với bản 18/11 phản ánh môi trường đo mới (MySQL local, JVM nóng trong cùng test) và mã nguồn đã thay đổi; cần dùng số liệu ngày 29/12 khi nộp báo cáo.

## 3. Chi tiết lỗi/chênh lệch đáng chú ý

- 3 CN có giá trị phản hồi **không đổi** so với bản 18/11 (giữ nguyên thứ tự đạt ngưỡng).
- Các CN chậm nhất lần này: CN1 Đăng ký tài khoản 726 ms, CN3 Đăng nhập (JWT) 577 ms; CN4 Quên mật khẩu 51 ms; CN2 Xác thực OTP 30 ms.
- Không có CN nào vượt quá 3.000 ms; không có test `@Disabled`.

## 4. Cách chạy lại

Script `report\benchmark_sla\scripts\run-sla-benchmark.cmd` hoặc `.ps1`:

```powershell
$env:TEST_DB_PASSWORD = '<mat khau MySQL cua ban>'
.\report\benchmark_sla\scripts\run-sla-benchmark.ps1
```

Script sẽ chạy `mvnw -B test -Dtest=PerformanceSlaBenchmarkTest`, ghi log `logs\sla-benchmark-test.log`, sao lại XML Surefire + CSV + MD vào `results\`, và tự tính lại số liệu tổng hợp (số test, trung bình/nhanh nhất/lâu nhất, số CN đạt SLA). Có tham số `-DbPassword`, `-DbUrl`, `-DbUsername` để ghi đè.

Lưu ý: **không commit mật khẩu**; script đọc từ biến môi trường `TEST_DB_PASSWORD` (hoặc nhận qua tham số).

## 5. Tệp trong `report/benchmark_sla/`

```
report/benchmark_sla/
├── README.md
├── config/
│   └── application-test.current.properties   (bản sao application-test.properties, đã lọc mật khẩu; dùng cho MySQL local)
├── logs/
│   └── sla-benchmark-test.log                    (log Maven 79/79)
├── scripts/
│   ├── run-sla-benchmark.ps1                     (chạy lại + tổng hợp)
│   └── run-sla-benchmark.cmd                     (chạy lại đơn giản)
└── results/
    ├── TEST-com.kltn.bookstore_be.PerformanceSlaBenchmarkTest.xml
    ├── benchmark_sla_data.csv                    (kết quả 29/12)
    ├── BENCHMARK_SLA_REPORT.md                   (báo cáo do test sinh, 29/12)
    ├── original-cb6aa46-pre-delete_BENCHMARK_SLA_REPORT.md   (khôi phục bản 18/11)
    └── original-cb6aa46-pre-delete_benchmark_sla_data.csv    (khôi phục bản 18/11)
```

---

_Báo cáo lập ngày 2026-12-29; commit `4037ae1ea9fbffa3ed3ed49579f2a316d57426cc`._

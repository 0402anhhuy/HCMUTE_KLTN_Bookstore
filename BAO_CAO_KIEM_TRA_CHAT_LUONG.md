# Báo cáo kiểm tra chất lượng mã nguồn

## Thông tin lần chạy

- **Ngày chạy:** 12/12/2026
- **Revision HEAD:** `38a33cc`
- **Tình trạng working tree:** Có thay đổi chưa commit; kết quả dưới đây phản ánh working tree tại thời điểm chạy, trừ mục Gitleaks HEAD.
- **Số tệp tracked tại HEAD:** 361
- **Môi trường:** Windows PowerShell, Node.js 25.9.0, npm 11.12.1, JDK 21.0.9

## Kết quả tổng hợp

| Tiêu chí / Metric | Công cụ | Ngưỡng cam kết | Kết quả thực tế |
|---|---|---:|---|
| Lỗi và cảnh báo Frontend (`no-unused-vars`, `no-undef`, `react-hooks`, `react-refresh`) | ESLint 10.15.0 (`npm run lint`) | 0 lỗi, 0 cảnh báo | **0 lỗi, 1 cảnh báo** (chạy lại 22/12/2026; cảnh báo `react-hooks/exhaustive-deps`) |
| Cảnh báo biên dịch Java, gồm kiểm tra generic | `javac` JDK 21 qua Maven, `-Xlint:unchecked,rawtypes` | 0 lỗi, 0 cảnh báo | **0 lỗi, 0 cảnh báo** |
| Phát hiện bytecode Priority 1 và nhóm `BAD_PRACTICE` / `STYLE` | SpotBugs 4.8.6.6 | 0 phát hiện theo tiêu chí | **161 tổng phát hiện; Priority 1: 0; `BAD_PRACTICE` / `STYLE`: 0** |
| Tuân thủ Checkstyle với Google Checks | Maven Checkstyle Plugin 3.6.0; Checkstyle engine 9.3 | 0 lỗi | **0 lỗi, 5.810 cảnh báo**, trong đó 3.928 cảnh báo indent |
| Vệ sinh log và xử lý ngoại lệ | `rg` trên `src/main/java` | 0 phát hiện | **19 kết quả:** `System.out` 16, `System.err` 3; `printStackTrace()` 0; khối `catch` rỗng 0 |
| Secret trong repository | Gitleaks 8.30.1 | 0 secret active | **Working tree: 7 phát hiện** (`.env`, `application.properties`, test properties — cần phân loại và rotate); quét git history phát hiện secret trong các commit trước khi `.env` được ignore |

## Chi tiết và phạm vi

### Frontend

Lệnh chạy:

```powershell
Set-Location .\bookstore_fe
npm run lint -- --max-warnings=0
```

Hai lỗi `no-undef` báo `process` chưa được định nghĩa trong
`vite.config.js`; một cảnh báo `react-hooks/exhaustive-deps` báo thiếu
dependency `name` trong `CustomSelect.jsx`. Lệnh kết thúc với mã lỗi do có lỗi
ESLint.

### Java compiler

Lệnh chạy:

```powershell
Set-Location .\bookstore_be
.\mvnw.cmd -B clean compile "-Dmaven.compiler.showWarnings=true" "-Dmaven.compiler.compilerArgs=-Xlint:unchecked,rawtypes"
```

Biên dịch 103 tệp Java thành công với `--release 21`; không có lỗi hoặc cảnh
báo compiler trong output.

### Checkstyle

Chạy Maven Checkstyle Plugin 3.6.0 với `google_checks.xml` từ bản Checkstyle
9.3. Repository chưa có cấu hình Checkstyle hoặc file Google Checks được quản
lý trong mã nguồn. Kết quả thô có 5.810 vi phạm mức `warning`, trong đó 3.928
thông báo liên quan indent. Đây là cấu hình Google Checks mặc định, không có
suppression/quy tắc điều chỉnh riêng cho convention 4 spaces của dự án; vì vậy
kết quả này không tương đương một lần chạy với cấu hình nghiệm thu tùy chỉnh.

### Log và exception

Lệnh rà soát:

```powershell
rg -n 'System\.(out|err)|printStackTrace\s*\(' .\bookstore_be\src\main\java -g '*.java'
rg -n -U 'catch\s*\([^)]*\)\s*\{\s*\}' .\bookstore_be\src\main\java -g '*.java'
```

Đây là số lần khớp mẫu trên mã nguồn production, không phải số tệp duy nhất.
Các khớp cần được xem xét thủ công trước khi kết luận đó là phát hiện thực.

### Gitleaks

Đã quét riêng archive của HEAD và working tree; bật `--redact`, không đưa giá
trị khớp vào báo cáo này. HEAD gồm 361 tệp tracked và không có phát hiện tại thời điểm quét HEAD. Lượt
quét working tree mới nhất (22:11 ngày 12/12/2026) quét khoảng 6,52 MB và có 6
phát hiện; cần phân loại false positive hay secret thật trước khi gọi là
“active”. Không lưu giá trị secret vào tài liệu.

### SpotBugs

Chạy:

```powershell
Set-Location .\bookstore_be
.\mvnw.cmd -B com.github.spotbugs:spotbugs-maven-plugin:4.8.6.6:spotbugs
```

Lượt chạy hoàn tất thành công sau khi tải dependency Maven. Báo cáo XML có 161
phát hiện tổng cộng; lọc theo Priority 1 và hai nhóm `BAD_PRACTICE` / `STYLE`
đều bằng 0.

## Cập nhật kiểm thử Backend (14/12/2026)

Lệnh chạy:

```powershell
Set-Location .\bookstore_be
.\mvnw.cmd -B test '-Dtest=!BookstoreBeApplicationTests,!PerformanceSlaBenchmarkTest'
```

Kết quả lần chạy lúc 21:55 (+07:00), với JDK 21.0.9:

- **150 test chạy; 0 failure, 0 error, 0 skipped; BUILD SUCCESS.**
- Đây là kết quả của tập test được chọn bởi lệnh trên, không phải 206 test và
  không bao gồm benchmark SLA.
- Log có cảnh báo Mockito về dynamic agent và thông báo lỗi SMTP/API trong
  `MailServiceTest`; chúng không làm lần chạy này thất bại.

**Lưu ý môi trường:** log ghi không có active profile (dùng `default`) và có
thông báo thực thi schema migration cùng DataSeeder. Vì vậy, cần xác nhận
datasource của lần chạy là database test riêng trước khi xem đây là bằng chứng
cho một lần kiểm thử cô lập hoặc chạy lại. Không đưa mật khẩu sinh tạm thời từ
log vào tài liệu.

## Cập nhật metric kiểm thử (22/12/2026)

Các kết quả chi tiết được tách theo từng report:

| Metric | Kết quả hiện có | Báo cáo |
|---|---|---|
| Backend automated tests | **322/322 pass** theo Surefire XML: 242 unit test (32 suite) + 79 SLA benchmark + 1 context test (`BookstoreBeApplicationTests`), 0 failures, 0 errors, 0 skipped | [BACKEND_TEST_REPORT.md](./bookstore_be/docs/BACKEND_TEST_REPORT.md) |
| Backend JaCoCo (line coverage) | **83,85%** (2694 / 3213 dòng, 88 class) — vượt ngưỡng 80,91% | [BACKEND_JACOCO_REPORT.md](./bookstore_be/docs/BACKEND_JACOCO_REPORT.md) |
| Frontend automated tests | 47/47 pass trên 13 test file | [FRONTEND_TEST_REPORT.md](./bookstore_fe/FRONTEND_TEST_REPORT.md) |
| Frontend coverage | All modules: 74,22% line; subset 8 module logic: 91,57% line (số 82,50% là số lịch sử Task 2, cần xác minh phạm vi 8 module) | [FRONTEND_COVERAGE_REPORT.md](./bookstore_fe/FRONTEND_COVERAGE_REPORT.md) |
| Manual test và defect | Chưa xác minh; cần execution record và defect tracker | [MANUAL_TEST_DEFECT_REPORT.md](./bookstore_be/docs/MANUAL_TEST_DEFECT_REPORT.md) |
| SLA benchmark | **79/79 đạt (100%)**, trung bình **527,65 ms**, min 5 ms, max 2.378 ms, 0 API vượt ngưỡng 3.000 ms | [BENCHMARK_SLA_REPORT.md](./bookstore_be/docs/BENCHMARK_SLA_REPORT.md) |
| Controller / API slice (@WebMvcTest) | Đã bổ sung unit-slice controller test (`AuthControllerTest`, `UserControllerTest`, `ReviewControllerTest`, `PublisherCategoryControllerTest`, `GlobalExceptionHandlerTest2`, `CommonControllersTest`) — phủ các nhánh 200/400/403/404/413/500 | các test mới trong `src/test/java` |
| Integration / Context (@SpringBootTest) | **ĐẠT**: 1 suite context (`BookstoreBeApplicationTests`) — 1/1 pass sau khi cấu hình TiDB cloud trong `application-test.properties` | `15_integration_context.sh` |
| Performance / SLA (PerformanceSlaBenchmarkTest) | **79/79 pass** (CN1–CN79), đường dẫn API đã đồng bộ về `/api/v1/...`; lần chạy 22/12/2026 | `16_performance_sla_tests.sh` |
| DataSeeder / Common controllers | Đã bổ sung `DataSeederTest` (9 test, phủ 100% DataSeeder 498 dòng) và `CommonControllersTest` (Health/AdminAudit/UploadController) | các test mới trong `src/test/java` |

Lưu ý: Frontend được đo với Node.js 25.9.0 trong khi CI dùng Node.js 22.
Số Frontend 82,50% chưa tái tạo được từ repo (hiện đo 74,22% toàn bộ / 91,57%
8 module logic); cần xác minh lại phạm vi Task 2. Các số liệu khảo sát 44 người
(3,75 → 4,47; 86,67%) chưa có file dữ liệu thô `survey.csv` trong repo nên chưa
chạy lại được `check_survey_scores.sh`.

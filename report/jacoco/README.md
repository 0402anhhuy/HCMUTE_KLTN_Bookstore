# Báo cáo JaCoCo Backend (4.4)

## Thông tin lần đo

| Thông tin                  | Giá trị                                                                                                                                        |
| -------------------------- | ---------------------------------------------------------------------------------------------------------------------------------------------- |
| **Ngày đo**                | **2026-12-29** (22:19:42 – 22:20:37, +07:00)                                                                                                   |
| Commit đã đo               | `4037ae1ea9fbffa3ed3ed49579f2a316d57426cc` (HEAD, merge nhánh `TranAnhHuy`)                                                                    |
| Thay đổi cục bộ kèm lần đo | `bookstore_be/src/test/java/.../common/CommonControllersTest.java` (sửa 2 test UploadController dùng PNG magic bytes hợp lệ — chưa commit)     |
| Lệnh đo                    | `./mvnw.cmd org.jacoco:jacoco-maven-plugin:0.8.12:prepare-agent test org.jacoco:jacoco-maven-plugin:0.8.12:report` (chạy trong `bookstore_be`) |
| Môi trường                 | Apache Maven 3.9.16, Java 21.0.9, JaCoCo 0.8.12, MySQL 8.0.45 local (`bookstore_test`)                                                         |
| Kết quả test               | **332 tests, 0 Failures, 0 Errors, 0 Skipped** trên 37 bộ — BUILD SUCCESS (55,04 s)                                                            |
| Tệp execution data         | `bookstore_be/target/jacoco.exec`                                                                                                              |
| Báo cáo JaCoCo             | `bookstore_be/target/site/jacoco/` (`jacoco.csv`, `jacoco.xml`, `index.html`)                                                                  |

> Lưu ý về SHA: câu hỏi gốc nói "11 tệp test thêm 22/12". Tại HEAD hiện tại (`4037ae1`) mã nguồn đã tiến thêm nhiều commit so với lần đo 20/12; repo hiện có **38 tệp test**, 332 test. Số đo dưới đây là số mới nhất, ghi rõ ngày đo **2026-12-29**.

## 1. Tổng quan coverage

| Chỉ số      | Covered |  Total |    Coverage |
| ----------- | ------: | -----: | ----------: |
| Line        |   2.736 |  3.254 | **84,08 %** |
| Branch      |     904 |  1.457 |     62,05 % |
| Method      |     344 |    414 |     83,09 % |
| Instruction |  12.777 | 15.074 |     84,76 % |

- Tổng số class phân tích: **88**
- Ngưỡng cam kết line coverage: **>= 70 %**
- **Kết quả: ĐẠT — 84,08 % ≥ 70 %** (kế thừa số liệu yêu cầu gốc 83,85 %, sau lần đo mới đạt 84,08 %).
- Lệnh kiểm chứng: `git log --all --oneline -G'jacoco'` → **không có commit nào** kết quả; `pom.xml` không cấu hình plugin JaCoCo (bằng `git grep` trên HEAD), nên mọi lần đo phải chạy full goal trên dòng lệnh như bên trên (hoặc dùng script kèm theo).

## 2. Coverage theo package

| Package                                             | Classes | Line Covered | Line Total |   Line % | Branch % | Method % | Instruction % |
| --------------------------------------------------- | ------: | -----------: | ---------: | -------: | -------: | -------: | ------------: |
| `com.kltn.bookstore_be`                             |       1 |           19 |         28 |  67,86 % | 100,00 % |  60,00 % |       63,97 % |
| `com.kltn.bookstore_be.audit.application`           |       1 |           20 |         20 | 100,00 % | 100,00 % |      100,00 % |
| `com.kltn.bookstore_be.audit.domain`                |       1 |            2 |          2 | 100,00 % |      n/a | 100,00 % |      100,00 % |
| `com.kltn.bookstore_be.audit.presentation`          |       1 |            3 |          3 | 100,00 % |      n/a | 100,00 % |      100,00 % |
| `com.kltn.bookstore_be.catalog.application`         |       4 |          324 |        365 |  88,77 % |  68,22 % |  84,75 % |       88,53 % |
| `com.kltn.bookstore_be.catalog.domain`              |       8 |           23 |         59 |  38,98 % |  40,00 % |  50,00 % |       60,25 % |
| `com.kltn.bookstore_be.catalog.infrastructure`      |       1 |          498 |        498 | 100,00 % |  98,33 % | 100,00 % |      100,00 % |
| `com.kltn.bookstore_be.catalog.presentation`        |       3 |           59 |        129 |  45,74 % |  22,73 % |  70,37 % |       48,33 % |
| `com.kltn.bookstore_be.common`                      |      11 |          180 |        219 |  82,19 % |  59,63 % |  82,93 % |       84,90 % |
| `com.kltn.bookstore_be.config`                      |       1 |            5 |          7 |  71,43 % |      n/a | 100,00 % |       66,67 % |
| `com.kltn.bookstore_be.identity.application`        |       3 |          143 |        196 |  72,96 % |  53,26 % |  73,08 % |       69,97 % |
| `com.kltn.bookstore_be.identity.domain`             |       5 |           19 |         20 |  95,00 % |  50,00 % | 100,00 % |       96,63 % |
| `com.kltn.bookstore_be.identity.infrastructure`     |       4 |           95 |         98 |  96,94 % |  75,00 % |  95,24 % |       96,14 % |
| `com.kltn.bookstore_be.identity.presentation`       |       3 |          113 |        113 | 100,00 % |  92,31 % | 100,00 % |       99,81 % |
| `com.kltn.bookstore_be.notification.application`    |       2 |           43 |         49 |  87,76 % |  64,29 % |  77,78 % |       87,73 % |
| `com.kltn.bookstore_be.notification.domain`         |       2 |            2 |          5 |  40,00 % |      n/a |  50,00 % |       82,50 % |
| `com.kltn.bookstore_be.notification.infrastructure` |       2 |            7 |         17 |  41,18 % |  25,00 % |  66,67 % |       52,31 % |
| `com.kltn.bookstore_be.ordering.application`        |       6 |          698 |        881 |  79,23 % |  55,59 % |  84,85 % |       79,75 % |
| `com.kltn.bookstore_be.ordering.domain`             |      14 |           16 |         47 |  34,04 % |   0,00 % |  57,14 % |       69,57 % |
| `com.kltn.bookstore_be.ordering.presentation`       |       6 |          230 |        232 |  99,14 % |  84,04 % | 100,00 % |       99,32 % |
| `com.kltn.bookstore_be.payment.application`         |       1 |           63 |         79 |  79,75 % |  50,00 % |  60,00 % |       74,47 % |
| `com.kltn.bookstore_be.payment.domain`              |       2 |            4 |          4 | 100,00 % |      n/a | 100,00 % |      100,00 % |
| `com.kltn.bookstore_be.payment.infrastructure`      |       1 |           64 |         70 |  91,43 % |  88,00 % |  87,50 % |       96,26 % |
| `com.kltn.bookstore_be.payment.presentation`        |       1 |            5 |          8 |  62,50 % |  50,00 % | 100,00 % |       52,50 % |
| `com.kltn.bookstore_be.review.application`          |       1 |           68 |         68 | 100,00 % |  90,00 % |  80,00 % |       96,13 % |
| `com.kltn.bookstore_be.review.domain`               |       2 |            2 |          6 |  33,33 % |   0,00 % |  50,00 % |       60,00 % |
| `com.kltn.bookstore_be.review.presentation`         |       1 |           31 |         31 | 100,00 % | 100,00 % |      100,00 % |

## 3. Class có nhiều dòng chưa phủ nhất

| Package                       | Class                          | Line Covered | Line Missed | Branch Missed |
| ----------------------------- | ------------------------------ | -----------: | ----------: | ------------: |
| `ordering.application`        | `OrderService`                 |          439 |         161 |           196 |
| `catalog.presentation`        | `ProductController`            |           26 |          70 |            17 |
| `identity.application`        | `UserService`                  |          118 |          53 |            43 |
| `catalog.application`         | `ProductService`               |          225 |          39 |            51 |
| `ordering.application`        | `PromotionService`             |          139 |          20 |            47 |
| `common`                      | `GlobalExceptionHandler`       |           17 |          17 |             8 |
| `catalog.domain`              | `Product`                      |           14 |          16 |            10 |
| `payment.application`         | `PaymentService`               |           63 |          16 |            24 |
| `ordering.domain`             | `Order`                        |            0 |          12 |            10 |
| `catalog.domain`              | `Publisher`                    |            0 |          12 |             6 |
| `notification.infrastructure` | `NotificationWebSocketHandler` |            4 |          10 |             3 |
| `common`                      | `RedisConfig`                  |            0 |           9 |             0 |

## 4. Tương quan với số liệu báo cáo cũ

| Chỉ số               | Cũ (20/12, commit `6dfb5a5`, 322 test) | Mới (29/12, commit `4037ae1`, 332 test) |      Chênh lệch |
| -------------------- | -------------------------------------: | --------------------------------------: | --------------: |
| Line coverage        |                  83,85 % (2.694/3.213) |                   84,08 % (2.736/3.254) |    +0,23 điểm % |
| Branch coverage      |                    60,35 % (822/1.362) |                     62,05 % (904/1.457) |    +1,70 điểm % |
| Method coverage      |                      83,21 % (342/411) |                       83,09 % (344/414) |    −0,12 điểm % |
| Instruction coverage |                82,96 % (12.224/14.734) |                 84,76 % (12.777/15.074) |    +1,80 điểm % |
| Số class             |                                     88 |                                      88 |               0 |
| Số test đã chạy      |                            322 (34 bộ) |                             332 (37 bộ) | +10 test, +3 bộ |

## 5. Ghi chú về lần chạy

- Lần chạy đầu tiên (ngày 29/12, 22:07–22:08) thất bại do 2 test trong `CommonControllersTest` (`uploadController_cloudinaryConfigured_returnsCloudUrl`, `uploadController_localFallback_savesFileAndReturnsUrl`) đã dùng dữ liệu `byte[]{1,2,3}` — không đúng chữ ký file PNG mà `UploadController` mới kiểm tra (magic bytes). Đã sửa 2 test dùng chữ ký PNG hợp lệ, sau đó chạy lại thành công (332/332).
- Test `BookstoreBeApplicationTests` (context integration) vẫn pass với MySQL `bookstore_test`; các unit test dùng Mockito không kết nối DB.
- Lệnh đo đã dùng `prepare-agent` (agent JVM) + `test` + `report`; không cần cấu hình plugin trong `pom.xml`.

## 6. Tệp trong thư mục này

```
report/jacoco/
├── README.md                         (báo cáo này)
├── logs/
│   └── jacoco-test.log               (log Maven đầy đủ lần đo 29/12)
├── scripts/
│   ├── run-jacoco.cmd                (chạy lại đo, PowerSHell/CMD)
│   └── run-jacoco.ps1                (chạy lại đo, PowerShell có tham số)
└── results/
    ├── jacoco.csv                    (CSV gốc từ JaCoCo — 88 class)
    ├── jacoco.xml                    (XML gốc từ JaCoCo)
    ├── index.html                    (HTML overview)
    ├── jacoco-packages.csv           (tổng hợp theo package)
    └── site/jacoco/                  (bản sao đầy đủ HTML report JaCoCo, mở index.html để xem)
```

## 7. Cách đo lại

```powershell
$env:TEST_DB_URL      = 'jdbc:mysql://localhost:3306/bookstore_test?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true'
$env:TEST_DB_USERNAME = 'root'
$env:TEST_DB_PASSWORD = '<mat khau MySQL cua ban>'
$env:TEST_DB_DRIVER   = 'com.mysql.cj.jdbc.Driver'
cd bookstore_be
.\mvnw.cmd org.jacoco:jacoco-maven-plugin:0.8.12:prepare-agent test org.jacoco:jacoco-maven-plugin:0.8.12:report
```

Hoặc chạy script: `report\jacoco\scripts\run-jacoco.cmd` (CMD) / `report\jacoco\scripts\run-jacoco.ps1` (PowerShell).

Lưu ý bảo mật: không commit mật khẩu thật; các file trong `config/` và `scripts/` của thư mục này đã được lọc khỏi giá trị mật khẩu, dùng biến môi trường `TEST_DB_PASSWORD`.

## 8. Ghi chú triển khai (script & sóng CLI)
- Nếu chạy tay từ `bookstore_be`: dùng đúng lệnh ở mục 7; nếu muốn đưa cả lần chạy `clean` vào, thêm `clean` trước `prepare-agent`.
- Script `run-jacoco.ps1` tự tạo lại `results\jacoco-packages.csv` từ `results\jacoco.csv` sau mỗi lần chạy; `run-jacoco.cmd` chỉ copy 3 tệp `jacoco.csv/jacoco.xml/index.html`.
- Nhiều lần chạy liên tiếp vào cùng `target/jacoco.exec` có thể cộng dồn dữ liệu; muốn đo sạch, xoá `bookstore_be\target` trước khi chạy.

---

_Báo cáo lập ngày 2026-12-29 từ JaCoCo 0.8.12 (`target/site/jacoco/jacoco.csv`)._

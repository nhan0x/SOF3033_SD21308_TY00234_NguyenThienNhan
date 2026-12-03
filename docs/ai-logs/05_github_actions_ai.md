# Nhật ký AI: Viết workflow CI/CD GitHub Actions (Tuần 5 - Y5)

## 1. Ngữ cảnh & Mục tiêu
- Ngày: 03/12/2026. Công cụ: Claude Code (trong VS Code).
- Workflow cũ `.github/workflows/test.yml` chỉ chạy `mvn clean test`. Lệnh này chạy JUnit, còn Selenium bị bỏ qua vì cần server. Vì vậy tab Actions xanh nhưng **chưa kiểm thử giao diện**, chưa có ảnh lỗi trong Artifacts.
- Yêu cầu Tuần 5 (README): chạy test Chrome Headless trên Ubuntu, upload báo cáo và ảnh chụp lỗi lên tab **Artifacts**.
- Khó khăn riêng của PolyCoffee: Selenium cần ứng dụng thật đang chạy. Ứng dụng cần Tomcat 11 và CSDL. Máy ảo GitHub không có sẵn hai thứ này.

## 2. Câu lệnh đã gửi cho AI (Prompt)

> Prompt trong mục này đã được biên tập lại (03/12/2026) cho đầy đủ ngữ cảnh, ràng buộc và định dạng đầu ra.

Tuần 4, 5, 6 được giao trong cùng một phiên làm việc. Prompt dưới đây là phần dành cho CI (Tuần 5):
```text
Vai trò: Bạn là kỹ sư DevOps/QA, viết workflow GitHub Actions cho dự án Java web có test Selenium.

Ngữ cảnh:
- Dự án PolyCoffee: Java 17, Maven, đóng gói target/PolyCoffee.war, cần Tomcat 11 và MySQL 8 mới chạy được.
- Test hiện có: JUnit 5 + Mockito cho Controller (chạy bằng mvn test), Selenium TestNG chạy bằng profile -Pui với testng.xml.
- Workflow cũ .github/workflows/test.yml chỉ chạy mvn clean test, nên Selenium bị bỏ qua dù tab Actions vẫn xanh.
- Ứng dụng đọc kết nối CSDL từ biến môi trường DB_URL, DB_USER, DB_PASSWORD (JdbcUtil); dữ liệu mẫu ở database/polycoffee.sql.
- Yêu cầu Tuần 5 (README.md): chạy Chrome Headless trên Ubuntu, upload báo cáo và ảnh chụp lỗi lên tab Artifacts.

Yêu cầu: Viết lại .github/workflows/test.yml gồm 2 job:
1. unit-test: JDK 17, cache Maven, chạy JUnit, upload báo cáo surefire.
2. ui-test (chạy sau unit-test): dựng MySQL 8 bằng services có health-check, nạp polycoffee.sql với utf8mb4,
   build WAR, cài Tomcat 11, deploy và đợi /PolyCoffee/home trả 200, chạy mvn test -Pui ở chế độ headless.
3. Upload artifact gồm surefire-reports, screenshots và log Tomcat, kể cả khi test fail.

Ràng buộc:
- Cố định phiên bản Tomcat và tải từ nguồn giữ lâu dài (không dùng link chỉ có bản mới nhất), có kiểm tra checksum.
- Không ghi mật khẩu thật vào repo; chỉ dùng tài khoản của CSDL tạm trong CI.
- Chạy thử cùng cấu hình ở máy local (MySQL Docker, -Dheadless=true) trước khi push.

Đầu ra: file workflow có chú thích từng bước, bảng so sánh với mẫu test.yml của thầy kèm lý do,
link run GitHub Actions và số liệu thật của từng job.
```

## 3. Kết quả do AI sinh ra (Raw Output)

Workflow chia 2 job (xem `.github/workflows/test.yml`):

1. **`unit-test`**: JDK 17 Temurin, cache Maven, `mvn -B clean test`, upload `junit-reports`.
2. **`ui-test`** (`needs: unit-test`):
   - `services.mysql` dùng image `mysql:8.0` với health-check `mysqladmin ping`.
   - Nạp `database/polycoffee.sql` bằng `mysql --default-character-set=utf8mb4` để giữ tiếng Việt.
   - `mvn package -DskipTests` để có `target/PolyCoffee.war`.
   - Tải Tomcat **11.0.29** từ **Maven Central** (`org/apache/tomcat/tomcat`), kiểm tra SHA-512, chép WAR vào `webapps/`, `startup.sh`, đợi `/PolyCoffee/home` trả 200 (tối đa 120 giây).
   - `DB_URL`, `DB_USER`, `DB_PASSWORD` khai báo ở `env` của job. Tomcat được khởi động trong job nên kế thừa ba biến này, và `JdbcUtil` đọc được. Không cần file `db.properties`.
   - `mvn -B test -Pui` chạy `testng.xml`. GitHub đặt sẵn `CI=true`, nên `UiConfig.headless()` bật `--headless=new --no-sandbox --disable-dev-shm-usage`.
   - `if: always()` upload artifact `test-execution-results` gồm `target/surefire-reports/`, `screenshots/` và `tomcat/logs/`. Test fail thì vẫn có ảnh và log để điều tra.

## 4. Chỉnh sửa của Sinh viên & Lý do sửa
Những điểm khác với mẫu `test.yml` trong cẩm nang của Thầy, kèm lý do:

| Mẫu của Thầy | Bản dùng cho PolyCoffee | Lý do |
| :--- | :--- | :--- |
| 1 job `mvn clean test -Dgroups=smoke` | 2 job: JUnit, sau đó Selenium | Mẫu giả định test UI chạy được mà không cần server. PolyCoffee phải có Tomcat và CSDL trước, nên tách job để JUnit lỗi thì không tốn thời gian dựng server |
| Không có CSDL | Service `mysql:8.0` và nạp script mẫu | Các ca UI so với dữ liệu mẫu (8 đồ uống đang bán, `staff1` có hóa đơn…) |
| Không triển khai web | Tải Tomcat từ Maven Central, có kiểm SHA-512 | Link `dlcdn.apache.org` chỉ giữ bản mới nhất và sẽ hỏng khi Tomcat ra bản mới. Maven Central giữ mọi phiên bản |
| Chạy `-Dgroups=smoke` | Chạy toàn bộ `testng.xml` (smoke + regression) | CI có đủ môi trường, nên chạy cả 18 lần chạy. Lệnh smoke vẫn dùng được ở máy local |
| JUnit và Selenium chung `mvn test` | Profile Maven `ui` ép surefire dùng provider TestNG | Có cả JUnit 5 và TestNG thì surefire tự chọn JUnit Platform, các class TestNG bị bỏ qua. Profile tách hai thế giới rõ ràng |

- Chuỗi kết nối thêm `useSSL=false&allowPublicKeyRetrieval=true`. MySQL 8 dùng `caching_sha2_password`, nên khi không dùng SSL thì driver phải được phép lấy public key, nếu không sẽ báo lỗi `Public Key Retrieval is not allowed`.
- **Kết quả chạy trên GitHub (03/12/2026, commit `67d91f3`):** run [#47036234445](https://github.com/nhan0x/SOF3033_SD21308_TY00234_NguyenThienNhan/actions/runs/47036234445), conclusion **success**.
  - Job `JUnit 5 - Unit test Controller`: `Tests run: 69, Failures: 0, Errors: 0, Skipped: 1`.
  - Job `Selenium TestNG - Chrome headless`: `PolyCoffee /home -> HTTP 200`, sau đó `Tests run: 18, Failures: 0, Errors: 0, Skipped: 0`.
  - Artifacts: `junit-reports` (~119 KB) và `test-execution-results` (~218 KB, gồm surefire-reports, screenshots, log Tomcat).
  - Workflow chạy xanh ngay lần đầu vì đã chạy thử cùng cấu hình ở máy local (MySQL 8 trong Docker, Tomcat 11.0.29, `-Dheadless=true`), và sửa 3 lỗi ở local trước khi push (xem `06_code_review_ai.md`, mục 10–12).
- **Câu hỏi bảo vệ cần chuẩn bị:** vì sao CI phải chạy headless (máy ảo không có màn hình); `needs:` dùng để làm gì; vì sao upload artifact phải có `if: always()`.

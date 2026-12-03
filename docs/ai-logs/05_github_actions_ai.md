# Nhật ký AI: Viết workflow CI/CD GitHub Actions (Tuần 5 - Y5)

## 1. Ngữ cảnh & Mục tiêu
- Ngày: 03/12/2026. Công cụ: Claude Code (trong VS Code).
- Workflow cũ `.github/workflows/test.yml` chỉ chạy `mvn clean test`. Lệnh này chạy JUnit, còn Selenium bị bỏ qua vì cần server. Vì vậy tab Actions xanh nhưng **chưa kiểm thử giao diện**, chưa có ảnh lỗi trong Artifacts.
- Yêu cầu Tuần 5 (README): chạy test Chrome Headless trên Ubuntu, upload báo cáo và ảnh chụp lỗi lên tab **Artifacts**.
- Khó khăn riêng của PolyCoffee: Selenium cần ứng dụng thật đang chạy. Ứng dụng cần Tomcat 11 và CSDL. Máy ảo GitHub không có sẵn hai thứ này.

## 2. Câu lệnh đã gửi cho AI (Prompt)
> "Bạn có thể giúp tôi đọc readme.md lộ trình của thầy và làm full rồi report update lại cho tôi tiến độ hoàn thành như thế nào? và đã làm những gì nhé"

AI tự tách phần Tuần 5 thành các việc: bật headless khi chạy CI, dựng CSDL và Tomcat trong job, chạy `testng.xml`, upload kết quả.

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
- **Kết quả chạy trên GitHub:** *[sinh viên điền sau khi push: link run, 2 job xanh, ảnh tab Actions, tên file artifact đã tải]*.
- **Câu hỏi bảo vệ cần chuẩn bị:** vì sao CI phải chạy headless (máy ảo không có màn hình); `needs:` dùng để làm gì; vì sao upload artifact phải có `if: always()`.

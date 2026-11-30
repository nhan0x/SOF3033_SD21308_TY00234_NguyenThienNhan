# Nhật ký AI: Thiết kế khung Selenium Page Object Model (Tuần 3 - Y4 phần 1)

> **Lưu ý trung thực:** phần "Prompt" được viết lại từ nội dung công việc và lịch sử commit (`502d038` ngày 29/11, `9bdf7c8`, `04048d0` ngày 30/11/2026), không phải bản sao nguyên văn. Thay bằng câu lệnh gốc nếu còn lưu. Mục "Kết quả chạy" ở phần 4 để trống chờ sinh viên điền sau khi chạy thật.

## 1. Ngữ cảnh & Mục tiêu
- Dự án PolyCoffee (Java 17, Jakarta Servlet, Tomcat 11, MySQL 8). Selenium 4.20.0 và JUnit 5.10.2 đã có trong `pom.xml`.
- Mục tiêu Tuần 3 (README, mục Tuần 3): dựng khung **Page Object Model**, có `LoginPage`, `RegisterPage`, `CrudPage`, dùng `WebDriverWait` thay vì `Thread.sleep`, chạy được Chrome ở máy local.
- Ràng buộc của PolyCoffee: **không có trang đăng ký công khai**. Tài khoản chỉ được tạo qua form *Thêm nhân viên* của quản lý, nên `RegisterPage` ánh xạ form này, còn `CrudPage` ánh xạ danh sách nhân viên (tạo, sửa, xóa).

- Về syllabus: ở phiên làm việc trước, sinh viên đã yêu cầu AI bám theo syllabus. Sau đó sinh viên quyết định **không cần bám syllabus nữa vì đã cũ**, tiếp tục làm theo cách đang có. Vì vậy các điểm lệch so với README (tên thư mục, tên file) không được coi là thiếu sót.

## 2. Câu lệnh đã gửi cho AI (Prompt)

**Prompt 1** (tóm tắt):
> "Thiết kế khung Selenium POM cho PolyCoffee theo lộ trình Tuần 3: LoginPage, RegisterPage, CrudPage, dùng WebDriverWait. Web không có trang đăng ký công khai, hãy dùng form thêm nhân viên của quản lý."

**Prompt 2** (tóm tắt):
> "Viết kịch bản test chạy Chrome: quản lý đăng nhập, tạo nhân viên, kiểm tra tên, sửa tên, xóa, kiểm tra đã biến mất. Test không được phụ thuộc dữ liệu cũ và phải tự dọn."

**Prompt 3** (tóm tắt):
> "Tạo thư mục `ui/pages` đúng cấu trúc README, viết `docs/SELENIUM_WEEK_3.md` hướng dẫn chạy và nghiệm thu."

## 3. Kết quả do AI sinh ra (Raw Output)

Mã nguồn trong `src/test/java/com/polycoffee/ui/`:

| File | Vai trò |
| :--- | :--- |
| `pages/LoginPage.java` | Mở `/auth/login`, nhập email và mật khẩu, bấm đăng nhập, đợi URL `/home` |
| `pages/RegisterPage.java` | Điền họ tên, email, mật khẩu ở form `/manager/staff/save` và lưu |
| `pages/CrudPage.java` | Mở form tạo, đọc tên theo email, đổi tên, xóa (xác nhận hộp thoại), kiểm tra tồn tại |
| `Week3EmployeeUiTest.java` | Kịch bản đầu cuối: tạo → đọc → sửa → xóa → xác nhận biến mất |
| `docs/SELENIUM_WEEK_3.md` | Hướng dẫn chuẩn bị môi trường và lệnh chạy |

Các kỹ thuật chính trong mã:
- Locator khai báo `private static final By`, tập trung một chỗ ở đầu mỗi Page.
- `WebDriverWait` 10 giây với `visibilityOfElementLocated`, `elementToBeClickable`, `urlToBe`, `alertIsPresent` (hộp thoại xác nhận xóa), `stalenessOf` (đợi dòng bị xóa khỏi DOM). Không dùng `Thread.sleep`.
- `CrudPage` tìm dòng theo email bằng `td[data-label='Email']`, không dựa vào vị trí dòng.
- `openRegistration()` trả về `RegisterPage`, nối các trang theo luồng người dùng.
- Test dùng email duy nhất `selenium-<UUID>@example.test`, xóa trong khối `finally`, rồi `assertFalse(hasEmployee)`.
- Tài khoản quản lý đọc từ biến môi trường `POLYCOFFEE_UI_EMAIL`/`POLYCOFFEE_UI_PASSWORD` (mặc định tài khoản mẫu), URL từ `-Dpolycoffee.ui.url`. Không ghi cứng mật khẩu thật.
- Test chỉ chạy khi có `-Dpolycoffee.ui=true` (`@EnabledIfSystemProperty`), nên `mvn test` mặc định bỏ qua nó, không làm hỏng CI khi chưa có Tomcat và MySQL.

Lệnh chạy:
```sh
mvn -Dtest=Week3EmployeeUiTest -Dpolycoffee.ui=true test
```

## 4. Chỉnh sửa của Sinh viên & Lý do sửa
- **Chuyển `RegisterPage`:** phiên bản mẫu của Thầy là trang đăng ký công khai; PolyCoffee không có, nên đổi sang form thêm nhân viên của quản lý. Cần giải thích điều này khi bảo vệ.
- **Cách ly dữ liệu:** `docs/SELENIUM_WEEK_3.md` cảnh báo nạp `database/polycoffee.sql` chỉ vào MySQL dành cho test, vì script `DROP TABLE` rồi tạo lại (bài học từ `04_debug_logs_ai.md`).
- **Tùy chọn Chrome:** thêm `--disable-search-engine-choice-screen` để màn hình chọn công cụ tìm kiếm của Chrome không chặn kịch bản.
- **Giới hạn đã biết (chưa xử lý):**
  - `LoginPage.login()` luôn đợi URL `/home`, nên chưa dùng được cho ca đăng nhập **sai**. Tuần 4 cần thêm phương thức đọc thông báo lỗi và cho `@DataProvider` nhiều tài khoản.
  - Test nằm ở `ui/Week3EmployeeUiTest.java`, không tách `ui/tests/` như README. Đây là lựa chọn có chủ ý: sinh viên quyết định không bám syllabus trong README vì đã cũ, cứ giữ cách làm hiện tại của dự án.
  - Chưa có `groups = "smoke"`, `testng.xml`, chụp ảnh khi lỗi (đều thuộc Tuần 4). Hiện dùng JUnit 5, chưa chuyển TestNG.
- **Kết quả chạy:** *[sinh viên điền: ngày chạy, Tomcat/MySQL đang bật, kết quả `Tests run`, ảnh chụp hoặc đường dẫn `target/surefire-reports/com.polycoffee.ui.Week3EmployeeUiTest.txt`]*.
- **Việc sinh viên cần tự làm trước khi bảo vệ:** chạy thật lệnh ở trên và xem Chrome tự thao tác; tự cố ý đổi một locator để thấy `TimeoutException` của `WebDriverWait`; giải thích vì sao dùng explicit wait thay vì `Thread.sleep`.

# Nhật ký AI: Thiết kế khung Selenium Page Object Model (Tuần 3 - Y4 phần 1)

> **Lưu ý trung thực:** phần "Prompt" được viết lại từ nội dung công việc và lịch sử commit (`502d038` ngày 29/11, `9bdf7c8`, `04048d0` ngày 30/11/2026), không phải bản sao nguyên văn. Thay bằng câu lệnh gốc nếu còn lưu. Mục "Kết quả chạy" ở phần 4 đã điền theo lần chạy thật ngày 03/12/2026.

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
- **Kết quả chạy:** lần chạy thật đầu tiên là ngày 03/12/2026, khi làm Tuần 4 (Tomcat 11.0.29, MySQL 8 nạp `database/polycoffee.sql`). Lần đầu **thất bại**, phát hiện 2 lỗi trong mã Tuần 3 (xem `06_code_review_ai.md`, mục 10 và 11). Sau khi sửa: `mvn -Dtest=Week3EmployeeUiTest -Dpolycoffee.ui=true test` cho `Tests run: 1, Failures: 0, Errors: 0`.
- **Việc sinh viên cần tự làm trước khi bảo vệ:** chạy thật lệnh ở trên và xem Chrome tự thao tác; tự cố ý đổi một locator để thấy `TimeoutException` của `WebDriverWait`; giải thích vì sao dùng explicit wait thay vì `Thread.sleep`.

---

# Phần bổ sung Tuần 4: nâng cấp TestNG (Y4 phần 2)

## 1. Ngữ cảnh & Mục tiêu
- Ngày: 03/12/2026. Công cụ: Claude Code. Prompt giống `05_github_actions_ai.md` (yêu cầu làm hết lộ trình).
- Mục tiêu Tuần 4: `groups = "smoke"`, `dependsOnMethods`, `@DataProvider`, `ITestListener` chụp ảnh khi fail, file `testng.xml`. Đây là các mục ở phần "Giới hạn đã biết" phía trên.

## 2. Kết quả do AI sinh ra
- `pom.xml`: thêm `org.testng:testng:7.10.2` và profile `ui` (surefire dùng provider `surefire-testng`, chạy `${testng.suite}`, mặc định `testng.xml`).
- Hạ tầng: `ui/base/UiConfig`, `DriverManager` (ThreadLocal, headless khi CI), `BaseUiTest`. `ui/listeners/ScreenshotListener`.
- Page mới: `HomePage`, `NavBar`, `ErrorPage`. Page cũ được mở rộng, lý do xem `06_code_review_ai.md`.
- Kịch bản trong `ui/tests/`: `HomeTest`, `LoginTest`, `EmployeeCrudTest`, `ScreenshotDemoTest`. Bảng ánh xạ TC ở `docs/TESTNG_CI_WEEK_4_5.md`.
- `testng.xml` (Smoke + Regression, `parallel="none"` nên chạy tuần tự), `testng-demo-fail.xml` (ca cố ý fail để demo chụp ảnh).

## 3. Chỉnh sửa & quyết định
- **Không dùng `dependsOnMethods` giữa hai nhóm khác nhau.** Ví dụ ca đăng xuất (regression) phụ thuộc ca đăng nhập (smoke). Khi `testng.xml` chỉ chạy nhóm regression, TestNG báo lỗi "depends on nonexistent method". Vì vậy chỉ chuỗi CRUD (cùng nhóm regression) dùng `dependsOnMethods`.
- **Bỏ ca email để trống và ca SQL injection ở tầng UI.** Ô email có thuộc tính HTML `required` và `type="email"`, nên trình duyệt chặn gửi form trước khi tới server. Hai ca này đã được kiểm ở tầng Unit (TC_AUTH_03) và giữ ở tầng Integ (TC_AUTH_08).
- **Họ tên `"   "` vẫn qua được `required`** (thuộc tính này chỉ chặn chuỗi rỗng), nên test được thông báo phía server "Họ tên không được để trống".
- `@BeforeClass`/`@AfterClass` có `alwaysRun = true`. Thiếu cờ này, khi `testng.xml` lọc theo groups, TestNG bỏ qua hàm cấu hình không thuộc nhóm, nên Chrome không được mở.
- **Kết quả chạy (03/12/2026, Tomcat 11.0.29 + MySQL 8 trong Docker, Chrome 158):**
  - Lần 1 `mvn test -Pui`: 18 lần chạy, **1 Failure, 2 Skipped**. `createEmployee` không tìm thấy cột `td[data-label='Họ tên']`. `updateEmployeeName` và `deleteEmployee` bị SKIP đúng như thiết kế `dependsOnMethods`. Listener lưu ảnh `screenshots/EmployeeCrudTest_createEmployee_20261203_112902_789.png`: ảnh cho thấy "Đã lưu nhân viên" và cột thật tên là **"Họ và tên"**. `@AfterClass` vẫn dọn nhân viên test.
  - Sửa locator, chạy lại: `Tests run: 18, Failures: 0, Errors: 0, Skipped: 0`, cả khi có giao diện lẫn `-Dheadless=true`.
  - `-Dgroups=smoke` lần đầu ra **12** lần chạy thay vì 6, vì `testng.xml` có 2 khối `<test>` và `-Dgroups` ghi đè bộ lọc của cả hai, nên mỗi ca smoke chạy 2 lần. Gộp thành 1 khối `<test>` thì đúng: `Tests run: 6`.
  - Suite demo `testng-demo-fail.xml`: `Tests run: 1, Failures: 1` (cố ý), có ảnh `screenshots/ScreenshotDemoTest_intentionallyFailingCheck_*.png`.

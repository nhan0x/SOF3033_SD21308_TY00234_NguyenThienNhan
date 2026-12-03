# Nhật ký AI: Thiết kế khung Selenium Page Object Model (Tuần 3 - Y4 phần 1)

> **Ghi chú:** phần "Prompt" được viết lại từ nội dung công việc và lịch sử commit (`502d038` ngày 29/11, `9bdf7c8`, `04048d0` ngày 30/11/2026), có biên tập cho đầy đủ ngữ cảnh. Mục "Kết quả chạy" ở phần 4 đã điền theo lần chạy thật ngày 03/12/2026.

## 1. Ngữ cảnh & Mục tiêu
- Dự án PolyCoffee (Java 17, Jakarta Servlet, Tomcat 11, MySQL 8). Selenium 4.20.0 và JUnit 5.10.2 đã có trong `pom.xml`.
- Mục tiêu Tuần 3 (README, mục Tuần 3): dựng khung **Page Object Model**, có `LoginPage`, `RegisterPage`, `CrudPage`, dùng `WebDriverWait` thay vì `Thread.sleep`, chạy được Chrome ở máy local.
- Ràng buộc của PolyCoffee: **không có trang đăng ký công khai**. Tài khoản chỉ được tạo qua form *Thêm nhân viên* của quản lý, nên `RegisterPage` ánh xạ form này, còn `CrudPage` ánh xạ danh sách nhân viên (tạo, sửa, xóa).

- Về syllabus: ở phiên làm việc trước, sinh viên đã yêu cầu AI bám theo syllabus. Sau đó sinh viên quyết định **không cần bám syllabus nữa vì đã cũ**, tiếp tục làm theo cách đang có. Vì vậy các điểm lệch so với README (tên thư mục, tên file) không được coi là thiếu sót.

## 2. Câu lệnh đã gửi cho AI (Prompt)

### Prompt 1: Thiết kế khung Page Object Model

```text
Vai trò: Bạn là kỹ sư Automation Test, dựng khung Selenium theo mẫu Page Object Model.

Ngữ cảnh:
- Dự án PolyCoffee: Java 17, Jakarta Servlet/JSP, Tomcat 11, MySQL 8. pom.xml đã có Selenium 4.20.0 và JUnit 5.10.2.
- Yêu cầu Tuần 3 (README.md): có LoginPage, RegisterPage, CrudPage; dùng WebDriverWait, không dùng Thread.sleep;
  chạy được Chrome ở máy local.
- Đặc thù: PolyCoffee KHÔNG có trang đăng ký công khai. Tài khoản chỉ được tạo qua form "Thêm nhân viên"
  của quản lý (/manager/staff/save). Danh sách nhân viên có thao tác tạo, sửa, xóa (xóa có hộp thoại xác nhận).

Đầu vào: các file JSP trong src/main/webapp (auth/login.jsp, staff/list.jsp, staff/form.jsp) để lấy locator thật.

Yêu cầu:
1. LoginPage: mở /auth/login, nhập email, mật khẩu, bấm đăng nhập.
2. RegisterPage: ánh xạ form Thêm nhân viên (họ tên, email, mật khẩu, vai trò), điền và lưu.
3. CrudPage: ánh xạ danh sách nhân viên: mở form tạo, tìm dòng theo email, đọc tên, đổi tên, xóa, kiểm tra còn tồn tại.
4. Các hàm điều hướng trả về Page tiếp theo (ví dụ openRegistration() trả về RegisterPage).

Ràng buộc:
- Locator khai báo private static final By ở đầu mỗi Page. Ưu tiên id, name, CSS theo thuộc tính ổn định
  (data-label, action). Không dùng XPath tuyệt đối hoặc chỉ số dòng.
- Locator phải lấy từ JSP thật, không đoán theo chữ hiển thị trên giao diện.
- Mọi thao tác chờ dùng WebDriverWait với điều kiện cụ thể (visibility, clickable, urlToBe, alertIsPresent, stalenessOf).

Đầu ra: các file trong src/test/java/com/polycoffee/ui/pages/ và một đoạn giải thích vì sao RegisterPage ánh xạ form nhân viên.
```

### Prompt 2: Viết kịch bản CRUD nhân viên chạy trên Chrome

```text
Ngữ cảnh: Đã có LoginPage, RegisterPage, CrudPage (Prompt 1). Ứng dụng chạy ở http://localhost:8080/PolyCoffee
với dữ liệu mẫu từ database/polycoffee.sql (có sẵn tài khoản quản lý).

Yêu cầu: Viết một test JUnit 5 đầu cuối chạy Chrome:
1. Quản lý đăng nhập.
2. Tạo nhân viên mới, kiểm tra tên hiển thị đúng trong danh sách.
3. Sửa tên, kiểm tra tên mới.
4. Xóa nhân viên, kiểm tra dòng đã biến mất.

Ràng buộc:
- Không phụ thuộc dữ liệu cũ: email sinh ngẫu nhiên dạng selenium-<UUID>@example.test.
- Luôn tự dọn: xóa nhân viên test trong khối finally, kể cả khi bước giữa bị lỗi.
- Không ghi cứng mật khẩu thật: đọc tài khoản từ biến môi trường POLYCOFFEE_UI_EMAIL / POLYCOFFEE_UI_PASSWORD
  (có giá trị mặc định là tài khoản mẫu), URL đọc từ -Dpolycoffee.ui.url.
- Test chỉ chạy khi có -Dpolycoffee.ui=true, để mvn test mặc định và CI không bị hỏng khi chưa có Tomcat và MySQL.
- Tắt các popup của Chrome có thể che phần tử (màn hình chọn công cụ tìm kiếm).

Đầu ra: file test, lệnh chạy, và các điều kiện cần có trước khi chạy (Tomcat, CSDL, Chrome).
```

### Prompt 3: Sắp xếp thư mục và viết tài liệu hướng dẫn

```text
Yêu cầu:
1. Đặt các Page vào src/test/java/com/polycoffee/ui/pages/.
2. Viết docs/SELENIUM_WEEK_3.md cho người chấm có thể tự chạy lại, gồm:
   - Điều kiện cần: JDK 17, Maven, Tomcat 11 đã deploy PolyCoffee, MySQL 8 đã nạp database/polycoffee.sql, Chrome.
   - Lệnh chạy test và các tham số (-Dpolycoffee.ui, -Dpolycoffee.ui.url, biến môi trường tài khoản).
   - Kết quả mong đợi khi chạy thành công.
   - Bảng nghiệm thu đối chiếu với yêu cầu Tuần 3 trong README.
   - Lỗi thường gặp và cách xử lý.

Ràng buộc: Cảnh báo rõ script polycoffee.sql có DROP TABLE, chỉ được nạp vào CSDL dành cho test.

Đầu ra: file Markdown tiếng Việt.
```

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

### Prompt cho Tuần 4

Phần Tuần 4 được giao trong cùng phiên làm việc với Tuần 5 và Tuần 6 (xem `05_github_actions_ai.md`). Prompt cho phần này:
```text
Vai trò: Bạn là kỹ sư Automation Test, nâng cấp bộ Selenium từ JUnit 5 sang TestNG.

Ngữ cảnh:
- Đã có khung POM Tuần 3 trong src/test/java/com/polycoffee/ui/ (LoginPage, RegisterPage, CrudPage, Week3EmployeeUiTest).
- Giới hạn đã biết của Tuần 3: LoginPage.login() luôn đợi /home nên chưa test được đăng nhập sai;
  driver tạo riêng trong từng class test; chưa có testng.xml, chưa chụp ảnh khi lỗi.
- Bộ JUnit Tuần 2 (controllers/*) phải tiếp tục chạy bằng mvn test như cũ.
- Yêu cầu Tuần 4 (README.md): groups = "smoke", dependsOnMethods, @DataProvider, ITestListener chụp ảnh khi fail, testng.xml.

Yêu cầu:
1. Thêm TestNG vào pom.xml và tạo profile Maven riêng (ví dụ -Pui) để chạy suite TestNG, không ảnh hưởng JUnit.
2. Hạ tầng dùng chung: cấu hình (URL, tài khoản, headless), DriverManager giữ driver bằng ThreadLocal, lớp BaseUiTest.
3. ScreenshotListener (ITestListener): khi ca fail thì lưu ảnh vào screenshots/<Class>_<method>_<thời gian>.png.
4. Kịch bản trong ui/tests/: trang chủ, đăng nhập (dùng @DataProvider cho nhiều bộ tài khoản đúng/sai),
   CRUD nhân viên (dùng dependsOnMethods), một ca cố ý fail để demo chụp ảnh (tách ra suite riêng).
5. testng.xml chia nhóm smoke và regression. Ánh xạ từng test về mã TC trong docs/TEST_CASES.md.

Ràng buộc:
- Chạy thật trên Tomcat 11 + MySQL 8 trước khi báo xong; báo cáo số liệu thật (Tests run, Failures, Skipped).
- Nếu ca nào không thể kiểm ở tầng UI (ví dụ trình duyệt chặn form do thuộc tính required) thì ghi lý do và tầng thay thế.
- Không để dependsOnMethods phụ thuộc chéo giữa hai nhóm khác nhau.

Đầu ra: mã nguồn, testng.xml, lệnh chạy (toàn bộ / chỉ smoke / headless), tài liệu docs/TESTNG_CI_WEEK_4_5.md.
```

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

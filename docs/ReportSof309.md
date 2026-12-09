# BÁO CÁO KIỂM THỬ NÂNG CAO CÙNG AI (SOF309 / SOF3033)

> **Dự án:** PolyCoffee – Hệ thống quản lý quán cà phê (Java 17, Jakarta Servlet/JSP, MySQL 8, Tomcat 11, Maven)  
> **Sinh viên thực hiện:** Nguyễn Thiện Nhân · **MSSV:** TY00234 · **Lớp:** SD21308  
> **Giảng viên hướng dẫn:** ThS. Trần Quang Bình (`binhtq7`)  
> **Tài liệu liên quan:** [SPECIFICATIONS.md](SPECIFICATIONS.md) · [TEST_PLAN.md](TEST_PLAN.md) · [TEST_CASES.md](TEST_CASES.md) · [TESTNG_CI_WEEK_4_5.md](TESTNG_CI_WEEK_4_5.md) · [SELENIUM_WEEK_3.md](SELENIUM_WEEK_3.md)

---

## I. BẢNG TỔNG HỢP BÁO CÁO (THEO MA TRẬN 3×3 CỦA GIẢNG VIÊN)

| Báo Cáo / Trình bày | JUnit (Unit / Controller) | TestNG (Suite & Data-Driven) | Selenium (UI Automation – POM) |
| :--- | :--- | :--- | :--- |
| **Testcase** | **[11]** **36 mã TC** trong `TEST_CASES.md` (*26 chỉ JUnit* + *10 dùng cả 3 công cụ*) + **1 ca bổ sung** (`Auth_DaoFailure`) → **68 lượt chạy** | **[12]** **16 mã TC** trong `TEST_CASES.md` (*6 TestNG+Selenium* + *10 dùng cả 3 công cụ*) + **2 ca bổ sung** (`updateEmployeeName`, `ScreenshotDemoTest`) → **18 lượt chạy** (`testng.xml`) + **1 demo fail** | **[13]** **16 mã TC giao diện** (*6 TestNG+Selenium* + *10 dùng cả 3 công cụ*) + **2 ca UI bổ sung** + **1 luồng E2E Tuần 3** (`Week3EmployeeUiTest`) |
| **Các class đã code** | **[21]** **38 file Java**: 1 Base (`ControllerTestBase`) + **37 class** `TC_*_ControllerTest` (7 package: `auth`, `drink`, `category`, `staff`, `stats`, `bill`, `extra`) | **[22]** **2 file Suite XML** (`testng.xml`, `testng-demo-fail.xml`) + **2 class hạ tầng** (`BaseUiTest`, `ScreenshotListener`) + **4 class TestNG** (`HomeTest`, `LoginTest`, `EmployeeCrudTest`, `ScreenshotDemoTest`) | **[23]** **10 file POM & Core**: `setup/` (`UiConfig`, `DriverManager`, `BaseUiTest`), `pages/` (**6 Page Objects**: `LoginPage`, `RegisterPage`, `CrudPage`, `HomePage`, `NavBar`, `ErrorPage`), `tests/Week3EmployeeUiTest` |
| **Kết Quả** | **[31]** **68 / 68 PASS** (`0 Fail`, `0 Error`, `1 Skipped` là `Week3EmployeeUiTest` khi chưa bật `-Dpolycoffee.ui=true`). Job `unit-test` trên GitHub Actions **Pass**. | **[32]** **18 / 18 PASS** (`6 smoke` + `12 regression`) ở cả Local & CI Headless; **1/1 Demo Fail** tự chụp ảnh lỗi vào `screenshots/`. Xuất HTML Report đầy đủ. | **[33]** **Chạy ổn định** trên Chrome local & Headless Ubuntu (Tomcat 11 + MySQL 8), 100% `WebDriverWait` (0 `Thread.sleep`), tự dọn dữ liệu test & lưu bằng chứng ảnh chụp. |

---

## II. PHẦN 1 – TESTCASE (MỤC 11 · 12 · 13)

Tổng số kịch bản đặc tả trong [TEST_CASES.md](TEST_CASES.md): **91 Test Cases** (10 module). Trong đó **42 ca đã tự động hóa và Pass**, **49 ca** chưa tự động hóa (`Integ`, `Manual`, `Tĩnh`, `Phiếu bán hàng`).

### Bảng phân bổ Test Case theo Công cụ (không trùng lặp nhóm)

| Nhóm công cụ | Số ca (trong 91 TC) | Danh sách mã Test Case | Kịch bản bổ sung trong mã nguồn |
| :--- | :---: | :--- | :--- |
| **Chỉ `JUnit`** | **26** | `TC_AUTH_03, 04, 07, 10, 13, 14, 16` · `TC_CAT_01, 02, 03, 04, 09` · `TC_DRK_01..07` · `TC_STF_03, 06` · `TC_BILL_11, 12` · `TC_STAT_02, 03, 06` | `Auth_DaoFailure_ControllerTest` |
| **`TestNG + Selenium`** | **6** | `TC_HOME_01, 02` · `TC_STF_01, 04, 08, 09` | `EmployeeCrudTest.updateEmployeeName`, `ScreenshotDemoTest` |
| **Cả 3 công cụ (`JUnit + TestNG + Selenium`)** | **10** | `TC_AUTH_01, 02, 05, 06, 09, 11, 12, 15` · `TC_STF_02, 07` | — |
| **`JUnit + Selenium` (Minh chứng Tuần 3)** | **—** | — | `Week3EmployeeUiTest` |
| **Chưa tự động hóa (`—`)** | **49** | Các ca `Integ`, `Manual`, `Tĩnh`, `Phiếu bán hàng` còn lại | — |

---

### [11] Testcase – JUnit 5 (Unit Test tầng Controller)
* **Phạm vi:** 36 mã TC trong [TEST_CASES.md](TEST_CASES.md) (**26 chỉ JUnit** + **10 dùng cả 3 công cụ**) + **1 ca bổ sung** (`Auth_DaoFailure_ControllerTest`).
* **Phân bổ theo module:**
  * `AUTH` (15 ca): `TC_AUTH_01..07`, `09..16` (đăng nhập, thông báo lỗi chung, tài khoản bị khóa, open-redirect, phân quyền Filter 403, logout, tài nguyên công khai).
  * `DRK` (7 ca): `TC_DRK_01..07` (thêm đồ uống, tên trống, giá âm/0, giảm giá biên 0–100%, loại không tồn tại).
  * `CAT` (5 ca): `TC_CAT_01..04`, `09` (thêm loại, biên 100/101 ký tự, 404 khi sửa loại không tồn tại).
  * `STF` (4 ca): `TC_STF_02, 03, 06, 07` (validate họ tên/email, biên mật khẩu 5/6 ký tự + hash, chặn tự xóa tài khoản).
  * `STAT` (3 ca): `TC_STAT_02, 03, 06` (khoảng ngày đảo ngược, ngày sai định dạng, mặc định 30 ngày gần nhất).
  * `BILL` (2 ca): `TC_BILL_11, 12` (chặn hủy hóa đơn qua GET, trả 404 khi bill không tồn tại).
  * `Extra` (1 ca): `Auth_DaoFailure_ControllerTest` (kiểm tra lan truyền ngoại lệ DAO bằng `assertThrows`).
* **Kỹ thuật kiểm thử áp dụng:** `@ParameterizedTest` (`@CsvSource` / `@ValueSource`) cho kiểm thử biên (`BVA`) & phân vùng tương đương (`EP`), `assertThrows()` cho kiểm thử ngoại lệ, Mockito giả lập `HttpServletRequest`, `HttpServletResponse`, `HttpSession`, DAO.

---

### [12] Testcase – TestNG (Suite, Groups, DataProvider & Listener)
* **Phạm vi:** 16 mã TC trong [TEST_CASES.md](TEST_CASES.md) (**6 chỉ TestNG + Selenium** + **10 dùng cả 3 công cụ**) + **2 ca bổ sung** = **18 lượt chạy trong `testng.xml`** + **1 ca demo fail trong `testng-demo-fail.xml`**.
* **Phân nhóm trong `testng.xml`:**
  * **Nhóm `smoke` (6 lượt chạy):**
    * `HomeTest.guestSeesOnlyAvailableDrinks` (`TC_HOME_01`) — 1 lượt
    * `LoginTest.managerLoginSucceeds` (`TC_AUTH_01`) — 1 lượt
    * `LoginTest.loginDataDriven` (`@DataProvider("loginAccounts")`: `TC_AUTH_01, 02, 05, 06`) — 4 lượt
  * **Nhóm `regression` (12 lượt chạy):**
    * `HomeTest.drinksAreGroupedByCategory` (`TC_HOME_02`) — 1 lượt
    * `LoginTest`: `redirectsBackToRequestedPage` (`TC_AUTH_09`), `guestIsSentToLogin` (`TC_AUTH_11`), `staffGetsForbiddenOnManagerPage` (`TC_AUTH_12`), `logoutEndsSession` (`TC_AUTH_15`) — 4 lượt
    * `EmployeeCrudTest` chuỗi `dependsOnMethods`: `createEmployee` (`TC_STF_01`) → `updateEmployeeName` (bổ sung) → `deleteEmployee` (`TC_STF_09`) — 3 lượt
    * `EmployeeCrudTest.rejectsInvalidEmployee` (`@DataProvider("invalidEmployees")`: `TC_STF_02, 04`) — 2 lượt
    * `EmployeeCrudTest.protectedAccountCannotBeDeleted` (`@DataProvider("protectedAccounts")`: `TC_STF_07, 08`) — 2 lượt
* **Suite demo lỗi (`testng-demo-fail.xml`):**
  * `ScreenshotDemoTest.intentionallyFailingCheck` — 1 lượt cố ý FAIL để kích hoạt `ScreenshotListener` chụp ảnh màn hình.

---

### [13] Testcase – Selenium 4 (UI Automation – Page Object Model)
* **Mối quan hệ với TestNG:** TestNG đóng vai trò **framework điều phối** (quản lý suite, `groups`, `dependsOnMethods`, `@DataProvider`, `ITestListener`), còn **Selenium 4** điều khiển trình duyệt Chrome thông qua mô hình **Page Object Model (POM)** để thực thi chính các kịch bản giao diện sau:
  * **Trang chủ công khai (2 ca):** `TC_HOME_01` (ẩn đồ uống ngừng bán), `TC_HOME_02` (nhóm theo 4 loại).
  * **Đăng nhập, phân quyền & phiên làm việc (8 ca):** `TC_AUTH_01, 02, 05, 06, 09, 11, 12, 15`.
  * **Quản lý nhân viên – CRUD & bảo vệ dữ liệu (7 ca):** `TC_STF_01` → sửa họ tên → `TC_STF_09`, validate dữ liệu sai (`TC_STF_02, 04`), chặn xóa tài khoản đang đăng nhập/đã có hóa đơn (`TC_STF_07, 08`).
  * **Luồng E2E minh chứng Tuần 3 (1 ca):** `Week3EmployeeUiTest` (Đăng nhập quản lý → Tạo → Đọc → Sửa → Xóa nhân viên, chạy bằng JUnit + Selenium).
  * **Minh chứng bắt lỗi UI (1 ca):** `ScreenshotDemoTest`.

---

## III. PHẦN 2 – CÁC CLASS ĐÃ CODE (MỤC 21 · 22 · 23)

### [21] Các class JUnit 5 đã code (`38 file Java`)
Thư mục gốc: `src/test/java/com/polycoffee/`

| Package | Số file | Danh sách class | Vai trò / Kỹ thuật |
| :--- | :---: | :--- | :--- |
| `Servlet/` | 1 | `ControllerTestBase.java` | Lớp cha dùng chung: khởi tạo mock `HttpServletRequest`, `HttpServletResponse`, `HttpSession` |
| `controllers/auth/` | 15 | `TC_AUTH_01_ControllerTest` .. `07`, `09` .. `16` | Test `LoginServlet`, `LogoutServlet`, `AuthFilter` (`@ParameterizedTest` ở TC_03, 04, 10, 16) |
| `controllers/drink/` | 7 | `TC_DRK_01_ControllerTest` .. `07` | Test `DrinkServlet` (`@ParameterizedTest` biên giá/giảm giá ở TC_02, 03, 05, 06) |
| `controllers/category/` | 5 | `TC_CAT_01_ControllerTest` .. `04`, `09` | Test `CategoryServlet` (`@ParameterizedTest` ở TC_02, biên 100/101 ký tự, 404) |
| `controllers/staff/` | 4 | `TC_STF_02`, `03`, `06`, `07_ControllerTest` | Test `StaffServlet` (`@ParameterizedTest` ở TC_02, 03; biên mật khẩu 5/6 ký tự + hash) |
| `controllers/stats/` | 3 | `TC_STAT_02`, `03`, `06_ControllerTest` | Test `StatsServlet` (`@ParameterizedTest` ở TC_03, khoảng ngày đảo ngược & mặc định 30 ngày) |
| `controllers/bill/` | 2 | `TC_BILL_11`, `12_ControllerTest` | Test `BillServlet` (chặn GET hủy hóa đơn, trả 404 khi thiếu bill) |
| `controllers/extra/` | 1 | `Auth_DaoFailure_ControllerTest.java` | Test `assertThrows()` xác nhận ngoại lệ DAO không bị nuốt |

---

### [22] Các class & file cấu hình TestNG đã code (`6 class Java + 2 file XML`)

| Loại | Đường dẫn / Tên file | Chức năng chính |
| :--- | :--- | :--- |
| **Suite chính** | [`testng.xml`](../testng.xml) | Điều phối chạy `smoke` + `regression` (`preserve-order="true"`), gắn `ScreenshotListener` |
| **Suite demo lỗi** | [`testng-demo-fail.xml`](../testng-demo-fail.xml) | Chạy riêng `ScreenshotDemoTest` để minh họa chụp ảnh tự động khi FAIL |
| **Base TestNG** | `ui/setup/BaseUiTest.java` | `@BeforeClass` mở trình duyệt, `@AfterClass` đóng trình duyệt, hỗ trợ `startAsGuest()` |
| **Listener** | `ui/setup/ScreenshotListener.java` | Implement `ITestListener`, override `onTestFailure()` lưu ảnh PNG vào `screenshots/` |
| **Test class** | `ui/tests/HomeTest.java` | 2 test method (`smoke` + `regression`) cho trang chủ |
| **Test class** | `ui/tests/LoginTest.java` | 6 test method + `@DataProvider("loginAccounts")` (4 tài khoản) |
| **Test class** | `ui/tests/EmployeeCrudTest.java` | 5 test method + `dependsOnMethods` (3 bước CRUD) + 2 `@DataProvider` + `@AfterClass cleanUp()` |
| **Test class** | `ui/tests/ScreenshotDemoTest.java` | 1 test method cố ý fail để kiểm chứng `ScreenshotListener` |

---

### [23] Các class Selenium POM đã code (`10 file Java`)
Thư mục gốc: `src/test/java/com/polycoffee/ui/`

| Tầng POM | Class | Trách nhiệm |
| :--- | :--- | :--- |
| `ui/setup/` | `UiConfig.java` | Đọc URL, tài khoản từ `-D` / biến môi trường; tự bật `--headless=new` khi chạy trên CI |
| `ui/setup/` | `DriverManager.java` | Khởi tạo `ChromeDriver`, quản lý an toàn theo luồng bằng `ThreadLocal<WebDriver>` |
| `ui/setup/` | `BaseUiTest.java` | Vòng đời mở/đóng WebDriver cho mọi UI test class |
| `ui/pages/` | `LoginPage.java` | Locator & thao tác đăng nhập, đọc thông báo lỗi đăng nhập |
| `ui/pages/` | `RegisterPage.java` | Locator & thao tác form thêm nhân viên mới, đọc lỗi validate |
| `ui/pages/` | `CrudPage.java` | Tìm nhân viên theo email, sửa họ tên, xóa nhân viên, xử lý alert xác nhận |
| `ui/pages/` | `HomePage.java` | Đọc danh sách tên đồ uống đang bán và đếm số lượng theo từng danh mục |
| `ui/pages/` | `NavBar.java` | Kiểm tra hiển thị menu quản lý, đọc tên người dùng đang đăng nhập, đăng xuất |
| `ui/pages/` | `ErrorPage.java` | Đọc mã lỗi HTTP (403/404) và nội dung thông báo lỗi phân quyền |
| `ui/tests/` | `Week3EmployeeUiTest.java` | Kịch bản E2E Tuần 3 (JUnit + Selenium): Tạo → Đọc → Sửa → Xóa nhân viên, tự dọn trong `finally` |

---

## IV. PHẦN 3 – KẾT QUẢ KIỂM THỬ (MỤC 31 · 32 · 33)

### [31] Kết quả JUnit 5 (Unit Test)
* **Lệnh thực thi:** `mvn test` (dùng OpenJDK 17, không cần khởi động Tomcat/MySQL nhờ Mockito).
* **Kết quả kiểm chứng thực tế:**
  * `Tests run: 69, Failures: 0, Errors: 0, Skipped: 1` → **68 / 68 lượt chạy Unit Test Controller PASS (100%)**.
  * 1 ca `Skipped` mặc định là `Week3EmployeeUiTest` (chỉ chạy khi truyền cờ `-Dpolycoffee.ui=true`).
  * `BUILD SUCCESS`.
* **Trên GitHub Actions (`.github/workflows/test.yml`):** Job `unit-test` chạy `mvn clean test` báo **Xanh (Pass)** và xuất artifact `junit-reports`.

---

### [32] Kết quả TestNG (Suite & Data-Driven)
* **Suite chính (`mvn test -Pui`):**
  * **18 / 18 PASS** (`0 Fail`, `0 Skip`): gồm **6 lượt `smoke`** và **12 lượt `regression`**, chạy đạt cả ở chế độ có giao diện (local) lẫn headless (CI).
  * Có thể lọc chạy nhanh nhóm smoke bằng `mvn test -Pui -Dgroups=smoke` (**6 / 6 PASS**).
* **Suite demo lỗi (`mvn test -Pui -Dtestng.suite=testng-demo-fail.xml`):**
  * **1 / 1 FAIL đúng như thiết kế**, `ScreenshotListener` tự động ghi log và lưu ảnh lỗi vào thư mục `screenshots/`.
* **Báo cáo xuất ra:** `target/surefire-reports/index.html` và `target/surefire-reports/emailable-report.html`.
* **Trên GitHub Actions:** Job `ui-test` (chạy sau `unit-test`) tự động dựng MySQL 8 → nạp `database/polycoffee.sql` → build `PolyCoffee.war` → deploy Tomcat 11.0.29 → chạy `mvn test -Pui` (Chrome headless) → upload artifact `test-execution-results` (gồm `surefire-reports/`, `screenshots/`, `tomcat/logs/`).

---

### [33] Kết quả Selenium 4 (UI Automation – POM) & Bằng chứng ảnh chụp
* Toàn bộ 6 Page Object dùng **100% `WebDriverWait`** (không dùng `Thread.sleep`), chạy ổn định, không phụ thuộc dữ liệu rác nhờ `UUID` email ngẫu nhiên và dọn dẹp tự động trong `@AfterClass` / `finally`.
* **Bằng chứng ảnh chụp thực tế trong `screenshots/`:**
  1. Ảnh tự động chụp bởi `ScreenshotListener` khi chạy `testng-demo-fail.xml`:  
     ![ScreenshotDemoTest](../screenshots/ScreenshotDemoTest_intentionallyFailingCheck_20261203_113048_804.png)
  2. Ảnh tự động chụp trong quá trình debug luồng CRUD nhân viên (`EmployeeCrudTest.createEmployee`):  
     ![EmployeeCrudTest](../screenshots/EmployeeCrudTest_createEmployee_20261203_112902_789.png)

---

## V. HƯỚNG DẪN CHẠY DEMO NHANH & MINH CHỨNG AI (Y5 – Y6)

### 1. Các lệnh chạy kiểm thử tại máy
```bash
# 1. Chạy toàn bộ JUnit 5 Unit Test (68/68 Pass, không cần Tomcat/MySQL)
mvn test

# 2. Chạy TestNG + Selenium nhóm Smoke (6 ca – nhanh nhất khi demo)
mvn test -Pui -Dgroups=smoke

# 3. Chạy toàn bộ TestNG + Selenium Suite (18 ca – smoke + regression)
mvn test -Pui

# 4. Demo chụp ảnh tự động khi test FAIL (lưu vào screenshots/)
mvn test -Pui -Dtestng.suite=testng-demo-fail.xml

# 5. Chạy kịch bản minh chứng Selenium POM Tuần 3 (JUnit + Selenium)
mvn -Dtest=Week3EmployeeUiTest -Dpolycoffee.ui=true test
```

### 2. Danh mục 6 file Minh chứng sử dụng AI (Tiêu chí Y6 – Điểm A)
| STT | File minh chứng | Nội dung chính |
| :---: | :--- | :--- |
| 1 | [01_test_design_ai.md](ai-logs/01_test_design_ai.md) | Đặc tả, Test Plan và 91 Test Cases (Tuần 1 – Y2) |
| 2 | [02_junit_script_ai.md](ai-logs/02_junit_script_ai.md) | Viết Unit Test Controller bằng JUnit 5 + Mockito (Tuần 2 – Y3) |
| 3 | [03_selenium_pom_ai.md](ai-logs/03_selenium_pom_ai.md) | Thiết kế khung Selenium Page Object Model (Tuần 3 – Y4-P1) |
| 4 | [04_debug_logs_ai.md](ai-logs/04_debug_logs_ai.md) | Phân tích & debug lỗi HTTP 500 trang chủ cùng AI |
| 5 | [05_github_actions_ai.md](ai-logs/05_github_actions_ai.md) | Cấu hình CI/CD GitHub Actions chạy Unit + UI headless (Tuần 5 – Y5) |
| 6 | [06_code_review_ai.md](ai-logs/06_code_review_ai.md) | Code review và tối ưu mã nguồn kiểm thử (Tuần 6 – Y6) |

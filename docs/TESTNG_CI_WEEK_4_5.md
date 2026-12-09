# Nghiệm thu TestNG (Tuần 4, Y4 phần 2) và CI/CD (Tuần 5, Y5)

## 1. Cấu trúc mã kiểm thử UI

```text
src/test/java/com/polycoffee/ui/
├── setup/                     # Chuẩn bị: cấu hình, mở/đóng trình duyệt, chụp ảnh khi lỗi
│   ├── UiConfig.java          # URL, tài khoản (đọc từ -D/biến môi trường), bật headless khi CI
│   ├── DriverManager.java     # Tạo ChromeDriver, giữ driver theo luồng (ThreadLocal)
│   ├── BaseUiTest.java        # @BeforeClass mở Chrome, @AfterClass đóng Chrome
│   └── ScreenshotListener.java  # ITestListener: test FAIL → chụp ảnh vào screenshots/
├── pages/                     # Page Object: chỉ chứa locator + hành động
│   ├── LoginPage.java  RegisterPage.java  CrudPage.java     (Tuần 3, đã mở rộng)
│   └── HomePage.java   NavBar.java        ErrorPage.java    (Tuần 4)
└── tests/                     # Kịch bản test: chỉ chứa bước test + assert
    ├── HomeTest.java          # TC_HOME_01 (smoke), TC_HOME_02
    ├── LoginTest.java         # TC_AUTH_01/02/05/06 (DataProvider, smoke), 09, 11, 12, 15
    ├── EmployeeCrudTest.java  # TC_STF_01 → sửa → TC_STF_09 (dependsOnMethods), 02/04, 07/08
    ├── ScreenshotDemoTest.java  # Ca cố ý FAIL để demo chụp ảnh (không nằm trong testng.xml)
    └── Week3EmployeeUiTest.java # Bản JUnit của Tuần 3, giữ lại làm minh chứng
testng.xml                     # Suite chính: nhóm smoke + regression, có listener
testng-demo-fail.xml           # Suite demo chụp ảnh lỗi
```

## 2. Kỹ thuật TestNG theo yêu cầu Tuần 4

| Yêu cầu | Vị trí trong mã |
| :--- | :--- |
| `groups = "smoke"` / `"regression"` | `HomeTest`, `LoginTest`, `EmployeeCrudTest`. `testng.xml` chạy cả hai nhóm, `-Dgroups=smoke` để chỉ chạy smoke |
| `dependsOnMethods` | `EmployeeCrudTest`: `updateEmployeeName` phụ thuộc `createEmployee`, `deleteEmployee` phụ thuộc `updateEmployeeName`. Tạo lỗi thì sửa và xóa bị **SKIP** |
| `@DataProvider` | `LoginTest.loginAccounts` (4 tài khoản), `EmployeeCrudTest.invalidEmployees` (2 dòng), `EmployeeCrudTest.protectedAccounts` (2 dòng) |
| `ITestListener` chụp ảnh | `ScreenshotListener.onTestFailure` lưu `screenshots/<Class>_<method>_<thời điểm>.png` |
| `WebDriverWait`, không `Thread.sleep` | Mọi Page Object |
| Headless cho CI | `UiConfig.headless()`: có biến `CI` hoặc `-Dheadless=true` thì thêm `--headless=new --no-sandbox --disable-dev-shm-usage` |

Số lần chạy của `testng.xml`: smoke 6 (`HomeTest` 1, `LoginTest` 1 + 4 dòng DataProvider) + regression 12 (`HomeTest` 1, `LoginTest` 4, `EmployeeCrudTest` 3 + 2 + 2) = **18**. Kết quả mong đợi tính theo dữ liệu mẫu, nên CSDL phải được nạp lại từ `database/polycoffee.sql` trước khi chạy.

## 3. Chạy ở máy local

1. Nạp `database/polycoffee.sql` vào một CSDL **dành cho test** (script xóa rồi tạo lại bảng).
2. Chạy PolyCoffee trên Tomcat 11 với `DB_URL`, `DB_USER`, `DB_PASSWORD` trỏ tới CSDL đó (Smart Tomcat hoặc Tomcat riêng). Kiểm tra `http://localhost:8080/PolyCoffee/home` mở được.
3. Từ thư mục chứa `pom.xml`:

```sh
mvn test                                   # Chỉ JUnit 5 (Unit test Controller), không cần server
mvn test -Pui                              # Toàn bộ testng.xml, Chrome hiện giao diện
mvn test -Pui -Dgroups=smoke               # Chỉ nhóm smoke
mvn test -Pui -Dheadless=true              # Chrome ẩn, giống CI
mvn test -Pui -Dtestng.suite=testng-demo-fail.xml   # Demo: 1 ca FAIL, có ảnh trong screenshots/
```

Kết quả: console in `[PASS]/[FAIL]/[SKIP]` từng ca, báo cáo ở `target/surefire-reports/` (mở `index.html` hoặc `emailable-report.html`).

Profile `ui` ép surefire dùng provider TestNG và chạy file `${testng.suite}` (mặc định `testng.xml`). Không bật profile thì surefire dùng JUnit Platform, nên các class TestNG không chạy khi `mvn test` thường. Nhờ vậy Unit test không cần server.

## 4. GitHub Actions (`.github/workflows/test.yml`)

| Job | Việc làm |
| :--- | :--- |
| `unit-test` | JDK 17, `mvn clean test` (JUnit 5), upload `junit-reports` |
| `ui-test` (chạy sau `unit-test`) | Service MySQL 8 → nạp `database/polycoffee.sql` → `mvn package` → tải Tomcat 11.0.29 từ Maven Central, kiểm SHA-512, deploy `PolyCoffee.war` → `mvn test -Pui` (Chrome headless vì `CI=true`) → upload `test-execution-results` gồm `target/surefire-reports/`, `screenshots/`, `tomcat/logs/` |

Cách nghiệm thu: push lên `main` → tab **Actions** → workflow **CI Automation Test** có 2 job xanh → cuối trang run, mục **Artifacts**, tải `test-execution-results.zip`.

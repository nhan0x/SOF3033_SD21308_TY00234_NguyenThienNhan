# Nhật ký AI: Viết Unit Test cho Controller (Servlet) bằng JUnit 5 + Mockito (Tuần 2 - Y3)

## 1. Ngữ cảnh & Mục tiêu
- Ngày: 25/11/2026. Dự án PolyCoffee (Java 17, Jakarta Servlet 6.1, Tomcat 11, MySQL 8), `src/test/` ban đầu chỉ có `.gitkeep`.
- Mục tiêu Tuần 2 (README, mục Tuần 2): viết Unit Test cho Controller trong `src/test/java/.../controllers/`, có `@ParameterizedTest` + `@CsvSource`, `assertThrows()`, `@Timeout`, và lệnh `mvn test -Dtest=*ControllerTest` đạt 100% Pass.
- Cơ sở thiết kế: các ca tầng **Unit** trong `docs/TEST_CASES.md`; chiến lược "Unit: Servlet = JUnit 5 + Mockito, mock DAO" trong `docs/TEST_PLAN.md` (mục 4).
- Giai đoạn 1: làm file demo `AuthControllerTest` (gộp nhiều ca) để hiểu test gì, pass hay fail, module hay hàm riêng lẻ.
- Giai đoạn 2: tách thành **mỗi mã Test Case ID một file riêng**, gom theo thư mục chức năng.

## 2. Câu lệnh đã gửi cho AI (Prompt)

**Prompt 1** (hỏi cách chạy web Maven, chuẩn bị môi trường):
> "muốn chạy web maven trên vs code thì thực hiện lệnh terminal ntn"

**Prompt 2** (yêu cầu chính của Tuần 2, mở sẵn file `AuthServlet.java` trong IDE):
> "Hiện tại dựa và Test case tôi đã viết và viết unit test thực hiẹn lộ trình tuần 2 trong readme.md giúp tôi. Và trước tiên là thực hiện 1 file demo trước giải thích file test đó viết test gì? Test pass hay fail? Test module hay hàm riêng lẻ?"

**Prompt 3** (yêu cầu minh chứng):
> "ghi những lệnh promt tôi chat với bạn vào ai-og nhé"

**Prompt 4** (tách test theo từng Test Case ID):
> "bây giờ nè tôi cần bạn test riêng lẻ từng mã test case id luôn và trong folder test thì để folder ví dụ như auth và trong folder auth là từng file test riêng lẻ của từng test case id"

## 3. Kết quả do AI sinh ra (Raw Output)

### 3.1. Trả lời Prompt 1 (tóm tắt)
- Mở terminal trong VS Code, `cd` vào thư mục có `pom.xml`.
- Spring Boot: `mvn spring-boot:run`. Servlet/JSP đóng gói WAR: `mvn tomcat7:run` / `mvn jetty:run` nếu có plugin, hoặc `mvn clean package` rồi copy `target/*.war` vào `webapps` của Tomcat.
- Lệnh hay dùng: `mvn clean`, `mvn compile`, `mvn clean install`, `mvn clean install -DskipTests`. Lỗi `mvn: command not found` thì `brew install maven`.

### 3.2. Trả lời Prompt 2: file demo `AuthControllerTest` (đã được thay bằng 3.4)
24 lần chạy, 0 fail. Trả lời 3 câu hỏi:
1. **Test gì?** Module đăng nhập/đăng xuất của `AuthServlet`.
2. **Pass hay fail?** Cả 24 ca pass; code khớp test case, chưa phát hiện lỗi.
3. **Module hay hàm riêng lẻ?** Cả hai. Phần lớn là **test module** (mock DAO + request/response, chạy thật `PasswordUtil` và `AuthUtil`). `safeTarget()` và `PasswordUtil.matches()` là **test hàm riêng lẻ**.

### 3.3. Trả lời Prompt 3
Tạo file này theo mẫu 4 mục của `docs/ai-logs/README.md`.

### 3.4. Trả lời Prompt 4: mỗi Test Case ID một file

**Phạm vi:** chỉ các ca có cột "Tầng" = **Unit** (Servlet/Filter, DAO được mock): 36 ca. Các ca **Integ** (cần MySQL thật), **Manual** (trình duyệt), **Tĩnh** (quét mã nguồn) và nhóm **Phiếu bán hàng** (chưa có code) không thuộc Tuần 2 nên chưa làm.

**Cấu trúc thư mục** (`src/test/java/com/polycoffee/`):
```
Servlet/ControllerTestBase.java        lớp nền dùng chung (mock request/response/session, hàm dựng Servlet)
controllers/
├── auth/       TC_AUTH_01 02 03 04 05 06 07 09 10 11 12 13 14 15 16   (15 file)
├── category/   TC_CAT_01 02 03 04 09                                  (5 file)
├── drink/      TC_DRK_01 02 03 04 05 06 07                            (7 file)
├── staff/      TC_STF_02 03 06 07                                     (4 file)
├── bill/       TC_BILL_11 12                                          (2 file)
├── stats/      TC_STAT_02 03 06                                       (3 file)
└── extra/      Auth_DaoFailure_ControllerTest                         (1 file, ngoài danh sách TC)
```
Mỗi file tên `TC_<NHÓM>_<SỐ>_ControllerTest.java`, đầu file có Javadoc chép lại mã TC, mô tả, dữ liệu, kết quả mong đợi, BR, và `@DisplayName` mang mã TC. Chạy riêng một ca: `mvn test -Dtest='TC_AUTH_07*'`. Chạy cả nhóm: `mvn test -Dtest='TC_AUTH_*'`.

**Điểm kỹ thuật:**
- Constructor nhận DAO của các Servlet là package-private, nên lớp nền `ControllerTestBase` đặt trong package `com.polycoffee.Servlet` và cung cấp `authServlet(dao)`, `categoryServlet(dao)`, ... Các test ở `controllers/<nhóm>/` gọi qua đó. **Không sửa mã nguồn chính.**
- Gọi Servlet qua `service(ServletRequest, ServletResponse)` (public) thay vì `doGet/doPost` (protected), nên test không cần cùng package.
- Ca `TC_AUTH_09`, `TC_AUTH_15` đi qua cả `AuthFilter` lẫn `AuthServlet` (đúng với luồng nhiều bước trong test case).
- Ca `TC_AUTH_11..14, 16` kiểm thử `AuthFilter` (bộ lọc), còn lại kiểm thử Servlet.
- Dùng `@ParameterizedTest` + `@CsvSource` cho các ca có nhiều giá trị biên: AUTH_03, 04, 10, 16; CAT_02; DRK_02, 03, 05, 06; STF_02, 03; STAT_03. Dùng `assertThrows` ở file `extra/`. `@Timeout(2s)` đặt ở lớp nền.

**Kết quả chạy:**
```
JAVA_HOME=$(/usr/libexec/java_home -v 17) mvn test -Dtest='*ControllerTest'
Tests run: 68, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```
(36 file TC + 1 file extra = 37 class; 68 lần chạy vì các ca tham số hóa chạy nhiều bộ dữ liệu.)

**Kiểm tra test có bắt được lỗi thật (mutation check):** tạm sửa `AuthServlet` thay `else if (!user.isEnabled())` bằng `else if (false)` rồi chạy `mvn test -Dtest='TC_AUTH_07*'` → **FAIL** (`Wanted but not invoked`: Servlet không còn báo "Tài khoản đã bị khóa"). Đã khôi phục file gốc, chạy lại → pass.

## 4. Chỉnh sửa của Sinh viên & Lý do sửa
- **Lỗi môi trường:** Maven trên máy dùng JDK 27 nên Lombok 1.18.44 báo `ExceptionInInitializerError: com.sun.tools.javac.tree.EndPosTable`. Xử lý: chạy với JDK 17 (đúng `maven.compiler.release=17`): `JAVA_HOME=$(/usr/libexec/java_home -v 17) mvn test ...`. Không sửa `pom.xml`.
- **Lỗi code AI sinh lần đầu (demo):** stub `when(userDAO.findByEmail(email))` ở dòng "mật khẩu trống" không bao giờ được gọi, Mockito strict stubs báo `UnnecessaryStubbingException`. Đã đổi sang `lenient().when(...)`.
- **Vị trí thư mục:** bản demo đặt trong package `Servlet` (lệch README). Bản tách từng TC đã đưa về đúng `src/test/java/.../controllers/<nhóm>/` như README, nhờ lớp nền `ControllerTestBase`.
- **Ca có điều kiện cần hiểu khi bảo vệ:**
  - TC_AUTH_13: phần "không có dòng mới trong bảng drinks" được bảo đảm bởi việc `chain.doFilter` không chạy (request bị chặn trước khi tới `DrinkServlet`), không phải bằng truy vấn DB.
  - TC_AUTH_14: chỉ kiểm tra Filter cho đi tiếp; "HTTP 200 hiển thị danh sách" thuộc `BillManageServlet`.
  - TC_CAT_02 (🔶 Q-4): `ParamUtil.getString` đã cắt khoảng trắng, nên tên toàn khoảng trắng bị coi là rỗng. Test pass, xác nhận đặc tả Q-4 theo hướng "có cắt".
  - TC_STAT_06 so sánh với `LocalDate.now()`, có thể lệch nếu chạy đúng lúc qua nửa đêm.
- **Chưa làm:**
  - Các ca Integ/Manual/Tĩnh và nhóm Phiếu bán hàng (xem 3.4).
  - Cột "Trạng thái" trong `docs/TEST_CASES.md` vẫn ghi "Chưa chạy"; cần cập nhật khi chốt kết quả.
  - Nhóm các ca 🔶 dự kiến fail (như TC_STATIC_01) thuộc tầng Tĩnh, chưa viết.
- **Việc sinh viên cần tự làm trước khi bảo vệ:** đọc từng file TC, giải thích được vì sao mock/không mock; tự thử phá một vài chỗ trong Servlet (như mutation check ở 3.4) để thấy test chuyển sang fail.

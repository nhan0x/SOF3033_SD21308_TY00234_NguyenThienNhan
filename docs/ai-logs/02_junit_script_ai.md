# Nhật ký AI: Viết Unit Test cho Controller (Servlet) bằng JUnit 5 + Mockito (Tuần 2 - Y3)

## 1. Ngữ cảnh & Mục tiêu
- Ngày: 25/11/2026. Dự án PolyCoffee (Java 17, Jakarta Servlet 6.1, Tomcat 11, MySQL 8), `src/test/` ban đầu chỉ có `.gitkeep`.
- Mục tiêu Tuần 2 (README, mục Tuần 2): viết Unit Test cho Controller trong `src/test/java/.../controllers/`, có `@ParameterizedTest` + `@CsvSource`, `assertThrows()`, `@Timeout`, và lệnh `mvn test -Dtest=*ControllerTest` đạt 100% Pass.
- Cơ sở thiết kế: các ca tầng **Unit** trong `docs/TEST_CASES.md`; chiến lược "Unit: Servlet = JUnit 5 + Mockito, mock DAO" trong `docs/TEST_PLAN.md` (mục 4).
- Giai đoạn 1: làm file demo `AuthControllerTest` (gộp nhiều ca) để hiểu test gì, pass hay fail, module hay hàm riêng lẻ.
- Giai đoạn 2: tách thành **mỗi mã Test Case ID một file riêng**, gom theo thư mục chức năng.

## 2. Câu lệnh đã gửi cho AI (Prompt)

> Prompt trong mục này đã được biên tập lại (03/12/2026) cho đầy đủ ngữ cảnh, ràng buộc và định dạng đầu ra.

### Prompt 1: Cách chạy web Maven trong VS Code

```text
Ngữ cảnh: Dự án PolyCoffee là web Java 17, Jakarta Servlet 6.1/JSP, đóng gói WAR bằng Maven, chạy trên Tomcat 11.
Tôi đang dùng VS Code trên macOS và đã cài JDK 17 cùng Maven.

Yêu cầu: Hướng dẫn các lệnh terminal để:
1. Biên dịch và đóng gói dự án (clean, compile, package).
2. Chạy ứng dụng trên Tomcat 11 ở máy local và mở được http://localhost:8080/PolyCoffee.
3. Chạy toàn bộ test hoặc chỉ một lớp test.

Ràng buộc: Chỉ dùng lệnh phù hợp với dự án Servlet/WAR (không phải Spring Boot).
Nếu máy có nhiều JDK thì chỉ cách chọn đúng JDK 17.

Đầu ra: danh sách lệnh theo thứ tự, mỗi lệnh có một câu giải thích, kèm cách xử lý lỗi thường gặp.
```

### Prompt 2: Viết Unit Test Tuần 2, bắt đầu bằng một file demo

```text
Vai trò: Bạn là kỹ sư kiểm thử Java, hướng dẫn sinh viên viết Unit Test cho Servlet.

Ngữ cảnh:
- Dự án PolyCoffee: Java 17, Jakarta Servlet 6.1, JDBC, MySQL 8. Thư mục src/test hiện chỉ có .gitkeep.
- Thiết kế test đã có: docs/TEST_CASES.md (chỉ lấy các ca có cột "Tầng" = Unit) và docs/TEST_PLAN.md mục 4
  (chiến lược "Unit: Servlet = JUnit 5 + Mockito, mock DAO").
- Yêu cầu Tuần 2 trong README.md: test đặt trong src/test/java/.../controllers/, có @ParameterizedTest + @CsvSource,
  assertThrows(), @Timeout, và lệnh mvn test -Dtest=*ControllerTest phải đạt 100% Pass.

Yêu cầu: Bước đầu chỉ làm MỘT file demo cho AuthServlet (đăng nhập, đăng xuất), dựa trên các ca TC_AUTH tầng Unit. Sau khi chạy, trả lời:
1. File test kiểm tra những gì (liệt kê theo mã TC)?
2. Kết quả chạy: bao nhiêu ca pass, bao nhiêu ca fail, ca fail là do lỗi code hay lỗi test?
3. Đây là test cả module hay test hàm riêng lẻ? Phần nào mock, phần nào chạy thật, vì sao?

Ràng buộc:
- Không sửa mã nguồn chính trong src/main. Nếu bắt buộc phải sửa thì hỏi tôi trước.
- Mock DAO bằng Mockito, không kết nối CSDL thật.
- Mỗi test có @DisplayName ghi mã TC tương ứng.

Đầu ra: file test, lệnh chạy, kết quả chạy thật (Tests run / Failures), và phần trả lời 3 câu hỏi trên.
```

### Prompt 3: Ghi minh chứng vào ai-log

```text
Yêu cầu: Tạo file docs/ai-logs/02_junit_script_ai.md ghi lại phiên làm việc Tuần 2 này.

Ràng buộc:
- Theo đúng mẫu 4 mục trong docs/ai-logs/README.md: Ngữ cảnh & Mục tiêu, Prompt, Kết quả AI sinh ra, Chỉnh sửa của sinh viên.
- Mỗi prompt ghi rõ mục đích, ngữ cảnh và yêu cầu đã giao.
- Phần kết quả ghi số liệu chạy thật (lệnh, Tests run, Failures), không ghi kết quả dự đoán.
- Phần chỉnh sửa ghi rõ lỗi AI gây ra, cách sửa và những việc chưa làm.
```

### Prompt 4: Tách test thành từng file theo mã Test Case ID

```text
Ngữ cảnh: File demo AuthControllerTest đã chạy pass. Giờ tôi muốn mỗi mã Test Case ID trong docs/TEST_CASES.md
có một file test riêng, để chạy và báo cáo theo từng ca.

Yêu cầu:
1. Phạm vi: tất cả ca có cột "Tầng" = Unit trong TEST_CASES.md. Liệt kê các ca bị loại (Integ, Manual, Tĩnh,
   chức năng chưa có code) và lý do.
2. Cấu trúc thư mục: src/test/java/com/polycoffee/controllers/<nhóm>/, ví dụ auth/, category/, drink/, staff/, bill/, stats/.
3. Tên file: TC_<NHÓM>_<SỐ>_ControllerTest.java. Đầu mỗi file có Javadoc chép lại mã TC, mô tả, dữ liệu,
   kết quả mong đợi và BR liên quan. @DisplayName mang mã TC.
4. Phần dùng chung (mock request/response/session, hàm khởi tạo Servlet) gom vào một lớp nền, không lặp lại ở từng file.
5. Thay file demo bằng bộ file mới.

Ràng buộc:
- Vẫn không sửa src/main.
- Giữ đủ yêu cầu Tuần 2: @ParameterizedTest + @CsvSource cho ca có nhiều giá trị biên, assertThrows, @Timeout.
- Chạy lại mvn test -Dtest='*ControllerTest' và báo kết quả thật.
- Kiểm tra test có bắt được lỗi thật: cố ý phá tạm một điều kiện trong Servlet, chạy lại ca liên quan để thấy fail,
  rồi khôi phục code.

Đầu ra: cây thư mục, bảng số file theo nhóm, lệnh chạy một ca / một nhóm, kết quả chạy.
```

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

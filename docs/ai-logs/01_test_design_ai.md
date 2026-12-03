# Nhật ký AI: Đặc tả, Test Plan và Test Case cho PolyCoffee (Tuần 1 - Y2)

> **Ghi chú:** phần "Prompt" được viết lại dựa trên nội dung công việc và lịch sử commit (`c103231`, `876857a`, `8d1654b`, ngày 21/11/2026), có biên tập cho đầy đủ ngữ cảnh.

## 1. Ngữ cảnh & Mục tiêu
- Ngày: 21/11/2026. Dự án PolyCoffee (Java Servlet/JSP, JDBC, MySQL 8). Đã có mã nguồn `src/main` (Lab 4–6).
- Mục tiêu Tuần 1 (README, mục Tuần 1): điền `SPECIFICATIONS.md`, rồi dùng AI sinh **Test Plan** và **Test Case** (Y2).
- Thứ tự làm: (1) đặc tả 4.0, (2) `TEST_PLAN.md`, (3) `TEST_CASES.md`. Mỗi bước dùng kết quả bước trước làm đầu vào ("RAG" thủ công: đưa đặc tả và mã nguồn vào ngữ cảnh để AI không bịa chức năng).

- Về syllabus: ở phiên làm việc trước, sinh viên đã yêu cầu AI bám theo syllabus. Sau đó sinh viên quyết định **không cần bám syllabus nữa vì đã cũ**, tiếp tục làm theo cách đang có.

## 2. Câu lệnh đã gửi cho AI (Prompt)

### Prompt 1: Viết đặc tả `SPECIFICATIONS.md` bản 4.0

```text
Vai trò: Bạn là Business Analyst kiêm Tester. Bạn viết đặc tả phần mềm làm đầu vào cho việc thiết kế kiểm thử.

Ngữ cảnh:
- Dự án PolyCoffee (môn SOF3033): web quản lý quán cà phê, Java 17, Jakarta Servlet/JSP, JDBC, MySQL 8, chạy trên Tomcat 11.
- Mã nguồn Lab 4–6 nằm trong src/main/java/com/polycoffee (Servlet, Filter, DAO, Entity, Util) và src/main/webapp (JSP).
  Script CSDL và dữ liệu mẫu nằm ở database/polycoffee.sql.
- docs/SPECIFICATIONS.md hiện là bản cũ. Bản 4.0 sẽ được dùng để lập Test Plan và sinh Test Case ở các bước sau.

Đầu vào: toàn bộ src/main và database/polycoffee.sql.

Yêu cầu: Viết lại SPECIFICATIONS.md bản 4.0 gồm các mục:
1. Tổng quan hệ thống và vai trò người dùng (khách, nhân viên, quản lý).
2. Dữ liệu mẫu lấy từ polycoffee.sql (tài khoản, loại, đồ uống, hóa đơn).
3. Quy tắc nghiệp vụ, mỗi quy tắc một mã BR-01, BR-02, ...
4. Yêu cầu phi chức năng NFR-xx (bảo mật, mã hóa mật khẩu, hiệu năng, giao diện).
5. Bảng validate từng trường: bắt buộc, kiểu dữ liệu, giới hạn, thông báo lỗi.
6. Ma trận phân quyền theo đường dẫn URL.
7. Rủi ro R-xx và điểm chưa chốt Q-x.

Ràng buộc:
- Chỉ ghi hành vi có thật trong code, kèm tên file/lớp nguồn khi cần đối chiếu. Không tự thêm chức năng.
- Điều không chắc chắn thì đưa vào mục rủi ro hoặc điểm chưa chốt, không đoán.
- Viết tiếng Việt, câu ngắn, rõ nghĩa.

Đầu ra: một file Markdown. Dùng bảng cho phần validate và phân quyền. Mã BR/NFR/R/Q đánh số liên tục để truy vết.
```

### Prompt 2: Lập `TEST_PLAN.md`

```text
Vai trò: Bạn là Test Lead, lập kế hoạch kiểm thử cho dự án PolyCoffee.

Ngữ cảnh:
- Đặc tả đã chốt: docs/SPECIFICATIONS.md bản 4.0 (BR-01..BR-32, NFR-01..NFR-07, R-01..R-10, Q-1..Q-5).
- Lộ trình môn học có 6 tuần: Tuần 1 thiết kế test, Tuần 2 Unit Test (JUnit 5 + Mockito), Tuần 3 Selenium POM,
  Tuần 4 TestNG, Tuần 5 CI GitHub Actions, Tuần 6 code review.
- Môi trường: Java 17, Maven, Tomcat 11, MySQL 8, Chrome.

Đầu vào: docs/SPECIFICATIONS.md và README.md (phần lộ trình 6 tuần).

Yêu cầu: Viết docs/TEST_PLAN.md gồm:
1. Mục tiêu và phạm vi (trong phạm vi / ngoài phạm vi, có lý do).
2. Chiến lược theo tầng: Unit, Integration, UI Selenium, kiểm tra tĩnh. Mỗi tầng ghi công cụ và đối tượng kiểm thử.
3. Môi trường và dữ liệu kiểm thử.
4. Kỹ thuật thiết kế ca: phân vùng tương đương, giá trị biên, bảng quyết định, chuyển trạng thái, đoán lỗi.
5. Phân bổ số ca dự kiến theo nhóm chức năng.
6. Tiêu chí bắt đầu, tiêu chí hoàn thành, tiêu chí tạm dừng.
7. Rủi ro kiểm thử và cách giảm thiểu.
8. Lịch thực hiện theo 6 tuần.

Ràng buộc: Mọi nhóm chức năng trong kế hoạch phải truy vết được về BR/NFR trong đặc tả. Không đưa vào chức năng mà đặc tả không có.

Đầu ra: file Markdown tiếng Việt, đánh số mục, dùng bảng cho chiến lược, phân bổ ca và lịch.
```

### Prompt 3: Sinh `TEST_CASES.md`

```text
Vai trò: Bạn là Test Designer, viết bộ test case chi tiết, đủ để người khác chạy lại mà không cần hỏi thêm.

Ngữ cảnh:
- Đặc tả: docs/SPECIFICATIONS.md bản 4.0. Kế hoạch: docs/TEST_PLAN.md (chiến lược tầng, kỹ thuật, phân bổ ca).
- Dữ liệu nền lấy từ database/polycoffee.sql: 3 tài khoản, 4 loại, 9 đồ uống, 3 hóa đơn.
- Bộ ca này sẽ được tự động hóa dần ở Tuần 2 (Unit), Tuần 3–4 (Selenium/TestNG).

Đầu vào: SPECIFICATIONS.md, TEST_PLAN.md, database/polycoffee.sql.

Yêu cầu: Viết docs/TEST_CASES.md. Mỗi ca có đủ các cột:
- Mã ca theo nhóm: TC_AUTH_xx, TC_CAT_xx, TC_DRK_xx, TC_STF_xx, TC_BILL_xx, TC_STAT_xx, ...
- Mã BR/NFR truy vết, mức ưu tiên P1–P3, kỹ thuật thiết kế, tầng kiểm thử (Unit / Integ / UI / Manual / Tĩnh).
- Điều kiện tiên quyết, dữ liệu kiểm thử, các bước thực hiện, kết quả mong đợi, trạng thái (mặc định "Chưa chạy").

Ràng buộc:
- Kết quả mong đợi phải cụ thể và kiểm chứng được: ghi đúng thông báo lỗi, URL chuyển hướng,
  số tiền tính sẵn từ dữ liệu mẫu.
- Ca nhằm xác nhận một rủi ro R-xx hoặc điểm chưa chốt Q-x thì đánh dấu 🔶 và ghi hành vi thật của code.
- Chức năng chưa có code (phiếu bán hàng) vẫn viết ca nhưng ghi rõ "chưa có code".
- Mỗi BR phải có ít nhất một ca. Cuối file có bảng thống kê số ca theo nhóm và theo mức ưu tiên.

Đầu ra: file Markdown tiếng Việt, mỗi nhóm chức năng một bảng.
```

## 3. Kết quả do AI sinh ra (Raw Output)

Ba tài liệu trong `docs/` (nội dung gốc xem trực tiếp trong các file):

| Tài liệu | Kết quả chính |
| :--- | :--- |
| `SPECIFICATIONS.md` (bản 4.0, 370 dòng) | Quy tắc **BR-01 đến BR-32**, **NFR-01 đến NFR-07**, bảng validate, phân quyền, rủi ro **R-01 đến R-10**, điểm chưa chốt **Q-1 đến Q-5** |
| `TEST_PLAN.md` (bản 4.0, 136 dòng) | Chiến lược 4 tầng, môi trường, kỹ thuật thiết kế, dữ liệu kiểm thử, phân bổ ca theo nhóm, tiêu chí, lịch 6 tuần |
| `TEST_CASES.md` | **91 ca** (65 ca P1, 6 ca 🔶), mỗi ca truy vết về BR/NFR, dữ liệu nền gồm 3 tài khoản, 4 loại, 9 đồ uống, 3 hóa đơn |

Phân bổ ca theo nhóm (trích TEST_PLAN mục 7): đăng nhập/phân quyền 17, trang chủ 2, loại đồ uống 9, đồ uống 13, nhân viên 12, hóa đơn 12, phiếu bán hàng 8, thống kê 9, phi chức năng 7, tĩnh 2.

## 4. Chỉnh sửa của Sinh viên & Lý do sửa
- **Chốt phạm vi phiếu bán hàng (Q-3):** nhóm BR-25 đến BR-28 là đặc tả của Lab 7–8, lúc viết chưa có code. Giữ trong kế hoạch và đánh dấu "chưa có code" ở TEST_CASES thay vì bỏ, để khi làm `PosServlet` thì có sẵn ca.
- **Giữ nguyên các ca 🔶:** các ca giả thuyết lỗi (như hủy hóa đơn đã thanh toán, R-05) ghi theo hành vi thật của code. Nếu kết quả khác mong đợi thì ghi là lỗi thật, không sửa mong đợi cho khớp.
- **Cập nhật 25/11/2026:** sau khi viết Unit Test Tuần 2 (xem `02_junit_script_ai.md`), cập nhật đầu `TEST_CASES.md`: 36 ca tầng Unit đã có mã test tự động và Pass. 55 ca còn lại vẫn "Chưa chạy". Q-4 (cắt khoảng trắng khi nhập tên) được xác nhận bằng TC_CAT_02: `ParamUtil.getString` có cắt.
- **Đồng bộ tài liệu với code (30/11/2026):** `TEST_PLAN.md` (nâng lên bản 4.1) và `TEST_CASES.md` ban đầu ghi **Tomcat 9, `javax`, MySQL 8**, trong khi code thật dùng **Tomcat 11, `jakarta`, SQL Server**. Đã sửa: môi trường, tầng Integration, Q-1 (chốt `jakarta`/Tomcat 11), lịch Tuần 3 (thực tế làm Selenium POM, Integration DAO dời lại) và bỏ ghi chú "repo chỉ có app console".
- **Còn lệch (chưa sửa):** `SPECIFICATIONS.md` 4.0 vẫn viết cho MySQL và `javax` (mục 2, mục 3.2 DDL, R-07, R-09). Cần cập nhật riêng nếu muốn đặc tả khớp code.
- **Điều AI làm tốt / cần kiểm tra lại:** AI tính sẵn số tiền từ dữ liệu mẫu, nhưng sinh viên phải tự cộng lại ít nhất vài ca (hóa đơn, doanh thu, top bán chạy) trước khi tin, vì sai một dòng dữ liệu mẫu sẽ lệch cả chuỗi ca.
- **Việc sinh viên cần tự làm trước khi bảo vệ:** giải thích được vì sao có 91 ca, vì sao chia P1/P2/P3, và một ca 🔶 bất kỳ kiểm tra rủi ro nào.

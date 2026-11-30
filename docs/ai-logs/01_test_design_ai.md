# Nhật ký AI: Đặc tả, Test Plan và Test Case cho PolyCoffee (Tuần 1 - Y2)

> **Lưu ý trung thực:** phần "Prompt" dưới đây được viết lại từ nội dung công việc và lịch sử commit (`c103231`, `876857a`, `8d1654b`, ngày 21/11/2026), không phải bản sao nguyên văn từng câu đã gõ. Trước khi nộp, sinh viên thay bằng câu lệnh gốc nếu còn lưu.

## 1. Ngữ cảnh & Mục tiêu
- Ngày: 21/11/2026. Dự án PolyCoffee (Java Servlet/JSP, JDBC, MySQL 8). Đã có mã nguồn `src/main` (Lab 4–6).
- Mục tiêu Tuần 1 (README, mục Tuần 1): điền `SPECIFICATIONS.md`, rồi dùng AI sinh **Test Plan** và **Test Case** (Y2).
- Thứ tự làm: (1) đặc tả 4.0, (2) `TEST_PLAN.md`, (3) `TEST_CASES.md`. Mỗi bước dùng kết quả bước trước làm đầu vào ("RAG" thủ công: đưa đặc tả và mã nguồn vào ngữ cảnh để AI không bịa chức năng).

- Về syllabus: ở phiên làm việc trước, sinh viên đã yêu cầu AI bám theo syllabus. Sau đó sinh viên quyết định **không cần bám syllabus nữa vì đã cũ**, tiếp tục làm theo cách đang có.

## 2. Câu lệnh đã gửi cho AI (Prompt)

**Prompt 1** (đặc tả, tóm tắt):
> "Đọc mã nguồn Lab 4–6 của PolyCoffee và viết lại `SPECIFICATIONS.md` bản 4.0: dữ liệu mẫu, quy tắc nghiệp vụ đánh mã BR-xx, bảng validate, phân quyền theo đường dẫn, rủi ro R-xx và điểm chưa chốt Q-x. Chỉ ghi điều có trong code, điều chưa chắc thì đưa vào mục rủi ro."

**Prompt 2** (Test Plan, tóm tắt):
> "Dựa vào SPECIFICATIONS 4.0, lập `TEST_PLAN.md`: mục tiêu, phạm vi, chiến lược theo các tầng của lộ trình 6 tuần (Unit, Integration, Selenium, Tĩnh), môi trường, kỹ thuật thiết kế (EP, BVA, bảng quyết định, chuyển trạng thái, đoán lỗi), tiêu chí bắt đầu/hoàn thành, rủi ro, lịch."

**Prompt 3** (Test Case, tóm tắt):
> "Từ Test Plan và đặc tả, sinh `TEST_CASES.md`: mỗi ca có mã, BR/NFR truy vết, mức ưu tiên P1–P3, kỹ thuật, tầng kiểm thử, dữ liệu mẫu, các bước và kết quả mong đợi. Tính sẵn số tiền trong kết quả mong đợi từ dữ liệu mẫu. Ca nhằm xác nhận rủi ro thì đánh dấu 🔶."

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

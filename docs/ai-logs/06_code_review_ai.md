# Nhật ký AI: Code review và tối ưu mã nguồn test (Tuần 6 - Y6)

## 1. Ngữ cảnh & Mục tiêu
- Ngày: 03/12/2026. Công cụ: Claude Code (trong VS Code).
- Phạm vi review: bộ Selenium Tuần 3 (`ui/pages/*`, `ui/Week3EmployeeUiTest.java`) trước khi nâng cấp sang TestNG (Tuần 4). Bộ JUnit Tuần 2 (`controllers/*`) đã review ở `02_junit_script_ai.md`.
- Mục tiêu (cẩm nang Tuần 6, bước 6.1): tối ưu selector, bỏ code thừa, refactor cấu trúc, tìm chỗ dễ gây test chập chờn (flaky).

## 2. Câu lệnh đã gửi cho AI (Prompt)
> "Bạn có thể giúp tôi đọc readme.md lộ trình của thầy và làm full rồi report update lại cho tôi tiến độ hoàn thành như thế nào? và đã làm những gì nhé"

Khi làm Tuần 4, AI đọc lại mã Tuần 3 và nêu các vấn đề dưới đây trước khi viết thêm.

## 3. Kết quả do AI sinh ra (Raw Output)

| # | Vấn đề tìm thấy | Mức độ | Đã xử lý |
| :---: | :--- | :---: | :--- |
| 1 | `LoginPage.login()` luôn đợi URL `/home`. Không viết được ca đăng nhập **sai**: ca đó sẽ chờ 10 giây rồi ném `TimeoutException` thay vì assert thông báo lỗi | Cao | Tách `open()`, `submit()` (không giả định kết quả), `errorMessage()`, `isDisplayed()`. Giữ `login()` cũ để test Tuần 3 không phải sửa |
| 2 | `RegisterPage.registerEmployee()` bấm Lưu rồi trả về ngay. Bước sau có thể đọc trang **cũ** trước khi form gửi xong (race condition, test chập chờn) | Trung bình | Thêm `wait.until(stalenessOf(nút Lưu))`: đợi trang cũ bị thay thế rồi mới đi tiếp. `LoginPage.submit()` làm tương tự |
| 3 | `CrudPage.deleteEmployeeIfPresent()` tự viết chuỗi bấm Xóa, chấp nhận hộp thoại, đợi dòng biến mất. Ca xóa mới sẽ phải chép lại | Thấp | Tách hàm riêng `confirmDelete(row)`, dùng chung cho `deleteEmployee()` và `deleteEmployeeIfPresent()` |
| 4 | Không đọc được thông báo flash (`Đã lưu nhân viên`, lỗi khi xóa). Test chỉ kiểm tra gián tiếp qua bảng | Trung bình | Thêm `successMessage()` (`.msg.ok[role='status']`) và `errorMessage()` (`.msg.err[role='alert']`) |
| 5 | Chrome bản mới hiện popup "mật khẩu bị lộ" sau khi đăng nhập bằng `123456`. Popup có thể che phần tử khi chạy có giao diện | Trung bình | Tắt trình quản lý mật khẩu qua `prefs` trong `DriverManager` |
| 6 | Driver tạo trực tiếp trong từng class test. Listener chụp ảnh không lấy được driver | Cao (cho Tuần 4) | `DriverManager` giữ driver bằng `ThreadLocal`. `BaseUiTest` mở/đóng Chrome. `ScreenshotListener` gọi `DriverManager.get()` |
| 7 | Selector | Ổn | Đã ưu tiên `By.id` và CSS theo `action`/`data-label`, không dùng XPath tuyệt đối hay chỉ số dòng. Giữ nguyên |
| 8 | `CrudPage.findEmployee()` chỉ tìm trên **trang 1** của danh sách (phân trang 10 dòng) | Thấp | **Chưa sửa**: dữ liệu mẫu có 3 tài khoản và test tự dọn. Nếu CSDL test có hơn 10 nhân viên thì cần thêm ô tìm kiếm/lọc theo email |
| 10 | **Phát hiện khi chạy thật:** `CrudPage` dùng `td[data-label='Họ tên']`, còn `staff/list.jsp` ghi `data-label="Họ và tên"`. Test Tuần 3 do AI viết **chưa từng chạy thật** nên lỗi không lộ ra | Cao | Sửa locator. Ảnh lỗi do `ScreenshotListener` chụp: `screenshots/EmployeeCrudTest_createEmployee_20261203_112902_789.png` |
| 11 | **Phát hiện khi chạy thật:** `Week3EmployeeUiTest` tự tạo Chrome và chưa tắt popup mật khẩu (mục 5), nên `TimeoutException` khi chờ ô `fullname` | Trung bình | Cho test Tuần 3 dùng chung `DriverManager.start()/quit()` |
| 12 | `testng.xml` có 2 khối `<test>` (Smoke, Regression). Chạy `-Dgroups=smoke` thì mỗi ca smoke chạy **2 lần** (12 thay vì 6) | Thấp | Gộp thành 1 khối `<test>` gồm cả hai nhóm |
| 9 | Kết quả mong đợi (8 đồ uống, `staff1` có hóa đơn) phụ thuộc dữ liệu mẫu | Thấp | Ghi rõ trong Javadoc `HomeTest` và `docs/TESTNG_CI_WEEK_4_5.md`. CI nạp lại script mỗi lần chạy |

## 4. Chỉnh sửa của Sinh viên & Lý do sửa
- Giữ `Week3EmployeeUiTest` (JUnit) làm minh chứng Tuần 3, không xóa. Luồng tương đương ở Tuần 4 là `EmployeeCrudTest` (TestNG, có `dependsOnMethods`).
- Mục 8 chấp nhận rủi ro, ghi lại để trả lời khi Thầy hỏi "test có chạy được trên dữ liệu thật không".
- **Điểm AI làm sai, chỉ lộ ra khi chạy thật:** mục 10, 11, 12. Bài học: review bằng mắt (mục 1–9) không thay được một lần chạy thật. Locator phải đối chiếu với file JSP/HTML thật, không đoán theo tên cột trên giao diện.
- **Câu hỏi bảo vệ:** "Chỉ ra điểm nào AI làm sai mà bạn đã tự tay sửa lại": dùng mục 10 (locator sai, có ảnh lỗi làm bằng chứng) và mục 1, 2 (một hàm làm hai việc, thiếu đợi sau khi submit).

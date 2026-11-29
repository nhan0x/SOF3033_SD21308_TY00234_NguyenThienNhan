# Nghiệm thu Selenium tuần 3 (Y4 - P1)

- `LoginPage` đăng nhập tài khoản quản lý.
- `RegisterPage` tạo tài khoản qua form **Thêm nhân viên** của quản lý. Đây là luồng tạo tài khoản có sẵn trong PolyCoffee.
- `CrudPage` mở form tạo, tìm nhân viên theo email, sửa họ tên và xóa nhân viên. Page Object dùng `WebDriverWait` cho các bước đợi điều hướng, phần tử và hộp thoại xác nhận.
- `Week3EmployeeUiTest` kiểm tra tên sau khi tạo và sửa, sau đó xác nhận email đã biến mất khỏi danh sách. Mỗi lần chạy dùng email riêng và dọn nhân viên thử nghiệm trong `finally`.

## Chạy trên Chrome ở máy local

Chuẩn bị JDK 17, Maven, Google Chrome và PolyCoffee đang chạy trên Tomcat 11 với MySQL 8. Nếu cần dữ liệu mẫu, nạp `database/polycoffee.sql` vào MySQL dành riêng cho test vì script tạo lại các bảng. Test mặc định dùng tài khoản quản lý mẫu. Nếu dùng tài khoản khác, đặt hai biến môi trường `POLYCOFFEE_UI_EMAIL` và `POLYCOFFEE_UI_PASSWORD`.

Từ thư mục chứa `pom.xml`, chạy:

```sh
mvn -Dtest=Week3EmployeeUiTest -Dpolycoffee.ui=true test
```

URL mặc định là `http://localhost:8080/PolyCoffee`. Có thể đổi bằng `-Dpolycoffee.ui.url=http://localhost:8080` nếu ứng dụng được triển khai ở context gốc. ChromeDriver do Selenium Manager tìm. Nếu máy đã có ChromeDriver tương thích, có thể truyền `-Dwebdriver.chrome.driver=/duong-dan/chromedriver`.

Bài test mở Chrome có giao diện và tự đóng sau khi chạy. Xem kết quả Maven hoặc `target/surefire-reports/com.polycoffee.ui.Week3EmployeeUiTest.txt`. Khi nghiệm thu, chạy lệnh trên và nộp URL trỏ trực tiếp đến commit Selenium POM trên repo.

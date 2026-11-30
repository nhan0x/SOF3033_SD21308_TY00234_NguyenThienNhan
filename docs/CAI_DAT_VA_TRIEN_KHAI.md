# HƯỚNG DẪN CÀI ĐẶT VÀ TRIỂN KHAI POLYCOFFEE

Ứng dụng web quản lý quán cà phê: Java 17, Servlet/JSP (Jakarta), SQL Server, Tomcat 10.1 trở lên (đã thử trên Tomcat 11).

## 1. Yêu cầu

| Thành phần | Phiên bản | Ghi chú |
| :--- | :--- | :--- |
| JDK | 17 | **Build bằng JDK 17.** Maven chạy trên JDK mới hơn (ví dụ 27) sẽ lỗi vì Lombok chưa tương thích |
| Maven | 3.6+ | |
| SQL Server | 2012 trở lên | Dùng `OFFSET … FETCH` để phân trang |
| Tomcat | 10.1 hoặc 11 | Dùng `jakarta.servlet`. Tomcat 9 trở xuống **không** chạy được bản này |

Nếu Maven mặc định dùng JDK khác 17, đặt trước khi build:

```bash
export JAVA_HOME=$(/usr/libexec/java_home -v 17)   # macOS
```

## 2. Tạo cơ sở dữ liệu

Mở `database/polycoffee-sqlserver.sql` trong SSMS và chạy trên cơ sở dữ liệu mới.
Nếu đã có cơ sở dữ liệu `polycoffee`, dùng một tên khác ở các câu lệnh
`DB_ID`, `CREATE DATABASE`, `USE` và trong chuỗi kết nối.

Để nâng cấp cơ sở dữ liệu có sẵn theo cấu trúc PolyCoffee trước đây, thêm hai
cột dưới đây vào đúng cơ sở dữ liệu ứng dụng. Các cột cho phép giá trị rỗng
để giữ lại dữ liệu cũ.

```sql
ALTER TABLE drinks ADD description NVARCHAR(500) NULL;
ALTER TABLE users ADD phone NVARCHAR(30) NULL;
```

Trên SQL Server, chạy thêm hai khối `CREATE PROCEDURE` ở cuối script để bật thống kê.

Nếu đang dùng bản MySQL trước đây, hai câu lệnh nâng cấp tương tự với
`VARCHAR` thay cho `NVARCHAR`.

Dữ liệu mẫu gồm 3 tài khoản (mật khẩu `123456`), 4 loại, 9 đồ uống, 3 hóa đơn:

| Email | Vai trò |
| :--- | :--- |
| `manager@polycoffee.com` | Quản lý |
| `staff1@polycoffee.com`, `staff2@polycoffee.com` | Nhân viên |

## 3. Cấu hình kết nối (không ghi cứng trong mã nguồn)

Đặt các biến môi trường trong tiến trình chạy Tomcat:

```bash
export DB_URL='jdbc:sqlserver://localhost:1433;databaseName=polycoffee;encrypt=true;trustServerCertificate=true'
export DB_USER='sa'
# Đặt DB_PASSWORD bằng mật khẩu của tài khoản SQL Server.
```

`trustServerCertificate=true` dành cho máy local. Khi triển khai, dùng chứng chỉ
được tin cậy và bỏ tùy chọn này. Maven loại `db.properties` khỏi WAR.

## 4. Build và chạy

```bash
mvn clean package            # tạo target/PolyCoffee.war
cp target/PolyCoffee.war $CATALINA_HOME/webapps/
$CATALINA_HOME/bin/catalina.sh run      # Windows: bin\catalina.bat run
```

Mở <http://localhost:8080/PolyCoffee/>.

| Đường dẫn | Ai dùng |
| :--- | :--- |
| `/home` | Tất cả (thực đơn) |
| `/employee/pos`, `/employee/pos/history` | Tài khoản đã đăng nhập |
| `/auth/login`, `/auth/logout` | Tất cả |
| `/manager/categories`, `/drinks`, `/staff`, `/bills` | Quản lý |
| `/manager/stats/revenue`, `/manager/stats/top-drinks` | Quản lý |

Nhân viên truy cập `/manager/*` nhận lỗi 403. Biểu đồ doanh thu dùng Chart.js từ CDN nên cần Internet.

## 5. Gửi email cấp lại mật khẩu

Thông tin mail đọc từ biến môi trường của tiến trình Tomcat, không nằm trong mã nguồn:

```bash
export MAIL_USER='tai-khoan@gmail.com'
export MAIL_PASSWORD='mat-khau-ung-dung'     # Gmail: dùng App Password
# Tùy chọn: MAIL_HOST (mặc định smtp.gmail.com), MAIL_PORT (mặc định 587)
```

Để thử mà không gửi thật, dùng máy chủ giả lập như Mailpit: `MAIL_HOST=localhost MAIL_PORT=1025` (bỏ trống `MAIL_USER`, gửi không xác thực).
Nếu chưa cấu hình hoặc gửi lỗi, mật khẩu cũ được khôi phục và hệ thống báo "Gửi email thất bại, mật khẩu chưa bị thay đổi".

## 6. Chạy kiểm thử

Chạy bộ test Maven bằng Java 17:

```bash
mvn clean test
```

Khi kiểm thử tích hợp, khởi tạo một cơ sở dữ liệu riêng từ script ở mục 2 rồi đặt
`DB_URL`, `DB_USER` và `DB_PASSWORD` trước khi khởi động Tomcat.

## 7. Ảnh đồ uống

Ảnh tải lên lưu vào thư mục `images/` của ứng dụng đã triển khai và **mất khi deploy lại WAR** (BR-14, rủi ro R-06). Ảnh mẫu trong dữ liệu (`cafe-den.jpg`...) chưa có file, hệ thống tự hiện ảnh thay thế `no-image.svg` cho tới khi tải ảnh thật lên.

## 8. Kiểm tra luồng bán hàng

Đăng nhập bằng tài khoản nhân viên, mở **Bán hàng**, thêm đồ uống, chỉnh số lượng
rồi hoàn thành hoặc hủy đơn. Kiểm tra kết quả trong **Lịch sử hóa đơn** và, với
tài khoản quản lý, tại **Hóa đơn** và **Doanh thu**.

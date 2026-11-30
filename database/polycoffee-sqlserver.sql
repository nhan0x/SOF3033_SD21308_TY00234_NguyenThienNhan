-- SQL Server 2012 trở lên. Chạy trên cơ sở dữ liệu mới.
-- Tài khoản mẫu sử dụng mật khẩu 123456.
IF DB_ID(N'polycoffee') IS NULL
    CREATE DATABASE polycoffee;
GO
USE polycoffee;
GO

CREATE TABLE categories (
    id    INT IDENTITY(1,1) PRIMARY KEY,
    name  NVARCHAR(100) NOT NULL UNIQUE
);

CREATE TABLE users (
    id        INT IDENTITY(1,1) PRIMARY KEY,
    fullname  NVARCHAR(100) NOT NULL,
    email     NVARCHAR(100) NOT NULL UNIQUE,
    password  NVARCHAR(100) NOT NULL,              -- SHA-256 dạng hex, 64 ký tự
    phone     NVARCHAR(30) NULL,
    manager   BIT NOT NULL DEFAULT 0,     -- 1: quản lý, 0: nhân viên
    enabled   BIT NOT NULL DEFAULT 1       -- 1: đang hoạt động, 0: bị khóa
);

CREATE TABLE drinks (
    id           INT IDENTITY(1,1) PRIMARY KEY,
    name         NVARCHAR(100) NOT NULL,
    image        NVARCHAR(255) NULL,
    description  NVARCHAR(500) NULL,
    unit_price   DECIMAL(18,0) NOT NULL CHECK (unit_price >= 0),
    discount     FLOAT NOT NULL DEFAULT 0 CHECK (discount BETWEEN 0 AND 1),
    available    BIT NOT NULL DEFAULT 1,   -- 1: đang bán, 0: ngừng bán
    category_id  INT NOT NULL,
    CONSTRAINT fk_drinks_categories FOREIGN KEY (category_id) REFERENCES categories(id)
);

CREATE TABLE bills (
    id           BIGINT IDENTITY(1,1) PRIMARY KEY,
    user_id      INT NOT NULL,
    created_at   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    checkout_at  DATETIME NULL,
    status       INT NOT NULL DEFAULT 0 CHECK (status IN (0, 1, 2)),  -- 0: đang xử lý, 1: đã thanh toán, 2: đã hủy
    CONSTRAINT fk_bills_users FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE bill_details (
    id          BIGINT IDENTITY(1,1) PRIMARY KEY,
    bill_id     BIGINT NOT NULL,
    drink_id    INT NOT NULL,
    unit_price  DECIMAL(18,0) NOT NULL,           -- giá tại thời điểm bán (chụp lại)
    discount    FLOAT NOT NULL DEFAULT 0,        -- giảm giá tại thời điểm bán
    quantity    INT NOT NULL CHECK (quantity > 0),
    CONSTRAINT fk_bd_bills  FOREIGN KEY (bill_id)  REFERENCES bills(id) ON DELETE CASCADE,
    CONSTRAINT fk_bd_drinks FOREIGN KEY (drink_id) REFERENCES drinks(id),
    CONSTRAINT uq_bd UNIQUE (bill_id, drink_id)
);

-- ---------------------------------------------------------------------------
-- Dữ liệu mẫu
-- ---------------------------------------------------------------------------
INSERT INTO users(fullname, email, password, manager, enabled) VALUES
(N'Nguyễn Quản Lý', 'manager@polycoffee.com', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 1, 1),
(N'Trần Văn Nhân',  'staff1@polycoffee.com',  '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 0, 1),
(N'Lê Thị Viên',    'staff2@polycoffee.com',  '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 0, 1);

INSERT INTO categories(name) VALUES (N'Cà phê'), (N'Trà'), (N'Sinh tố'), (N'Nước ép');

INSERT INTO drinks(name, image, unit_price, discount, available, category_id) VALUES
(N'Cà phê đen',      'cafe-den.jpg',    20000, 0,   1, 1),
(N'Cà phê sữa',      'cafe-sua.jpg',    25000, 0,   1, 1),
(N'Bạc xỉu',         'bac-xiu.jpg',     29000, 0.1, 1, 1),
(N'Trà đào cam sả',  'tra-dao.jpg',     35000, 0,   1, 2),
(N'Trà vải',         'tra-vai.jpg',     32000, 0,   1, 2),
(N'Sinh tố bơ',      'sinh-to-bo.jpg',  40000, 0,   1, 3),
(N'Sinh tố xoài',    'sinh-to-xoai.jpg',38000, 0,   1, 3),
(N'Nước ép cam',     'ep-cam.jpg',      35000, 0,   1, 4),
(N'Nước ép dưa hấu', 'ep-dua-hau.jpg',  30000, 0,   0, 4);

INSERT INTO bills(user_id, created_at, checkout_at, status) VALUES
(2, DATEADD(day, -2, CURRENT_TIMESTAMP), DATEADD(day, -2, CURRENT_TIMESTAMP), 1),
(2, DATEADD(day, -1, CURRENT_TIMESTAMP), DATEADD(day, -1, CURRENT_TIMESTAMP), 1),
(3, CURRENT_TIMESTAMP, NULL, 0);

INSERT INTO bill_details(bill_id, drink_id, unit_price, discount, quantity) VALUES
(1, 1, 20000, 0,   2), (1, 4, 35000, 0, 1),
(2, 2, 25000, 0,   3), (2, 6, 40000, 0, 1), (2, 3, 29000, 0.1, 2),
(3, 5, 32000, 0,   2);
GO

CREATE PROCEDURE dbo.PolyCoffeeTopDrinks
    @fromDate DATE,
    @untilDate DATE,
    @maxRows INT
AS
BEGIN
    SET NOCOUNT ON;
    SELECT TOP (@maxRows) d.name, SUM(CAST(bd.quantity AS BIGINT)) AS qty,
           SUM(bd.quantity * bd.unit_price * (1 - bd.discount)) AS revenue
    FROM bills b
    JOIN bill_details bd ON bd.bill_id = b.id
    JOIN drinks d ON d.id = bd.drink_id
    WHERE b.status = 1 AND b.checkout_at >= @fromDate AND b.checkout_at < @untilDate
    GROUP BY d.id, d.name
    ORDER BY qty DESC, revenue DESC, d.id;
END;
GO

CREATE PROCEDURE dbo.PolyCoffeeRevenueByDay
    @fromDate DATE,
    @untilDate DATE
AS
BEGIN
    SET NOCOUNT ON;
    SELECT CONVERT(CHAR(10), CAST(b.checkout_at AS DATE), 23) AS bill_day,
           COUNT(DISTINCT b.id) AS bill_count,
           SUM(bd.quantity * bd.unit_price * (1 - bd.discount)) AS revenue
    FROM bills b
    JOIN bill_details bd ON bd.bill_id = b.id
    WHERE b.status = 1 AND b.checkout_at >= @fromDate AND b.checkout_at < @untilDate
    GROUP BY CAST(b.checkout_at AS DATE)
    ORDER BY bill_day;
END;
GO

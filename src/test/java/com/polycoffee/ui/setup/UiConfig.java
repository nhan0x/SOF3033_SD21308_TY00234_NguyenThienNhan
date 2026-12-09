package com.polycoffee.ui.setup;

/**
 * Cấu hình chung cho bộ Selenium. Không ghi cứng mật khẩu thật trong mã nguồn:
 * mọi giá trị đều đọc từ system property hoặc biến môi trường, chỉ rơi về dữ liệu mẫu
 * trong database/polycoffee.sql khi không được đặt.
 */
public final class UiConfig {

    /** Mật khẩu chung của các tài khoản mẫu trong database/polycoffee.sql. */
    public static final String SAMPLE_PASSWORD = "123456";
    public static final String STAFF_EMAIL = "staff1@polycoffee.com";

    private UiConfig() {
    }

    /** URL gốc của ứng dụng, ví dụ http://localhost:8080/PolyCoffee (không có dấu / ở cuối). */
    public static String baseUrl() {
        return System.getProperty("polycoffee.ui.url", "http://localhost:8080/PolyCoffee")
                .replaceFirst("/+$", "");
    }

    public static String managerEmail() {
        return System.getenv().getOrDefault("POLYCOFFEE_UI_EMAIL", "manager@polycoffee.com");
    }

    public static String managerPassword() {
        return System.getenv().getOrDefault("POLYCOFFEE_UI_PASSWORD", SAMPLE_PASSWORD);
    }

    /** Chạy Chrome ẩn khi ở CI (GitHub Actions luôn đặt CI=true) hoặc khi truyền -Dheadless=true. */
    public static boolean headless() {
        return System.getenv("CI") != null || Boolean.getBoolean("headless");
    }
}

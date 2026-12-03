package com.polycoffee.ui.listeners;

import com.polycoffee.ui.base.DriverManager;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;
import org.testng.ITestListener;
import org.testng.ITestResult;
import org.testng.Reporter;

/**
 * Tuần 4 (Lab 8 cũ): tự chụp màn hình trình duyệt mỗi khi một ca kiểm thử thất bại.
 * Ảnh lưu ở thư mục {@code screenshots/} tại gốc dự án, tên gồm class, method và thời điểm.
 * Đăng ký trong testng.xml qua thẻ {@code <listeners>}.
 */
public class ScreenshotListener implements ITestListener {

    static final Path SCREENSHOT_DIR = Paths.get("screenshots");
    private static final DateTimeFormatter STAMP = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss_SSS");

    @Override
    public void onTestSuccess(ITestResult result) {
        System.out.println("[PASS] " + describe(result));
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        System.out.println("[SKIP] " + describe(result));
    }

    @Override
    public void onTestFailure(ITestResult result) {
        System.out.println("[FAIL] " + describe(result));
        WebDriver driver = DriverManager.get();
        if (!(driver instanceof TakesScreenshot)) {
            System.out.println("       Không chụp được ảnh: trình duyệt chưa mở.");
            return;
        }
        try {
            Files.createDirectories(SCREENSHOT_DIR);
            String name = result.getTestClass().getRealClass().getSimpleName() + "_"
                    + result.getMethod().getMethodName() + "_"
                    + LocalDateTime.now().format(STAMP) + ".png";
            Path file = SCREENSHOT_DIR.resolve(name);
            Files.write(file, ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES));
            result.setAttribute("screenshot", file.toString());
            Reporter.log("Screenshot: " + file);
            System.out.println("       Ảnh lỗi: " + file.toAbsolutePath());
        } catch (IOException | WebDriverException e) {
            System.out.println("       Không chụp được ảnh: " + e.getMessage());
        }
    }

    private static String describe(ITestResult result) {
        String params = result.getParameters().length == 0 ? "" : " " + Arrays.toString(result.getParameters());
        return result.getTestClass().getRealClass().getSimpleName() + "." + result.getMethod().getMethodName() + params;
    }
}

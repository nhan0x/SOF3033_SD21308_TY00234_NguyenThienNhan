package com.polycoffee.ui.pages;

import java.time.Duration;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/** Trang /auth/login. */
public class LoginPage {
    private static final By EMAIL = By.id("email");
    private static final By PASSWORD = By.id("password");
    private static final By SUBMIT = By.cssSelector("form[action$='/auth/login'] button[type='submit']");
    private static final By ERROR = By.cssSelector(".auth-wrap .msg.err[role='alert']");

    private final WebDriver driver;
    private final WebDriverWait wait;
    private final String baseUrl;

    public LoginPage(WebDriver driver, String baseUrl) {
        this.driver = driver;
        this.baseUrl = baseUrl;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public LoginPage open() {
        driver.get(baseUrl + "/auth/login");
        return this;
    }

    /** Đăng nhập đúng tài khoản và đợi về trang chủ (giữ nguyên hành vi của Tuần 3). */
    public void login(String email, String password) {
        open().submit(email, password);
        wait.until(ExpectedConditions.urlToBe(baseUrl + "/home"));
    }

    /**
     * Điền form trên trang đăng nhập đang mở rồi gửi, không giả định kết quả.
     * Dùng cho ca đăng nhập sai hoặc ca chuyển hướng về trang đã yêu cầu (redirect).
     */
    public void submit(String email, String password) {
        type(EMAIL, email);
        type(PASSWORD, password);
        WebElement button = wait.until(ExpectedConditions.elementToBeClickable(SUBMIT));
        button.click();
        wait.until(ExpectedConditions.stalenessOf(button));
    }

    public String errorMessage() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(ERROR)).getText().trim();
    }

    public boolean isDisplayed() {
        return driver.getCurrentUrl().contains("/auth/login")
                && !driver.findElements(EMAIL).isEmpty();
    }

    private void type(By locator, String text) {
        WebElement field = wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
        field.clear();
        field.sendKeys(text);
    }
}

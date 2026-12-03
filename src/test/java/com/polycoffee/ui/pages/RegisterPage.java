package com.polycoffee.ui.pages;

import java.time.Duration;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/** PolyCoffee managers register accounts through the new employee form. */
public class RegisterPage {
    private static final By FULL_NAME = By.id("fullname");
    private static final By EMAIL = By.id("email");
    private static final By PASSWORD = By.id("password");
    private static final By SAVE = By.cssSelector("form[action$='/manager/staff/save'] button[type='submit']");
    private static final By ERROR = By.cssSelector(".manager-form-panel .msg.err[role='alert']");

    private final WebDriverWait wait;

    public RegisterPage(WebDriver driver) {
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public void registerEmployee(String fullName, String email, String password) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(FULL_NAME)).sendKeys(fullName);
        wait.until(ExpectedConditions.visibilityOfElementLocated(EMAIL)).sendKeys(email);
        wait.until(ExpectedConditions.visibilityOfElementLocated(PASSWORD)).sendKeys(password);
        WebElement save = wait.until(ExpectedConditions.elementToBeClickable(SAVE));
        save.click();
        wait.until(ExpectedConditions.stalenessOf(save));
    }

    /** Thông báo lỗi server trả về khi form không hợp lệ (form được hiển thị lại). */
    public String errorMessage() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(ERROR)).getText().trim();
    }
}

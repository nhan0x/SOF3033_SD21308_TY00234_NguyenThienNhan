package com.polycoffee.ui.pages;

import java.time.Duration;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/** PolyCoffee managers register accounts through the new employee form. */
public class RegisterPage {
    private static final By FULL_NAME = By.id("fullname");
    private static final By EMAIL = By.id("email");
    private static final By PASSWORD = By.id("password");
    private static final By SAVE = By.cssSelector("form[action$='/manager/staff/save'] button[type='submit']");

    private final WebDriverWait wait;

    public RegisterPage(WebDriver driver) {
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public void registerEmployee(String fullName, String email, String password) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(FULL_NAME)).sendKeys(fullName);
        wait.until(ExpectedConditions.visibilityOfElementLocated(EMAIL)).sendKeys(email);
        wait.until(ExpectedConditions.visibilityOfElementLocated(PASSWORD)).sendKeys(password);
        wait.until(ExpectedConditions.elementToBeClickable(SAVE)).click();
    }
}

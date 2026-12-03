package com.polycoffee.ui.pages;

import java.time.Duration;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/** Trang lỗi chung (403, 404, 500...) trong WEB-INF/views/error/. */
public class ErrorPage {
    private static final By CODE = By.cssSelector(".error-page .code");
    private static final By MESSAGE = By.cssSelector(".error-page p:not(.code)");

    private final WebDriverWait wait;

    public ErrorPage(WebDriver driver) {
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public String code() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(CODE)).getText().trim();
    }

    public String message() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(MESSAGE)).getText().trim();
    }
}

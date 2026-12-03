package com.polycoffee.ui.pages;

import java.time.Duration;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/** Thanh điều hướng có ở mọi trang (_header.jspf). */
public class NavBar {
    private static final By USER_NAME = By.cssSelector("nav.nav .user");
    private static final By LOGOUT = By.cssSelector("nav.nav a[href$='/auth/logout']");
    private static final By LOGIN_LINK = By.cssSelector("nav.nav a.login-link");
    private static final By STAFF_MENU = By.cssSelector("nav.nav a[href$='/manager/staff']");

    private final WebDriver driver;
    private final WebDriverWait wait;

    public NavBar(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public String loggedInUser() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(USER_NAME)).getText().trim();
    }

    public boolean hasManagerMenu() {
        return !driver.findElements(STAFF_MENU).isEmpty();
    }

    public void logout() {
        wait.until(ExpectedConditions.elementToBeClickable(LOGOUT)).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(LOGIN_LINK));
    }
}

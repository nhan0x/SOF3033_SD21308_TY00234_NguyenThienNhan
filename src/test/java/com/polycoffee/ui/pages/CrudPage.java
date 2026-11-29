package com.polycoffee.ui.pages;

import java.time.Duration;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/** Employee management list and its edit form. */
public class CrudPage {
    private static final By NEW_EMPLOYEE = By.cssSelector("a[href$='/manager/staff/new']");
    private static final By ROWS = By.cssSelector("table.responsive tbody tr");
    private static final By EMAIL_CELL = By.cssSelector("td[data-label='Email']");
    private static final By NAME_CELL = By.cssSelector("td[data-label='Họ tên']");
    private static final By EDIT = By.cssSelector("a[href*='/manager/staff/edit?']");
    private static final By FULL_NAME = By.id("fullname");
    private static final By SAVE = By.cssSelector("form[action$='/manager/staff/save'] button[type='submit']");
    private static final By DELETE = By.cssSelector("form[action$='/manager/staff/delete'] button[type='submit']");

    private final WebDriver driver;
    private final WebDriverWait wait;
    private final String listUrl;

    public CrudPage(WebDriver driver, String baseUrl) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        this.listUrl = baseUrl + "/manager/staff";
    }

    public RegisterPage openRegistration() {
        driver.get(listUrl);
        wait.until(ExpectedConditions.elementToBeClickable(NEW_EMPLOYEE)).click();
        return new RegisterPage(driver);
    }

    public String employeeName(String email) {
        waitForList();
        return wait.until(browser -> findEmployee(email)).findElement(NAME_CELL).getText();
    }

    public void renameEmployee(String email, String newName) {
        waitForList();
        WebElement row = wait.until(browser -> findEmployee(email));
        wait.until(ExpectedConditions.elementToBeClickable(row.findElement(EDIT))).click();
        WebElement name = wait.until(ExpectedConditions.visibilityOfElementLocated(FULL_NAME));
        name.clear();
        name.sendKeys(newName);
        wait.until(ExpectedConditions.elementToBeClickable(SAVE)).click();
        waitForList();
    }

    public void deleteEmployeeIfPresent(String email) {
        driver.get(listUrl);
        waitForList();
        WebElement row = findEmployee(email);
        if (row != null) {
            wait.until(ExpectedConditions.elementToBeClickable(row.findElement(DELETE))).click();
            wait.until(ExpectedConditions.alertIsPresent()).accept();
            wait.until(ExpectedConditions.stalenessOf(row));
            waitForList();
        }
    }

    public boolean hasEmployee(String email) {
        waitForList();
        return findEmployee(email) != null;
    }

    private void waitForList() {
        wait.until(ExpectedConditions.urlToBe(listUrl));
        wait.until(ExpectedConditions.visibilityOfElementLocated(NEW_EMPLOYEE));
    }

    private WebElement findEmployee(String email) {
        return driver.findElements(ROWS).stream()
                .filter(row -> row.findElement(EMAIL_CELL).getText().equals(email))
                .findFirst()
                .orElse(null);
    }
}

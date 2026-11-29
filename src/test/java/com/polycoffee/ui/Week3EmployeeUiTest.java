package com.polycoffee.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import com.polycoffee.ui.pages.CrudPage;
import com.polycoffee.ui.pages.LoginPage;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

@EnabledIfSystemProperty(named = "polycoffee.ui", matches = "true")
class Week3EmployeeUiTest {
    private WebDriver driver;

    @BeforeEach
    void openChrome() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--disable-search-engine-choice-screen");
        driver = new ChromeDriver(options);
    }

    @AfterEach
    void closeChrome() {
        if (driver != null) {
            driver.quit();
        }
    }

    @Test
    void managerCanRegisterReadUpdateAndDeleteEmployee() {
        String baseUrl = System.getProperty("polycoffee.ui.url", "http://localhost:8080/PolyCoffee")
                .replaceFirst("/+$", "");
        String managerEmail = System.getenv().getOrDefault("POLYCOFFEE_UI_EMAIL", "manager@polycoffee.com");
        String managerPassword = System.getenv().getOrDefault("POLYCOFFEE_UI_PASSWORD", "123456");
        String employeeEmail = "selenium-" + UUID.randomUUID() + "@example.test";

        new LoginPage(driver, baseUrl).login(managerEmail, managerPassword);
        CrudPage staff = new CrudPage(driver, baseUrl);
        try {
            staff.openRegistration().registerEmployee("Selenium Employee", employeeEmail, "Test123456!");
            assertEquals("Selenium Employee", staff.employeeName(employeeEmail));

            staff.renameEmployee(employeeEmail, "Selenium Employee Updated");
            assertEquals("Selenium Employee Updated", staff.employeeName(employeeEmail));
        } finally {
            staff.deleteEmployeeIfPresent(employeeEmail);
        }
        assertFalse(staff.hasEmployee(employeeEmail));
    }
}

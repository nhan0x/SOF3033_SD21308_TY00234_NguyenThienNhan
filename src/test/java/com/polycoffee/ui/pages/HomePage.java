package com.polycoffee.ui.pages;

import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/** Trang chủ công khai /home: thực đơn nhóm theo loại đồ uống. */
public class HomePage {
    private static final By HERO = By.cssSelector(".hero h2");
    private static final By GROUP = By.cssSelector("section.menu-group");
    private static final By GROUP_TITLE = By.cssSelector("h3");
    private static final By DRINK_NAME = By.cssSelector(".card h4");

    private final WebDriver driver;
    private final WebDriverWait wait;
    private final String baseUrl;

    public HomePage(WebDriver driver, String baseUrl) {
        this.driver = driver;
        this.baseUrl = baseUrl;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public HomePage open() {
        driver.get(baseUrl + "/home");
        wait.until(ExpectedConditions.visibilityOfElementLocated(HERO));
        return this;
    }

    public List<String> drinkNames() {
        return driver.findElements(DRINK_NAME).stream()
                .map(e -> e.getText().trim())
                .collect(Collectors.toList());
    }

    /** Tên loại → số đồ uống hiển thị trong nhóm đó, giữ thứ tự trên trang. */
    public Map<String, Integer> drinkCountByCategory() {
        Map<String, Integer> counts = new LinkedHashMap<>();
        for (WebElement group : driver.findElements(GROUP)) {
            counts.put(group.findElement(GROUP_TITLE).getText().trim(), group.findElements(DRINK_NAME).size());
        }
        return counts;
    }
}

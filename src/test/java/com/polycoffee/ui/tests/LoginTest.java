package com.polycoffee.ui.tests;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

import com.polycoffee.ui.setup.BaseUiTest;
import com.polycoffee.ui.setup.UiConfig;
import com.polycoffee.ui.pages.ErrorPage;
import com.polycoffee.ui.pages.LoginPage;
import com.polycoffee.ui.pages.NavBar;
import java.time.Duration;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

/** Đăng nhập, đăng xuất và phân quyền (nhóm TC_AUTH trong docs/TEST_CASES.md). */
public class LoginTest extends BaseUiTest {

    private static final String WRONG_CREDENTIALS = "Email hoặc mật khẩu không đúng";

    private LoginPage loginPage;
    private NavBar navBar;

    @BeforeMethod(alwaysRun = true)
    public void resetSession() {
        startAsGuest();
        loginPage = new LoginPage(driver, baseUrl);
        navBar = new NavBar(driver);
    }

    @Test(groups = "smoke", description = "TC_AUTH_01: quản lý đăng nhập đúng, thấy menu quản lý")
    public void managerLoginSucceeds() {
        loginPage.login(UiConfig.managerEmail(), UiConfig.managerPassword());

        assertEquals(driver.getCurrentUrl(), baseUrl + "/home");
        assertTrue(navBar.hasManagerMenu(), "Quản lý phải thấy menu Nhân viên");
    }

    /** Mỗi dòng: email, mật khẩu, có đăng nhập được không, chữ mong đợi (tên trên menu hoặc thông báo lỗi). */
    @DataProvider(name = "loginAccounts")
    public Object[][] loginAccounts() {
        return new Object[][] {
            {"manager@polycoffee.com", "123456", true, "Nguyễn Quản Lý"},             // TC_AUTH_01
            {"staff1@polycoffee.com", "123456", true, "Trần Văn Nhân"},               // TC_AUTH_02
            {"khong@co.com", "123456", false, WRONG_CREDENTIALS},                     // TC_AUTH_05
            {"manager@polycoffee.com", "sai123", false, WRONG_CREDENTIALS},           // TC_AUTH_06
        };
    }

    @Test(groups = "smoke", dataProvider = "loginAccounts",
            description = "TC_AUTH_01/02/05/06: đăng nhập hàng loạt tài khoản (Data-Driven)")
    public void loginDataDriven(String email, String password, boolean expectSuccess, String expectedText) {
        loginPage.open().submit(email, password);

        if (expectSuccess) {
            new WebDriverWait(driver, Duration.ofSeconds(10))
                    .until(ExpectedConditions.urlToBe(baseUrl + "/home"));
            assertEquals(navBar.loggedInUser(), expectedText);
        } else {
            assertEquals(loginPage.errorMessage(), expectedText);
            assertTrue(loginPage.isDisplayed(), "Đăng nhập sai phải ở lại trang đăng nhập");
        }
    }

    @Test(groups = "regression", description = "TC_AUTH_09: đăng nhập xong quay về đúng trang đã yêu cầu")
    public void redirectsBackToRequestedPage() {
        driver.get(baseUrl + "/manager/stats/revenue");
        assertTrue(loginPage.isDisplayed(), "Khách phải bị chuyển tới trang đăng nhập");

        loginPage.submit(UiConfig.managerEmail(), UiConfig.managerPassword());

        new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.urlToBe(baseUrl + "/manager/stats/revenue"));
    }

    @Test(groups = "regression", description = "TC_AUTH_11: khách mở trang quản lý bị chuyển tới đăng nhập")
    public void guestIsSentToLogin() {
        driver.get(baseUrl + "/manager/bills");

        assertTrue(loginPage.isDisplayed(), "Khách phải bị chuyển tới trang đăng nhập");
        assertTrue(driver.getCurrentUrl().contains("redirect="), "URL phải giữ lại trang đã yêu cầu");
    }

    @Test(groups = "regression", description = "TC_AUTH_12: nhân viên mở trang quản lý nhận lỗi 403")
    public void staffGetsForbiddenOnManagerPage() {
        loginPage.login(UiConfig.STAFF_EMAIL, UiConfig.SAMPLE_PASSWORD);
        assertFalse(navBar.hasManagerMenu(), "Nhân viên không được thấy menu quản lý");

        driver.get(baseUrl + "/manager/bills");

        ErrorPage error = new ErrorPage(driver);
        assertEquals(error.code(), "403");
        assertEquals(error.message(), "Bạn không có quyền truy cập chức năng này.");
    }

    @Test(groups = "regression", description = "TC_AUTH_15: đăng xuất hủy phiên làm việc")
    public void logoutEndsSession() {
        loginPage.login(UiConfig.managerEmail(), UiConfig.managerPassword());
        navBar.logout();

        driver.get(baseUrl + "/manager/bills");

        assertTrue(loginPage.isDisplayed(), "Sau khi đăng xuất phải đăng nhập lại mới vào được");
    }
}

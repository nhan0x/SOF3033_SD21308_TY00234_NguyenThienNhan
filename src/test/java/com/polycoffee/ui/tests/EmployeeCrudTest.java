package com.polycoffee.ui.tests;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

import com.polycoffee.ui.setup.BaseUiTest;
import com.polycoffee.ui.setup.UiConfig;
import com.polycoffee.ui.pages.CrudPage;
import com.polycoffee.ui.pages.LoginPage;
import com.polycoffee.ui.pages.RegisterPage;
import java.util.UUID;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

/**
 * Quản lý nhân viên (nhóm TC_STF). Luồng tạo → sửa → xóa nối bằng {@code dependsOnMethods}:
 * tạo không thành công thì sửa và xóa bị SKIP thay vì báo lỗi dây chuyền.
 * Mỗi lần chạy dùng email riêng và tự dọn dữ liệu trong {@link #cleanUp()}.
 */
public class EmployeeCrudTest extends BaseUiTest {

    private final String email = "selenium-" + UUID.randomUUID() + "@example.test";
    private CrudPage staff;

    @BeforeClass(alwaysRun = true)
    public void loginAsManager() {
        new LoginPage(driver, baseUrl).login(UiConfig.managerEmail(), UiConfig.managerPassword());
        staff = new CrudPage(driver, baseUrl);
    }

    @Test(groups = "regression", description = "TC_STF_01: thêm nhân viên hợp lệ")
    public void createEmployee() {
        staff.openRegistration().registerEmployee("Selenium Employee", email, "Test123456!");

        assertEquals(staff.successMessage(), "Đã lưu nhân viên");
        assertEquals(staff.employeeName(email), "Selenium Employee");
    }

    @Test(groups = "regression", dependsOnMethods = "createEmployee",
            description = "Sửa họ tên nhân viên vừa tạo")
    public void updateEmployeeName() {
        staff.open().renameEmployee(email, "Selenium Employee Updated");

        assertEquals(staff.successMessage(), "Đã lưu nhân viên");
        assertEquals(staff.employeeName(email), "Selenium Employee Updated");
    }

    @Test(groups = "regression", dependsOnMethods = "updateEmployeeName",
            description = "TC_STF_09: xóa nhân viên chưa có hóa đơn")
    public void deleteEmployee() {
        staff.open().deleteEmployee(email);

        assertEquals(staff.successMessage(), "Đã xóa nhân viên");
        assertFalse(staff.hasEmployee(email), "Nhân viên đã xóa vẫn còn trong danh sách");
    }

    /** Mỗi dòng: họ tên, email, thông báo lỗi mong đợi. */
    @DataProvider(name = "invalidEmployees")
    public Object[][] invalidEmployees() {
        return new Object[][] {
            {"   ", "blank-" + UUID.randomUUID() + "@example.test", "Họ tên không được để trống"}, // TC_STF_02
            {"Trùng Email", "manager@polycoffee.com", "Email đã được sử dụng"},                 // TC_STF_04
        };
    }

    @Test(groups = "regression", dataProvider = "invalidEmployees",
            description = "TC_STF_02/04: form thêm nhân viên từ chối dữ liệu sai")
    public void rejectsInvalidEmployee(String fullName, String employeeEmail, String expectedError) {
        RegisterPage form = staff.openRegistration();
        form.registerEmployee(fullName, employeeEmail, "abcdef");

        assertEquals(form.errorMessage(), expectedError);
    }

    /** Mỗi dòng: email tài khoản được bảo vệ, thông báo lỗi mong đợi khi xóa. */
    @DataProvider(name = "protectedAccounts")
    public Object[][] protectedAccounts() {
        return new Object[][] {
            {UiConfig.managerEmail(), "Không thể tự xóa tài khoản đang đăng nhập"},            // TC_STF_07
            {UiConfig.STAFF_EMAIL, "Không thể xóa: nhân viên đã có dữ liệu (hãy khóa tài khoản)"}, // TC_STF_08
        };
    }

    @Test(groups = "regression", dataProvider = "protectedAccounts",
            description = "TC_STF_07/08: không xóa được tài khoản đang đăng nhập hoặc đã có hóa đơn")
    public void protectedAccountCannotBeDeleted(String accountEmail, String expectedError) {
        staff.open().deleteEmployee(accountEmail);

        assertEquals(staff.errorMessage(), expectedError);
        assertTrue(staff.hasEmployee(accountEmail), "Tài khoản được bảo vệ không được bị xóa");
    }

    @AfterClass(alwaysRun = true)
    public void cleanUp() {
        if (staff != null) {
            staff.deleteEmployeeIfPresent(email);
        }
    }
}

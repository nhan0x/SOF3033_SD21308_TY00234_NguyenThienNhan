package com.polycoffee.ui.tests;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

import com.polycoffee.ui.setup.BaseUiTest;
import com.polycoffee.ui.pages.HomePage;
import java.util.List;
import java.util.Map;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

/**
 * Trang chủ công khai (TC_HOME). Kết quả mong đợi tính theo dữ liệu mẫu database/polycoffee.sql:
 * 9 đồ uống, trong đó "Nước ép dưa hấu" đang ngừng bán.
 */
public class HomeTest extends BaseUiTest {

    private HomePage home;

    @BeforeMethod(alwaysRun = true)
    public void openHomeAsGuest() {
        startAsGuest();
        home = new HomePage(driver, baseUrl).open();
    }

    @Test(groups = "smoke", description = "TC_HOME_01: khách chỉ thấy đồ uống đang bán")
    public void guestSeesOnlyAvailableDrinks() {
        List<String> drinks = home.drinkNames();

        assertEquals(drinks.size(), 8, "Số đồ uống đang bán: " + drinks);
        assertTrue(drinks.contains("Cà phê đen"));
        assertFalse(drinks.contains("Nước ép dưa hấu"), "Đồ uống ngừng bán không được hiển thị");
    }

    @Test(groups = "regression", description = "TC_HOME_02: đồ uống được nhóm theo loại")
    public void drinksAreGroupedByCategory() {
        Map<String, Integer> groups = home.drinkCountByCategory();

        assertEquals(groups, Map.of("Cà phê", 3, "Trà", 2, "Sinh tố", 2, "Nước ép", 1));
    }
}

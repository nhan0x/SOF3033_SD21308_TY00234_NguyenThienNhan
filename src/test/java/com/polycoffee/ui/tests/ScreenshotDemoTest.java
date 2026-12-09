package com.polycoffee.ui.tests;

import static org.testng.Assert.assertEquals;

import com.polycoffee.ui.setup.BaseUiTest;
import com.polycoffee.ui.pages.HomePage;
import org.testng.annotations.Test;

/**
 * Ca CỐ Ý THẤT BẠI để minh họa ScreenshotListener khi bảo vệ. Không nằm trong testng.xml.
 * Chạy riêng: mvn test -Pui -Dtestng.suite=testng-demo-fail.xml  → xem ảnh mới trong screenshots/.
 */
public class ScreenshotDemoTest extends BaseUiTest {

    @Test(groups = "demo", description = "Demo: so sánh tiêu đề sai để test fail và được chụp ảnh")
    public void intentionallyFailingCheck() {
        new HomePage(driver, baseUrl).open();

        assertEquals(driver.getTitle(), "Tiêu đề không tồn tại",
                "Ca demo cố ý sai: tiêu đề thật của trang chủ là '" + driver.getTitle() + "'");
    }
}

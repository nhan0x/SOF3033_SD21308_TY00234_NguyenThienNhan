package com.polycoffee.controllers.drink;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.polycoffee.DAO.CategoryDAO;
import com.polycoffee.DAO.DrinkDAO;
import com.polycoffee.Entity.Category;
import com.polycoffee.Entity.Drink;
import com.polycoffee.Servlet.ControllerTestBase;
import com.polycoffee.Servlet.DrinkServlet;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;

/**
 * TC_DRK_05 | Thêm đồ uống | Giảm giá ngoài khoảng 0-100% bị từ chối | Negative | P1 · BVA · Unit | BR-11
 * Dữ liệu: -1% và 101% (hai biên ngoài). Mong đợi: "Giảm giá phải từ 0 đến 100%" cho cả hai.
 */
@DisplayName("TC_DRK_05: giảm giá ngoài 0-100% bị từ chối")
class TC_DRK_05_ControllerTest extends ControllerTestBase {

    @Mock private DrinkDAO drinkDAO;
    @Mock private CategoryDAO categoryDAO;

    @ParameterizedTest(name = "[{index}] discount={0}%")
    @CsvSource({"-1", "101", "100.5", "abc"})
    void discountOutOfRange_isRejected(String discount) throws Exception {
        DrinkServlet servlet = drinkServlet(drinkDAO, categoryDAO);
        param("name", "Latte");
        param("unitPrice", "45000");
        param("discount", discount);
        param("categoryId", "1");

        post(servlet, "/save");

        assertFormError("Giảm giá phải từ 0 đến 100%");
        verify(drinkDAO, never()).create(any(Drink.class));
    }
}

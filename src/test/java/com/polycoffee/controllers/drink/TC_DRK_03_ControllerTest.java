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
 * TC_DRK_03 | Thêm đồ uống | Đơn giá âm bị từ chối | Negative | P1 · BVA · Unit | BR-11
 * Biên dưới không hợp lệ: -1. Mong đợi: "Đơn giá phải là số không âm", không lưu.
 * Thêm các giá trị lạ cùng nhóm không hợp lệ: chữ, số thập phân, rỗng.
 */
@DisplayName("TC_DRK_03: đơn giá âm / sai định dạng bị từ chối")
class TC_DRK_03_ControllerTest extends ControllerTestBase {

    @Mock private DrinkDAO drinkDAO;
    @Mock private CategoryDAO categoryDAO;

    @ParameterizedTest(name = "[{index}] unitPrice=\"{0}\"")
    @CsvSource({"-1", "abc", "'12.5'", "''"})
    void invalidPrice_isRejected(String price) throws Exception {
        DrinkServlet servlet = drinkServlet(drinkDAO, categoryDAO);
        param("name", "Latte");
        param("unitPrice", price);
        param("categoryId", "1");

        post(servlet, "/save");

        assertFormError("Đơn giá phải là số không âm");
        verify(drinkDAO, never()).create(any(Drink.class));
    }
}

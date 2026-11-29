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
 * TC_DRK_04 | Thêm đồ uống | Đơn giá 0 được chấp nhận | Positive | P1 · BVA · Unit | BR-11
 * Biên dưới hợp lệ: 0. Mong đợi: lưu thành công.
 */
@DisplayName("TC_DRK_04: đơn giá 0 được chấp nhận")
class TC_DRK_04_ControllerTest extends ControllerTestBase {

    @Mock private DrinkDAO drinkDAO;
    @Mock private CategoryDAO categoryDAO;

    @Test
    void priceZero_isAccepted() throws Exception {
        DrinkServlet servlet = drinkServlet(drinkDAO, categoryDAO);
        when(categoryDAO.findById(1)).thenReturn(new Category(1, "Cà phê"));
        param("name", "Nước lọc");
        param("unitPrice", "0");
        param("discount", "0");
        param("categoryId", "1");

        post(servlet, "/save");

        ArgumentCaptor<Drink> saved = ArgumentCaptor.forClass(Drink.class);
        verify(drinkDAO).create(saved.capture());
        assertEquals(0.0, saved.getValue().getUnitPrice());
        assertFlash("flashOk", "Đã lưu đồ uống");
    }
}

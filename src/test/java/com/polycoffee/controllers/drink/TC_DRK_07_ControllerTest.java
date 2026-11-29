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
 * TC_DRK_07 | Thêm đồ uống | Loại không tồn tại | Negative | P1 · EP · Unit | BR-11
 * Dữ liệu: categoryId = 999 (DAO trả null). Mong đợi: "Vui lòng chọn loại đồ uống", không lưu.
 */
@DisplayName("TC_DRK_07: loại đồ uống không tồn tại")
class TC_DRK_07_ControllerTest extends ControllerTestBase {

    @Mock private DrinkDAO drinkDAO;
    @Mock private CategoryDAO categoryDAO;

    @Test
    void unknownCategory_isRejected() throws Exception {
        DrinkServlet servlet = drinkServlet(drinkDAO, categoryDAO);
        when(categoryDAO.findById(999)).thenReturn(null);
        param("name", "Latte");
        param("unitPrice", "45000");
        param("discount", "0");
        param("categoryId", "999");

        post(servlet, "/save");

        assertFormError("Vui lòng chọn loại đồ uống");
        verify(drinkDAO, never()).create(any(Drink.class));
    }
}

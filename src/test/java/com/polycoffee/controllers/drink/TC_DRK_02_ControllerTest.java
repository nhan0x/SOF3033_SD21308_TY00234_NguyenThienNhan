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
 * TC_DRK_02 | Thêm đồ uống | Tên để trống | Negative | P1 · EP · Unit | BR-11
 * Mong đợi: "Tên đồ uống không được để trống", không lưu.
 */
@DisplayName("TC_DRK_02: tên đồ uống để trống")
class TC_DRK_02_ControllerTest extends ControllerTestBase {

    @Mock private DrinkDAO drinkDAO;
    @Mock private CategoryDAO categoryDAO;

    @ParameterizedTest(name = "[{index}] name=\"{0}\"")
    @CsvSource({"''", "'   '"})
    void emptyName_isRejected(String name) throws Exception {
        DrinkServlet servlet = drinkServlet(drinkDAO, categoryDAO);
        param("name", name);
        param("unitPrice", "45000");
        param("categoryId", "1");

        post(servlet, "/save");

        assertFormError("Tên đồ uống không được để trống");
        verify(drinkDAO, never()).create(any(Drink.class));
    }
}

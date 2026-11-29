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
 * TC_DRK_06 | Thêm đồ uống | Giảm giá 0% và 100% được chấp nhận | Positive | P1 · BVA · Unit | BR-11
 * Mong đợi: cả hai lưu thành công; trong DB lưu 0 và 1 (tỷ lệ, không phải phần trăm).
 */
@DisplayName("TC_DRK_06: giảm giá 0% và 100% được chấp nhận")
class TC_DRK_06_ControllerTest extends ControllerTestBase {

    @Mock private DrinkDAO drinkDAO;
    @Mock private CategoryDAO categoryDAO;

    @ParameterizedTest(name = "[{index}] {0}% -> lưu {1}")
    @CsvSource({"0, 0.0", "100, 1.0"})
    void discountBoundary_isAcceptedAndStoredAsRatio(String percent, double expectedStored) throws Exception {
        DrinkServlet servlet = drinkServlet(drinkDAO, categoryDAO);
        when(categoryDAO.findById(1)).thenReturn(new Category(1, "Cà phê"));
        param("name", "Latte");
        param("unitPrice", "45000");
        param("discount", percent);
        param("categoryId", "1");

        post(servlet, "/save");

        ArgumentCaptor<Drink> saved = ArgumentCaptor.forClass(Drink.class);
        verify(drinkDAO).create(saved.capture());
        assertEquals(expectedStored, saved.getValue().getDiscount());
    }
}

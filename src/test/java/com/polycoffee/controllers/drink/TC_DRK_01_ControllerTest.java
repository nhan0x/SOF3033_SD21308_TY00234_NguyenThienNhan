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
 * TC_DRK_01 | Thêm đồ uống | Thêm đồ uống hợp lệ | Positive | P1 · EP · Unit | BR-11
 * Dữ liệu: tên Latte, giá 45000, giảm 0%, loại Cà phê (id 1).
 * Mong đợi: gọi drinkDAO.create với đúng dữ liệu; "Đã lưu đồ uống"; chuyển về danh sách.
 */
@DisplayName("TC_DRK_01: thêm đồ uống hợp lệ")
class TC_DRK_01_ControllerTest extends ControllerTestBase {

    @Mock private DrinkDAO drinkDAO;
    @Mock private CategoryDAO categoryDAO;

    @Test
    void validDrink_isSaved() throws Exception {
        DrinkServlet servlet = drinkServlet(drinkDAO, categoryDAO);
        when(categoryDAO.findById(1)).thenReturn(new Category(1, "Cà phê"));
        param("name", "Latte");
        param("unitPrice", "45000");
        param("discount", "0");
        param("categoryId", "1");

        post(servlet, "/save");

        ArgumentCaptor<Drink> saved = ArgumentCaptor.forClass(Drink.class);
        verify(drinkDAO).create(saved.capture());
        assertEquals("Latte", saved.getValue().getName());
        assertEquals(45000.0, saved.getValue().getUnitPrice());
        assertEquals(0.0, saved.getValue().getDiscount());
        assertEquals(1, saved.getValue().getCategoryId());
        assertFlash("flashOk", "Đã lưu đồ uống");
        assertRedirect("/manager/drinks");
    }
}

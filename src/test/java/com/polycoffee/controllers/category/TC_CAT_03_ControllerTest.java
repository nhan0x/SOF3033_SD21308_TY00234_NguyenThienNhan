package com.polycoffee.controllers.category;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;

import com.polycoffee.DAO.impl.CategoryDAO;
import com.polycoffee.Entity.Category;
import com.polycoffee.Servlet.CategoryServlet;
import com.polycoffee.Servlet.ControllerTestBase;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;

/**
 * TC_CAT_03 | Thêm loại | Tên đúng 100 ký tự được chấp nhận | Positive | P1 · BVA · Unit | BR-09
 * Biên trên hợp lệ: 100 ký tự. Mong đợi: lưu thành công.
 */
@DisplayName("TC_CAT_03: tên loại 100 ký tự được chấp nhận")
class TC_CAT_03_ControllerTest extends ControllerTestBase {

    @Mock private CategoryDAO dao;

    @Test
    void name100Chars_isAccepted() throws Exception {
        CategoryServlet servlet = categoryServlet(dao);
        String name100 = "a".repeat(100);
        param("name", name100);

        post(servlet, "/save");

        ArgumentCaptor<Category> saved = ArgumentCaptor.forClass(Category.class);
        verify(dao).create(saved.capture());
        assertEquals(name100, saved.getValue().getName());
        assertFlash("flashOk", "Đã lưu loại đồ uống");
    }
}

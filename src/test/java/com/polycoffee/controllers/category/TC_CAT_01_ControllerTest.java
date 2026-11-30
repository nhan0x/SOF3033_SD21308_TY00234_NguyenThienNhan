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
 * TC_CAT_01 | Thêm loại | Thêm loại hợp lệ | Positive | P1 · EP · Unit | BR-09
 * Dữ liệu: tên "Bánh ngọt".
 * Mong đợi: gọi dao.create, thông báo "Đã lưu loại đồ uống", chuyển về danh sách.
 */
@DisplayName("TC_CAT_01: thêm loại hợp lệ")
class TC_CAT_01_ControllerTest extends ControllerTestBase {

    @Mock private CategoryDAO dao;

    @Test
    void validName_isSavedAndRedirectsToList() throws Exception {
        CategoryServlet servlet = categoryServlet(dao);
        param("name", "Bánh ngọt");

        post(servlet, "/save");

        ArgumentCaptor<Category> saved = ArgumentCaptor.forClass(Category.class);
        verify(dao).create(saved.capture());
        assertEquals("Bánh ngọt", saved.getValue().getName());
        assertFlash("flashOk", "Đã lưu loại đồ uống");
        assertRedirect("/manager/categories");
    }
}

package com.polycoffee.controllers.category;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import com.polycoffee.DAO.impl.CategoryDAO;
import com.polycoffee.Entity.Category;
import com.polycoffee.Servlet.CategoryServlet;
import com.polycoffee.Servlet.ControllerTestBase;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

/**
 * TC_CAT_04 | Thêm loại | Tên 101 ký tự bị từ chối | Negative | P1 · BVA · Unit | BR-09
 * Biên trên không hợp lệ: 101 ký tự. Mong đợi: "Tên loại tối đa 100 ký tự", không lưu.
 */
@DisplayName("TC_CAT_04: tên loại 101 ký tự bị từ chối")
class TC_CAT_04_ControllerTest extends ControllerTestBase {

    @Mock private CategoryDAO dao;

    @Test
    void name101Chars_isRejected() throws Exception {
        CategoryServlet servlet = categoryServlet(dao);
        param("name", "a".repeat(101));

        post(servlet, "/save");

        assertFormError("Tên loại tối đa 100 ký tự");
        verify(dao, never()).create(any(Category.class));
    }
}

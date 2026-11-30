package com.polycoffee.controllers.category;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.polycoffee.DAO.impl.CategoryDAO;
import com.polycoffee.Servlet.CategoryServlet;
import com.polycoffee.Servlet.ControllerTestBase;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

/**
 * TC_CAT_09 | Sửa loại | Mở sửa loại không tồn tại | Negative | P2 · BVA · Unit | BR-09
 * Dữ liệu: GET /manager/categories/edit?id=999. Mong đợi: HTTP 404.
 */
@DisplayName("TC_CAT_09: mở sửa loại không tồn tại -> 404")
class TC_CAT_09_ControllerTest extends ControllerTestBase {

    @Mock private CategoryDAO dao;

    @Test
    void editMissingCategory_returns404() throws Exception {
        CategoryServlet servlet = categoryServlet(dao);
        when(dao.findById(999)).thenReturn(null);
        param("id", "999");

        get(servlet, "/edit");

        verify(resp).sendError(HttpServletResponse.SC_NOT_FOUND, "Không tìm thấy loại đồ uống");
    }
}

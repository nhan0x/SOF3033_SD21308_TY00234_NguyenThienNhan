package com.polycoffee.controllers.category;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import com.polycoffee.DAO.impl.CategoryDAO;
import com.polycoffee.Entity.Category;
import com.polycoffee.Servlet.CategoryServlet;
import com.polycoffee.Servlet.ControllerTestBase;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.Mock;

/**
 * TC_CAT_02 | Thêm loại | Tên để trống hoặc toàn khoảng trắng | Negative | P1 · EP · Unit | BR-09
 * 🔶 Q-4: cần xác nhận có cắt khoảng trắng. Kết quả: ParamUtil.getString đã cắt (trim) nên "   " thành "".
 * Mong đợi: ở lại form, thông báo "Tên loại không được để trống", không lưu.
 */
@DisplayName("TC_CAT_02: tên loại để trống / toàn khoảng trắng")
class TC_CAT_02_ControllerTest extends ControllerTestBase {

    @Mock private CategoryDAO dao;

    @ParameterizedTest(name = "[{index}] name=\"{0}\"")
    @CsvSource({"''", "'   '", "'\t'"})
    void blankName_isRejected(String name) throws Exception {
        CategoryServlet servlet = categoryServlet(dao);
        param("name", name);

        post(servlet, "/save");

        assertFormError("Tên loại không được để trống");
        verify(dao, never()).create(any(Category.class));
    }
}

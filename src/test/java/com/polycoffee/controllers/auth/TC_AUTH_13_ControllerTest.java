package com.polycoffee.controllers.auth;

import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import com.polycoffee.Filter.AuthFilter;
import com.polycoffee.Servlet.ControllerTestBase;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * TC_AUTH_13 | Phân quyền | Nhân viên gửi POST tới /manager/drinks/save | Negative | P1 · SEC · Unit | BR-04
 * Mong đợi: HTTP 403 và DrinkServlet KHÔNG được gọi (chain.doFilter không chạy), nên không có đồ uống mới.
 * Phần "không có dòng mới trong bảng drinks" được bảo đảm vì request bị chặn trước khi tới Servlet.
 */
@DisplayName("TC_AUTH_13: nhân viên POST /manager/drinks/save bị 403")
class TC_AUTH_13_ControllerTest extends ControllerTestBase {

    @Test
    void staff_postToManagerArea_isForbiddenAndNeverReachesServlet() throws Exception {
        loginAs(user(2, STAFF_EMAIL, false, true));
        requestPath("/manager", "/drinks/save");

        new AuthFilter().doFilter((ServletRequest) req, (ServletResponse) resp, chain);

        verify(resp).sendError(HttpServletResponse.SC_FORBIDDEN, "Bạn không có quyền truy cập chức năng này");
        verify(chain, never()).doFilter(req, resp);
    }
}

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
 * TC_AUTH_12 | Phân quyền | Nhân viên GET /manager/bills | Negative | P1 · SEC · Unit | BR-04
 * Mong đợi: HTTP 403 với thông báo "Bạn không có quyền truy cập chức năng này"; request không đi tiếp.
 */
@DisplayName("TC_AUTH_12: nhân viên mở /manager/bills bị 403")
class TC_AUTH_12_ControllerTest extends ControllerTestBase {

    @Test
    void staff_getManagerArea_isForbidden() throws Exception {
        loginAs(user(2, STAFF_EMAIL, false, true));
        requestPath("/manager", "/bills");

        new AuthFilter().doFilter((ServletRequest) req, (ServletResponse) resp, chain);

        verify(resp).sendError(HttpServletResponse.SC_FORBIDDEN, "Bạn không có quyền truy cập chức năng này");
        verify(chain, never()).doFilter(req, resp);
    }
}

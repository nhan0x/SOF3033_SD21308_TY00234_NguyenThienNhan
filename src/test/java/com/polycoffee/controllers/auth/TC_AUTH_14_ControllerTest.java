package com.polycoffee.controllers.auth;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import com.polycoffee.Filter.AuthFilter;
import com.polycoffee.Servlet.ControllerTestBase;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * TC_AUTH_14 | Phân quyền | Quản lý truy cập được /manager/bills | Positive | P1 · EP · Unit | BR-04
 * Mong đợi: Filter cho request đi tiếp tới Servlet (không 403, không redirect).
 * Phần "HTTP 200, hiển thị danh sách" thuộc về BillManageServlet, xem TC_BILL_xx.
 */
@DisplayName("TC_AUTH_14: quản lý được đi tiếp vào /manager/bills")
class TC_AUTH_14_ControllerTest extends ControllerTestBase {

    @Test
    void manager_isAllowedThrough() throws Exception {
        loginAs(user(1, MANAGER_EMAIL, true, true));
        requestPath("/manager", "/bills");

        new AuthFilter().doFilter((ServletRequest) req, (ServletResponse) resp, chain);

        verify(chain).doFilter(req, resp);
        verify(resp, never()).sendError(anyInt(), anyString());
        verify(resp, never()).sendRedirect(anyString());
    }
}

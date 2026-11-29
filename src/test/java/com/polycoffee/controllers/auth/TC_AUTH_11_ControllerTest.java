package com.polycoffee.controllers.auth;

import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import com.polycoffee.Filter.AuthFilter;
import com.polycoffee.Servlet.ControllerTestBase;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * TC_AUTH_11 | Phân quyền | Khách truy cập /manager/bills khi chưa đăng nhập | Negative
 * | P1 · SEC · Unit | BR-03
 * Mong đợi: chuyển đến /auth/login?redirect=...; không cho request đi tiếp (không lộ dữ liệu hóa đơn).
 */
@DisplayName("TC_AUTH_11: khách mở /manager/bills bị chuyển về đăng nhập")
class TC_AUTH_11_ControllerTest extends ControllerTestBase {

    @Test
    void anonymousVisitor_isRedirectedToLogin() throws Exception {
        requestPath("/manager", "/bills"); // chưa đăng nhập: getSession(false) = null (mặc định)

        new AuthFilter().doFilter((ServletRequest) req, (ServletResponse) resp, chain);

        assertRedirect("/auth/login?redirect=%2Fmanager%2Fbills");
        verify(chain, never()).doFilter(req, resp);
    }
}

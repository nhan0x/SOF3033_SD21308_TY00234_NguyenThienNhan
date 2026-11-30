package com.polycoffee.controllers.auth;

import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.polycoffee.DAO.impl.UserDAO;
import com.polycoffee.Filter.AuthFilter;
import com.polycoffee.Servlet.AuthServlet;
import com.polycoffee.Servlet.ControllerTestBase;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

/**
 * TC_AUTH_09 | Đăng nhập | Chuyển hướng sau đăng nhập về đúng trang đã yêu cầu | Positive
 * | P2 · EP · Unit | BR-03, BR-05
 * Luồng 2 bước, đi qua 2 thành phần:
 *   1. AuthFilter: chưa đăng nhập mở /manager/stats/revenue -> /auth/login?redirect=/manager/stats/revenue
 *   2. AuthServlet: đăng nhập quản lý với redirect đó -> chuyển đến /manager/stats/revenue
 */
@DisplayName("TC_AUTH_09: đăng nhập xong quay lại đúng trang đã yêu cầu")
class TC_AUTH_09_ControllerTest extends ControllerTestBase {

    @Mock private UserDAO userDAO;

    @Test
    void loginRedirectsBackToRequestedPage() throws Exception {
        // Bước 1: Filter chặn người chưa đăng nhập và nhớ lại trang đã yêu cầu
        requestPath("/manager", "/stats/revenue");
        new AuthFilter().doFilter((ServletRequest) req, (ServletResponse) resp, chain);
        assertRedirect("/auth/login?redirect=%2Fmanager%2Fstats%2Frevenue");
        verify(chain, never()).doFilter(req, resp);

        // Bước 2: đăng nhập quản lý, form mang theo tham số redirect
        AuthServlet servlet = authServlet(userDAO);
        when(userDAO.findByEmail(MANAGER_EMAIL)).thenReturn(user(1, MANAGER_EMAIL, true, true));
        param("email", MANAGER_EMAIL);
        param("password", RAW_PASSWORD);
        param("redirect", "/manager/stats/revenue");

        post(servlet, "/login");

        assertRedirect("/manager/stats/revenue");
    }
}

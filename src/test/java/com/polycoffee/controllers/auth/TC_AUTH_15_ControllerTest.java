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
 * TC_AUTH_15 | Đăng xuất | Đăng xuất hủy session | Positive | P1 · ST · Unit | BR-06
 * Bước 2: GET /auth/logout -> hủy session, chuyển về /auth/login.
 * Bước 3: mở /manager/bills sau đó -> bị chuyển về login (session đã mất).
 */
@DisplayName("TC_AUTH_15: đăng xuất hủy session")
class TC_AUTH_15_ControllerTest extends ControllerTestBase {

    @Mock private UserDAO userDAO;

    @Test
    void logout_invalidatesSession_thenManagerAreaIsBlocked() throws Exception {
        AuthServlet servlet = authServlet(userDAO);
        // Lần gọi getSession(false) đầu (trong logout) thấy session; các lần sau (sau khi hủy) là null
        when(req.getSession(false)).thenReturn(session, (jakarta.servlet.http.HttpSession) null);

        get(servlet, "/logout");

        verify(session).invalidate();
        assertRedirect("/auth/login");

        // Bước 3: cùng "trình duyệt" mở lại trang quản lý
        requestPath("/manager", "/bills");
        new AuthFilter().doFilter((ServletRequest) req, (ServletResponse) resp, chain);

        assertRedirect("/auth/login?redirect=%2Fmanager%2Fbills");
        verify(chain, never()).doFilter(req, resp);
    }
}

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
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * TC_AUTH_16 | Công khai | Trang công khai không yêu cầu đăng nhập | Positive | P2 · BVA · Unit | BR-03
 * Dữ liệu: /home, /auth/login, /css/style.css khi chưa đăng nhập.
 * Mong đợi: cả ba cho đi tiếp, không chuyển hướng. Thêm các biên: gốc "/", /js, /images.
 * Cột 'pathInfo' = NULL nghĩa là URL không có phần pathInfo.
 */
@DisplayName("TC_AUTH_16: trang công khai không cần đăng nhập")
class TC_AUTH_16_ControllerTest extends ControllerTestBase {

    @ParameterizedTest(name = "[{index}] {0}{1}")
    @CsvSource(value = {
        "/home,            NULL",
        "/auth,            /login",
        "/css/style.css,   NULL",
        "/,                NULL",
        "/js/app.js,       NULL",
        "/images/logo.png, NULL"
    }, nullValues = "NULL")
    void publicPath_isNotBlocked(String servletPath, String pathInfo) throws Exception {
        requestPath(servletPath, pathInfo); // chưa đăng nhập

        new AuthFilter().doFilter((ServletRequest) req, (ServletResponse) resp, chain);

        verify(chain).doFilter(req, resp);
        verify(resp, never()).sendRedirect(anyString());
        verify(resp, never()).sendError(anyInt(), anyString());
    }
}

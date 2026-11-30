package com.polycoffee.controllers.auth;

import static org.mockito.Mockito.when;

import com.polycoffee.DAO.impl.UserDAO;
import com.polycoffee.Servlet.AuthServlet;
import com.polycoffee.Servlet.ControllerTestBase;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

/**
 * TC_AUTH_06 | Đăng nhập | Sai mật khẩu, thông báo không tiết lộ email có tồn tại hay không
 * | Negative | P1 · SEC · Unit | BR-01
 * Dữ liệu: manager@... / sai123.
 * Mong đợi: cùng thông báo với TC_AUTH_05: "Email hoặc mật khẩu không đúng".
 */
@DisplayName("TC_AUTH_06: sai mật khẩu, cùng thông báo với email không tồn tại")
class TC_AUTH_06_ControllerTest extends ControllerTestBase {

    @Mock private UserDAO userDAO;

    @Test
    void wrongPassword_showsSameMessageAsUnknownEmail() throws Exception {
        AuthServlet servlet = authServlet(userDAO);
        when(userDAO.findByEmail(MANAGER_EMAIL)).thenReturn(user(1, MANAGER_EMAIL, true, true));
        param("email", MANAGER_EMAIL);
        param("password", "sai123");

        post(servlet, "/login");

        // Đúng từng ký tự với thông báo của TC_AUTH_05 để kẻ tấn công không dò được email
        assertFormError("Email hoặc mật khẩu không đúng");
        assertNoSessionWrite();
    }
}

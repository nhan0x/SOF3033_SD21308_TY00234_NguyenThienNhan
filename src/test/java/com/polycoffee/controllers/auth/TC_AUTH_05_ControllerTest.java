package com.polycoffee.controllers.auth;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.polycoffee.DAO.impl.UserDAO;
import com.polycoffee.Servlet.AuthServlet;
import com.polycoffee.Servlet.ControllerTestBase;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

/**
 * TC_AUTH_05 | Đăng nhập | Email không tồn tại | Negative | P1 · EP · Unit | BR-01
 * Dữ liệu: khong@co.com / 123456 (DAO trả null).
 * Mong đợi: thông báo "Email hoặc mật khẩu không đúng"; không tạo session.
 */
@DisplayName("TC_AUTH_05: email không tồn tại")
class TC_AUTH_05_ControllerTest extends ControllerTestBase {

    @Mock private UserDAO userDAO;

    @Test
    void unknownEmail_showsGenericError() throws Exception {
        AuthServlet servlet = authServlet(userDAO);
        when(userDAO.findByEmail("khong@co.com")).thenReturn(null);
        param("email", "khong@co.com");
        param("password", RAW_PASSWORD);

        post(servlet, "/login");

        verify(userDAO).findByEmail("khong@co.com");
        assertFormError("Email hoặc mật khẩu không đúng");
        assertNoSessionWrite();
    }
}

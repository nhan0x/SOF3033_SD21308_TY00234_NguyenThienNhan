package com.polycoffee.controllers.auth;

import static org.mockito.Mockito.when;

import com.polycoffee.DAO.impl.UserDAO;
import com.polycoffee.Servlet.AuthServlet;
import com.polycoffee.Servlet.ControllerTestBase;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

/**
 * TC_AUTH_07 | Đăng nhập | Tài khoản bị khóa, đúng mật khẩu | Negative | P1 · ST · Unit | BR-02
 * Dữ liệu: staff1 / 123456 với enabled = false (mô phỏng UPDATE users SET enabled = 0).
 * Mong đợi: thông báo "Tài khoản đã bị khóa"; không tạo session.
 */
@DisplayName("TC_AUTH_07: tài khoản bị khóa")
class TC_AUTH_07_ControllerTest extends ControllerTestBase {

    @Mock private UserDAO userDAO;

    @Test
    void lockedAccount_isRejectedEvenWithCorrectPassword() throws Exception {
        AuthServlet servlet = authServlet(userDAO);
        when(userDAO.findByEmail(STAFF_EMAIL)).thenReturn(user(2, STAFF_EMAIL, false, false));
        param("email", STAFF_EMAIL);
        param("password", RAW_PASSWORD);

        post(servlet, "/login");

        assertFormError("Tài khoản đã bị khóa");
        assertNoSessionWrite();
    }
}

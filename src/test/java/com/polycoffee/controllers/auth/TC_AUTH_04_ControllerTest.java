package com.polycoffee.controllers.auth;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import com.polycoffee.DAO.impl.UserDAO;
import com.polycoffee.Servlet.AuthServlet;
import com.polycoffee.Servlet.ControllerTestBase;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.Mock;

/**
 * TC_AUTH_04 | Đăng nhập | Mật khẩu để trống | Negative | P1 · EP · Unit | BR-01
 * Dữ liệu: email đúng, mật khẩu "" (hoặc không gửi tham số password).
 * Mong đợi: thông báo "Vui lòng nhập email và mật khẩu"; không truy vấn DB.
 */
@DisplayName("TC_AUTH_04: mật khẩu để trống")
class TC_AUTH_04_ControllerTest extends ControllerTestBase {

    @Mock private UserDAO userDAO;

    /** Cột 'NULL' nghĩa là trình duyệt không gửi tham số password. */
    @ParameterizedTest(name = "[{index}] password={0}")
    @CsvSource(value = {"''", "NULL"}, nullValues = "NULL")
    void emptyPassword_showsRequiredMessage(String password) throws Exception {
        AuthServlet servlet = authServlet(userDAO);
        param("email", MANAGER_EMAIL);
        param("password", password);

        post(servlet, "/login");

        assertFormError("Vui lòng nhập email và mật khẩu");
        verify(userDAO, never()).findByEmail(anyString());
        assertNoSessionWrite();
    }
}

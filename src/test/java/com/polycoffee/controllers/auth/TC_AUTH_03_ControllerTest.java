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
 * TC_AUTH_03 | Đăng nhập | Email để trống | Negative | P1 · EP · Unit | BR-01
 * Dữ liệu: email "" (và toàn khoảng trắng), mật khẩu 123456.
 * Mong đợi: ở lại trang đăng nhập; thông báo "Vui lòng nhập email và mật khẩu"; không truy vấn DB.
 */
@DisplayName("TC_AUTH_03: email để trống")
class TC_AUTH_03_ControllerTest extends ControllerTestBase {

    @Mock private UserDAO userDAO;

    @ParameterizedTest(name = "[{index}] email=\"{0}\"")
    @CsvSource({"''", "'   '"})
    void emptyEmail_showsRequiredMessage(String email) throws Exception {
        AuthServlet servlet = authServlet(userDAO);
        param("email", email);
        param("password", RAW_PASSWORD);

        post(servlet, "/login");

        assertFormError("Vui lòng nhập email và mật khẩu");
        verify(userDAO, never()).findByEmail(anyString());
        assertNoSessionWrite();
    }
}

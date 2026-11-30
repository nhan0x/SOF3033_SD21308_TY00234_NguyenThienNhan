package com.polycoffee.controllers.auth;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.polycoffee.DAO.impl.UserDAO;
import com.polycoffee.Servlet.AuthServlet;
import com.polycoffee.Servlet.ControllerTestBase;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.Mock;

/**
 * TC_AUTH_10 | Đăng nhập | Tham số redirect trỏ ra ngoài site bị bỏ qua | Negative
 * | P1 · SEC · Unit | BR-05
 * Dữ liệu: redirect = //evil.example (và các biến thể trình duyệt hiểu là URL tuyệt đối).
 * Mong đợi: đăng nhập đúng nhưng chuyển đến /home, không chuyển ra ngoài (chống open redirect).
 */
@DisplayName("TC_AUTH_10: redirect ra ngoài site bị bỏ qua")
class TC_AUTH_10_ControllerTest extends ControllerTestBase {

    @Mock private UserDAO userDAO;

    @ParameterizedTest(name = "[{index}] redirect=\"{0}\" -> /home")
    @CsvSource({
        "//evil.example",
        "'/\\evil.example'",
        "http://evil.example",
        "https://evil.example/manager",
        "evil.example/manager"
    })
    void externalRedirect_isIgnored(String redirect) throws Exception {
        AuthServlet servlet = authServlet(userDAO);
        when(userDAO.findByEmail(MANAGER_EMAIL)).thenReturn(user(1, MANAGER_EMAIL, true, true));
        param("email", MANAGER_EMAIL);
        param("password", RAW_PASSWORD);
        param("redirect", redirect);

        post(servlet, "/login");

        verify(resp).sendRedirect("/home");
    }
}

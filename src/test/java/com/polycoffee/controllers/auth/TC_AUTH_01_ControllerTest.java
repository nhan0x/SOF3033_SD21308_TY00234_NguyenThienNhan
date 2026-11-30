package com.polycoffee.controllers.auth;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.polycoffee.DAO.impl.UserDAO;
import com.polycoffee.Entity.User;
import com.polycoffee.Servlet.AuthServlet;
import com.polycoffee.Servlet.ControllerTestBase;
import com.polycoffee.Util.AuthUtil;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;

/**
 * TC_AUTH_01 | Đăng nhập | Quản lý đăng nhập đúng | Positive | P1 · EP · Unit | BR-01, BR-05
 * Dữ liệu: manager@polycoffee.com / 123456.
 * Mong đợi: chuyển đến /home; session có authUser với manager = true.
 */
@DisplayName("TC_AUTH_01: quản lý đăng nhập đúng")
class TC_AUTH_01_ControllerTest extends ControllerTestBase {

    @Mock private UserDAO userDAO;

    @Test
    void managerLogin_savesSessionAndRedirectsHome() throws Exception {
        AuthServlet servlet = authServlet(userDAO);
        when(userDAO.findByEmail(MANAGER_EMAIL)).thenReturn(user(1, MANAGER_EMAIL, true, true));
        param("email", MANAGER_EMAIL);
        param("password", RAW_PASSWORD);

        post(servlet, "/login");

        ArgumentCaptor<User> saved = ArgumentCaptor.forClass(User.class);
        verify(session).setAttribute(eq(AuthUtil.KEY), saved.capture());
        assertEquals(MANAGER_EMAIL, saved.getValue().getEmail());
        assertTrue(saved.getValue().isManager(), "manager phải = true");
        assertNull(saved.getValue().getPassword(), "Session không được giữ bản băm mật khẩu");
        assertRedirect("/home");
    }
}

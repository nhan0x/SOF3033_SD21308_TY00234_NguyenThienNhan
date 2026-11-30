package com.polycoffee.controllers.auth;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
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
 * TC_AUTH_02 | Đăng nhập | Nhân viên đăng nhập đúng | Positive | P1 · EP · Unit | BR-01, BR-05
 * Dữ liệu: staff1@polycoffee.com / 123456.
 * Mong đợi: chuyển đến /home; manager = false.
 */
@DisplayName("TC_AUTH_02: nhân viên đăng nhập đúng")
class TC_AUTH_02_ControllerTest extends ControllerTestBase {

    @Mock private UserDAO userDAO;

    @Test
    void staffLogin_savesSessionWithManagerFalse() throws Exception {
        AuthServlet servlet = authServlet(userDAO);
        when(userDAO.findByEmail(STAFF_EMAIL)).thenReturn(user(2, STAFF_EMAIL, false, true));
        param("email", STAFF_EMAIL);
        param("password", RAW_PASSWORD);

        post(servlet, "/login");

        ArgumentCaptor<User> saved = ArgumentCaptor.forClass(User.class);
        verify(session).setAttribute(eq(AuthUtil.KEY), saved.capture());
        assertEquals(STAFF_EMAIL, saved.getValue().getEmail());
        assertFalse(saved.getValue().isManager(), "manager phải = false");
        assertRedirect("/home");
    }
}

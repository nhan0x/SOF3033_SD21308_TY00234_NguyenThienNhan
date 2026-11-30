package com.polycoffee.controllers.extra;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import com.polycoffee.DAO.impl.UserDAO;
import com.polycoffee.Servlet.AuthServlet;
import com.polycoffee.Servlet.ControllerTestBase;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

/**
 * KHÔNG thuộc mã TC nào trong TEST_CASES.md. Bản mock của tinh thần TC_NFR_04 (DAO không nuốt lỗi),
 * giữ lại để minh họa Exception Testing bằng assertThrows (yêu cầu Bước 2.3, Tuần 2).
 * Mong đợi: DAO ném RuntimeException (mất kết nối DB) thì Servlet ném lại đúng lỗi đó, không tạo session.
 */
@DisplayName("Extra: lỗi DAO được ném ra, không bị nuốt (assertThrows)")
class Auth_DaoFailure_ControllerTest extends ControllerTestBase {

    @Mock private UserDAO userDAO;

    @Test
    void daoFailure_isPropagated_notSwallowed() throws Exception {
        AuthServlet servlet = authServlet(userDAO);
        RuntimeException dbDown = new RuntimeException("Communications link failure");
        when(userDAO.findByEmail(MANAGER_EMAIL)).thenThrow(dbDown);
        param("email", MANAGER_EMAIL);
        param("password", RAW_PASSWORD);

        RuntimeException thrown = assertThrows(RuntimeException.class, () -> post(servlet, "/login"));

        assertSame(dbDown, thrown);
        assertNoSessionWrite();
    }
}

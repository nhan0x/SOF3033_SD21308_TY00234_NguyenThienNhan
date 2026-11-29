package com.polycoffee.controllers.staff;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import com.polycoffee.DAO.UserDAO;
import com.polycoffee.Entity.User;
import com.polycoffee.Servlet.ControllerTestBase;
import com.polycoffee.Servlet.StaffServlet;
import com.polycoffee.Util.PasswordUtil;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;

/**
 * TC_STF_07 | Xóa nhân viên | Quản lý không tự xóa được tài khoản của mình | Negative | P1 · ST · Unit | BR-17
 * Dữ liệu: quản lý id 1 đang đăng nhập, gửi POST xóa id 1.
 * Mong đợi: "Không thể tự xóa tài khoản đang đăng nhập"; không gọi deleteById.
 */
@DisplayName("TC_STF_07: quản lý không tự xóa chính mình")
class TC_STF_07_ControllerTest extends ControllerTestBase {

    @Mock private UserDAO dao;

    @Test
    void manager_cannotDeleteOwnAccount() throws Exception {
        StaffServlet servlet = staffServlet(dao);
        loginAs(user(1, MANAGER_EMAIL, true, true));
        param("id", "1");

        post(servlet, "/delete");

        assertFlash("flashError", "Không thể tự xóa tài khoản đang đăng nhập");
        verify(dao, never()).deleteById(anyInt());
        assertRedirect("/manager/staff");
    }
}

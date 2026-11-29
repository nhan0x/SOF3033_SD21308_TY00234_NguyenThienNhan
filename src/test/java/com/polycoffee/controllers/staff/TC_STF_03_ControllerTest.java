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
 * TC_STF_03 | Thêm nhân viên | Email sai định dạng | Negative | P1 · EP · Unit | BR-15
 * Dữ liệu: "abc", "a@b", "a b@c.com" (và thêm "@poly.com", "a@@poly.com"). Mỗi giá trị: "Email không hợp lệ", không lưu.
 */
@DisplayName("TC_STF_03: email nhân viên sai định dạng")
class TC_STF_03_ControllerTest extends ControllerTestBase {

    @Mock private UserDAO dao;

    @ParameterizedTest(name = "[{index}] email=\"{0}\"")
    @CsvSource({"abc", "a@b", "'a b@c.com'", "@poly.com", "a@@poly.com"})
    void invalidEmail_isRejected(String email) throws Exception {
        StaffServlet servlet = staffServlet(dao);
        param("fullname", "Phạm A");
        param("email", email);
        param("password", "abc123");

        post(servlet, "/save");

        assertFormError("Email không hợp lệ");
        verify(dao, never()).create(any(User.class));
    }
}

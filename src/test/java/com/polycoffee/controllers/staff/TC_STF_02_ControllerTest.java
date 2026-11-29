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
 * TC_STF_02 | Thêm nhân viên | Họ tên để trống | Negative | P1 · EP · Unit | BR-15
 * Mong đợi: "Họ tên không được để trống", không lưu.
 */
@DisplayName("TC_STF_02: họ tên nhân viên để trống")
class TC_STF_02_ControllerTest extends ControllerTestBase {

    @Mock private UserDAO dao;

    @ParameterizedTest(name = "[{index}] fullname=\"{0}\"")
    @CsvSource({"''", "'   '"})
    void emptyFullname_isRejected(String fullname) throws Exception {
        StaffServlet servlet = staffServlet(dao);
        param("fullname", fullname);
        param("email", "a@poly.com");
        param("password", "abc123");

        post(servlet, "/save");

        assertFormError("Họ tên không được để trống");
        verify(dao, never()).create(any(User.class));
    }
}

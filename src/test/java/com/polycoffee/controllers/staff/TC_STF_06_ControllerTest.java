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
 * TC_STF_06 | Thêm nhân viên | Mật khẩu 5 ký tự bị từ chối, 6 ký tự được chấp nhận
 * | Positive / Negative | P1 · BVA · Unit | BR-16
 * Lần 1: "abcde" -> "Mật khẩu tối thiểu 6 ký tự". Lần 2: "abcdef" -> lưu, mật khẩu lưu dạng SHA-256.
 */
@DisplayName("TC_STF_06: biên độ dài mật khẩu 5 / 6 ký tự")
class TC_STF_06_ControllerTest extends ControllerTestBase {

    @Mock private UserDAO dao;

    @Test
    void password5Chars_isRejected() throws Exception {
        StaffServlet servlet = staffServlet(dao);
        param("fullname", "Phạm A");
        param("email", "a@poly.com");
        param("password", "abcde");

        post(servlet, "/save");

        assertFormError("Mật khẩu tối thiểu 6 ký tự");
        verify(dao, never()).create(any(User.class));
    }

    @Test
    void password6Chars_isAcceptedAndStoredAsHash() throws Exception {
        StaffServlet servlet = staffServlet(dao);
        param("fullname", "Phạm A");
        param("email", "a@poly.com");
        param("password", "abcdef");

        post(servlet, "/save");

        ArgumentCaptor<User> saved = ArgumentCaptor.forClass(User.class);
        verify(dao).create(saved.capture());
        assertNotEquals("abcdef", saved.getValue().getPassword(), "Không được lưu mật khẩu thô");
        assertEquals(PasswordUtil.hash("abcdef"), saved.getValue().getPassword());
        assertFlash("flashOk", "Đã lưu nhân viên");
    }
}

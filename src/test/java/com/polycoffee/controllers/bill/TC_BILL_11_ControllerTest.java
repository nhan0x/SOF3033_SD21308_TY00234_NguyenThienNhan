package com.polycoffee.controllers.bill;

import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import com.polycoffee.DAO.impl.BillDAO;
import com.polycoffee.DAO.impl.BillDetailDAO;
import com.polycoffee.Servlet.BillManageServlet;
import com.polycoffee.Servlet.ControllerTestBase;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

/**
 * TC_BILL_11 | Hủy hóa đơn | Hủy phải dùng POST. GET không đổi trạng thái | Negative | P1 · SEC · Unit | BR-24, NFR-06
 * Dữ liệu: GET /manager/bills/cancel?id=3.
 * Mong đợi: HTTP 405, header Allow: POST; không gọi billDAO.cancel; không báo hủy thành công.
 */
@DisplayName("TC_BILL_11: GET /cancel không được đổi trạng thái hóa đơn")
class TC_BILL_11_ControllerTest extends ControllerTestBase {

    @Mock private BillDAO billDAO;
    @Mock private BillDetailDAO detailDAO;

    @Test
    void getCancel_isRejectedAndChangesNothing() throws Exception {
        BillManageServlet servlet = billServlet(billDAO, detailDAO);
        param("id", "3");

        get(servlet, "/cancel");

        verify(resp).setHeader("Allow", "POST");
        verify(resp).sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED, "Hủy hóa đơn phải dùng POST");
        verify(billDAO, never()).cancel(anyLong());
        assertNoSessionWrite(); // không có flashOk "Đã hủy hóa đơn"
    }
}

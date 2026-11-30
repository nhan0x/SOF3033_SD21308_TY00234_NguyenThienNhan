package com.polycoffee.controllers.bill;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.polycoffee.DAO.impl.BillDAO;
import com.polycoffee.DAO.impl.BillDetailDAO;
import com.polycoffee.Servlet.BillManageServlet;
import com.polycoffee.Servlet.ControllerTestBase;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

/**
 * TC_BILL_12 | Chi tiết | Mở chi tiết hóa đơn không tồn tại | Negative | P2 · BVA · Unit | BR-23
 * Dữ liệu: GET /manager/bills/detail?id=999. Mong đợi: HTTP 404.
 */
@DisplayName("TC_BILL_12: chi tiết hóa đơn không tồn tại -> 404")
class TC_BILL_12_ControllerTest extends ControllerTestBase {

    @Mock private BillDAO billDAO;
    @Mock private BillDetailDAO detailDAO;

    @Test
    void detailOfMissingBill_returns404() throws Exception {
        BillManageServlet servlet = billServlet(billDAO, detailDAO);
        when(billDAO.findSummaryById(999L)).thenReturn(null);
        param("id", "999");

        get(servlet, "/detail");

        verify(resp).sendError(HttpServletResponse.SC_NOT_FOUND, "Không tìm thấy hóa đơn");
    }
}

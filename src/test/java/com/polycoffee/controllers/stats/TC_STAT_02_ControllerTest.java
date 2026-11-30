package com.polycoffee.controllers.stats;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import com.polycoffee.DAO.impl.BillDAO;
import com.polycoffee.Servlet.ControllerTestBase;
import com.polycoffee.Servlet.StatsServlet;
import java.time.LocalDate;
import java.util.Collections;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

/**
 * TC_STAT_02 | Ngày | Từ ngày lớn hơn đến ngày | Negative | P1 · BVA · Unit | BR-30
 * Dữ liệu: from = D, to = D-5 (khoảng ngược).
 * Mong đợi: "Từ ngày phải nhỏ hơn hoặc bằng đến ngày"; không truy vấn; danh sách trả về rỗng.
 */
@DisplayName("TC_STAT_02: từ ngày lớn hơn đến ngày")
class TC_STAT_02_ControllerTest extends ControllerTestBase {

    @Mock private BillDAO dao;

    @Test
    void reversedRange_showsErrorAndQueriesNothing() throws Exception {
        StatsServlet servlet = statsServlet(dao);
        LocalDate d = LocalDate.now();
        param("from", d.toString());
        param("to", d.minusDays(5).toString());

        get(servlet, "/revenue");

        verify(req).setAttribute("error", "Từ ngày phải nhỏ hơn hoặc bằng đến ngày");
        verify(req).setAttribute("points", Collections.emptyList());
        verify(dao, never()).revenueByDay(any(), any());
        verify(dispatcher).forward(req, resp);
    }
}

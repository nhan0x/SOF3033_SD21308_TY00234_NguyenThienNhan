package com.polycoffee.controllers.stats;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import com.polycoffee.DAO.impl.BillDAO;
import com.polycoffee.Servlet.ControllerTestBase;
import com.polycoffee.Servlet.StatsServlet;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.Mock;

/**
 * TC_STAT_03 | Ngày | Định dạng ngày sai | Negative | P1 · EP · Unit | BR-30
 * Dữ liệu: ?from=2026/11/01&to=2026/11/30 (dấu "/"), và các dạng sai khác, ở cả 2 trang thống kê.
 * Mong đợi: "Ngày không hợp lệ (định dạng yyyy-MM-dd)"; không truy vấn DB.
 */
@DisplayName("TC_STAT_03: định dạng ngày sai")
class TC_STAT_03_ControllerTest extends ControllerTestBase {

    @Mock private BillDAO dao;

    @ParameterizedTest(name = "[{index}] {0}: from={1}, to={2}")
    @CsvSource({
        "/revenue,    2026/11/01, 2026/11/30",
        "/revenue,    01-11-2026, 30-11-2026",
        "/revenue,    abc,        2026-11-30",
        "/top-drinks, 2026/11/01, 2026/11/30",
        "/top-drinks, 2026-13-45, 2026-11-30"
    })
    void badDateFormat_showsError(String path, String from, String to) throws Exception {
        StatsServlet servlet = statsServlet(dao);
        param("from", from);
        param("to", to);

        get(servlet, path);

        verify(req).setAttribute("error", "Ngày không hợp lệ (định dạng yyyy-MM-dd)");
        verify(dao, never()).revenueByDay(any(), any());
        verify(dao, never()).topDrinks(any(), any(), anyInt());
        verify(dispatcher).forward(req, resp);
    }
}

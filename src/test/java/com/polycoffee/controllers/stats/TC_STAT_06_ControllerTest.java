package com.polycoffee.controllers.stats;

import static org.mockito.Mockito.verify;

import com.polycoffee.DAO.impl.BillDAO;
import com.polycoffee.Servlet.ControllerTestBase;
import com.polycoffee.Servlet.StatsServlet;
import java.time.LocalDate;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

/**
 * TC_STAT_06 | Ngày | Mặc định là 30 ngày gần nhất | Positive | P2 · BVA · Unit | BR-30
 * Dữ liệu: /manager/stats/revenue không tham số.
 * Mong đợi: ô "từ ngày" = hôm nay - 30, ô "đến ngày" = hôm nay; truy vấn đúng khoảng đó.
 * (Có thể lệch nếu test chạy đúng lúc qua nửa đêm; xác suất không đáng kể.)
 */
@DisplayName("TC_STAT_06: mặc định 30 ngày gần nhất")
class TC_STAT_06_ControllerTest extends ControllerTestBase {

    @Mock private BillDAO dao;

    @Test
    void noParams_defaultsToLast30Days() throws Exception {
        StatsServlet servlet = statsServlet(dao);
        LocalDate today = LocalDate.now();

        get(servlet, "/revenue"); // không gán tham số from/to

        verify(req).setAttribute("from", today.minusDays(30).toString());
        verify(req).setAttribute("to", today.toString());
        verify(dao).revenueByDay(today.minusDays(30), today);
    }
}

package com.polycoffee.Servlet;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import com.polycoffee.DAO.impl.BillDAO;
import com.polycoffee.DAO.impl.BillDetailDAO;
import com.polycoffee.DAO.impl.CategoryDAO;
import com.polycoffee.DAO.impl.DrinkDAO;
import com.polycoffee.DAO.impl.UserDAO;
import com.polycoffee.Entity.User;
import com.polycoffee.Util.AuthUtil;
import com.polycoffee.Util.PasswordUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Lớp nền dùng chung cho mọi test case ở tầng Unit (Servlet và Filter, DAO được mock).
 *
 * <p>Tại sao nằm trong package {@code com.polycoffee.Servlet}? Constructor nhận DAO của các Servlet là
 * package-private (để tiêm mock), nên chỉ lớp cùng package mới tạo được. Các test case nằm ở
 * {@code com.polycoffee.controllers.<nhóm>} gọi qua các hàm {@code xxxServlet(...)} bên dưới,
 * không cần sửa mã nguồn chính.
 *
 * <p>Mock có sẵn: request, response, session, dispatcher, FilterChain, ServletContext.
 * Mặc định: context path rỗng, chưa đăng nhập (getSession(false) = null), getSession() = session.
 */
@ExtendWith(MockitoExtension.class)
@Timeout(value = 2, unit = TimeUnit.SECONDS) // Bước 2.4: không ca nào được treo quá 2 giây
public abstract class ControllerTestBase {

    // ---------- Hằng số dùng chung (khớp dữ liệu nền trong TEST_CASES.md) ----------
    protected static final String MANAGER_EMAIL = "manager@polycoffee.com";
    protected static final String STAFF_EMAIL = "staff1@polycoffee.com";
    protected static final String RAW_PASSWORD = "123456";

    protected static final String LOGIN_VIEW = AuthServlet.LOGIN_VIEW;
    protected static final String CATEGORY_FORM = CategoryServlet.FORM;
    protected static final String DRINK_FORM = DrinkServlet.FORM;
    protected static final String STAFF_FORM = StaffServlet.FORM;
    protected static final String STATS_REVENUE_VIEW = StatsServlet.REVENUE;
    protected static final String STATS_TOP_VIEW = StatsServlet.TOP_DRINKS;

    // ---------- Mock servlet API ----------
    @Mock protected HttpServletRequest req;
    @Mock protected HttpServletResponse resp;
    @Mock protected HttpSession session;
    @Mock protected RequestDispatcher dispatcher;
    @Mock protected FilterChain chain;
    @Mock protected ServletConfig servletConfig;
    @Mock protected ServletContext servletContext;

    @BeforeEach
    void setUpServletApi() {
        lenient().when(req.getContextPath()).thenReturn("");
        lenient().when(req.getSession()).thenReturn(session);
        lenient().when(req.getSession(false)).thenReturn(null); // mặc định: chưa đăng nhập
        lenient().when(req.getRequestDispatcher(anyString())).thenReturn(dispatcher);
        lenient().when(servletConfig.getServletContext()).thenReturn(servletContext);
    }

    // ---------- Tạo Servlet (đã init) ----------
    protected AuthServlet authServlet(UserDAO dao) throws ServletException {
        return started(new AuthServlet(dao));
    }

    protected CategoryServlet categoryServlet(CategoryDAO dao) throws ServletException {
        return started(new CategoryServlet(dao));
    }

    protected DrinkServlet drinkServlet(DrinkDAO drinkDAO, CategoryDAO categoryDAO) throws ServletException {
        return started(new DrinkServlet(drinkDAO, categoryDAO));
    }

    protected StaffServlet staffServlet(UserDAO dao) throws ServletException {
        return started(new StaffServlet(dao));
    }

    protected BillManageServlet billServlet(BillDAO billDAO, BillDetailDAO detailDAO) throws ServletException {
        return started(new BillManageServlet(billDAO, detailDAO));
    }

    protected StatsServlet statsServlet(BillDAO dao) throws ServletException {
        return started(new StatsServlet(dao));
    }

    private <T extends HttpServlet> T started(T servlet) throws ServletException {
        servlet.init(servletConfig); // getServletContext() trong Servlet cần config
        return servlet;
    }

    // ---------- Dựng request ----------
    /** Gán tham số form/query. Dùng lenient để ca nào không đọc tham số này cũng không lỗi. */
    protected void param(String name, String value) {
        lenient().when(req.getParameter(name)).thenReturn(value);
    }

    /** Đường dẫn cho Filter: servletPath + pathInfo (vd "/manager" + "/bills"). */
    protected void requestPath(String servletPath, String pathInfo) {
        lenient().when(req.getServletPath()).thenReturn(servletPath);
        lenient().when(req.getPathInfo()).thenReturn(pathInfo);
    }

    /** Giả lập người dùng đã đăng nhập (session chứa authUser). */
    protected void loginAs(User user) {
        lenient().when(req.getSession(false)).thenReturn(session);
        lenient().when(session.getAttribute(AuthUtil.KEY)).thenReturn(user);
    }

    protected static User user(int id, String email, boolean manager, boolean enabled) {
        return new User(id, "Tên " + id, email, PasswordUtil.hash(RAW_PASSWORD), manager, enabled);
    }

    // ---------- Gọi Servlet ----------
    protected void get(HttpServlet servlet, String pathInfo) throws Exception {
        call(servlet, "GET", pathInfo);
    }

    protected void post(HttpServlet servlet, String pathInfo) throws Exception {
        call(servlet, "POST", pathInfo);
    }

    private void call(HttpServlet servlet, String method, String pathInfo) throws Exception {
        lenient().when(req.getMethod()).thenReturn(method);
        lenient().when(req.getPathInfo()).thenReturn(pathInfo);
        // service(ServletRequest, ServletResponse) là hàm public của HttpServlet, tự chọn doGet/doPost
        servlet.service((ServletRequest) req, (ServletResponse) resp);
    }

    // ---------- Kiểm tra kết quả hay dùng ----------
    /** Ở lại form: có thông báo lỗi, forward về view, không redirect. */
    protected void assertFormError(String message) throws Exception {
        verify(req).setAttribute("error", message);
        verify(dispatcher).forward(req, resp);
        verify(resp, never()).sendRedirect(anyString());
    }

    protected void assertRedirect(String url) throws Exception {
        verify(resp).sendRedirect(url);
    }

    protected void assertFlash(String key, String message) {
        verify(session).setAttribute(key, message);
    }

    protected void assertNoSessionWrite() {
        verify(session, never()).setAttribute(anyString(), any());
    }
}

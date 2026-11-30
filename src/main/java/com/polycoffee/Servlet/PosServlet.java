package com.polycoffee.Servlet;

import com.polycoffee.DAO.impl.BillDAO;
import com.polycoffee.DAO.impl.BillDetailDAO;
import com.polycoffee.DAO.impl.DrinkDAO;
import com.polycoffee.DAO.impl.PosDAO;
import com.polycoffee.DAO.impl.PosDAO.Action;
import com.polycoffee.Entity.Bill;
import com.polycoffee.Entity.BillDetail;
import com.polycoffee.Entity.Drink;
import com.polycoffee.Util.AuthUtil;
import com.polycoffee.Util.Page;
import com.polycoffee.Util.ParamUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@WebServlet("/employee/pos/*")
public class PosServlet extends HttpServlet {
    private final DrinkDAO drinks = new DrinkDAO();
    private final BillDAO bills = new BillDAO();
    private final BillDetailDAO details = new BillDetailDAO();
    private final PosDAO pos = new PosDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getPathInfo();
        if ("/history".equals(path)) {
            int userId = AuthUtil.getUser(req).getId();
            int page = ParamUtil.getInt(req, "page", 1);
            req.setAttribute("pg", bills.findByUserId(userId, page, Page.SIZE));
            req.setAttribute("pagerBase", req.getContextPath() + "/employee/pos/history?");
            req.getRequestDispatcher("/WEB-INF/views/employee/history.jsp").forward(req, resp);
            return;
        }
        if (path != null && !path.equals("/")) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        long billId = ParamUtil.getLong(req, "billId", 0);
        List<BillDetail> lines = List.of();
        if (billId > 0) {
            Bill bill = bills.findById(billId);
            if (bill == null || bill.getUserId() != AuthUtil.getUser(req).getId()) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            lines = details.findByBillId(billId);
            req.setAttribute("bill", bill);
        }

        String keyword = ParamUtil.getString(req, "keyword", "");
        String search = keyword.toLowerCase(Locale.ROOT);
        List<Drink> catalog = drinks.findAll();
        List<Drink> products = new ArrayList<>();
        Map<Integer, Drink> drinkById = new HashMap<>();
        for (Drink drink : catalog) {
            drinkById.put(drink.getId(), drink);
            if (drink.isAvailable() && drink.getName().toLowerCase(Locale.ROOT).contains(search)) {
                products.add(drink);
            }
        }

        double total = 0;
        for (BillDetail line : lines) {
            double priceAfterDiscount = line.getUnitPrice() * (1 - line.getDiscount());
            total += priceAfterDiscount * line.getQuantity();
        }

        req.setAttribute("products", products);
        req.setAttribute("drinkById", drinkById);
        req.setAttribute("lines", lines);
        req.setAttribute("total", total);
        req.setAttribute("keyword", keyword);
        req.getRequestDispatcher("/WEB-INF/views/employee/pos.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String path = req.getPathInfo() == null ? "" : req.getPathInfo();
        Action action = switch (path) {
            case "/init" -> Action.ADD;
            case "/checkout" -> Action.CHECKOUT;
            case "/cancel" -> Action.CANCEL;
            case "/update-quantity" -> switch (ParamUtil.getString(req, "action", "")) {
                case "increase" -> Action.INCREASE;
                case "decrease" -> Action.DECREASE;
                case "remove" -> Action.REMOVE;
                default -> null;
            };
            default -> null;
        };
        if (action == null) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        long billId = ParamUtil.getLong(req, "billId", 0);
        int drinkId = ParamUtil.getInt(req, "drinkId", 0);
        long result = pos.apply(AuthUtil.getUser(req).getId(), billId, drinkId, action);
        if (result == 0) {
            req.getSession().setAttribute("flashError", "Không thể thực hiện thao tác trên đơn hàng.");
        } else if (action == Action.CHECKOUT || action == Action.CANCEL) {
            req.getSession().setAttribute("flashOk",
                    action == Action.CHECKOUT ? "Đã hoàn thành đơn hàng." : "Đã hủy đơn hàng.");
            billId = 0;
        } else {
            billId = result;
        }
        resp.sendRedirect(req.getContextPath() + "/employee/pos" + (billId > 0 ? "?billId=" + billId : ""));
    }
}

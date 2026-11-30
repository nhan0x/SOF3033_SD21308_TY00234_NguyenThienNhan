package com.polycoffee.DAO.impl;

import com.polycoffee.Util.JdbcUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/** Ghi nhận các thao tác trên phiếu bán hàng của nhân viên. */
public class PosDAO {

    public enum Action { ADD, INCREASE, DECREASE, REMOVE, CHECKOUT, CANCEL }

    /**
     * Khóa phiếu trong giao dịch để tuần tự hóa các thay đổi và thanh toán.
     * Trả về ID phiếu nếu thành công, hoặc 0 nếu yêu cầu không hợp lệ.
     */
    public long apply(int userId, long billId, int drinkId, Action action) {
        try (Connection con = JdbcUtil.getConnection()) {
            con.setAutoCommit(false);
            try {
                if (action == Action.ADD && billId == 0) {
                    try (PreparedStatement ps = con.prepareStatement(
                            "INSERT INTO bills(user_id) VALUES (?)", Statement.RETURN_GENERATED_KEYS)) {
                        ps.setInt(1, userId);
                        ps.executeUpdate();
                        try (ResultSet keys = ps.getGeneratedKeys()) {
                            if (!keys.next()) {
                                throw new SQLException("Không lấy được ID hóa đơn");
                            }
                            billId = keys.getLong(1);
                        }
                    }
                }

                String lockSql = JdbcUtil.isSqlServer()
                        ? "SELECT id FROM bills WITH (UPDLOCK, HOLDLOCK) WHERE id=? AND user_id=? AND status=0"
                        : "SELECT id FROM bills WHERE id=? AND user_id=? AND status=0 FOR UPDATE";
                try (PreparedStatement ps = con.prepareStatement(lockSql)) {
                    ps.setLong(1, billId);
                    ps.setInt(2, userId);
                    try (ResultSet rows = ps.executeQuery()) {
                        if (!rows.next()) {
                            con.rollback();
                            return 0;
                        }
                    }
                }

                int changed = switch (action) {
                    case ADD -> addDrink(con, billId, drinkId);
                    case INCREASE -> write(con, """
                            UPDATE bill_details SET quantity=quantity+1 WHERE bill_id=? AND drink_id=?
                            """, billId, drinkId);
                    case DECREASE -> decrease(con, billId, drinkId);
                    case REMOVE -> write(con, "DELETE FROM bill_details WHERE bill_id=? AND drink_id=?",
                            billId, drinkId);
                    case CHECKOUT -> write(con, """
                            UPDATE bills SET status=1, checkout_at=CURRENT_TIMESTAMP WHERE id=?
                            AND EXISTS (SELECT 1 FROM bill_details WHERE bill_id=?)
                            """, billId, billId);
                    case CANCEL -> write(con, "UPDATE bills SET status=2 WHERE id=?", billId);
                };
                if (changed == 0) {
                    con.rollback();
                    return 0;
                }
                con.commit();
                return billId;
            } catch (SQLException | RuntimeException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Lỗi ghi hóa đơn bán hàng", e);
        }
    }

    private static int addDrink(Connection con, long billId, int drinkId) throws SQLException {
        int updated = write(con, """
                UPDATE bill_details SET quantity=quantity+1 WHERE bill_id=? AND drink_id=?
                AND EXISTS (SELECT 1 FROM drinks WHERE id=? AND available=1)
                """, billId, drinkId, drinkId);
        return updated > 0 ? updated : write(con, """
                INSERT INTO bill_details(bill_id, drink_id, unit_price, discount, quantity)
                SELECT ?, id, unit_price, discount, 1 FROM drinks WHERE id=? AND available=1
                AND NOT EXISTS (SELECT 1 FROM bill_details WHERE bill_id=? AND drink_id=?)
                """, billId, drinkId, billId, drinkId);
    }

    private static int decrease(Connection con, long billId, int drinkId) throws SQLException {
        int removed = write(con, "DELETE FROM bill_details WHERE bill_id=? AND drink_id=? AND quantity=1",
                billId, drinkId);
        return removed > 0 ? removed : write(con, """
                UPDATE bill_details SET quantity=quantity-1 WHERE bill_id=? AND drink_id=? AND quantity>1
                """, billId, drinkId);
    }

    private static int write(Connection con, String sql, long... values) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 0; i < values.length; i++) {
                ps.setLong(i + 1, values[i]);
            }
            return ps.executeUpdate();
        }
    }
}

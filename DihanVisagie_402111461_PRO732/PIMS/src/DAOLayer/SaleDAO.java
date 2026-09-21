package DAOLayer;
/**
 *
 * @author Dihan Visagie
 */
import DBLayer.DBConnection;
import ModelLayer.CartItem;
import ModelLayer.Sale;
import ModelLayer.SaleItem;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

public class SaleDAO {

    /* Saves a sale: inserts the sales row, the sale_items rows and reduces stock,
      all in one transaction. Returns the saved Sale (with ID, date and items)
      so the bill window can display it. */

     /**
     * @throws SQLException if stock is too low, a medicine is expired,
     *                      or any database error happens (everything is rolled back)
     */
    public Sale saveSale(List<CartItem> cart, int userId) throws SQLException {
        if (cart == null || cart.isEmpty()) {
            throw new SQLException("The cart is empty.");
        }

        BigDecimal total = BigDecimal.ZERO;
        for (CartItem ci : cart) {
            total = total.add(ci.getLineTotal());
        }

        String insertSale = "INSERT INTO sales (total_amount, user_id) VALUES (?, ?)";
        String insertItem = "INSERT INTO sale_items (sale_id, medicine_id, quantity_sold, price_at_sale) "
                + "VALUES (?, ?, ?, ?)";

        // Only reduces stock if enough is available and the medicine has not expired
        String reduceStock = "UPDATE medicines SET quantity_in_stock = quantity_in_stock - ? "
                + "WHERE medicine_id = ? AND quantity_in_stock >= ? AND expiry_date >= CURDATE()";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                // Sale Header
                int saleId;
                try (PreparedStatement ps = conn.prepareStatement(insertSale, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setBigDecimal(1, total);
                    ps.setInt(2, userId);
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new SQLException("Could not get the new sale ID.");
                        }
                        saleId = keys.getInt(1);
                    }
                }

                // Line items and stock
                Sale sale = new Sale();
                sale.setSaleId(saleId);
                sale.setTotalAmount(total);
                sale.setUserId(userId);

                try (PreparedStatement psItem = conn.prepareStatement(insertItem);
                     PreparedStatement psStock = conn.prepareStatement(reduceStock)) {
                    for (CartItem ci : cart) {
                        int medId = ci.getMedicine().getMedicineId();

                        psStock.setInt(1, ci.getQuantity());
                        psStock.setInt(2, medId);
                        psStock.setInt(3, ci.getQuantity());
                        if (psStock.executeUpdate() == 0) {
                            throw new SQLException("Not enough stock, or expired: "
                                    + ci.getMedicine().getName());
                        }

                        psItem.setInt(1, saleId);
                        psItem.setInt(2, medId);
                        psItem.setInt(3, ci.getQuantity());
                        psItem.setBigDecimal(4, ci.getUnitPrice());
                        psItem.executeUpdate();

                        SaleItem si = new SaleItem(0, saleId, medId, ci.getQuantity(), ci.getUnitPrice());
                        si.setMedicineName(ci.getMedicine().getName());
                        sale.getItems().add(si);
                    }
                }

                // Read back the timestamp the database assigned
                try (PreparedStatement ps = conn.prepareStatement(
                        "SELECT sale_date FROM sales WHERE sale_id = ?")) {
                    ps.setInt(1, saleId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            sale.setSaleDate(rs.getTimestamp("sale_date"));
                        }
                    }
                }

                conn.commit();
                return sale;

            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }
}

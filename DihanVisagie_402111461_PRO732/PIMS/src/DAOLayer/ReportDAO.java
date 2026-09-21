package DAOLayer;
/**
 *
 * @author Dihan Visagie
 */
import DBLayer.DBConnection;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Vector;
import javax.swing.table.DefaultTableModel;

public class ReportDAO {

    /* All sales, newest first. */
    public DefaultTableModel getSalesReport() throws SQLException {
        return getSalesReport(null, null);
    }

    /* Sales between two dates (inclusive). Pass null for both to get everything. */
    public DefaultTableModel getSalesReport(LocalDate from, LocalDate to) throws SQLException {
        boolean filtered = from != null && to != null;
        String sql = "SELECT s.sale_id AS `Sale ID`, "
                + "DATE_FORMAT(s.sale_date, '%Y-%m-%d %H:%i') AS `Date`, "
                + "u.full_name AS `Cashier`, "
                + "(SELECT COALESCE(SUM(si.quantity_sold), 0) FROM sale_items si "
                + "  WHERE si.sale_id = s.sale_id) AS `Items Sold`, "
                + "s.total_amount AS `Total (R)` "
                + "FROM sales s JOIN users u ON s.user_id = u.user_id "
                + (filtered ? "WHERE DATE(s.sale_date) BETWEEN ? AND ? " : "")
                + "ORDER BY s.sale_date DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (filtered) {
                ps.setDate(1, Date.valueOf(from));
                ps.setDate(2, Date.valueOf(to));
            }
            try (ResultSet rs = ps.executeQuery()) {
                return toModel(rs);
            }
        }
    }

    /* Units sold and revenue for each medicine, best sellers first. */
    public DefaultTableModel getItemWiseReport() throws SQLException {
        String sql = "SELECT m.medicine_id AS `ID`, m.name AS `Medicine`, "
                + "m.medicine_type AS `Type`, "
                + "SUM(si.quantity_sold) AS `Units Sold`, "
                + "SUM(si.quantity_sold * si.price_at_sale) AS `Revenue (R)` "
                + "FROM sale_items si JOIN medicines m ON si.medicine_id = m.medicine_id "
                + "GROUP BY m.medicine_id, m.name, m.medicine_type "
                + "ORDER BY `Units Sold` DESC";
        return run(sql);
    }

    /* Medicines at or below their reorder level, most urgent first. */
    public DefaultTableModel getLowStockReport() throws SQLException {
        String sql = "SELECT m.medicine_id AS `ID`, m.name AS `Medicine`, "
                + "m.quantity_in_stock AS `In Stock`, m.reorder_level AS `Reorder Level`, "
                + "(m.reorder_level - m.quantity_in_stock) AS `Shortfall`, "
                + "COALESCE(s.name, 'None') AS `Supplier` "
                + "FROM medicines m LEFT JOIN suppliers s ON m.supplier_id = s.supplier_id "
                + "WHERE m.quantity_in_stock <= m.reorder_level "
                + "ORDER BY `Shortfall` DESC";
        return run(sql);
    }

    /* Medicines expiring within the next month, soonest first. */
    public DefaultTableModel getExpiryReport() throws SQLException {
        String sql = "SELECT m.medicine_id AS `ID`, m.name AS `Medicine`, "
                + "m.expiry_date AS `Expiry Date`, "
                + "DATEDIFF(m.expiry_date, CURDATE()) AS `Days Left`, "
                + "m.quantity_in_stock AS `In Stock`, "
                + "COALESCE(s.name, 'None') AS `Supplier` "
                + "FROM medicines m LEFT JOIN suppliers s ON m.supplier_id = s.supplier_id "
                + "WHERE m.expiry_date BETWEEN CURDATE() AND DATE_ADD(CURDATE(), INTERVAL 1 MONTH) "
                + "ORDER BY m.expiry_date";
        return run(sql);
    }

    // Helpers

    private DefaultTableModel run(String sql) throws SQLException {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return toModel(rs);
        }
    }

    /* Copies a ResultSet into a read-only table model. */
    private DefaultTableModel toModel(ResultSet rs) throws SQLException {
        ResultSetMetaData meta = rs.getMetaData();
        int cols = meta.getColumnCount();

        Vector<String> headings = new Vector<>();
        for (int i = 1; i <= cols; i++) {
            headings.add(meta.getColumnLabel(i));
        }

        Vector<Vector<Object>> data = new Vector<>();
        while (rs.next()) {
            Vector<Object> row = new Vector<>();
            for (int i = 1; i <= cols; i++) {
                row.add(rs.getObject(i));
            }
            data.add(row);
        }

        return new DefaultTableModel(data, headings) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }
}
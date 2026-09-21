package DAOLayer;
/**
 *
 * @author Dihan Visagie
 */
import DBLayer.DBConnection;
import ModelLayer.Medicine;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class MedicineDAO {

    private static final String SELECT_WITH_SUPPLIER =
            "SELECT m.*, s.name AS supplier_name "
                    + "FROM medicines m LEFT JOIN suppliers s ON m.supplier_id = s.supplier_id ";

    public List<Medicine> getAll() throws SQLException {
        return query(SELECT_WITH_SUPPLIER + "ORDER BY m.name", null);
    }

    /* Case-insensitive search on name, company or type. */
    public List<Medicine> search(String keyword) throws SQLException {
        String sql = SELECT_WITH_SUPPLIER
                + "WHERE m.name LIKE ? OR m.company LIKE ? OR m.medicine_type LIKE ? "
                + "ORDER BY m.name";
        return query(sql, "%" + keyword + "%");
    }

    public Medicine getById(int id) throws SQLException {
        String sql = SELECT_WITH_SUPPLIER + "WHERE m.medicine_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public void add(Medicine m) throws SQLException {
        String sql = "INSERT INTO medicines (name, company, medicine_type, price, "
                + "quantity_in_stock, reorder_level, expiry_date, supplier_id) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            fill(ps, m);
            ps.executeUpdate();
        }
    }

    public void update(Medicine m) throws SQLException {
        String sql = "UPDATE medicines SET name=?, company=?, medicine_type=?, price=?, "
                + "quantity_in_stock=?, reorder_level=?, expiry_date=?, supplier_id=? "
                + "WHERE medicine_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            fill(ps, m);
            ps.setInt(9, m.getMedicineId());
            ps.executeUpdate();
        }
    }

    /* Fails with a foreign key error if the medicine appears in past sales. */
    public void delete(int medicineId) throws SQLException {
        String sql = "DELETE FROM medicines WHERE medicine_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, medicineId);
            ps.executeUpdate();
        }
    }

    // Helpers

    private List<Medicine> query(String sql, String likeParam) throws SQLException {
        List<Medicine> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (likeParam != null) {
                ps.setString(1, likeParam);
                ps.setString(2, likeParam);
                ps.setString(3, likeParam);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(map(rs));
                }
            }
        }
        return list;
    }

    /* Sets parameters 1-8 shared by INSERT and UPDATE. */
    private void fill(PreparedStatement ps, Medicine m) throws SQLException {
        ps.setString(1, m.getName());
        ps.setString(2, m.getCompany());
        ps.setString(3, m.getMedicineType());
        ps.setBigDecimal(4, m.getPrice());
        ps.setInt(5, m.getQuantityInStock());
        ps.setInt(6, m.getReorderLevel());
        ps.setDate(7, Date.valueOf(m.getExpiryDate()));
        if (m.getSupplierId() > 0) {
            ps.setInt(8, m.getSupplierId());
        } else {
            ps.setNull(8, Types.INTEGER);
        }
    }

    private Medicine map(ResultSet rs) throws SQLException {
        Medicine m = new Medicine(
                rs.getInt("medicine_id"),
                rs.getString("name"),
                rs.getString("company"),
                rs.getString("medicine_type"),
                rs.getBigDecimal("price"),
                rs.getInt("quantity_in_stock"),
                rs.getInt("reorder_level"),
                rs.getDate("expiry_date").toLocalDate(),
                rs.getInt("supplier_id"));
        m.setSupplierName(rs.getString("supplier_name"));
        return m;
    }
}
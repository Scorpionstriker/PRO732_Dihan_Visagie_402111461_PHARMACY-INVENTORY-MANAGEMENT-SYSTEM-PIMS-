package UILayer.cashier;
/**
 *
 * @author Dihan Visagie
 */
import DAOLayer.MedicineDAO;
import ModelLayer.Medicine;
import UtilLayer.UIStyle;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/* Cashier tab: read-only price and availability lookup. Cashiers cannot edit medicines here. */
public class StockCheckPanel extends JPanel {

    private static final String[] COLUMNS = {
            "Name", "Company", "Type", "Price (R)", "In Stock", "Expiry", "Status"
    };

    private final MedicineDAO dao = new MedicineDAO();
    private List<Medicine> all = new ArrayList<>();
    private List<Medicine> shown = new ArrayList<>();

    private final JTextField txtSearch = new JTextField(24);
    private final JLabel lblCount = new JLabel(" ");

    private final DefaultTableModel tableModel = new DefaultTableModel(COLUMNS, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }

        @Override
        public Class<?> getColumnClass(int col) {
            switch (col) {
                case 3: return BigDecimal.class;
                case 4: return Integer.class;
                default: return String.class;
            }
        }
    };
    private final JTable table = new JTable(tableModel);

    public StockCheckPanel() {
        setLayout(new BorderLayout(12, 12));
        setBackground(UIStyle.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        // Top bar
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        bar.setOpaque(false);
        bar.add(UIStyle.titleLabel("Stock Check"));
        bar.add(javax.swing.Box.createHorizontalStrut(20));
        bar.add(UIStyle.formLabel("Search medicine:"));
        txtSearch.setFont(UIStyle.FONT_NORMAL);
        bar.add(txtSearch);
        JButton btnClear = new JButton("Clear");
        UIStyle.styleSecondaryButton(btnClear);
        bar.add(btnClear);
        add(bar, BorderLayout.NORTH);

        // Table
        UIStyle.styleTable(table);
        table.setAutoCreateRowSorter(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value,
                                                           boolean isSelected, boolean hasFocus, int row, int column) {
                super.getTableCellRendererComponent(t, value, isSelected, hasFocus, row, column);
                setHorizontalAlignment(value instanceof Number ? SwingConstants.RIGHT : SwingConstants.LEFT);
                setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                setBackground(isSelected ? UIStyle.SELECTION : Color.WHITE);
                setForeground(UIStyle.TEXT);
                if (column == 6 && value != null) {
                    setFont(UIStyle.FONT_BOLD);
                    String s = value.toString();
                    if (s.equals("In stock")) {
                        setForeground(new Color(21, 128, 61));
                    } else if (s.equals("Low stock")) {
                        setForeground(new Color(180, 83, 9));
                    } else {
                        setForeground(UIStyle.DANGER);
                    }
                }
                return this;
            }
        };
        table.setDefaultRenderer(Object.class, renderer);
        table.setDefaultRenderer(Number.class, renderer);
        add(new JScrollPane(table), BorderLayout.CENTER);

        lblCount.setFont(UIStyle.FONT_NORMAL.deriveFont(12f));
        lblCount.setForeground(UIStyle.SECONDARY);
        add(lblCount, BorderLayout.SOUTH);

        // live search while typing
        txtSearch.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { applyFilter(); }
            @Override public void removeUpdate(DocumentEvent e) { applyFilter(); }
            @Override public void changedUpdate(DocumentEvent e) { applyFilter(); }
        });
        btnClear.addActionListener(e -> txtSearch.setText(""));

        refresh();
    }

    /* Reloads medicines from the database. Called when the tab is opened. */
    public void refresh() {
        try {
            all = dao.getAll();
            applyFilter();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void applyFilter() {
        String k = txtSearch.getText().trim().toLowerCase();
        shown = new ArrayList<>();
        tableModel.setRowCount(0);
        for (Medicine m : all) {
            if (k.isEmpty() || contains(m.getName(), k) || contains(m.getCompany(), k)
                    || contains(m.getMedicineType(), k)) {
                shown.add(m);
                tableModel.addRow(new Object[]{
                        m.getName(), m.getCompany(), m.getMedicineType(), m.getPrice(),
                        m.getQuantityInStock(), m.getExpiryDate().toString(), status(m)
                });
            }
        }
        lblCount.setText("  " + shown.size() + " medicine(s) shown");
    }

    private static boolean contains(String text, String keyword) {
        return text != null && text.toLowerCase().contains(keyword);
    }

    private static String status(Medicine m) {
        if (m.isExpired()) {
            return "Expired";
        }
        if (m.getQuantityInStock() <= 0) {
            return "Out of stock";
        }
        if (m.isLowStock()) {
            return "Low stock";
        }
        return "In stock";
    }
}

package UILayer.admin;
/**
 *
 * @author Dihan Visagie
 */
import DAOLayer.MedicineDAO;
import DAOLayer.SupplierDAO;
import ModelLayer.Medicine;
import ModelLayer.Supplier;
import UtilLayer.UIStyle;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.text.ParseException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SpinnerDateModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/* Admin tab: full CRUD for medicines. */
public class MedicinePanel extends JPanel {

    private static final String[] COLUMNS = {
            "ID", "Name", "Company", "Type", "Price (R)", "In Stock", "Reorder Level", "Expiry", "Supplier"
    };

    private final MedicineDAO medicineDAO = new MedicineDAO();
    private final SupplierDAO supplierDAO = new SupplierDAO();

    private List<Medicine> medicines = new ArrayList<>();
    private int selectedId = -1;

    // search
    private final JTextField txtSearch = new JTextField(22);

    // table
    private final DefaultTableModel tableModel = new DefaultTableModel(COLUMNS, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }

        @Override
        public Class<?> getColumnClass(int col) {
            switch (col) {
                case 0: case 5: case 6: return Integer.class;
                case 4: return BigDecimal.class;
                default: return String.class;
            }
        }
    };
    private final JTable table = new JTable(tableModel);

    // form
    private final JTextField txtName = new JTextField();
    private final JTextField txtCompany = new JTextField();
    private final JComboBox<String> cboType = new JComboBox<>(
            new String[]{"Tablet", "Capsule", "Syrup", "Injection", "Cream"});
    private final JTextField txtPrice = new JTextField();
    private final JSpinner spStock = new JSpinner(new SpinnerNumberModel(0, 0, 1000000
            , 1));
    private final JSpinner spReorder = new JSpinner(new SpinnerNumberModel(10, 0, 1000000
            , 1));
    private final JSpinner spExpiry = new JSpinner(new SpinnerDateModel());
    private final JComboBox<Supplier> cboSupplier = new JComboBox<>();

    public MedicinePanel() {
        setLayout(new BorderLayout(12, 12));
        setBackground(UIStyle.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        add(buildSearchBar(), BorderLayout.NORTH);
        add(buildTableArea(), BorderLayout.CENTER);
        add(buildFormCard(), BorderLayout.EAST);

        clearForm();
        refresh();
    }

    // UI Builder

    private JPanel buildSearchBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        bar.setOpaque(false);
        bar.add(UIStyle.titleLabel("Manage Medicines"));
        bar.add(javax.swing.Box.createHorizontalStrut(24));
        bar.add(UIStyle.formLabel("Search:"));
        txtSearch.setFont(UIStyle.FONT_NORMAL);
        bar.add(txtSearch);

        JButton btnSearch = new JButton("Search");
        UIStyle.stylePrimaryButton(btnSearch);
        JButton btnAll = new JButton("Show All");
        UIStyle.styleSecondaryButton(btnAll);
        bar.add(btnSearch);
        bar.add(btnAll);

        btnSearch.addActionListener(e -> loadMedicines());
        txtSearch.addActionListener(e -> loadMedicines());
        btnAll.addActionListener(e -> {
            txtSearch.setText("");
            loadMedicines();
        });
        return bar;
    }

    private JPanel buildTableArea() {
        UIStyle.styleTable(table);
        table.setAutoCreateRowSorter(true);
        table.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);

        ColourRenderer renderer = new ColourRenderer();
        table.setDefaultRenderer(Object.class, renderer);
        table.setDefaultRenderer(Number.class, renderer);

        table.getColumnModel().getColumn(0).setPreferredWidth(40);
        table.getColumnModel().getColumn(1).setPreferredWidth(190);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) {
                return;
            }
            int viewRow = table.getSelectedRow();
            if (viewRow >= 0) {
                int modelRow = table.convertRowIndexToModel(viewRow);
                if (modelRow < medicines.size()) {
                    fillForm(medicines.get(modelRow));
                }
            }
        });

        JLabel legend = new JLabel("  Red row = expired | Yellow row = at or below reorder level");
        legend.setFont(UIStyle.FONT_NORMAL.deriveFont(12f));
        legend.setForeground(UIStyle.SECONDARY);

        JPanel area = new JPanel(new BorderLayout(0, 6));
        area.setOpaque(false);
        area.add(new JScrollPane(table), BorderLayout.CENTER);
        area.add(legend, BorderLayout.SOUTH);
        return area;
    }

    private JPanel buildFormCard() {
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(UIStyle.CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIStyle.GRID),
                BorderFactory.createEmptyBorder(14, 16, 14, 16)));
        card.setPreferredSize(new Dimension(340, 0));

        JLabel heading = new JLabel("Medicine Details");
        heading.setFont(UIStyle.FONT_HEADING);
        heading.setForeground(UIStyle.PRIMARY_DARK);
        GridBagConstraints h = new GridBagConstraints();
        h.gridx = 0;
        h.gridy = 0;
        h.gridwidth = 2;
        h.anchor = GridBagConstraints.WEST;
        h.insets = new Insets(0, 0, 10, 0);
        card.add(heading, h);

        cboType.setEditable(true);
        spExpiry.setEditor(new JSpinner.DateEditor(spExpiry, "yyyy-MM-dd"));

        for (Component c : new Component[]{txtName, txtCompany, cboType, txtPrice,
                spStock, spReorder, spExpiry, cboSupplier}) {
            c.setFont(UIStyle.FONT_NORMAL);
        }

        addRow(card, 1, "Name", txtName);
        addRow(card, 2, "Company", txtCompany);
        addRow(card, 3, "Type", cboType);
        addRow(card, 4, "Price (R)", txtPrice);
        addRow(card, 5, "In Stock", spStock);
        addRow(card, 6, "Reorder Level", spReorder);
        addRow(card, 7, "Expiry Date", spExpiry);
        addRow(card, 8, "Supplier", cboSupplier);

        JButton btnAdd = new JButton("Add");
        JButton btnUpdate = new JButton("Update");
        JButton btnDelete = new JButton("Delete");
        JButton btnClear = new JButton("Clear");
        UIStyle.stylePrimaryButton(btnAdd);
        UIStyle.stylePrimaryButton(btnUpdate);
        UIStyle.styleDangerButton(btnDelete);
        UIStyle.styleSecondaryButton(btnClear);

        JPanel buttons = new JPanel(new GridLayout(2, 2, 8, 8));
        buttons.setOpaque(false);
        buttons.add(btnAdd);
        buttons.add(btnUpdate);
        buttons.add(btnDelete);
        buttons.add(btnClear);

        GridBagConstraints b = new GridBagConstraints();
        b.gridx = 0;
        b.gridy = 9;
        b.gridwidth = 2;
        b.fill = GridBagConstraints.HORIZONTAL;
        b.insets = new Insets(16, 0, 0, 0);
        card.add(buttons, b);

        // filler so the form stays at the top
        GridBagConstraints f = new GridBagConstraints();
        f.gridx = 0;
        f.gridy = 10;
        f.weighty = 1;
        card.add(new JPanel(), f);

        btnAdd.addActionListener(e -> addMedicine());
        btnUpdate.addActionListener(e -> updateMedicine());
        btnDelete.addActionListener(e -> deleteMedicine());
        btnClear.addActionListener(e -> clearForm());
        return card;
    }

    private void addRow(JPanel p, int y, String label, Component field) {
        GridBagConstraints l = new GridBagConstraints();
        l.gridx = 0;
        l.gridy = y;
        l.anchor = GridBagConstraints.WEST;
        l.insets = new Insets(5, 0, 5, 10);
        p.add(UIStyle.formLabel(label), l);

        GridBagConstraints f = new GridBagConstraints();
        f.gridx = 1;
        f.gridy = y;
        f.weightx = 1;
        f.fill = GridBagConstraints.HORIZONTAL;
        f.insets = new Insets(5, 0, 5, 0);
        p.add(field, f);
    }

    // Data loading

    /* Reloads suppliers and medicines. Called when the tab is opened. */
    public void refresh() {
        loadSuppliers();
        loadMedicines();
    }

    private void loadSuppliers() {
        try {
            Supplier previous = (Supplier) cboSupplier.getSelectedItem();
            cboSupplier.removeAllItems();
            for (Supplier s : supplierDAO.getAll()) {
                cboSupplier.addItem(s);
                if (previous != null && previous.getSupplierId() == s.getSupplierId()) {
                    cboSupplier.setSelectedItem(s);
                }
            }
        } catch (SQLException ex) {
            showDbError(ex);
        }
    }

    private void loadMedicines() {
        try {
            String keyword = txtSearch.getText().trim();
            medicines = keyword.isEmpty() ? medicineDAO.getAll() : medicineDAO.search(keyword);

            tableModel.setRowCount(0);
            for (Medicine m : medicines) {
                tableModel.addRow(new Object[]{
                        m.getMedicineId(), m.getName(), m.getCompany(), m.getMedicineType(),
                        m.getPrice(), m.getQuantityInStock(), m.getReorderLevel(),
                        m.getExpiryDate().toString(),
                        m.getSupplierName() == null ? "None" : m.getSupplierName()
                });
            }
        } catch (SQLException ex) {
            showDbError(ex);
        }
    }

    // Form handling

    private void fillForm(Medicine m) {
        selectedId = m.getMedicineId();
        txtName.setText(m.getName());
        txtCompany.setText(m.getCompany());
        cboType.setSelectedItem(m.getMedicineType());
        txtPrice.setText(m.getPrice().toPlainString());
        spStock.setValue(m.getQuantityInStock());
        spReorder.setValue(m.getReorderLevel());
        spExpiry.setValue(toDate(m.getExpiryDate()));
        for (int i = 0; i < cboSupplier.getItemCount(); i++) {
            if (cboSupplier.getItemAt(i).getSupplierId() == m.getSupplierId()) {
                cboSupplier.setSelectedIndex(i);
                break;
            }
        }
    }

    private void clearForm() {
        selectedId = -1;
        table.clearSelection();
        txtName.setText("");
        txtCompany.setText("");
        cboType.setSelectedIndex(0);
        txtPrice.setText("");
        spStock.setValue(0);
        spReorder.setValue(10);
        spExpiry.setValue(toDate(LocalDate.now().plusYears(1)));
        if (cboSupplier.getItemCount() > 0) {
            cboSupplier.setSelectedIndex(0);
        }
        txtName.requestFocusInWindow();
    }

    /* Validates the form. Returns a Medicine, or null (after showing a message) if invalid. */
    private Medicine readForm(boolean isNew) {
        String name = txtName.getText().trim();
        String company = txtCompany.getText().trim();
        Object typeObj = cboType.getSelectedItem();
        String type = typeObj == null ? "" : typeObj.toString().trim();

        if (name.isEmpty()) {
            warn("Please enter the medicine name.");
            return null;
        }
        if (name.length() > 150 || company.length() > 100 || type.length() > 50) {
            warn("One of the text fields is too long (name max 150, company max 100, type max 50).");
            return null;
        }
        if (type.isEmpty()) {
            warn("Please choose or type a medicine type.");
            return null;
        }

        BigDecimal price;
        try {
            price = new BigDecimal(txtPrice.getText().trim()).setScale(2, RoundingMode.HALF_UP);
        } catch (NumberFormatException ex) {
            warn("Price must be a number, for example 25.50");
            return null;
        }
        if (price.signum() <= 0 || price.compareTo(new BigDecimal("99999999.99")) > 0) {
            warn("Price must be greater than 0.");
            return null;
        }

        int stock;
        int reorder;
        LocalDate expiry;
        try {
            spStock.commitEdit();
            spReorder.commitEdit();
            spExpiry.commitEdit();
            stock = (Integer) spStock.getValue();
            reorder = (Integer) spReorder.getValue();
            expiry = toLocalDate((Date) spExpiry.getValue());
        } catch (ParseException ex) {
            warn("Please enter valid numbers and a date in the format yyyy-MM-dd.");
            return null;
        }

        if (isNew && expiry.isBefore(LocalDate.now())) {
            warn("You cannot add a medicine that has already expired.");
            return null;
        }

        Supplier supplier = (Supplier) cboSupplier.getSelectedItem();
        if (supplier == null) {
            warn("Please add a supplier first (Manage Suppliers tab), then select it here.");
            return null;
        }

        Medicine m = new Medicine();
        m.setName(name);
        m.setCompany(company);
        m.setMedicineType(type);
        m.setPrice(price);
        m.setQuantityInStock(stock);
        m.setReorderLevel(reorder);
        m.setExpiryDate(expiry);
        m.setSupplierId(supplier.getSupplierId());
        return m;
    }

    // CRUD actions

    private void addMedicine() {
        Medicine m = readForm(true);
        if (m == null) {
            return;
        }
        try {
            medicineDAO.add(m);
            info("Medicine added.");
            loadMedicines();
            clearForm();
        } catch (SQLException ex) {
            showDbError(ex);
        }
    }

    private void updateMedicine() {
        if (selectedId < 0) {
            warn("Select a medicine in the table first.");
            return;
        }
        Medicine m = readForm(false);
        if (m == null) {
            return;
        }
        m.setMedicineId(selectedId);
        try {
            medicineDAO.update(m);
            info("Medicine updated.");
            loadMedicines();
            clearForm();
        } catch (SQLException ex) {
            showDbError(ex);
        }
    }

    private void deleteMedicine() {
        if (selectedId < 0) {
            warn("Select a medicine in the table first.");
            return;
        }
        int choice = JOptionPane.showConfirmDialog(this,
                "Delete \"" + txtName.getText() + "\"? This cannot be undone.",
                "Confirm delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (choice != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            medicineDAO.delete(selectedId);
            info("Medicine deleted.");
            loadMedicines();
            clearForm();
        } catch (SQLException ex) {
            if (ex.getErrorCode() == 1451) {
                warn("This medicine appears in past sales and cannot be deleted.\n"
                        + "Set its stock to 0 instead.");
            } else {
                showDbError(ex);
            }
        }
    }

    // Helpers

    private static Date toDate(LocalDate d) {
        return Date.from(d.atStartOfDay(ZoneId.systemDefault()).toInstant());
    }

    private static LocalDate toLocalDate(Date d) {
        return d.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }

    private void warn(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Please check", JOptionPane.WARNING_MESSAGE);
    }

    private void info(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showDbError(SQLException ex) {
        JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
    }

    /* Colours expired rows red and low-stock rows yellow. */
    private class ColourRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object value,
                                                       boolean isSelected, boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(t, value, isSelected, hasFocus, row, column);
            setHorizontalAlignment(value instanceof Number ? SwingConstants.RIGHT : SwingConstants.LEFT);
            setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));

            if (isSelected) {
                setBackground(UIStyle.SELECTION);
                setForeground(UIStyle.TEXT);
                return this;
            }
            setBackground(Color.WHITE);
            setForeground(UIStyle.TEXT);
            int modelRow = t.convertRowIndexToModel(row);
            if (modelRow < medicines.size()) {
                Medicine m = medicines.get(modelRow);
                if (m.isExpired()) {
                    setBackground(new Color(254, 226, 226));
                    setForeground(UIStyle.DANGER);
                } else if (m.isLowStock()) {
                    setBackground(new Color(254, 243, 199));
                }
            }
            return this;
        }
    }
}

package UILayer.admin;
/**
 *
 * @author Dihan Visagie
 */
import DAOLayer.SupplierDAO;
import ModelLayer.Supplier;
import UtilLayer.UIStyle;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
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
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

/* Admin tab: CRUD for suppliers. */
public class SupplierPanel extends JPanel {

    private static final String[] COLUMNS = {"ID", "Name", "Contact Person", "Phone", "Email", "Address"};

    private final SupplierDAO dao = new SupplierDAO();
    private List<Supplier> suppliers = new ArrayList<>();
    private int selectedId = -1;

    private final DefaultTableModel tableModel = new DefaultTableModel(COLUMNS, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }

        @Override
        public Class<?> getColumnClass(int col) {
            return col == 0 ? Integer.class : String.class;
        }
    };
    private final JTable table = new JTable(tableModel);

    private final JTextField txtName = new JTextField();
    private final JTextField txtContact = new JTextField();
    private final JTextField txtPhone = new JTextField();
    private final JTextField txtEmail = new JTextField();
    private final JTextArea txtAddress = new JTextArea(4, 20);

    public SupplierPanel() {
        setLayout(new BorderLayout(12, 12));
        setBackground(UIStyle.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        top.setOpaque(false);
        top.add(UIStyle.titleLabel("Manage Suppliers"));
        add(top, BorderLayout.NORTH);

        UIStyle.styleTable(table);
        table.setAutoCreateRowSorter(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getColumnModel().getColumn(0).setPreferredWidth(40);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) {
                return;
            }
            int viewRow = table.getSelectedRow();
            if (viewRow >= 0) {
                int modelRow = table.convertRowIndexToModel(viewRow);
                if (modelRow < suppliers.size()) {
                    fillForm(suppliers.get(modelRow));
                }
            }
        });
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(buildFormCard(), BorderLayout.EAST);

        refresh();
    }

    private JPanel buildFormCard() {
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(UIStyle.CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIStyle.GRID),
                BorderFactory.createEmptyBorder(14, 16, 14, 16)));
        card.setPreferredSize(new Dimension(340, 0));

        JLabel heading = new JLabel("Supplier Details");
        heading.setFont(UIStyle.FONT_HEADING);
        heading.setForeground(UIStyle.PRIMARY_DARK);
        GridBagConstraints h = new GridBagConstraints();
        h.gridx = 0;
        h.gridy = 0;
        h.gridwidth = 2;
        h.anchor = GridBagConstraints.WEST;
        h.insets = new Insets(0, 0, 10, 0);
        card.add(heading, h);

        txtAddress.setLineWrap(true);
        txtAddress.setWrapStyleWord(true);
        txtAddress.setBorder(BorderFactory.createEmptyBorder(3, 5, 3, 5));
        for (Component c : new Component[]{txtName, txtContact, txtPhone, txtEmail, txtAddress}) {
            c.setFont(UIStyle.FONT_NORMAL);
        }

        addRow(card, 1, "Name", txtName);
        addRow(card, 2, "Contact Person", txtContact);
        addRow(card, 3, "Phone", txtPhone);
        addRow(card, 4, "Email", txtEmail);
        addRow(card, 5, "Address", new JScrollPane(txtAddress));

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
        b.gridy = 6;
        b.gridwidth = 2;
        b.fill = GridBagConstraints.HORIZONTAL;
        b.insets = new Insets(16, 0, 0, 0);
        card.add(buttons, b);

        GridBagConstraints f = new GridBagConstraints();
        f.gridx = 0;
        f.gridy = 7;
        f.weighty = 1;
        card.add(new JPanel(), f);

        btnAdd.addActionListener(e -> addSupplier());
        btnUpdate.addActionListener(e -> updateSupplier());
        btnDelete.addActionListener(e -> deleteSupplier());
        btnClear.addActionListener(e -> clearForm());
        return card;
    }

    private void addRow(JPanel p, int y, String label, Component field) {
        GridBagConstraints l = new GridBagConstraints();
        l.gridx = 0;
        l.gridy = y;
        l.anchor = GridBagConstraints.NORTHWEST;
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

    // Data

    public void refresh() {
        try {
            suppliers = dao.getAll();
            tableModel.setRowCount(0);
            for (Supplier s : suppliers) {
                tableModel.addRow(new Object[]{
                        s.getSupplierId(), s.getName(), s.getContactPerson(),
                        s.getPhone(), s.getEmail(), s.getAddress()
                });
            }
        } catch (SQLException ex) {
            showDbError(ex);
        }
    }

    private void fillForm(Supplier s) {
        selectedId = s.getSupplierId();
        txtName.setText(s.getName());
        txtContact.setText(nullToEmpty(s.getContactPerson()));
        txtPhone.setText(nullToEmpty(s.getPhone()));
        txtEmail.setText(nullToEmpty(s.getEmail()));
        txtAddress.setText(nullToEmpty(s.getAddress()));
    }

    private void clearForm() {
        selectedId = -1;
        table.clearSelection();
        txtName.setText("");
        txtContact.setText("");
        txtPhone.setText("");
        txtEmail.setText("");
        txtAddress.setText("");
        txtName.requestFocusInWindow();
    }

    private Supplier readForm() {
        String name = txtName.getText().trim();
        String contact = txtContact.getText().trim();
        String phone = txtPhone.getText().trim();
        String email = txtEmail.getText().trim();
        String address = txtAddress.getText().trim();

        if (name.isEmpty()) {
            warn("Please enter the supplier name.");
            return null;
        }
        if (name.length() > 100 || contact.length() > 100 || email.length() > 100) {
            warn("Name, contact person and email can each be at most 100 characters.");
            return null;
        }
        if (!phone.isEmpty() && !phone.matches("[0-9+\\-\\s()]{7,20}")) {
            warn("Phone must be 7-20 characters and contain only digits, spaces, +, - or brackets.");
            return null;
        }
        if (!email.isEmpty() && !email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            warn("Please enter a valid email address, for example name@company.co.za");
            return null;
        }

        Supplier s = new Supplier();
        s.setName(name);
        s.setContactPerson(contact);
        s.setPhone(phone);
        s.setEmail(email);
        s.setAddress(address);
        return s;
    }

    // CRUD actions

    private void addSupplier() {
        Supplier s = readForm();
        if (s == null) {
            return;
        }
        try {
            dao.add(s);
            info("Supplier added.");
            refresh();
            clearForm();
        } catch (SQLException ex) {
            showDbError(ex);
        }
    }

    private void updateSupplier() {
        if (selectedId < 0) {
            warn("Select a supplier in the table first.");
            return;
        }
        Supplier s = readForm();
        if (s == null) {
            return;
        }
        s.setSupplierId(selectedId);
        try {
            dao.update(s);
            info("Supplier updated.");
            refresh();
            clearForm();
        } catch (SQLException ex) {
            showDbError(ex);
        }
    }

    private void deleteSupplier() {
        if (selectedId < 0) {
            warn("Select a supplier in the table first.");
            return;
        }
        int choice = JOptionPane.showConfirmDialog(this,
                "Delete supplier \"" + txtName.getText() + "\"?",
                "Confirm delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (choice != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            dao.delete(selectedId);
            info("Supplier deleted.");
            refresh();
            clearForm();
        } catch (SQLException ex) {
            if (ex.getErrorCode() == 1451) {
                warn("This supplier still has medicines linked to it.\n"
                        + "Change or delete those medicines first.");
            } else {
                showDbError(ex);
            }
        }
    }

    // Helpers

    private static String nullToEmpty(String s) {
        return s == null ? "" : s;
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
}
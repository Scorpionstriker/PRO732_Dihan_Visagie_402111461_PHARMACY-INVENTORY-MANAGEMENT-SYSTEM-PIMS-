package UILayer.admin;
/**
 *
 * @author Dihan Visagie
 */
import DAOLayer.UserDAO;
import ModelLayer.User;
import UtilLayer.Session;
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
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

/* Admin tab: create, edit and delete user accounts (mainly Cashiers). */
public class UserPanel extends JPanel {

    private static final String[] COLUMNS = {"ID", "Username", "Full Name", "Role"};

    private final UserDAO dao = new UserDAO();
    private List<User> users = new ArrayList<>();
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

    private final JTextField txtUsername = new JTextField();
    private final JTextField txtFullName = new JTextField();
    private final JPasswordField txtPassword = new JPasswordField();
    private final JComboBox<String> cboRole = new JComboBox<>(new String[]{"Cashier", "Admin"});
    private final JLabel lblHint = new JLabel(" ");

    public UserPanel() {
        setLayout(new BorderLayout(12, 12));
        setBackground(UIStyle.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        top.setOpaque(false);
        top.add(UIStyle.titleLabel("Manage Users"));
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
                if (modelRow < users.size()) {
                    fillForm(users.get(modelRow));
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

        JLabel heading = new JLabel("User Details");
        heading.setFont(UIStyle.FONT_HEADING);
        heading.setForeground(UIStyle.PRIMARY_DARK);
        GridBagConstraints h = new GridBagConstraints();
        h.gridx = 0;
        h.gridy = 0;
        h.gridwidth = 2;
        h.anchor = GridBagConstraints.WEST;
        h.insets = new Insets(0, 0, 10, 0);
        card.add(heading, h);

        for (Component c : new Component[]{txtUsername, txtFullName, txtPassword, cboRole}) {
            c.setFont(UIStyle.FONT_NORMAL);
        }

        addRow(card, 1, "Username", txtUsername);
        addRow(card, 2, "Full Name", txtFullName);
        addRow(card, 3, "Password", txtPassword);
        addRow(card, 4, "Role", cboRole);

        lblHint.setFont(UIStyle.FONT_NORMAL.deriveFont(12f));
        lblHint.setForeground(UIStyle.SECONDARY);
        lblHint.setText("<html>New user: password required (min 4 characters).<br>"
                + "Editing: leave password blank to keep it.</html>");
        GridBagConstraints hint = new GridBagConstraints();
        hint.gridx = 0;
        hint.gridy = 5;
        hint.gridwidth = 2;
        hint.anchor = GridBagConstraints.WEST;
        hint.insets = new Insets(6, 0, 0, 0);
        card.add(lblHint, hint);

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

        btnAdd.addActionListener(e -> addUser());
        btnUpdate.addActionListener(e -> updateUser());
        btnDelete.addActionListener(e -> deleteUser());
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

    // Data

    public void refresh() {
        try {
            users = dao.getAll();
            tableModel.setRowCount(0);
            for (User u : users) {
                tableModel.addRow(new Object[]{
                        u.getUserId(), u.getUsername(), u.getFullName(), u.getRole()
                });
            }
        } catch (SQLException ex) {
            showDbError(ex);
        }
    }

    private void fillForm(User u) {
        selectedId = u.getUserId();
        txtUsername.setText(u.getUsername());
        txtFullName.setText(u.getFullName());
        txtPassword.setText("");
        cboRole.setSelectedItem(u.getRole());
    }

    private void clearForm() {
        selectedId = -1;
        table.clearSelection();
        txtUsername.setText("");
        txtFullName.setText("");
        txtPassword.setText("");
        cboRole.setSelectedIndex(0);
        txtUsername.requestFocusInWindow();
    }

    /* Validates the text fields. Returns a User (no password), or null if invalid. */
    private User readForm() {
        String username = txtUsername.getText().trim();
        String fullName = txtFullName.getText().trim();

        if (username.isEmpty() || fullName.isEmpty()) {
            warn("Please enter both a username and a full name.");
            return null;
        }
        if (!username.matches("[A-Za-z0-9_.]{3,50}")) {
            warn("Username must be 3-50 characters: letters, numbers, underscore or dot only.");
            return null;
        }
        if (fullName.length() > 100) {
            warn("Full name can be at most 100 characters.");
            return null;
        }

        User u = new User();
        u.setUsername(username);
        u.setFullName(fullName);
        u.setRole((String) cboRole.getSelectedItem());
        return u;
    }

    // CRUD actions

    private void addUser() {
        User u = readForm();
        if (u == null) {
            return;
        }
        String password = new String(txtPassword.getPassword());
        if (password.length() < 4) {
            warn("Password must be at least 4 characters.");
            return;
        }
        try {
            dao.add(u, password);
            info("User created.");
            refresh();
            clearForm();
        } catch (SQLException ex) {
            handleSaveError(ex);
        }
    }

    private void updateUser() {
        if (selectedId < 0) {
            warn("Select a user in the table first.");
            return;
        }
        User u = readForm();
        if (u == null) {
            return;
        }
        String password = new String(txtPassword.getPassword());
        if (!password.isEmpty() && password.length() < 4) {
            warn("Password must be at least 4 characters (or leave it blank to keep the current one).");
            return;
        }
        if (isCurrentUser(selectedId) && !"Admin".equals(u.getRole())) {
            warn("You cannot remove your own Admin role.");
            return;
        }
        u.setUserId(selectedId);
        try {
            dao.update(u, password);
            info("User updated.");
            refresh();
            clearForm();
        } catch (SQLException ex) {
            handleSaveError(ex);
        }
    }

    private void deleteUser() {
        if (selectedId < 0) {
            warn("Select a user in the table first.");
            return;
        }
        if (isCurrentUser(selectedId)) {
            warn("You cannot delete the account you are logged in with.");
            return;
        }
        int choice = JOptionPane.showConfirmDialog(this,
                "Delete user \"" + txtUsername.getText() + "\"?",
                "Confirm delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (choice != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            dao.delete(selectedId);
            info("User deleted.");
            refresh();
            clearForm();
        } catch (SQLException ex) {
            if (ex.getErrorCode() == 1451) {
                warn("This user has processed sales and cannot be deleted\n"
                        + "(the sales history must be kept).");
            } else {
                showDbError(ex);
            }
        }
    }

    // Helpers

    private boolean isCurrentUser(int userId) {
        return Session.getCurrentUser() != null && Session.getCurrentUser().getUserId() == userId;
    }

    private void handleSaveError(SQLException ex) {
        if (ex.getErrorCode() == 1062) {
            warn("That username is already taken. Please choose another.");
        } else {
            showDbError(ex);
        }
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
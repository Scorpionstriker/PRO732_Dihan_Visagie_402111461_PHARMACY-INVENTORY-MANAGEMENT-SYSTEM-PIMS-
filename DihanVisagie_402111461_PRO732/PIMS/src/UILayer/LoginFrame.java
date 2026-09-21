package UILayer;
/**
 *
 * @author Dihan Visagie
 */
import UILayer.admin.AdminDashboard;
import UILayer.cashier.CashierDashboard;
import DAOLayer.UserDAO;
import ModelLayer.User;
import UtilLayer.Session;
import UtilLayer.UIStyle;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import UtilLayer.BackgroundPanel;
/*
 Login screen. Checks the credentials and redirects to the
 Admin or Cashier dashboard depending on the user's role.
 */
public class LoginFrame extends JFrame {

    private final JTextField txtUsername = new JTextField(20);
    private final JPasswordField txtPassword = new JPasswordField(20);
    private final JCheckBox chkShow = new JCheckBox("Show password");
    private final JLabel lblError = new JLabel(" ", SwingConstants.CENTER);
    private final JButton btnLogin = new JButton("Login");
    private final JButton btnExit = new JButton("Exit");

    private int failedAttempts = 0;

    public LoginFrame() {
        setTitle("HealthFirst Pharmacy - Login");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(460, 560);
        setResizable(false);
        setLocationRelativeTo(null);

        buildUI();
        wireEvents();
    }

    private void buildUI() {
        /*
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UIStyle.BACKGROUND); */

        BackgroundPanel root = new BackgroundPanel("/image/login_bg.jpg", 0.35f, Color.WHITE);
        root.setLayout(new BorderLayout());

        // Header
        JPanel banner = new JPanel(new GridBagLayout());
        banner.setBackground(UIStyle.PRIMARY);
        banner.setPreferredSize(new Dimension(460, 80));
        JLabel name = new JLabel("HealthFirst Pharmacy", SwingConstants.CENTER);
        name.setFont(UIStyle.FONT_TITLE);
        name.setForeground(Color.WHITE);
        JLabel sub = new JLabel("Pharmacy Inventory Management System", SwingConstants.CENTER);
        sub.setFont(UIStyle.FONT_NORMAL);
        sub.setForeground(new Color(204, 251, 241));
        GridBagConstraints b = new GridBagConstraints();
        b.gridx = 0;
        b.gridy = 0;
        banner.add(name, b);
        b.gridy = 1;
        b.insets = new Insets(6, 0, 0, 0);
        banner.add(sub, b);
        root.add(banner, BorderLayout.NORTH);

        // Form

        /*
        JPanel wrap = new JPanel(new GridBagLayout());
        wrap.setBackground(UIStyle.BACKGROUND); */

        JPanel wrap = new JPanel(new GridBagLayout());
        wrap.setOpaque(false);

        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(UIStyle.CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIStyle.GRID),
                BorderFactory.createEmptyBorder(24, 30, 24, 30)));

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.anchor = GridBagConstraints.WEST;
        c.insets = new Insets(4, 0, 4, 0);

        JLabel heading = new JLabel("Sign in to continue");
        heading.setFont(UIStyle.FONT_HEADING);
        heading.setForeground(UIStyle.TEXT);
        c.gridy = 0;
        c.insets = new Insets(0, 0, 14, 0);
        card.add(heading, c);

        c.insets = new Insets(4, 0, 4, 0);
        c.gridy = 1;
        card.add(UIStyle.formLabel("Username"), c);
        styleField(txtUsername);
        c.gridy = 2;
        card.add(txtUsername, c);

        c.gridy = 3;
        c.insets = new Insets(12, 0, 4, 0);
        card.add(UIStyle.formLabel("Password"), c);
        styleField(txtPassword);
        c.gridy = 4;
        c.insets = new Insets(4, 0, 4, 0);
        card.add(txtPassword, c);

        chkShow.setFont(UIStyle.FONT_NORMAL);
        chkShow.setOpaque(false);
        c.gridy = 5;
        card.add(chkShow, c);

        lblError.setFont(UIStyle.FONT_BOLD);
        lblError.setForeground(UIStyle.DANGER);
        c.gridy = 6;
        c.insets = new Insets(10, 0, 6, 0);
        card.add(lblError, c);

        UIStyle.stylePrimaryButton(btnLogin);
        c.gridy = 7;
        c.insets = new Insets(4, 0, 4, 0);
        card.add(btnLogin, c);

        UIStyle.styleSecondaryButton(btnExit);
        c.gridy = 8;
        card.add(btnExit, c);

        wrap.add(card);
        root.add(wrap, BorderLayout.CENTER);

        setContentPane(root);
        getRootPane().setDefaultButton(btnLogin);
    }

    private void styleField(JTextField f) {
        f.setFont(UIStyle.FONT_NORMAL);
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIStyle.GRID),
                BorderFactory.createEmptyBorder(6, 8, 6, 8)));
    }

    private void wireEvents() {
        btnLogin.addActionListener(e -> doLogin());
        btnExit.addActionListener(e -> System.exit(0));
        chkShow.addActionListener(e ->
                txtPassword.setEchoChar(chkShow.isSelected() ? (char) 0 : '•'));
    }

    private void doLogin() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            showError("Please enter both username and password.");
            return;
        }

        try {
            User user = new UserDAO().authenticate(username, password);
            if (user == null) {
                failedAttempts++;
                showError("Invalid username or password (attempt " + failedAttempts + ").");
                txtPassword.setText("");
                txtPassword.requestFocusInWindow();
                return;
            }

            Session.login(user);
            dispose();

            // Role-based redirection
            if (user.isAdmin()) {
                new AdminDashboard().setVisible(true);
            } else {
                new CashierDashboard().setVisible(true);
            }

        } catch (SQLException ex) {
            showError("Database error: " + ex.getMessage());
        }
    }

    private void showError(String message) {
        lblError.setText("<html><div style='text-align:center;width:280px'>"
                + message + "</div></html>");
    }
}

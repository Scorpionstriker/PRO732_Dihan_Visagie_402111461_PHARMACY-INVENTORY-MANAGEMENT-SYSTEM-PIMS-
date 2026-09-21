package UILayer.admin;
/**
 *
 * @author Dihan Visagie
 */
import UILayer.LoginFrame;
import UtilLayer.Session;
import UtilLayer.UIStyle;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Component;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;

/* Main window for administrators: one tab per management area. */
public class AdminDashboard extends JFrame {

    private final MedicinePanel medicinePanel = new MedicinePanel();
    private final SupplierPanel supplierPanel = new SupplierPanel();
    private final UserPanel userPanel = new UserPanel();
    private final ReportPanel reportPanel = new ReportPanel();

    public AdminDashboard() {
        setTitle("HealthFirst Pharmacy - Admin Dashboard");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1200, 740);
        setMinimumSize(new Dimension(1000, 620));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UIStyle.BACKGROUND);

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UIStyle.PRIMARY);
        header.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));

        JLabel title = new JLabel("HealthFirst Pharmacy  |  Admin Dashboard");
        title.setFont(UIStyle.FONT_HEADING.deriveFont(20f));
        title.setForeground(Color.WHITE);
        header.add(title, BorderLayout.WEST);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        right.setOpaque(false);
        String who = Session.getCurrentUser() != null
                ? Session.getCurrentUser().getFullName() : "Administrator";
        JLabel welcome = new JLabel("Logged in as: " + who);
        welcome.setFont(UIStyle.FONT_NORMAL);
        welcome.setForeground(Color.WHITE);
        JButton btnLogout = new JButton("Logout");
        UIStyle.styleDangerButton(btnLogout);
        btnLogout.addActionListener(e -> logout());
        right.add(welcome);
        right.add(btnLogout);
        header.add(right, BorderLayout.EAST);

        root.add(header, BorderLayout.NORTH);

        // Tabs
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(UIStyle.FONT_BOLD);
        tabs.addTab("Manage Medicines", medicinePanel);
        tabs.addTab("Manage Suppliers", supplierPanel);
        tabs.addTab("Manage Users", userPanel);
        tabs.addTab("Reports", reportPanel);

        // Reload data when a tab is opened, so changes on other tabs show up
        tabs.addChangeListener(e -> {
            Component selected = tabs.getSelectedComponent();
            if (selected == medicinePanel) {
                medicinePanel.refresh();
            } else if (selected == supplierPanel) {
                supplierPanel.refresh();
            } else if (selected == userPanel) {
                userPanel.refresh();
            } else if (selected == reportPanel) {
                reportPanel.refresh();
            }
        });

        root.add(tabs, BorderLayout.CENTER);
        setContentPane(root);
    }

    private void logout() {
        Session.logout();
        dispose();
        new LoginFrame().setVisible(true);
    }
}

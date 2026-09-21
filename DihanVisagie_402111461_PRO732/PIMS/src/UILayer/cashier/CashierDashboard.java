package UILayer.cashier;
/**
 *
 * @author Dihan Visagie
 */
import UILayer.LoginFrame;
import UtilLayer.Session;
import UtilLayer.UIStyle;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;

/* Main window for cashiers: Point of Sale and Stock Check only. */
public class CashierDashboard extends JFrame {

    private final PosPanel posPanel = new PosPanel();
    private final StockCheckPanel stockPanel = new StockCheckPanel();

    public CashierDashboard() {
        setTitle("HealthFirst Pharmacy - Cashier");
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

        JLabel title = new JLabel("HealthFirst Pharmacy  |  Cashier");
        title.setFont(UIStyle.FONT_HEADING.deriveFont(20f));
        title.setForeground(Color.WHITE);
        header.add(title, BorderLayout.WEST);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        right.setOpaque(false);
        String who = Session.getCurrentUser() != null
                ? Session.getCurrentUser().getFullName() : "Cashier";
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
        tabs.addTab("Point of Sale", posPanel);
        tabs.addTab("Stock Check", stockPanel);
        tabs.addChangeListener(e -> {
            Component selected = tabs.getSelectedComponent();
            if (selected == posPanel) {
                posPanel.refresh();
            } else if (selected == stockPanel) {
                stockPanel.refresh();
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
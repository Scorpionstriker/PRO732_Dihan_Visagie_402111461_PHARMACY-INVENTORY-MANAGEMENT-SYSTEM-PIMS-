package PimsMainLayer;
/**
 *
 * @author Dihan Visagie
 */
import UILayer.LoginFrame;
import DBLayer.DBConnection;
import java.sql.Connection;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/*
 Entry point for the Pharmacy Inventory Management System (PIMS).
 Sets the look and feel, checks the database connection,
 then opens the login screen.
 */
public class Main {

    public static void main(String[] args) {

        // Use the system's native look and feel (falls back to default if it fails)
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception e) {
            System.err.println("Could not set look and feel: " + e.getMessage());
        }

        // Run all Swing code on the Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {

            // Check the database is reachable before showing the login screen
            try (Connection conn = DBConnection.getConnection()) {
            } catch (Exception e) {
                JOptionPane.showMessageDialog(
                        null,
                        "Could not connect to the database.\n"
                                + "Make sure MySQL is running and database.sql has been imported.\n\n"
                                + "Details: " + e.getMessage(),
                        "Database Connection Error",
                        JOptionPane.ERROR_MESSAGE);
                System.exit(1);
            }

            // Open the login screen
            new LoginFrame().setVisible(true);
        });
    }
}
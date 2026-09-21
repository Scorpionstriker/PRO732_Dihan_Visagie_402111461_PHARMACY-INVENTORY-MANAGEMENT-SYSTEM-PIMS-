package DBLayer;
/**
 *
 * @author Dihan Visagie
 */
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/* Provides a connection to the PIMS MySQL database.
   Change the three constants below to match your MySQL setup.
 */
public class DBConnection {

    private static final String URL =
            "jdbc:mysql://localhost:3306/healthfirst_pims"
                    + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASSWORD = "**********";

    // Prevent instantiation, all access is through the static method
    private DBConnection() {
    }

    /*
     Opens a new connection. Callers should close it, ideally with
     try-with-resources.
     */
    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException(
                    "MySQL JDBC driver not found. Add the Connector/J jar to Libraries.", e);
        }
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
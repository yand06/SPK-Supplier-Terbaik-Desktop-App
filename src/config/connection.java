package config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 *
 * @author YAND_LAAWE
 */
public class connection {

    private Connection connection;

    public Connection connect() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
            Class.forName("com.mysql.cj.jdbc.Driver");
            String url = "jdbc:mysql://localhost:3306/spk_saw_supplier_terbaik";
            connection = DriverManager.getConnection(url, "root", "");
        } catch (ClassNotFoundException | SQLException e) {
            System.out.println("Disconnected: " + e.getMessage());
        }
        return connection;
    }

}

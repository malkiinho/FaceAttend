package pl.projekt.database;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DataBaseConnection {

    private static final Properties props = new Properties();

    // Ladowanie konfiguracji z pliku config.properties przy starcie klasy
    static {
        try (InputStream input = DataBaseConnection.class
                .getClassLoader()
                .getResourceAsStream("config.properties")) {

            if (input == null) {
                throw new RuntimeException(
                    "[DB] Nie znaleziono pliku config.properties w resources!");
            }
            props.load(input);

        } catch (IOException e) {
            throw new RuntimeException(
                "[DB] Blad odczytu config.properties: " + e.getMessage(), e);
        }
    }

    public static Connection connect() {
        Connection conn = null;
        String url      = props.getProperty("db.url");
        String username = props.getProperty("db.username");
        String password = props.getProperty("db.password");

        try {
            conn = DriverManager.getConnection(url, username, password);
        } catch (SQLException e) {
            System.out.println("Connection failed!");
            e.printStackTrace();
        }

        return conn;
    }
}

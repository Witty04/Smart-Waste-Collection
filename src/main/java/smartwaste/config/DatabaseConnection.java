package smartwaste.config;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public final class DatabaseConnection {
    private DatabaseConnection() {}

    public static Connection open() throws SQLException {
        Properties settings = new Properties();
        try (InputStream input = DatabaseConnection.class.getResourceAsStream("/db.properties")) {
            if (input == null) {
                throw new SQLException("Salin db.properties.example ke db.properties dahulu.");
            }
            settings.load(input);
        } catch (IOException error) {
            throw new SQLException("Gagal membaca db.properties.", error);
        }
        return DriverManager.getConnection(settings.getProperty("db.url"),
                settings.getProperty("db.username"), settings.getProperty("db.password"));
    }
}

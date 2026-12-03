package cl.duoc.verdeurbano.database;

import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class MyConnection {
    private static final String RUTA = "config/bd.properties";
    private static String url, user, password;

    static {
        Properties p = new Properties();
        try (FileInputStream in = new FileInputStream(RUTA)) {
            p.load(in);
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo leer " + RUTA, e);
        }
        url = p.getProperty("url");
        user = p.getProperty("user");
        password = p.getProperty("password", "");
    }

    private MyConnection() {}

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }
}

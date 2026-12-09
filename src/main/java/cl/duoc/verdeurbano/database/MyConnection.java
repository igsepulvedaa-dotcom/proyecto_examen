package cl.duoc.verdeurbano.database;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/** Credenciales externas: nunca escribir contraseñas en el código fuente. */
public final class MyConnection {
    private static final Properties CONFIG = new Properties();

    static {
        try (InputStream in = abrirConfiguracion()) {
            CONFIG.load(in);
        } catch (IOException e) {
            throw new IllegalStateException(
                    "No se puede leer la conexión. Copia config/bd.properties.example "
                    + "como config/bd.properties y revisa sql/README_INSTALACION.md", e);
        }
        if (CONFIG.getProperty("url") == null || CONFIG.getProperty("user") == null) {
            throw new IllegalStateException("En bd.properties deben existir las propiedades url y user.");
        }
    }

    private MyConnection() { }

    private static InputStream abrirConfiguracion() throws IOException {
        // Funciona aunque IntelliJ se abra en la carpeta externa o en VerdeUrbano.
        Path[] candidatos = {
                Path.of("config", "bd.properties"),
                Path.of("VerdeUrbano", "config", "bd.properties"),
                Path.of("config", "bd.properties.example"),
                Path.of("VerdeUrbano", "config", "bd.properties.example")
        };
        for (Path p : candidatos) {
            if (Files.exists(p)) {
                if (p.getFileName().toString().endsWith(".example")) {
                    System.err.println("AVISO: usando " + p + " (no existe bd.properties). "
                            + "Copialo como bd.properties si cambias usuario/clave.");
                }
                return Files.newInputStream(p);
            }
        }
        // Alternativa para ejecutar desde el classpath si se eligió copiar a resources/config.
        InputStream recurso = MyConnection.class.getResourceAsStream("/config/bd.properties");
        if (recurso != null) return recurso;
        throw new FileNotFoundException("No existe config/bd.properties. Carpeta actual: "
                + System.getProperty("user.dir"));
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(CONFIG.getProperty("url"),
                CONFIG.getProperty("user"), CONFIG.getProperty("password", ""));
    }
}

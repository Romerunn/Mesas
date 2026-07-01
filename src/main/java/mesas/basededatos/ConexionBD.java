package mesas.basededatos;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Singleton que gestiona la conexión con la base de datos SQLite.
 */
public class ConexionBD {

    private static ConexionBD instancia;
    private Connection conexion;
    private final String URL = "jdbc:sqlite:gestormesas.db";

    private ConexionBD() {
        conectar();
        inicializarEsquema();
    }

    /**
     * @return La única instancia de ConexionBD
     */
    public static ConexionBD getInstancia() {
        if (instancia == null) {
            instancia = new ConexionBD();
        }
        return instancia;
    }

    private void conectar() {
        try {
            conexion = DriverManager.getConnection(URL);
            // Habilitar soporte para llaves foráneas en SQLite
            try (Statement stmt = conexion.createStatement()) {
                stmt.execute("PRAGMA foreign_keys = ON;");
            }
        } catch (SQLException e) {
            System.err.println("Error al conectar con la base de datos: " + e.getMessage());
        }
    }

    /**
     * @return El objeto Connection activo
     */
    public Connection getConexion() {
        try {
            if (conexion == null || conexion.isClosed()) {
                conectar();
            }
        } catch (SQLException e) {
            System.err.println("Error al verificar la conexión: " + e.getMessage());
        }
        return conexion;
    }

    private void inicializarEsquema() {
        try (InputStream is = getClass().getResourceAsStream("/esquema_inicial.sql")) {
            if (is == null) {
                System.err.println("No se encontró esquema_inicial.sql en los resources.");
                return;
            }
            BufferedReader reader = new BufferedReader(new InputStreamReader(is));
            StringBuilder script = new StringBuilder();
            String linea;
            while ((linea = reader.readLine()) != null) {
                // Ignorar comentarios
                if (!linea.trim().startsWith("--")) {
                    script.append(linea).append("\n");
                }
            }
            
            String[] comandos = script.toString().split(";");
            try (Statement stmt = conexion.createStatement()) {
                for (String comando : comandos) {
                    if (!comando.trim().isEmpty()) {
                        stmt.execute(comando.trim());
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Error al inicializar el esquema: " + e.getMessage());
        }
    }
}

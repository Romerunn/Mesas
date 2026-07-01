package mesas.basededatos;

import java.io.File;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ConfigDAO {

    public String obtenerConfiguracion(String clave) {
        String sql = "SELECT valor FROM configuracion WHERE clave = ?";
        try (Connection conn = ConexionBD.getInstancia().getConexion();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
             
            pstmt.setString(1, clave);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getString("valor");
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener configuracion: " + e.getMessage());
        }
        return null;
    }

    public void actualizarConfiguracion(String clave, String valor) {
        String sql = "INSERT INTO configuracion (clave, valor) VALUES (?, ?) ON CONFLICT(clave) DO UPDATE SET valor = excluded.valor";
        try (Connection conn = ConexionBD.getInstancia().getConexion();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
             
            pstmt.setString(1, clave);
            pstmt.setString(2, valor);
            pstmt.executeUpdate();
            
        } catch (SQLException e) {
            System.err.println("Error al actualizar configuracion: " + e.getMessage());
        }
    }

    public String obtenerRutaImagenes() {
        String ruta = obtenerConfiguracion("ruta_imagenes");
        if (ruta == null || ruta.trim().isEmpty()) {
            return System.getProperty("user.home") + File.separator + ".gestormesas" + File.separator + "imagenes_productos" + File.separator;
        }
        if (!ruta.endsWith("/") && !ruta.endsWith("\\")) {
            ruta += File.separator;
        }
        return ruta;
    }
}

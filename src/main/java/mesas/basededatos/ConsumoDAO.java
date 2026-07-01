package mesas.basededatos;

import mesas.entidades.Consumo;
import mesas.entidades.Producto;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ConsumoDAO {

    public void insertar(Consumo consumo) {
        String sql = "INSERT INTO consumos_sesion (id_sesion, id_producto, cantidad, subtotal) VALUES (?, ?, ?, ?)";
        try (Connection conn = ConexionBD.getInstancia().getConexion();
             PreparedStatement pstmt = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {

            pstmt.setInt(1, consumo.getIdSesion());
            pstmt.setInt(2, consumo.getProducto().getIdProducto());
            pstmt.setInt(3, consumo.getCantidad());
            pstmt.setDouble(4, consumo.getSubtotal());
            pstmt.executeUpdate();
            
            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    consumo.setIdConsumo(generatedKeys.getInt(1));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al insertar consumo: " + e.getMessage());
        }
    }

    public List<Consumo> obtenerConsumosPorSesion(int idSesion) {
        List<Consumo> consumos = new ArrayList<>();
        String sql = "SELECT c.*, p.nombre, p.precio, p.ruta_imagen FROM consumos_sesion c " +
                     "JOIN productos p ON c.id_producto = p.id_producto " +
                     "WHERE c.id_sesion = ?";
                     
        try (Connection conn = ConexionBD.getInstancia().getConexion();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, idSesion);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                Producto p = new Producto(
                        rs.getInt("id_producto"),
                        rs.getString("nombre"),
                        rs.getDouble("precio"),
                        rs.getString("ruta_imagen")
                );
                
                Consumo c = new Consumo(
                        rs.getInt("id_consumo"),
                        rs.getInt("id_sesion"),
                        p,
                        rs.getInt("cantidad"),
                        rs.getDouble("subtotal")
                );
                consumos.add(c);
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener consumos de sesión: " + e.getMessage());
        }
        return consumos;
    }
}

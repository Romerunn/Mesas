package mesas.basededatos;

import mesas.entidades.Mesa;
import mesas.entidades.MesaLibre;
import mesas.entidades.MesaPingPong;
import mesas.entidades.MesaPool;
import mesas.entidades.MesaTresBandas;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MesaDAOImpl implements MesaDAO {

    @Override
    public List<Mesa> obtenerTodas() {
        List<Mesa> mesas = new ArrayList<>();
        String sql = "SELECT * FROM mesas";

        try (Connection conn = ConexionBD.getInstancia().getConexion();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                mesas.add(instanciarMesa(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener mesas: " + e.getMessage());
        }
        return mesas;
    }

    @Override
    public void insertar(Mesa mesa) {
        String sql = "INSERT INTO mesas (nombre, tipo, tarifa_base, tarifa_noche, posicion_x, posicion_y) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = ConexionBD.getInstancia().getConexion();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, mesa.getNombre());
            pstmt.setString(2, mesa.getTipo());
            pstmt.setDouble(3, mesa.getTarifaBase());
            pstmt.setDouble(4, mesa.getTarifaNoche());
            pstmt.setDouble(5, mesa.getPosicionX());
            pstmt.setDouble(6, mesa.getPosicionY());
            pstmt.executeUpdate();

        } catch (SQLException e) {
            System.err.println("Error al insertar mesa: " + e.getMessage());
        }
    }

    public void editar(Mesa mesa, int idMesa) {
        String sql = "UPDATE mesas SET nombre = ?, tipo = ?, tarifa_base = ?, tarifa_noche = ?, posicion_x = ?, posicion_y = ? WHERE id_mesa = ?"; // Consulta SQL de edición parametrizada por identificador.
        try (Connection conn = ConexionBD.getInstancia().getConexion(); 
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, mesa.getNombre()); 
            pstmt.setString(2, mesa.getTipo()); 
            pstmt.setDouble(3, mesa.getTarifaBase());
            pstmt.setDouble(4, mesa.getTarifaNoche());
            pstmt.setDouble(5, mesa.getPosicionX());
            pstmt.setDouble(6, mesa.getPosicionY());
            pstmt.setInt(7, idMesa);
            pstmt.executeUpdate(); 

        } catch (SQLException e) { 
            System.err.println("Error al editar mesa: " + e.getMessage()); 
        } 
    }
    
    @Override
    public void actualizarPosicion(int idMesa, double x, double y) {
        String sql = "UPDATE mesas SET posicion_x = ?, posicion_y = ? WHERE id_mesa = ?";
        try (Connection conn = ConexionBD.getInstancia().getConexion();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setDouble(1, x);
            pstmt.setDouble(2, y);
            pstmt.setInt(3, idMesa);
            pstmt.executeUpdate();

        } catch (SQLException e) {
            System.err.println("Error al actualizar posicion de mesa: " + e.getMessage());
        }
    }

    @Override
    public void eliminar(int idMesa) {
        String sql = "DELETE FROM mesas WHERE id_mesa = ?";
        try (Connection conn = ConexionBD.getInstancia().getConexion();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, idMesa);
            pstmt.executeUpdate();

        } catch (SQLException e) {
            System.err.println("Error al eliminar mesa: " + e.getMessage());
        }
    }

    private Mesa instanciarMesa(ResultSet rs) throws SQLException {
        int id = rs.getInt("id_mesa");
        String nombre = rs.getString("nombre");
        String tipo = rs.getString("tipo");
        double tarifaBase = rs.getDouble("tarifa_base");
        double tarifaNoche = rs.getDouble("tarifa_noche");
        double x = rs.getDouble("posicion_x");
        double y = rs.getDouble("posicion_y");

        switch (tipo) {
            case "Pool":
                return new MesaPool(id, nombre, tarifaBase, tarifaNoche, x, y);
            case "Tres Bandas":
                return new MesaTresBandas(id, nombre, tarifaBase, tarifaNoche, x, y);
            case "Ping Pong":
                return new MesaPingPong(id, nombre, tarifaBase, tarifaNoche, x, y);
            case "Libre":
            default:
                return new MesaLibre(id, nombre, tarifaBase, tarifaNoche, x, y);
        }
    }
}

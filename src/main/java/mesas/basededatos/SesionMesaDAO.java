package mesas.basededatos;

import mesas.entidades.SesionMesa;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SesionMesaDAO {

    public void insertar(SesionMesa sesion) {
        String sql = "INSERT INTO sesiones (id_mesa, hora_inicio, hora_ultimo_cambio, estado) VALUES (?, ?, ?, ?)";
        try (Connection conn = ConexionBD.getInstancia().getConexion();
             PreparedStatement pstmt = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {

            pstmt.setInt(1, sesion.getIdMesa());
            pstmt.setString(2, sesion.getHoraInicio());
            pstmt.setString(3, sesion.getHoraUltimoCambio());
            pstmt.setString(4, sesion.getEstado());
            pstmt.executeUpdate();
            
            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    sesion.setIdSesion(generatedKeys.getInt(1));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al insertar sesion: " + e.getMessage());
        }
    }

    public void actualizarEstadoSesion(SesionMesa sesion) {
        String sql = "UPDATE sesiones SET hora_ultimo_cambio = ?, segundos_jugados = ?, estado = ?, hora_fin = ?, total_tiempo_cobrado = ?, gran_total = ? WHERE id_sesion = ?";
        try (Connection conn = ConexionBD.getInstancia().getConexion();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, sesion.getHoraUltimoCambio());
            pstmt.setInt(2, sesion.getSegundosJugados());
            pstmt.setString(3, sesion.getEstado());
            pstmt.setString(4, sesion.getHoraFin());
            pstmt.setDouble(5, sesion.getTotalTiempoCobrado());
            pstmt.setDouble(6, sesion.getGranTotal());
            pstmt.setInt(7, sesion.getIdSesion());
            pstmt.executeUpdate();

        } catch (SQLException e) {
            System.err.println("Error al actualizar sesion: " + e.getMessage());
        }
    }

    public SesionMesa obtenerSesionActivaOPausada(int idMesa) {
        String sql = "SELECT * FROM sesiones WHERE id_mesa = ? AND estado IN ('ACTIVA', 'PAUSADA')";
        try (Connection conn = ConexionBD.getInstancia().getConexion();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, idMesa);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                SesionMesa s = new SesionMesa();
                s.setIdSesion(rs.getInt("id_sesion"));
                s.setIdMesa(rs.getInt("id_mesa"));
                s.setHoraInicio(rs.getString("hora_inicio"));
                s.setHoraFin(rs.getString("hora_fin"));
                s.setHoraUltimoCambio(rs.getString("hora_ultimo_cambio"));
                s.setSegundosJugados(rs.getInt("segundos_jugados"));
                s.setEstado(rs.getString("estado"));
                s.setTotalTiempoCobrado(rs.getDouble("total_tiempo_cobrado"));
                s.setGranTotal(rs.getDouble("gran_total"));
                return s;
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener sesion activa: " + e.getMessage());
        }
        return null;
    }
    
    public List<SesionMesa> obtenerTodas() {
        List<SesionMesa> sesiones = new ArrayList<>();
        String sql = "SELECT * FROM sesiones ORDER BY id_sesion DESC";
        try (Connection conn = ConexionBD.getInstancia().getConexion();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                SesionMesa s = new SesionMesa();
                s.setIdSesion(rs.getInt("id_sesion"));
                s.setIdMesa(rs.getInt("id_mesa"));
                s.setHoraInicio(rs.getString("hora_inicio"));
                s.setHoraFin(rs.getString("hora_fin"));
                s.setHoraUltimoCambio(rs.getString("hora_ultimo_cambio"));
                s.setSegundosJugados(rs.getInt("segundos_jugados"));
                s.setEstado(rs.getString("estado"));
                s.setTotalTiempoCobrado(rs.getDouble("total_tiempo_cobrado"));
                s.setGranTotal(rs.getDouble("gran_total"));
                sesiones.add(s);
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener todas las sesiones: " + e.getMessage());
        }
        return sesiones;
    }
}

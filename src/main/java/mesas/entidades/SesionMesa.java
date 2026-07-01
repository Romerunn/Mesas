package mesas.entidades;

import java.util.ArrayList;
import java.util.List;

/**
 * Representa el uso (sesión) de una mesa en un lapso de tiempo.
 */
public class SesionMesa {
    private int idSesion;
    private int idMesa;
    private String horaInicio;
    private String horaFin;
    private String horaUltimoCambio;
    private int segundosJugados;
    private String estado; // 'ACTIVA', 'PAUSADA', 'FINALIZADA'
    private double totalTiempoCobrado;
    private double granTotal;
    
    private List<Consumo> consumos;

    public SesionMesa() {
        this.consumos = new ArrayList<>();
    }

    public int getIdSesion() {
        return idSesion;
    }

    public void setIdSesion(int idSesion) {
        this.idSesion = idSesion;
    }

    public int getIdMesa() {
        return idMesa;
    }

    public void setIdMesa(int idMesa) {
        this.idMesa = idMesa;
    }

    public String getHoraInicio() {
        return horaInicio;
    }

    public void setHoraInicio(String horaInicio) {
        this.horaInicio = horaInicio;
    }

    public String getHoraFin() {
        return horaFin;
    }

    public void setHoraFin(String horaFin) {
        this.horaFin = horaFin;
    }

    public String getHoraUltimoCambio() {
        return horaUltimoCambio;
    }

    public void setHoraUltimoCambio(String horaUltimoCambio) {
        this.horaUltimoCambio = horaUltimoCambio;
    }

    public int getSegundosJugados() {
        return segundosJugados;
    }

    public void setSegundosJugados(int segundosJugados) {
        this.segundosJugados = segundosJugados;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public double getTotalTiempoCobrado() {
        return totalTiempoCobrado;
    }

    public void setTotalTiempoCobrado(double totalTiempoCobrado) {
        this.totalTiempoCobrado = totalTiempoCobrado;
    }

    public double getGranTotal() {
        return granTotal;
    }

    public void setGranTotal(double granTotal) {
        this.granTotal = granTotal;
    }

    public List<Consumo> getConsumos() {
        return consumos;
    }

    public void setConsumos(List<Consumo> consumos) {
        this.consumos = consumos;
    }
}

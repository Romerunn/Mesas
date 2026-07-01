package mesas.ui;

import javafx.application.Platform;
import javafx.scene.control.Label;
import mesas.entidades.Mesa;
import mesas.entidades.SesionMesa;
import mesas.servicios.ServicioMesa;
import mesas.utilidades.MetodosAyuda;

import java.util.Timer;
import java.util.TimerTask;

public class CronometroVisualUI {

    private Timer timer;
    private final Label lblTiempo;
    private final Label lblCosto;
    private final Label lblGranTotal;
    private SesionMesa sesion;
    private Mesa mesa;
    private boolean corriendo = false;

    public CronometroVisualUI(Label lblTiempo, Label lblCosto, Label lblGranTotal) {
        this.lblTiempo = lblTiempo;
        this.lblCosto = lblCosto;
        this.lblGranTotal = lblGranTotal;
    }

    public void setDatos(SesionMesa sesion, Mesa mesa) {
        this.sesion = sesion;
        this.mesa = mesa;
        actualizarUI();
    }

    public void iniciar() {
        if (corriendo) return;
        corriendo = true;
        timer = new Timer(true);
        timer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                Platform.runLater(() -> actualizarUI());
            }
        }, 0, 1000);
    }

    public void detener() {
        if (timer != null) {
            timer.cancel();
            timer = null;
        }
        corriendo = false;
        if (sesion != null) {
            actualizarUI();
        }
    }

    private void actualizarUI() {
        if (sesion == null) return;
        
        long segundosNetos = sesion.getSegundosJugados();
        if ("ACTIVA".equals(sesion.getEstado())) {
            int transcurridos = MetodosAyuda.calcularDiferenciaSegundos(sesion.getHoraUltimoCambio(), MetodosAyuda.obtenerHoraActualISO());
            segundosNetos += transcurridos;
        }

        long h = segundosNetos / 3600;
        long m = (segundosNetos % 3600) / 60;
        long s = segundosNetos % 60;

        if (lblTiempo != null) {
            lblTiempo.setText(String.format("%02d:%02d:%02d", h, m, s));
        }

        if (mesa != null && lblCosto != null) {
            double costoTiempo = ServicioMesa.getInstancia().calcularCostoEnTiempoReal(sesion, mesa);
            lblCosto.setText(MetodosAyuda.formatearMoneda(costoTiempo));
            
            if (lblGranTotal != null) {
                double subtotalConsumos = sesion.getConsumos() != null ? 
                    sesion.getConsumos().stream().mapToDouble(c -> c.getSubtotal()).sum() : 0.0;
                lblGranTotal.setText(MetodosAyuda.formatearMoneda(costoTiempo + subtotalConsumos));
            }
        }
    }
}

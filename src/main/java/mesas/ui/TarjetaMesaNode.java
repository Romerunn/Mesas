package mesas.ui;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import mesas.entidades.Mesa;
import mesas.entidades.SesionMesa;
import mesas.servicios.ServicioMesa;

public class TarjetaMesaNode extends VBox {

    private Mesa mesa;
    private SesionMesa sesionActiva;
    private Label lblNombre;
    private Label lblTiempo;
    private CronometroVisualUI cronometroUI;

    public TarjetaMesaNode(Mesa mesa) {
        this.mesa = mesa;
        
        this.getStyleClass().add("tarjeta-mesa");
        this.setPrefSize(180, 150);
        this.setAlignment(Pos.CENTER);
        this.setSpacing(10);

        lblNombre = new Label(mesa.getNombre() + " (" + mesa.getTipo() + ")");
        lblNombre.getStyleClass().add("titulo-mesa");

        lblTiempo = new Label("00:00:00");
        lblTiempo.getStyleClass().add("texto-cronometro");

        this.getChildren().addAll(lblNombre, lblTiempo);

        cronometroUI = new CronometroVisualUI(lblTiempo, null, null);
        
        cargarEstadoSesion();
    }

    public void cargarEstadoSesion() {
        sesionActiva = ServicioMesa.getInstancia().obtenerSesionActivaOPausada(mesa.getIdMesa());
        if (sesionActiva != null) {
            if (!this.getStyleClass().contains("tarjeta-mesa-activa")) {
                this.getStyleClass().add("tarjeta-mesa-activa");
            }
            cronometroUI.setDatos(sesionActiva, mesa);
            if ("ACTIVA".equals(sesionActiva.getEstado())) {
                cronometroUI.iniciar();
            } else {
                cronometroUI.detener();
            }
        } else {
            this.getStyleClass().remove("tarjeta-mesa-activa");
            cronometroUI.detener();
            lblTiempo.setText("00:00:00");
        }
    }

    public Mesa getMesa() {
        return mesa;
    }

    public SesionMesa getSesionActiva() {
        return sesionActiva;
    }

    public void detenerCronometroGlobal() {
        cronometroUI.detener();
    }
}

package mesas.ui;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import mesas.entidades.SesionMesa;
import mesas.servicios.ServicioMesa;
import mesas.utilidades.MetodosAyuda;

import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

public class ControladorRegistro implements Initializable {

    @FXML private TableView<SesionMesa> tablaRegistro;
    @FXML private TableColumn<SesionMesa, String> colId;
    @FXML private TableColumn<SesionMesa, String> colMesa;
    @FXML private TableColumn<SesionMesa, String> colInicio;
    @FXML private TableColumn<SesionMesa, String> colFin;
    @FXML private TableColumn<SesionMesa, String> colEstado;
    @FXML private TableColumn<SesionMesa, String> colTiempo;
    @FXML private TableColumn<SesionMesa, String> colTotal;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        configurarColumnas();
        cargarDatos();
    }

    private void configurarColumnas() {
        colId.setCellValueFactory(data -> new SimpleStringProperty(String.valueOf(data.getValue().getIdSesion())));
        colMesa.setCellValueFactory(data -> new SimpleStringProperty(String.valueOf(data.getValue().getIdMesa())));
        colInicio.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getHoraInicio()));
        colFin.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getHoraFin() != null ? data.getValue().getHoraFin() : "-"));
        colEstado.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getEstado()));
        colTiempo.setCellValueFactory(data -> new SimpleStringProperty(MetodosAyuda.formatearMoneda(data.getValue().getTotalTiempoCobrado())));
        colTotal.setCellValueFactory(data -> new SimpleStringProperty(MetodosAyuda.formatearMoneda(data.getValue().getGranTotal())));
    }

    private void cargarDatos() {
        List<SesionMesa> sesiones = ServicioMesa.getInstancia().obtenerTodasLasSesiones();
        tablaRegistro.setItems(FXCollections.observableArrayList(sesiones));
    }
}

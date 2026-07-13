package mesas.ui;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;
import mesas.entidades.Mesa;
import mesas.entidades.MesaLibre;
import mesas.entidades.MesaPingPong;
import mesas.entidades.MesaPool;
import mesas.entidades.MesaTresBandas;
import mesas.servicios.ServicioMesa;

import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

public class ControladorEditarMesas implements Initializable {

    @FXML private FlowPane flowPaneEditorMesas;
    @FXML private TextField txtNombreMesa;
    @FXML private ComboBox<String> cmbTipoMesa;
    @FXML private TextField txtTarifaBase;
    @FXML private Button btnGuardarMesa;
    @FXML private Button btnEliminarMesa;

    private TarjetaMesaNode tarjetaSeleccionada;
    private ObservableList<String> tiposMesas = FXCollections.observableArrayList("Pool", "Tres Bandas", "Ping Pong", "Libre");

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        cmbTipoMesa.setItems(tiposMesas);
        cmbTipoMesa.getSelectionModel().selectFirst();
        
        cargarMesas();
        
        btnGuardarMesa.setOnAction(e -> guardarMesa());
        btnEliminarMesa.setOnAction(e -> eliminarMesa());
    }

    private void cargarMesas() {
        flowPaneEditorMesas.getChildren().clear();
        List<Mesa> mesas = ServicioMesa.getInstancia().obtenerTodasLasMesas();
        mesas.sort((m1, m2) -> Double.compare(m1.getPosicionX(), m2.getPosicionX()));
        
        for (Mesa mesa : mesas) {
            TarjetaMesaNode tarjeta = new TarjetaMesaNode(mesa);
            tarjeta.detenerCronometroGlobal(); // No queremos que cuenten aquí visualmente
            
            tarjeta.setOnMouseClicked(e -> seleccionarMesa(tarjeta));
            
            GestorDragDropMesas.configurarDragAndDrop(flowPaneEditorMesas, tarjeta, this::guardarNuevoOrden);
            
            flowPaneEditorMesas.getChildren().add(tarjeta);
        }
    }

    private void seleccionarMesa(TarjetaMesaNode tarjeta) {
        if (tarjetaSeleccionada != null) {
            tarjetaSeleccionada.setStyle("");
        }
        tarjetaSeleccionada = tarjeta;
        tarjetaSeleccionada.setStyle("-fx-border-color: #c95c5c; -fx-border-width: 3;");
        
        btnEliminarMesa.setDisable(false);
        txtNombreMesa.setText(tarjeta.getMesa().getNombre());
        cmbTipoMesa.getSelectionModel().select(tarjeta.getMesa().getTipo());
        txtTarifaBase.setText(String.valueOf(tarjeta.getMesa().getTarifaBase()));
    }

    private void guardarMesa() {
        try {
            
            String nombre = txtNombreMesa.getText();
            String tipo = cmbTipoMesa.getSelectionModel().getSelectedItem();
            double tarifaBase = Double.parseDouble(txtTarifaBase.getText());
            
            Mesa nuevaMesa;
            int order = flowPaneEditorMesas.getChildren().size();


            if (tarjetaSeleccionada == null) {                
                
            switch (tipo) {
                case "Pool": nuevaMesa = new MesaPool(0, nombre, tarifaBase, 0, order, 0); break;
                case "Tres Bandas": nuevaMesa = new MesaTresBandas(0, nombre, tarifaBase, 0, order, 0); break;
                case "Ping Pong": nuevaMesa = new MesaPingPong(0, nombre, tarifaBase, 0, order, 0); break;
                default: nuevaMesa = new MesaLibre(0, nombre, tarifaBase, 0, order, 0); break;
            }

                ServicioMesa.getInstancia().agregarMesa(nuevaMesa); 

            } else {
                Mesa mesaSeleccionada = tarjetaSeleccionada != null ? tarjetaSeleccionada.getMesa() : null;
                double posicionX = mesaSeleccionada.getPosicionX();
                switch (tipo) { 
                case "Pool": nuevaMesa = new MesaPool(0, nombre, tarifaBase, 0, posicionX, 0); break;
                case "Tres Bandas": nuevaMesa = new MesaTresBandas(0, nombre, tarifaBase, 0, posicionX, 0); break;
                case "Ping Pong": nuevaMesa = new MesaPingPong(0, nombre, tarifaBase, 0, posicionX, 0); break;
                default: nuevaMesa = new MesaLibre(0, nombre, tarifaBase, 0, posicionX, 0); break;
                }


                ServicioMesa.getInstancia().editarMesa(nuevaMesa, mesaSeleccionada.getIdMesa());

            }

            limpiarFormulario();
            cargarMesas();
            
        } catch (NumberFormatException e) {
            System.err.println("La tarifa base debe ser un número.");
        }
    }

    private void eliminarMesa() {
        if (tarjetaSeleccionada != null) {
            ServicioMesa.getInstancia().eliminarMesa(tarjetaSeleccionada.getMesa().getIdMesa());
            limpiarFormulario();
            cargarMesas();
        }
    }

    private void limpiarFormulario() {
        tarjetaSeleccionada = null;
        btnEliminarMesa.setDisable(true);
        txtNombreMesa.clear();
        txtTarifaBase.clear();
        cmbTipoMesa.getSelectionModel().selectFirst();
    }

    private void guardarNuevoOrden() {
        int i = 0;
        for (Node n : flowPaneEditorMesas.getChildren()) {
            if (n instanceof TarjetaMesaNode) {
                TarjetaMesaNode t = (TarjetaMesaNode) n;
                ServicioMesa.getInstancia().guardarPosicionMesa(t.getMesa().getIdMesa(), i, 0);
                i++;
            }
        }
        cargarMesas();
    }
}

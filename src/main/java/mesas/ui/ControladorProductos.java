package mesas.ui;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.stage.Stage;
import mesas.entidades.Producto;
import mesas.entidades.SesionMesa;
import mesas.servicios.ServicioMesa;
import mesas.servicios.ServicioProducto;

import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

public class ControladorProductos implements Initializable {

    @FXML private ListView<Producto> listProductosDialogo;
    @FXML private Spinner<Integer> spinCantidad;
    @FXML private Button btnCancelar;
    @FXML private Button btnConfirmar;

    private SesionMesa sesionDestino;
    private Stage stage;
    private Runnable onComplete;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        spinCantidad.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 100, 1));
        
        listProductosDialogo.setCellFactory(param -> new ListCell<>() {
            @Override
            protected void updateItem(Producto item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.getNombre() + " - $" + item.getPrecio());
                }
            }
        });

        List<Producto> productos = ServicioProducto.getInstancia().obtenerTodosLosProductos();
        listProductosDialogo.setItems(FXCollections.observableArrayList(productos));
        if (!productos.isEmpty()) {
            listProductosDialogo.getSelectionModel().selectFirst();
        }

        btnCancelar.setOnAction(e -> stage.close());
        btnConfirmar.setOnAction(e -> confirmar());
    }

    public void setDatos(SesionMesa sesion, Stage stage, Runnable onComplete) {
        this.sesionDestino = sesion;
        this.stage = stage;
        this.onComplete = onComplete;
    }

    private void confirmar() {
        Producto seleccionado = listProductosDialogo.getSelectionModel().getSelectedItem();
        if (seleccionado != null && sesionDestino != null) {
            ServicioMesa.getInstancia().agregarConsumo(sesionDestino, seleccionado, spinCantidad.getValue());
            if (onComplete != null) onComplete.run();
            stage.close();
        }
    }
}

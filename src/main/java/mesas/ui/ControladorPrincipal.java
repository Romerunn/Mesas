package mesas.ui;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextInputDialog;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.MenuItem;
import javafx.scene.control.CheckMenuItem;
import javafx.stage.DirectoryChooser;
import java.io.File;
import mesas.basededatos.ConfigDAO;
import mesas.entidades.Mesa;
import mesas.entidades.SesionMesa;
import mesas.servicios.ServicioMesa;

import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;

public class ControladorPrincipal implements Initializable {

    @FXML private Button btnNavMesas;
    @FXML private Button btnNavProductos;
    @FXML private Button btnNavRegistro;
    @FXML private Button btnNavEditarMesas;
    
    @FXML private Label lblNombreAdmin;
    @FXML private Button btnConfigUsuario;
    @FXML private Button btnConfig;

    @FXML private AnchorPane panelContenidoCentral;
    @FXML private FlowPane flowPaneMesas;
    @FXML private VBox panelDetallesRight;
    
    @FXML private Label lblDetalleNombreMesa;
    @FXML private Label lblDetalleEstado;
    @FXML private Label lblDetalleCronometro;
    @FXML private Label lblDetalleCostoTiempo;
    @FXML private Label lblDetalleGranTotal;
    @FXML private VBox vboxConsumosList;
    
    @FXML private Button btnAccionPrincipal;
    @FXML private Button btnAgregarProducto;
    @FXML private Button btnPausarCronometro;
    @FXML private Button btnFinalizarSesion;

    private TarjetaMesaNode tarjetaSeleccionada;
    private CronometroVisualUI cronometroPanelDerecho;
    private ConfigDAO configDAO;
    
    // Almacena el ScrollPane original del Tablero para poder restaurarlo
    private Node contenidoMesasOriginal;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        configDAO = new ConfigDAO();
        cargarConfiguraciones();
        
        // Enlazar propiedad managed con visible para que no ocupe espacio cuando esté oculto
        panelDetallesRight.managedProperty().bind(panelDetallesRight.visibleProperty());
        
        // Guardar el nodo original del centro (Tablero de Mesas)
        contenidoMesasOriginal = panelContenidoCentral.getChildren().get(0);
        
        cronometroPanelDerecho = new CronometroVisualUI(lblDetalleCronometro, lblDetalleCostoTiempo, lblDetalleGranTotal);
        
        configurarNavegacion();
        cargarTableroMesas();
        
        btnConfigUsuario.setOnAction(e -> cambiarNombreAdmin());
        configurarMenuConfiguracion();
    }

    private void configurarNavegacion() {
        btnNavMesas.setOnAction(e -> {
            panelContenidoCentral.getChildren().setAll(contenidoMesasOriginal);
            cargarTableroMesas();
        });
        
        btnNavProductos.setOnAction(e -> cargarVistaCentro("/ui/VistaProductos.fxml"));
        btnNavRegistro.setOnAction(e -> cargarVistaCentro("/ui/VistaRegistro.fxml"));
        btnNavEditarMesas.setOnAction(e -> cargarVistaCentro("/ui/VistaEditarMesas.fxml"));
    }

    private void cargarVistaCentro(String rutaFXML) {
        try {
            panelDetallesRight.setVisible(false);
            if (tarjetaSeleccionada != null) {
                tarjetaSeleccionada.setStyle("-fx-border-color: #386c59;");
                tarjetaSeleccionada = null;
            }
            cronometroPanelDerecho.detener();

            FXMLLoader loader = new FXMLLoader(getClass().getResource(rutaFXML));
            Node vista = loader.load();
            AnchorPane.setTopAnchor(vista, 0.0);
            AnchorPane.setBottomAnchor(vista, 0.0);
            AnchorPane.setLeftAnchor(vista, 0.0);
            AnchorPane.setRightAnchor(vista, 0.0);
            
            // No reemplaza toda la ventana, reemplaza solo el panel central
            panelContenidoCentral.getChildren().setAll(vista);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void cargarTableroMesas() {
        if (flowPaneMesas != null) {
            for (Node node : flowPaneMesas.getChildren()) {
                if (node instanceof TarjetaMesaNode) {
                    ((TarjetaMesaNode) node).detenerCronometroGlobal();
                }
            }
            flowPaneMesas.getChildren().clear();
        }
        
        List<Mesa> mesas = ServicioMesa.getInstancia().obtenerTodasLasMesas();
        
        // Ordenar por posicionX asumiendo que es el índice de orden.
        mesas.sort((m1, m2) -> Double.compare(m1.getPosicionX(), m2.getPosicionX()));
        
        for (Mesa mesa : mesas) {
            TarjetaMesaNode tarjeta = new TarjetaMesaNode(mesa);
            tarjeta.setOnMouseClicked(e -> seleccionarMesa(tarjeta));
            flowPaneMesas.getChildren().add(tarjeta);
        }
    }

    private void seleccionarMesa(TarjetaMesaNode tarjeta) {
        if (tarjetaSeleccionada != null) {
            tarjetaSeleccionada.setStyle("");
        }
        tarjetaSeleccionada = tarjeta;
        tarjetaSeleccionada.setStyle("-fx-border-color: #5c9c84; -fx-border-width: 3;");
        
        panelDetallesRight.setVisible(true);
        actualizarPanelDerecho();
    }

    private void actualizarPanelDerecho() {
        if (tarjetaSeleccionada == null) return;
        
        Mesa mesa = tarjetaSeleccionada.getMesa();
        SesionMesa sesion = tarjetaSeleccionada.getSesionActiva();
        
        lblDetalleNombreMesa.setText(mesa.getNombre());
        cronometroPanelDerecho.detener();
        vboxConsumosList.getChildren().clear();
        
        btnAccionPrincipal.setOnAction(null);
        btnPausarCronometro.setOnAction(null);
        btnFinalizarSesion.setOnAction(null);
        btnAgregarProducto.setOnAction(null);
        
        if (sesion == null) {
            lblDetalleEstado.setText("Estado: Libre");
            lblDetalleCronometro.setText("00:00:00");
            lblDetalleCostoTiempo.setText("$ 0");
            lblDetalleGranTotal.setText("$ 0");
            
            btnAccionPrincipal.setText("Iniciar cronómetro");
            btnAccionPrincipal.setVisible(true);
            btnPausarCronometro.setVisible(false);
            btnFinalizarSesion.setVisible(false);
            btnAgregarProducto.setDisable(true);
            
            btnAccionPrincipal.setOnAction(e -> {
                ServicioMesa.getInstancia().iniciarOReanudarSesion(mesa.getIdMesa());
                tarjetaSeleccionada.cargarEstadoSesion();
                actualizarPanelDerecho();
            });
            
        } else {
            lblDetalleEstado.setText("Estado: " + sesion.getEstado());
            btnAgregarProducto.setDisable(false);
            
            // Cargar consumos
            if (sesion.getConsumos() != null) {
                sesion.getConsumos().forEach(c -> {
                    Label lbl = new Label(c.getCantidad() + "x " + c.getProducto().getNombre() + " - $" + c.getSubtotal());
                    lbl.getStyleClass().add("label");
                    vboxConsumosList.getChildren().add(lbl);
                });
            }
            
            btnFinalizarSesion.setVisible(true);
            btnFinalizarSesion.setOnAction(e -> {
                ServicioMesa.getInstancia().finalizarSesion(sesion, mesa);
                tarjetaSeleccionada.cargarEstadoSesion();
                actualizarPanelDerecho();
            });

            btnAgregarProducto.setOnAction(e -> abrirDialogoProductos(sesion));

            if ("ACTIVA".equals(sesion.getEstado())) {
                btnAccionPrincipal.setVisible(false);
                btnPausarCronometro.setVisible(true);
                btnPausarCronometro.setText("Pausar cronómetro");
                
                cronometroPanelDerecho.setDatos(sesion, mesa);
                cronometroPanelDerecho.iniciar();
                
                btnPausarCronometro.setOnAction(e -> {
                    ServicioMesa.getInstancia().pausarSesion(sesion);
                    tarjetaSeleccionada.cargarEstadoSesion();
                    actualizarPanelDerecho();
                });
                
            } else if ("PAUSADA".equals(sesion.getEstado())) {
                btnPausarCronometro.setVisible(false);
                btnAccionPrincipal.setVisible(true);
                btnAccionPrincipal.setText("Reanudar cronómetro");
                
                cronometroPanelDerecho.setDatos(sesion, mesa);
                cronometroPanelDerecho.detener(); // Forzar update visual
                
                btnAccionPrincipal.setOnAction(e -> {
                    ServicioMesa.getInstancia().iniciarOReanudarSesion(mesa.getIdMesa());
                    tarjetaSeleccionada.cargarEstadoSesion();
                    actualizarPanelDerecho();
                });
            }
        }
    }
    
    private void abrirDialogoProductos(SesionMesa sesion) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/ui/DialogoProductos.fxml"));
            Parent root = loader.load();
            
            ControladorProductos controlador = loader.getController();
            
            Stage dialog = new Stage();
            dialog.initModality(Modality.APPLICATION_MODAL);
            dialog.setTitle("Agregar Producto");
            dialog.setScene(new Scene(root));
            
            controlador.setDatos(sesion, dialog, () -> {
                // Callback al terminar de agregar
                tarjetaSeleccionada.cargarEstadoSesion();
                actualizarPanelDerecho();
            });
            
            dialog.showAndWait();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void cargarConfiguraciones() {
        String admin = configDAO.obtenerConfiguracion("nombre_administrador");
        if (admin != null) lblNombreAdmin.setText(admin);
        
        String oscuroStr = configDAO.obtenerConfiguracion("modo_oscuro");
        aplicarTema(Boolean.parseBoolean(oscuroStr));
    }
    
    private void cambiarNombreAdmin() {
        TextInputDialog dialog = new TextInputDialog(lblNombreAdmin.getText());
        dialog.setTitle("Editar Nombre");
        dialog.setHeaderText("Cambiar nombre del administrador");
        dialog.setContentText("Nombre:");
        
        Optional<String> result = dialog.showAndWait();
        result.ifPresent(nombre -> {
            if (nombre.length() <= 30) {
                configDAO.actualizarConfiguracion("nombre_administrador", nombre);
                lblNombreAdmin.setText(nombre);
            }
        });
    }

    private void configurarMenuConfiguracion() {
        ContextMenu menu = new ContextMenu();
        
        CheckMenuItem itemModoOscuro = new CheckMenuItem("Modo Oscuro");
        String oscuroStr = configDAO.obtenerConfiguracion("modo_oscuro");
        itemModoOscuro.setSelected(Boolean.parseBoolean(oscuroStr));
        itemModoOscuro.setOnAction(e -> {
            boolean nuevoOscuro = itemModoOscuro.isSelected();
            configDAO.actualizarConfiguracion("modo_oscuro", String.valueOf(nuevoOscuro));
            aplicarTema(nuevoOscuro);
        });
        
        MenuItem itemCarpeta = new MenuItem("Carpeta de Imágenes...");
        itemCarpeta.setOnAction(e -> {
            DirectoryChooser directoryChooser = new DirectoryChooser();
            directoryChooser.setTitle("Seleccionar Carpeta de Imágenes");
            
            String rutaActual = configDAO.obtenerRutaImagenes();
            File dirActual = new File(rutaActual);
            if (dirActual.exists() && dirActual.isDirectory()) {
                directoryChooser.setInitialDirectory(dirActual);
            }
            
            File selectedDirectory = directoryChooser.showDialog(btnConfig.getScene().getWindow());
            if (selectedDirectory != null) {
                configDAO.actualizarConfiguracion("ruta_imagenes", selectedDirectory.getAbsolutePath());
            }
        });
        
        menu.getItems().addAll(itemModoOscuro, itemCarpeta);
        
        btnConfig.setOnAction(e -> {
            menu.show(btnConfig, javafx.geometry.Side.BOTTOM, 0, 0);
        });
    }
    
    private void aplicarTema(boolean modoOscuro) {
        Scene scene = lblNombreAdmin.getScene();
        if (scene != null) {
            scene.getStylesheets().clear();
            if (modoOscuro) {
                scene.getStylesheets().add(getClass().getResource("/ui/estilos-oscuro.css").toExternalForm());
            } else {
                scene.getStylesheets().add(getClass().getResource("/ui/estilos.css").toExternalForm());
            }

            // Si la escena aún no está lista, nos aseguramos de que el root la tome al cargarse
        BorderPane root = (BorderPane) panelContenidoCentral.getParent();
        root.getStylesheets().clear();
        if (modoOscuro) {
            root.getStylesheets().add(getClass().getResource("/ui/estilos-oscuro.css").toExternalForm());
        } else {
            root.getStylesheets().add(getClass().getResource("/ui/estilos.css").toExternalForm());
        }
        }
    }
}

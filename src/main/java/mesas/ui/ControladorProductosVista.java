package mesas.ui;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;
import mesas.entidades.Producto;
import mesas.basededatos.ConfigDAO;
import mesas.servicios.ServicioProducto;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.ResourceBundle;
import java.util.UUID;

public class ControladorProductosVista implements Initializable {

    @FXML private ListView<Producto> listProductos;
    @FXML private TextField txtNombreProducto;
    @FXML private TextField txtPrecioProducto;
    @FXML private Label lblRutaImagen;
    @FXML private ImageView imgPreview;
    @FXML private Button btnSeleccionarImagen;
    @FXML private Button btnGuardarProducto;
    @FXML private Button btnEliminarProducto;

    private Producto productoSeleccionado;
    private File archivoImagenSeleccionado;
    private final ConfigDAO configDAO = new ConfigDAO();

    private String getDirectorioImagenes() {
        return configDAO.obtenerRutaImagenes();
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        crearDirectorioSiNoExiste();
        
        listProductos.setCellFactory(param -> new ListCell<>() {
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

        cargarProductos();

        listProductos.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            seleccionarProducto(newSelection);
        });

        btnSeleccionarImagen.setOnAction(e -> seleccionarImagen());
        btnGuardarProducto.setOnAction(e -> guardarProducto());
        btnEliminarProducto.setOnAction(e -> eliminarProducto());
    }

    private void crearDirectorioSiNoExiste() {
        File dir = new File(getDirectorioImagenes());
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }

    private void cargarProductos() {
        List<Producto> productos = ServicioProducto.getInstancia().obtenerTodosLosProductos();
        ObservableList<Producto> observableList = FXCollections.observableArrayList(productos);
        listProductos.setItems(observableList);
    }

    private void seleccionarProducto(Producto producto) {
        this.productoSeleccionado = producto;
        if (producto != null) {
            btnEliminarProducto.setDisable(false);
            txtNombreProducto.setText(producto.getNombre());
            txtPrecioProducto.setText(String.valueOf(producto.getPrecio()));
            lblRutaImagen.setText(producto.getRutaImagen() != null ? producto.getRutaImagen() : "Ninguna seleccionada");
            
            cargarImagenPreview(producto.getRutaImagen());
        }
    }

    private void seleccionarImagen() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Buscar Foto de Producto");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Imágenes", "*.jpg", "*.png", "*.jpeg")
        );
        File file = fileChooser.showOpenDialog(btnSeleccionarImagen.getScene().getWindow());
        if (file != null) {
            archivoImagenSeleccionado = file;
            lblRutaImagen.setText(file.getName());
            Image img = new Image(file.toURI().toString());
            imgPreview.setImage(img);
        }
    }

    private void guardarProducto() {
        try {
            String nombre = txtNombreProducto.getText();
            double precio = Double.parseDouble(txtPrecioProducto.getText());
            String rutaRelativa = "icono_aperitivo.png"; // Defecto

            if (archivoImagenSeleccionado != null) {
                String extension = "";
                String nombreOriginal = archivoImagenSeleccionado.getName();
                int i = nombreOriginal.lastIndexOf('.');
                if (i > 0) {
                    extension = nombreOriginal.substring(i);
                }
                
                String nombreNuevo = UUID.randomUUID().toString() + extension;
                Path rutaDestino = Paths.get(getDirectorioImagenes(), nombreNuevo);
                Files.copy(archivoImagenSeleccionado.toPath(), rutaDestino, StandardCopyOption.REPLACE_EXISTING);
                
                rutaRelativa = nombreNuevo;
            } else if (productoSeleccionado != null && productoSeleccionado.getRutaImagen() != null) {
                rutaRelativa = productoSeleccionado.getRutaImagen();
                Producto nuevo = new Producto(productoSeleccionado.getIdProducto(), nombre, precio, rutaRelativa);
                ServicioProducto.getInstancia().editarProducto(nuevo);
            } else {
                Producto nuevo = new Producto(0, nombre, precio, rutaRelativa);
                ServicioProducto.getInstancia().agregarProducto(nuevo);
            }
            
            limpiarFormulario();
            cargarProductos();
            
        } catch (NumberFormatException e) {
            System.err.println("Precio inválido.");
        } catch (IOException e) {
            System.err.println("Error al copiar imagen.");
        }
    }

    private void eliminarProducto() {
        if (productoSeleccionado != null) {
            ServicioProducto.getInstancia().eliminarProducto(productoSeleccionado.getIdProducto());
            limpiarFormulario();
            cargarProductos();
        }
    }

    private void limpiarFormulario() {
        productoSeleccionado = null;
        archivoImagenSeleccionado = null;
        btnEliminarProducto.setDisable(true);
        txtNombreProducto.clear();
        txtPrecioProducto.clear();
        lblRutaImagen.setText("Ninguna seleccionada");
        imgPreview.setImage(null);
    }
    
    private void cargarImagenPreview(String rutaRelativa) {
        if (rutaRelativa == null || "icono_aperitivo.png".equals(rutaRelativa)) {
            imgPreview.setImage(null); // Aqui podría cargar un recurso por defecto real si lo tuviera
            return;
        }
        File imgFile = new File(getDirectorioImagenes() + rutaRelativa);
        if (imgFile.exists()) {
            imgPreview.setImage(new Image(imgFile.toURI().toString()));
        } else {
            imgPreview.setImage(null);
        }
    }
}

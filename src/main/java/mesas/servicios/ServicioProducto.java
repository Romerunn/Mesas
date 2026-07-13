package mesas.servicios;

import mesas.basededatos.ProductoDAO;
import mesas.entidades.Producto;

import java.util.List;

/**
 * Servicio Singleton que gestiona la lógica de productos.
 */
public class ServicioProducto {

    private static ServicioProducto instancia;
    private final ProductoDAO productoDAO;

    private ServicioProducto() {
        this.productoDAO = new ProductoDAO();
    }

    public static ServicioProducto getInstancia() {
        if (instancia == null) {
            instancia = new ServicioProducto();
        }
        return instancia;
    }

    public List<Producto> obtenerTodosLosProductos() {
        return productoDAO.obtenerTodos();
    }

    public void agregarProducto(Producto producto) {
        productoDAO.insertar(producto);
    }

    public void editarProducto(Producto producto) {
        productoDAO.editar(producto);
    }

    public void eliminarProducto(int idProducto) {
        productoDAO.eliminar(idProducto);
    }
}

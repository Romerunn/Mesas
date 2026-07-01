package mesas.entidades;

/**
 * Representa la cantidad y subtotal de un producto en una sesión.
 */
public class Consumo {
    private int idConsumo;
    private int idSesion;
    private Producto producto;
    private int cantidad;
    private double subtotal;

    public Consumo(int idConsumo, int idSesion, Producto producto, int cantidad, double subtotal) {
        this.idConsumo = idConsumo;
        this.idSesion = idSesion;
        this.producto = producto;
        this.cantidad = cantidad;
        this.subtotal = subtotal;
    }

    public int getIdConsumo() {
        return idConsumo;
    }

    public void setIdConsumo(int idConsumo) {
        this.idConsumo = idConsumo;
    }

    public int getIdSesion() {
        return idSesion;
    }

    public void setIdSesion(int idSesion) {
        this.idSesion = idSesion;
    }

    public Producto getProducto() {
        return producto;
    }

    public void setProducto(Producto producto) {
        this.producto = producto;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
    }

    public double getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(double subtotal) {
        this.subtotal = subtotal;
    }
}

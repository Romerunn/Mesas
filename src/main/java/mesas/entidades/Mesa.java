package mesas.entidades;

/**
 * Clase base abstracta que representa una Mesa en el sistema.
 */
public abstract class Mesa {
    
    private int idMesa;
    private String nombre;
    private String tipo;
    private double tarifaBase;
    private double tarifaNoche;
    private double posicionX;
    private double posicionY;

    public Mesa(int idMesa, String nombre, String tipo, double tarifaBase, double tarifaNoche, double posicionX, double posicionY) {
        this.idMesa = idMesa;
        this.nombre = nombre;
        this.tipo = tipo;
        this.tarifaBase = tarifaBase;
        this.tarifaNoche = tarifaNoche;
        this.posicionX = posicionX;
        this.posicionY = posicionY;
    }

    public int getIdMesa() {
        return idMesa;
    }

    public void setIdMesa(int idMesa) {
        this.idMesa = idMesa;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public double getTarifaBase() {
        return tarifaBase;
    }

    public void setTarifaBase(double tarifaBase) {
        this.tarifaBase = tarifaBase;
    }

    public double getTarifaNoche() {
        return tarifaNoche;
    }

    public void setTarifaNoche(double tarifaNoche) {
        this.tarifaNoche = tarifaNoche;
    }

    public double getPosicionX() {
        return posicionX;
    }

    public void setPosicionX(double posicionX) {
        this.posicionX = posicionX;
    }

    public double getPosicionY() {
        return posicionY;
    }

    public void setPosicionY(double posicionY) {
        this.posicionY = posicionY;
    }
}

package mesas.entidades;

/**
 * Representa una Mesa Libre. Hereda de Mesa.
 */
public class MesaLibre extends Mesa implements Tarifable {

    public MesaLibre(int idMesa, String nombre, double tarifaBase, double tarifaNoche, double posicionX, double posicionY) {
        super(idMesa, nombre, "Libre", tarifaBase, tarifaNoche, posicionX, posicionY);
    }

    @Override
    public double calcularCosto(long minutos) {
        return (getTarifaBase() / 60.0) * minutos;
    }
}

package mesas.entidades;

/**
 * Representa una Mesa de Tres Bandas.
 */
public class MesaTresBandas extends Mesa implements Tarifable {

    public MesaTresBandas(int idMesa, String nombre, double tarifaBase, double tarifaNoche, double posicionX, double posicionY) {
        super(idMesa, nombre, "Tres Bandas", tarifaBase, tarifaNoche, posicionX, posicionY);
    }

    @Override
    public double calcularCosto(long minutos) {
        return (getTarifaBase() / 60.0) * minutos;
    }
}

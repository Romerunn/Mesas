package mesas.entidades;

/**
 * Representa una Mesa de Pool.
 */
public class MesaPool extends Mesa implements Tarifable {

    public MesaPool(int idMesa, String nombre, double tarifaBase, double tarifaNoche, double posicionX, double posicionY) {
        super(idMesa, nombre, "Pool", tarifaBase, tarifaNoche, posicionX, posicionY);
    }

    @Override
    public double calcularCosto(long minutos) {
        // Lógica simple por defecto. La facturación exacta fraccionada
        // (día/noche real-time) se manejará a nivel de ServicioMesa.
        return (getTarifaBase() / 60.0) * minutos;
    }
}

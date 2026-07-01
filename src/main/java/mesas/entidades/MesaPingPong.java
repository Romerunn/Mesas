package mesas.entidades;

/**
 * Representa una Mesa de Ping Pong.
 */
public class MesaPingPong extends Mesa implements Tarifable {

    public MesaPingPong(int idMesa, String nombre, double tarifaBase, double tarifaNoche, double posicionX, double posicionY) {
        super(idMesa, nombre, "Ping Pong", tarifaBase, tarifaNoche, posicionX, posicionY);
    }

    @Override
    public double calcularCosto(long minutos) {
        return (getTarifaBase() / 60.0) * minutos;
    }
}

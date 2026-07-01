package mesas.basededatos;

import mesas.entidades.Mesa;
import java.util.List;

public interface MesaDAO {
    List<Mesa> obtenerTodas();
    void insertar(Mesa mesa);
    void actualizarPosicion(int idMesa, double x, double y);
    void eliminar(int idMesa);
}

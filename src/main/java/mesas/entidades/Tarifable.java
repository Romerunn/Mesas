package mesas.entidades;

/**
 * Interfaz para objetos que pueden calcular su costo basado en el tiempo de uso.
 */
public interface Tarifable {
    
    /**
     * Calcula el costo basado en los minutos de uso.
     * @param minutos Minutos transcurridos.
     * @return El costo calculado.
     */
    double calcularCosto(long minutos);
}

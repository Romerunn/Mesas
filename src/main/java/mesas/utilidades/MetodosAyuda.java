package mesas.utilidades;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

public class MetodosAyuda {
    
    private static final DateTimeFormatter ISO_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /**
     * Obtiene la hora actual del sistema en formato ISO.
     * @return String de la fecha y hora actual.
     */
    public static String obtenerHoraActualISO() {
        return LocalDateTime.now().format(ISO_FORMATTER);
    }

    /**
     * Convierte un string ISO a LocalDateTime.
     * @param isoString Fecha en formato ISO.
     * @return Objeto LocalDateTime.
     */
    public static LocalDateTime parsearISO(String isoString) {
        return LocalDateTime.parse(isoString, ISO_FORMATTER);
    }

    /**
     * Calcula la diferencia en segundos entre dos fechas.
     * @param inicio Fecha inicial en ISO.
     * @param fin Fecha final en ISO.
     * @return Segundos transcurridos.
     */
    public static int calcularDiferenciaSegundos(String inicio, String fin) {
        LocalDateTime dtInicio = parsearISO(inicio);
        LocalDateTime dtFin = parsearISO(fin);
        return (int) ChronoUnit.SECONDS.between(dtInicio, dtFin);
    }
    
    /**
     * Formatea un valor double a un texto de moneda (sin decimales y con puntos de miles)
     */
    public static String formatearMoneda(double valor) {
        return String.format("$ %,.0f", valor).replace(",", ".");
    }
}

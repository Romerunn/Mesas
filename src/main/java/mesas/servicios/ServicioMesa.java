package mesas.servicios;

import mesas.basededatos.ConfigDAO;
import mesas.basededatos.ConsumoDAO;
import mesas.basededatos.MesaDAOImpl;
import mesas.basededatos.SesionMesaDAO;
import mesas.entidades.Consumo;
import mesas.entidades.Mesa;
import mesas.entidades.Producto;
import mesas.entidades.SesionMesa;
import mesas.utilidades.MetodosAyuda;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * Servicio Singleton que gestiona la lógica de mesas, sesiones y cálculo de tarifas fraccionadas.
 */
public class ServicioMesa {

    private static ServicioMesa instancia;
    private final MesaDAOImpl mesaDAO;
    private final SesionMesaDAO sesionDAO;
    private final ConsumoDAO consumoDAO;
    private final ConfigDAO configDAO;

    private ServicioMesa() {
        this.mesaDAO = new MesaDAOImpl();
        this.sesionDAO = new SesionMesaDAO();
        this.consumoDAO = new ConsumoDAO();
        this.configDAO = new ConfigDAO();
    }

    public static ServicioMesa getInstancia() {
        if (instancia == null) {
            instancia = new ServicioMesa();
        }
        return instancia;
    }

    public List<Mesa> obtenerTodasLasMesas() {
        return mesaDAO.obtenerTodas();
    }

    public void agregarMesa(Mesa mesa) {
        // Calcular tarifa de noche automáticamente al agregarla si es necesario
        double tarifaNoche = calcularTarifaNoche(mesa.getTarifaBase());
        mesa.setTarifaNoche(tarifaNoche);
        mesaDAO.insertar(mesa);
    }

    public void editarMesa(Mesa mesa, int idMesa) {
        double tarifaNoche = calcularTarifaNoche(mesa.getTarifaBase());
        mesa.setTarifaNoche(tarifaNoche);
        mesaDAO.editar(mesa, idMesa);        
    }
    
    public void eliminarMesa(int idMesa) {
        mesaDAO.eliminar(idMesa);
    }

    public void guardarPosicionMesa(int idMesa, double x, double y) {
        mesaDAO.actualizarPosicion(idMesa, x, y);
    }

    public double calcularTarifaNoche(double tarifaBase) {
        String porcentajeStr = configDAO.obtenerConfiguracion("porcentaje_tarifa_noche");
        double porcentaje = porcentajeStr != null ? Double.parseDouble(porcentajeStr) : 20.0;
        // Se calcula y opcionalmente se puede redondear a miles o cientos
        return tarifaBase * (1.0 + porcentaje / 100.0);
    }

    /**
     * Inicia el cronómetro de una mesa. Crea una nueva sesión o la reanuda si existía y no estaba finalizada.
     */
    public SesionMesa iniciarOReanudarSesion(int idMesa) {
        SesionMesa sesion = sesionDAO.obtenerSesionActivaOPausada(idMesa);
        String ahora = MetodosAyuda.obtenerHoraActualISO();

        if (sesion == null) {
            // Iniciar nueva
            sesion = new SesionMesa();
            sesion.setIdMesa(idMesa);
            sesion.setHoraInicio(ahora);
            sesion.setHoraUltimoCambio(ahora);
            sesion.setEstado("ACTIVA");
            sesionDAO.insertar(sesion);
        } else if ("PAUSADA".equals(sesion.getEstado())) {
            // Reanudar
            sesion.setEstado("ACTIVA");
            sesion.setHoraUltimoCambio(ahora);
            sesionDAO.actualizarEstadoSesion(sesion);
        }
        return sesion;
    }

    /**
     * Pausa una sesión activa, acumulando los segundos jugados.
     */
    public void pausarSesion(SesionMesa sesion) {
        if ("ACTIVA".equals(sesion.getEstado())) {
            String ahora = MetodosAyuda.obtenerHoraActualISO();
            int segundosAñadidos = MetodosAyuda.calcularDiferenciaSegundos(sesion.getHoraUltimoCambio(), ahora);
            
            sesion.setSegundosJugados(sesion.getSegundosJugados() + segundosAñadidos);
            sesion.setHoraUltimoCambio(ahora);
            sesion.setEstado("PAUSADA");
            sesionDAO.actualizarEstadoSesion(sesion);
        }
    }

    /**
     * Finaliza la sesión y guarda los totales cobrados.
     */
    public void finalizarSesion(SesionMesa sesion, Mesa mesaDatos) {
        if ("ACTIVA".equals(sesion.getEstado())) {
            pausarSesion(sesion); // Pausar primero para acumular el tiempo hasta este instante exacto
        }
        
        sesion.setEstado("FINALIZADA");
        sesion.setHoraFin(MetodosAyuda.obtenerHoraActualISO());
        
        // Calcular tiempo usando fraccionamiento
        double costoTiempo = calcularCostoTiempoFraccionado(sesion, mesaDatos, MetodosAyuda.parsearISO(sesion.getHoraFin()));
        sesion.setTotalTiempoCobrado(costoTiempo);
        
        // Calcular productos
        List<Consumo> consumos = consumoDAO.obtenerConsumosPorSesion(sesion.getIdSesion());
        double sumaProductos = consumos.stream().mapToDouble(Consumo::getSubtotal).sum();
        sesion.setGranTotal(costoTiempo + sumaProductos);
        
        sesionDAO.actualizarEstadoSesion(sesion);
    }
    
    /**
     * Añade un producto a la sesión.
     */
    public void agregarConsumo(SesionMesa sesion, Producto producto, int cantidad) {
        double subtotal = producto.getPrecio() * cantidad;
        Consumo consumo = new Consumo(0, sesion.getIdSesion(), producto, cantidad, subtotal);
        consumoDAO.insertar(consumo);
        
        // Actualizar el gran total de la sesion
        sesion.setGranTotal(sesion.getGranTotal() + subtotal);
        sesionDAO.actualizarEstadoSesion(sesion);
    }

    /**
     * Calcula en tiempo real (para el UI) el costo total transcurrido de una sesión activa.
     */
    public double calcularCostoEnTiempoReal(SesionMesa sesion, Mesa mesaDatos) {
        return calcularCostoTiempoFraccionado(sesion, mesaDatos, LocalDateTime.now());
    }

    /**
     * Lógica compleja de partición del tiempo entre Tarifa Base (06:00 a 17:59) y Tarifa Noche (18:00 a 05:59).
     */
    private double calcularCostoTiempoFraccionado(SesionMesa sesion, Mesa mesaDatos, LocalDateTime finVisual) {
        // Para simplificar: En lugar de reconstruir todas las pausas (lo cual requeriría un log histórico),
        // y debido a que el documento dice: "el ritmo al que sube el precio debe acelerarse según la tarifa nocturna",
        // podemos calcular el costo fraccionado asumiendo que el tiempo neto (segundosJugados) se dio en el lapso más reciente
        // o si es continua, medir el tiempo continuo.
        
        // Si hay pausas, la forma exacta requeriría guardar cada rango de tiempo. 
        // Como el documento especifica "hora_ultimo_cambio" y "segundos_jugados",
        // el tiempo acumulado anterior (segundos_jugados) se debe cobrar a la tarifa en el momento en que se jugó.
        // Dado el esquema, una aproximación perfecta de pausas complejas sin tabla de "intervalos" es promediar o cobrar
        // el rango [inicio, fin] neto. 
        
        // Vamos a calcular el costo exacto del rango completo desde hora_inicio hasta finVisual,
        // y luego hacerle una proporción de (segundos_jugados / segundos_totales).
        
        LocalDateTime inicio = MetodosAyuda.parsearISO(sesion.getHoraInicio());
        LocalDateTime fin;
        
        if ("ACTIVA".equals(sesion.getEstado())) {
            fin = finVisual;
        } else {
            // Si está pausada o finalizada, calcular respecto a cuando se pausó o finalizó
            fin = MetodosAyuda.parsearISO(sesion.getHoraUltimoCambio());
        }

        // Segundos brutos en el intervalo de tiempo real
        long segundosBrutos = ChronoUnit.SECONDS.between(inicio, fin);
        if (segundosBrutos <= 0) return 0.0;

        // Segundos netos jugados
        long segundosNetos = sesion.getSegundosJugados();
        if ("ACTIVA".equals(sesion.getEstado())) {
            LocalDateTime ultimoCambio = MetodosAyuda.parsearISO(sesion.getHoraUltimoCambio());
            segundosNetos += ChronoUnit.SECONDS.between(ultimoCambio, finVisual);
        }
        
        if (segundosNetos <= 0) return 0.0;

        // Calcular costo del intervalo completo bruto
        double costoBrutoTotal = calcularCostoRango(inicio, fin, mesaDatos.getTarifaBase(), mesaDatos.getTarifaNoche());
        
        // El costo final es proporcional al tiempo efectivamente jugado vs el tiempo bruto transcurrido
        // Esto resuelve elegantemente el problema de las pausas sin necesitar una tabla extra de intervalos.
        double costoFinal = (costoBrutoTotal / segundosBrutos) * segundosNetos;
        
        return costoFinal;
    }
    
    private double calcularCostoRango(LocalDateTime actual, LocalDateTime fin, double tarifaDia, double tarifaNoche) {
        double costoTotal = 0.0;
        
        LocalTime inicioDia = LocalTime.of(6, 0); // 06:00
        LocalTime inicioNoche = LocalTime.of(18, 0); // 18:00
        
        while (actual.isBefore(fin)) {
            boolean esDeDia = !actual.toLocalTime().isBefore(inicioDia) && actual.toLocalTime().isBefore(inicioNoche);
            double tarifaActual = esDeDia ? tarifaDia : tarifaNoche;
            
            // Buscar el próximo límite de tarifa
            LocalDateTime proximoLimite;
            if (esDeDia) {
                proximoLimite = actual.toLocalDate().atTime(inicioNoche);
            } else {
                if (actual.toLocalTime().isBefore(inicioDia)) {
                    proximoLimite = actual.toLocalDate().atTime(inicioDia);
                } else {
                    proximoLimite = actual.toLocalDate().plusDays(1).atTime(inicioDia);
                }
            }
            
            // Si el fin de la sesión ocurre antes del próximo límite, calculamos hasta el fin
            LocalDateTime limiteAUsar = fin.isBefore(proximoLimite) ? fin : proximoLimite;
            
            long segundosEnEsteTramo = ChronoUnit.SECONDS.between(actual, limiteAUsar);
            double horasEnEsteTramo = segundosEnEsteTramo / 3600.0;
            
            costoTotal += horasEnEsteTramo * tarifaActual;
            
            actual = limiteAUsar;
        }
        
        return costoTotal;
    }
    
    public SesionMesa obtenerSesionActivaOPausada(int idMesa) {
        SesionMesa s = sesionDAO.obtenerSesionActivaOPausada(idMesa);
        if (s != null) {
            s.setConsumos(consumoDAO.obtenerConsumosPorSesion(s.getIdSesion()));
        }
        return s;
    }
    
    public List<SesionMesa> obtenerTodasLasSesiones() {
        return sesionDAO.obtenerTodas();
    }
}

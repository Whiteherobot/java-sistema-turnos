package turnos;

import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Emite turnos, los asigna a las ventanillas y lleva las estadísticas.
 */
public class SistemaTurnos {

    private final Clock reloj;
    private final Map<Servicio, ColaTurnos> colas = new EnumMap<>(Servicio.class);
    private final Map<Servicio, Integer> emitidos = new EnumMap<>(Servicio.class);
    private final Map<Servicio, List<Duration>> esperas = new EnumMap<>(Servicio.class);
    private final List<Ventanilla> ventanillas = new ArrayList<>();

    public SistemaTurnos(Clock reloj) {
        this.reloj = reloj;
        for (Servicio s : Servicio.values()) {
            colas.put(s, new ColaTurnos());
            emitidos.put(s, 0);
            esperas.put(s, new ArrayList<>());
        }
    }

    public Ventanilla abrirVentanilla(Servicio servicio) {
        Ventanilla v = new Ventanilla(ventanillas.size() + 1, servicio);
        ventanillas.add(v);
        return v;
    }

    public Turno emitir(Servicio servicio, boolean preferencial) {
        int numero = emitidos.merge(servicio, 1, Integer::sum);
        Turno turno = Turno.nuevo(servicio, preferencial, numero, LocalDateTime.now(reloj));
        colas.get(servicio).agregar(turno);
        return turno;
    }

    /**
     * La ventanilla termina su turno actual y llama al siguiente de su servicio.
     * Si no hay nadie esperando, queda libre y devuelve vacío.
     */
    public Optional<Turno> llamarSiguiente(int numeroVentanilla) {
        Ventanilla v = ventanilla(numeroVentanilla);
        Optional<Turno> siguiente = colas.get(v.getServicio()).siguiente();
        siguiente.ifPresent(t -> esperas.get(t.servicio()).add(Duration.between(t.emision(), LocalDateTime.now(reloj))));
        v.atender(siguiente.orElse(null));
        return siguiente;
    }

    public Ventanilla ventanilla(int numero) {
        if (numero < 1 || numero > ventanillas.size()) {
            throw new IllegalArgumentException("No existe la ventanilla " + numero);
        }
        return ventanillas.get(numero - 1);
    }

    public List<Ventanilla> getVentanillas() {
        return Collections.unmodifiableList(ventanillas);
    }

    public int enEspera(Servicio servicio) {
        return colas.get(servicio).enEspera();
    }

    public int emitidos(Servicio servicio) {
        return emitidos.get(servicio);
    }

    /** Turnos que ya fueron llamados a una ventanilla. */
    public int llamados(Servicio servicio) {
        return esperas.get(servicio).size();
    }

    /** Espera promedio desde la emisión hasta la llamada; cero si nadie fue llamado. */
    public Duration esperaPromedio(Servicio servicio) {
        List<Duration> lista = esperas.get(servicio);
        if (lista.isEmpty()) {
            return Duration.ZERO;
        }
        return lista.stream().reduce(Duration.ZERO, Duration::plus).dividedBy(lista.size());
    }
}

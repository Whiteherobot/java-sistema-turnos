package turnos;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Optional;

/**
 * Turnos en espera de un servicio. Los preferenciales se atienden primero,
 * pero después de {@link #MAX_PREFERENCIALES_SEGUIDOS} preferenciales seguidos
 * pasa un turno normal, para que la fila normal no espere indefinidamente.
 */
class ColaTurnos {

    static final int MAX_PREFERENCIALES_SEGUIDOS = 2;

    private final Deque<Turno> preferenciales = new ArrayDeque<>();
    private final Deque<Turno> normales = new ArrayDeque<>();
    private int preferencialesSeguidos;

    void agregar(Turno turno) {
        (turno.preferencial() ? preferenciales : normales).addLast(turno);
    }

    Optional<Turno> siguiente() {
        boolean tocaNormal = preferencialesSeguidos >= MAX_PREFERENCIALES_SEGUIDOS && !normales.isEmpty();
        if (!preferenciales.isEmpty() && !tocaNormal) {
            preferencialesSeguidos++;
            return Optional.of(preferenciales.removeFirst());
        }
        preferencialesSeguidos = 0;
        return Optional.ofNullable(normales.pollFirst());
    }

    int enEspera() {
        return preferenciales.size() + normales.size();
    }
}

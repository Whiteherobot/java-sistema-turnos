package turnos;

import java.util.Optional;

/**
 * Ventanilla que atiende un solo servicio.
 */
public class Ventanilla {

    private final int numero;
    private final Servicio servicio;
    private Turno enAtencion;
    private int atendidos;

    Ventanilla(int numero, Servicio servicio) {
        this.numero = numero;
        this.servicio = servicio;
    }

    /** Pasa a atender un nuevo turno (o queda libre) y cuenta el anterior como atendido. */
    void atender(Turno turno) {
        if (enAtencion != null) {
            atendidos++;
        }
        enAtencion = turno;
    }

    public int getNumero() {
        return numero;
    }

    public Servicio getServicio() {
        return servicio;
    }

    public Optional<Turno> getEnAtencion() {
        return Optional.ofNullable(enAtencion);
    }

    public int getAtendidos() {
        return atendidos;
    }
}

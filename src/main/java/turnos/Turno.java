package turnos;

import java.time.LocalDateTime;

/**
 * Turno emitido. Los preferenciales llevan una P en el código (por ejemplo CP-003).
 */
public record Turno(String codigo, Servicio servicio, boolean preferencial, LocalDateTime emision) {

    static Turno nuevo(Servicio servicio, boolean preferencial, int numero, LocalDateTime emision) {
        String codigo = String.format("%c%s-%03d", servicio.prefijo, preferencial ? "P" : "", numero);
        return new Turno(codigo, servicio, preferencial, emision);
    }
}

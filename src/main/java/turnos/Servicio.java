package turnos;

/**
 * Servicios que se atienden; cada uno tiene su propia numeración de turnos.
 */
public enum Servicio {
    CAJA('C', "Caja"),
    ATENCION_CLIENTE('A', "Atención al cliente");

    final char prefijo;
    private final String nombre;

    Servicio(char prefijo, String nombre) {
        this.prefijo = prefijo;
        this.nombre = nombre;
    }

    @Override
    public String toString() {
        return nombre;
    }
}

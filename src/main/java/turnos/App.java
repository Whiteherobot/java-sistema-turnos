package turnos;

import java.io.PrintStream;
import java.time.Clock;
import java.time.Duration;
import java.util.Scanner;

/**
 * Menú de consola del sistema de turnos.
 */
public class App {

    private final SistemaTurnos sistema;
    private final Scanner teclado;
    private final PrintStream salida;

    public App(SistemaTurnos sistema, Scanner teclado, PrintStream salida) {
        this.sistema = sistema;
        this.teclado = teclado;
        this.salida = salida;
    }

    public static void main(String[] args) {
        SistemaTurnos sistema = new SistemaTurnos(Clock.systemDefaultZone());
        sistema.abrirVentanilla(Servicio.CAJA);
        sistema.abrirVentanilla(Servicio.CAJA);
        sistema.abrirVentanilla(Servicio.ATENCION_CLIENTE);
        new App(sistema, new Scanner(System.in), System.out).ejecutar();
    }

    public void ejecutar() {
        while (true) {
            salida.print("""

                    Sistema de turnos
                    1. Emitir turno
                    2. Llamar siguiente (ventanilla)
                    3. Pantalla
                    4. Reportes
                    0. Salir
                    Opción:\s""");
            if (!teclado.hasNextLine()) {
                return;
            }
            try {
                switch (teclado.nextLine().strip()) {
                    case "1" -> emitir();
                    case "2" -> llamar();
                    case "3" -> pantalla();
                    case "4" -> reportes();
                    case "0" -> {
                        return;
                    }
                    default -> salida.println("Opción no válida.");
                }
            } catch (IllegalArgumentException ex) {
                salida.println("Error: " + ex.getMessage());
            }
        }
    }

    private void emitir() {
        Servicio servicio = elegirServicio();
        String respuesta = pedir("¿Atención preferencial? (adulto mayor, embarazada, discapacidad) s/n");
        Turno t = sistema.emitir(servicio, respuesta.equalsIgnoreCase("s"));
        salida.printf("Su turno es %s · %s · turnos en espera, incluido el suyo: %d%n",
                t.codigo(), servicio, sistema.enEspera(servicio));
    }

    private void llamar() {
        int numero = pedirEntero("Ventanilla (1-" + sistema.getVentanillas().size() + ")");
        Ventanilla v = sistema.ventanilla(numero);
        sistema.llamarSiguiente(numero).ifPresentOrElse(
                t -> salida.printf("Turno %s, acérquese a la ventanilla %d.%n", t.codigo(), v.getNumero()),
                () -> salida.printf("No hay turnos de %s en espera. La ventanilla %d queda libre.%n",
                        v.getServicio(), v.getNumero()));
    }

    private void pantalla() {
        salida.println();
        salida.printf("%-11s %-20s %s%n", "Ventanilla", "Servicio", "Atendiendo");
        for (Ventanilla v : sistema.getVentanillas()) {
            salida.printf("%-11d %-20s %s%n", v.getNumero(), v.getServicio(),
                    v.getEnAtencion().map(Turno::codigo).orElse("libre"));
        }
        for (Servicio s : Servicio.values()) {
            salida.printf("En espera para %s: %d%n", s, sistema.enEspera(s));
        }
    }

    private void reportes() {
        salida.println();
        salida.printf("%-20s %8s %8s %9s %14s%n", "Servicio", "Emitidos", "Llamados", "En espera", "Espera prom.");
        for (Servicio s : Servicio.values()) {
            salida.printf("%-20s %8d %8d %9d %14s%n", s, sistema.emitidos(s), sistema.llamados(s),
                    sistema.enEspera(s), formato(sistema.esperaPromedio(s)));
        }
        salida.println();
        for (Ventanilla v : sistema.getVentanillas()) {
            salida.printf("Ventanilla %d (%s): %d atendidos%n", v.getNumero(), v.getServicio(), v.getAtendidos());
        }
    }

    private Servicio elegirServicio() {
        Servicio[] servicios = Servicio.values();
        for (int i = 0; i < servicios.length; i++) {
            salida.printf("  %d. %s%n", i + 1, servicios[i]);
        }
        int opcion = pedirEntero("Servicio");
        if (opcion < 1 || opcion > servicios.length) {
            throw new IllegalArgumentException("Servicio no válido");
        }
        return servicios[opcion - 1];
    }

    static String formato(Duration d) {
        return String.format("%d min %02d s", d.toMinutes(), d.toSecondsPart());
    }

    private String pedir(String texto) {
        salida.print(texto + ": ");
        return teclado.hasNextLine() ? teclado.nextLine().strip() : "";
    }

    private int pedirEntero(String texto) {
        String valor = pedir(texto);
        try {
            return Integer.parseInt(valor);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(texto + " debe ser un número");
        }
    }
}

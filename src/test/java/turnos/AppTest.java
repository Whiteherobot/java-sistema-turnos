package turnos;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.assertTrue;

class AppTest {

    @Test
    void flujoCompletoDesdeElMenu() {
        SistemaTurnos sistema = new SistemaTurnos(new RelojManual());
        sistema.abrirVentanilla(Servicio.CAJA);
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        String teclado = "1\n1\nn\n1\n1\ns\n2\n1\n3\n4\n2\n7\n9\n0\n";
        new App(sistema, new Scanner(teclado), new PrintStream(buffer, true, StandardCharsets.UTF_8)).ejecutar();
        String salida = buffer.toString(StandardCharsets.UTF_8);

        assertTrue(salida.contains("Su turno es C-001"));
        assertTrue(salida.contains("Su turno es CP-002"));
        assertTrue(salida.contains("Turno CP-002, acérquese a la ventanilla 1."));
        assertTrue(salida.contains("1           Caja                 CP-002"));
        assertTrue(salida.contains("Error: No existe la ventanilla 7"));
        assertTrue(salida.contains("Opción no válida."));
    }

    @Test
    void formateaDuraciones() {
        assertTrue(App.formato(java.time.Duration.ofSeconds(425)).equals("7 min 05 s"));
    }
}

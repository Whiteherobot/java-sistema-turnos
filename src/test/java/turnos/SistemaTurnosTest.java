package turnos;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SistemaTurnosTest {

    private RelojManual reloj;
    private SistemaTurnos sistema;

    @BeforeEach
    void preparar() {
        reloj = new RelojManual();
        sistema = new SistemaTurnos(reloj);
        sistema.abrirVentanilla(Servicio.CAJA);              // 1
        sistema.abrirVentanilla(Servicio.ATENCION_CLIENTE);  // 2
    }

    private String llamar(int ventanilla) {
        return sistema.llamarSiguiente(ventanilla).map(Turno::codigo).orElse("-");
    }

    @Test
    void numeraPorServicioYMarcaLosPreferenciales() {
        assertEquals("C-001", sistema.emitir(Servicio.CAJA, false).codigo());
        assertEquals("CP-002", sistema.emitir(Servicio.CAJA, true).codigo());
        assertEquals("A-001", sistema.emitir(Servicio.ATENCION_CLIENTE, false).codigo());
    }

    @Test
    void cadaVentanillaAtiendeSoloSuServicio() {
        sistema.emitir(Servicio.ATENCION_CLIENTE, false);
        assertEquals("-", llamar(1));
        assertEquals("A-001", llamar(2));
    }

    @Test
    void preferencialesPrimeroPeroSinDejarEsperandoALosNormales() {
        sistema.emitir(Servicio.CAJA, false);   // C-001
        sistema.emitir(Servicio.CAJA, false);   // C-002
        for (int i = 0; i < 4; i++) {
            sistema.emitir(Servicio.CAJA, true);  // CP-003 .. CP-006
        }
        List<String> orden = new ArrayList<>();
        for (int i = 0; i < 6; i++) {
            orden.add(llamar(1));
        }
        assertEquals(List.of("CP-003", "CP-004", "C-001", "CP-005", "CP-006", "C-002"), orden);
    }

    @Test
    void cuentaAtendidosAlPasarAlSiguiente() {
        sistema.emitir(Servicio.CAJA, false);
        sistema.emitir(Servicio.CAJA, false);
        llamar(1);
        assertEquals(0, sistema.ventanilla(1).getAtendidos());
        llamar(1);
        llamar(1);   // ya no hay nadie: termina el segundo y queda libre
        assertEquals(2, sistema.ventanilla(1).getAtendidos());
        assertTrue(sistema.ventanilla(1).getEnAtencion().isEmpty());
    }

    @Test
    void calculaLaEsperaPromedio() {
        sistema.emitir(Servicio.CAJA, false);
        sistema.emitir(Servicio.CAJA, false);
        reloj.avanzar(Duration.ofMinutes(4));
        llamar(1);                               // esperó 4 min
        reloj.avanzar(Duration.ofMinutes(6));
        llamar(1);                               // esperó 10 min
        assertEquals(Duration.ofMinutes(7), sistema.esperaPromedio(Servicio.CAJA));
        assertEquals(Duration.ZERO, sistema.esperaPromedio(Servicio.ATENCION_CLIENTE));
        assertEquals(2, sistema.llamados(Servicio.CAJA));
        assertEquals(0, sistema.enEspera(Servicio.CAJA));
    }

    @Test
    void rechazaVentanillaInexistente() {
        assertThrows(IllegalArgumentException.class, () -> sistema.llamarSiguiente(9));
    }
}

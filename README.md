# java-sistema-turnos

[![CI](https://github.com/Whiteherobot/java-sistema-turnos/actions/workflows/ci.yml/badge.svg)](https://github.com/Whiteherobot/java-sistema-turnos/actions/workflows/ci.yml)

Sistema de turnos de atención al cliente, como el de un banco, en consola.
Empezó en junio de 2022 como el boceto de un menú (Turnos, Cajeros, Reportes)
que después se convirtió en el proyecto integrador del semestre.

- **Turnos por servicio**: Caja (`C-001`) y Atención al cliente (`A-001`). Los
  turnos preferenciales (adultos mayores, embarazadas, personas con
  discapacidad) llevan una P (`CP-002`) y se atienden primero.
- **Sin espera indefinida**: después de dos preferenciales seguidos pasa un
  turno normal, para que la fila normal también avance.
- **Ventanillas**: cada una atiende un servicio. Al llamar al siguiente, el
  turno anterior cuenta como atendido.
- **Pantalla y reportes**: qué atiende cada ventanilla, cuántos esperan,
  turnos emitidos y llamados, y espera promedio por servicio.

```
Ventanilla (1-3): Turno CP-002, acérquese a la ventanilla 1.

Ventanilla  Servicio             Atendiendo
1           Caja                 CP-002
2           Caja                 libre
3           Atención al cliente  A-001
En espera para Caja: 1
En espera para Atención al cliente: 0
```

## Cómo correrlo

Necesitas JDK 17 o superior. El proyecto trae el wrapper de Maven.

```bash
./mvnw verify                             # compila y corre las pruebas
java -jar target/sistema-turnos-1.0.0.jar
```

Arranca con dos ventanillas de caja y una de atención al cliente.

## Estructura

```
src/main/java/turnos/
├── App.java            menú de consola
├── SistemaTurnos.java  emisión, llamadas y estadísticas
├── ColaTurnos.java     cola con prioridad preferencial
├── Ventanilla.java
├── Turno.java
└── Servicio.java
```

Las pruebas cubren la numeración, el orden de atención con preferenciales, las
ventanillas, la espera promedio (con un reloj controlado) y el menú. Corren en
GitHub Actions con Java 17 y 21.

## Qué cambió desde la entrega

La versión de 2022 era un archivo de 22 líneas con el menú: llamaba a una clase
`VistaTurnos` que no existía, las opciones de cajeros y reportes estaban vacías
y no tenía `pom.xml`. En 2026 se completó a partir de esa idea.

## Autor

Michael Lata ([@Whiteherobot](https://github.com/Whiteherobot)). Licencia MIT.

## Licencia

MIT. Ver [LICENSE](LICENSE).

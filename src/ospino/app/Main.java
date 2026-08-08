
package ospino.app;

import ospino.model.*;
import ospino.repository.EventoRepository;
import ospino.repository.RepositoryFactory;
import ospino.service.EventoService;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Optional;
import java.util.Properties;
import java.io.FileInputStream;

public class Main {

    private static final String PROPERTIES_PATH = "resources/application.properties";

    public static void main(String[] args) throws Exception {

        EventoRepository repo = RepositoryFactory.crear(PROPERTIES_PATH);
        EventoService servicio = new EventoService(repo);

        Expositor exp1 = new Expositor("EXP1", "Laura", "Torres", 3500, "laura@correo.com");
        Expositor exp2 = new Expositor("EXP2", "Carlos", "Ramos", 4200, "carlos@correo.com");
        Expositor exp3 = new Expositor("EXP3", "Diana", "Vega", 3900, "diana@correo.com");

        // ---- a. CRUD ----
        servicio.crear(new Evento(0, "Java Avanzado", LocalDate.of(2020, 7, 10), "Av. Central 100", 100,
                Categoria.PLATINUM, LocalTime.of(9, 0), LocalTime.of(12, 0), true, exp1));
        servicio.crear(new Evento(0, "Spring Boot Bootcamp", LocalDate.of(2020, 8, 5), "Av. Central 100", 50,
                Categoria.GOLD, LocalTime.of(14, 0), LocalTime.of(16, 0), true, exp2));
        servicio.crear(new Evento(0, "Bases de Datos", LocalDate.of(2019, 11, 20), "Jr. Lima 200", 80,
                Categoria.SILVER, LocalTime.of(9, 0), LocalTime.of(11, 0), false, exp3));
        servicio.crear(new Evento(0, "Cloud Computing", LocalDate.of(2021, 2, 15), "Jr. Lima 200", 120,
                Categoria.PLATINUM, LocalTime.of(10, 0), LocalTime.of(13, 0), false, exp1));
        servicio.crear(new Evento(0, "Testing con JUnit", LocalDate.of(2020, 9, 2), "Av. Central 100", 40,
                Categoria.GOLD, LocalTime.of(15, 0), LocalTime.of(17, 0), true, exp2));
        servicio.crear(new Evento(0, "Microservicios", LocalDate.of(2020, 9, 15), "Av. Central 100", 60,
                Categoria.SILVER, LocalTime.of(9, 0), LocalTime.of(11, 0), true, exp3));

        System.out.println("== Todos los eventos creados ==");
        servicio.listar().forEach(System.out::println);

        Optional<Evento> primero = servicio.buscarPorId(1);
        if (primero.isPresent()) {
            Evento actualizado = new Evento(primero.get().getId(), primero.get().getNombre(),
                    primero.get().getFecha(), primero.get().getDireccion(), 150,
                    primero.get().getCategoria(), primero.get().getHoraIngreso(),
                    primero.get().getHoraSalida(), primero.get().isTemporadaAlta(), primero.get().getExpositor());
            servicio.actualizar(actualizado);
            System.out.println("\n== Evento #1 actualizado (capacidad a 150) ==");
            System.out.println(servicio.buscarPorId(1).get());
        }

        servicio.eliminar(4);
        System.out.println("\n== Después de eliminar el evento #4 ==");
        servicio.listar().forEach(System.out::println);

        // ---- b. orden ascendente / descendente ----
        System.out.println("\n== b. Orden ascendente por fecha ==");
        servicio.ordenarAsc().forEach(System.out::println);
        System.out.println("\n== b. Orden descendente por fecha ==");
        servicio.ordenarDesc().forEach(System.out::println);

        // ---- c. filtro por rango de fechas ----
        System.out.println("\n== c. Eventos entre 2020-01-01 y 2020-12-31 ==");
        servicio.filtrarPorRango(LocalDate.of(2020, 1, 1), LocalDate.of(2020, 12, 31)).forEach(System.out::println);

        // ---- d. capacidad máxima y mínima ----
        System.out.println("\n== d. Evento con capacidad máxima ==");
        servicio.eventoCapacidadMaxima().ifPresent(e -> System.out.println(servicio.resumenCapacidad(e)));
        System.out.println("== d. Evento con capacidad mínima ==");
        servicio.eventoCapacidadMinima().ifPresent(e -> System.out.println(servicio.resumenCapacidad(e)));

        // ---- e. estadísticas de costo ----
        System.out.println("\n== e. Estadísticas de costo ==");
        var stats = servicio.estadisticasCosto();
        System.out.printf("Promedio: %.2f | Mínimo: %.2f | Máximo: %.2f%n",
                stats.getAverage(), stats.getMin(), stats.getMax());
        System.out.println("Eventos por encima del promedio: " + servicio.cantidadSobrePromedio());

        // ---- f. día y mes con más eventos ----
        System.out.println("\n== f. Cantidad de eventos por día de la semana ==");
        System.out.println(servicio.cantidadPorDiaSemana());
        System.out.println("== f. Cantidad de eventos por mes ==");
        System.out.println(servicio.cantidadPorMes());
        servicio.diaSemanaConMasEventos().ifPresent(e ->
                System.out.println("Día con más eventos: " + e.getKey() + " (" + e.getValue() + ")"));
        servicio.mesConMasEventos().ifPresent(e ->
                System.out.println("Mes con más eventos: " + e.getKey() + " (" + e.getValue() + ")"));

        // ---- g. backup en un hilo aparte ----
        Properties props = new Properties();
        try (FileInputStream in = new FileInputStream(PROPERTIES_PATH)) {
            props.load(in);
        }
        String rutaBackup = props.getProperty("backup.path", "C:/eventos");
        System.out.println("\n== g. Iniciando backup cada 10s durante 1 minuto en " + rutaBackup + " ==");
        servicio.backup(rutaBackup);

        // ---- h. periodo 2020-Q3 ----
        String periodo = "2020-Q3";
        System.out.println("\n== h. Eventos del periodo " + periodo + " ==");
        servicio.eventosDePeriodo(periodo).forEach(System.out::println);
        System.out.println("== h. Eventos antiguos (anteriores a " + periodo + ") ==");
        servicio.eventosAntiguosA(periodo).forEach(System.out::println);
        System.out.println("== h. Eventos nuevos (posteriores a " + periodo + ") ==");
        servicio.eventosNuevosA(periodo).forEach(System.out::println);

        System.out.println("\nEsperando a que termine el backup (60s)...");
        Thread.sleep(65_000);
        System.out.println("Fin del programa.");
    }
}

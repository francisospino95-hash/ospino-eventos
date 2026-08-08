
package ospino.app;

import ospino.model.*;
import ospino.repository.EventoRepository;
import ospino.repository.MemoryRepository;
import ospino.service.BackupWorker;
import ospino.service.EventoService;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Punto 2 del enunciado: probar solo los métodos necesarios del mantenimiento
 * de eventos (usa memoria para que las pruebas sean rápidas y repetibles).
 */
public class Pruebas {

    public static void main(String[] args) throws Exception {
        EventoRepository repo = new MemoryRepository();
        EventoService servicio = new EventoService(repo);

        Expositor exp = new Expositor("EXP1", "Laura", "Torres", 3500, "laura@correo.com");

        pruebaTraslape(servicio, exp);
        pruebaPeriodos(servicio, exp);
        pruebaBackup(servicio);
        pruebaReportes(servicio);
    }

    // a. Prueba de creación de eventos y que no se puedan traslapar
    private static void pruebaTraslape(EventoService servicio, Expositor exp){
        System.out.println("== a. Prueba de traslape ==");
        Evento base = new Evento(0, "Congreso Java", LocalDate.of(2020, 7, 10), "Av. Central 100", 100,
                Categoria.PLATINUM, LocalTime.of(9, 0), LocalTime.of(12, 0), true, exp);
        servicio.crear(base);
        System.out.println("Evento base creado correctamente.");

        Evento solapado = new Evento(0, "Otro evento en el mismo horario", LocalDate.of(2020, 7, 10),
                "Av. Central 100", 50, Categoria.GOLD, LocalTime.of(10, 0), LocalTime.of(11, 0), true, exp);
        try {
            servicio.crear(solapado);
            System.out.println("ERROR: se creó un evento que debía haberse rechazado.");
        } catch (IllegalStateException ex) {
            System.out.println("Correcto, se rechazó el traslape: " + ex.getMessage());
        }
    }

    // b. Prueba de creación de eventos en varios periodos y listado por periodo
    private static void pruebaPeriodos(EventoService servicio, Expositor exp){
        System.out.println("\n== b. Prueba de periodos ==");
        servicio.crear(new Evento(0, "Evento 2019-Q4", LocalDate.of(2019, 11, 5), "Jr. Lima 200", 30,
                Categoria.SILVER, LocalTime.of(9, 0), LocalTime.of(10, 0), false, exp));
        servicio.crear(new Evento(0, "Evento 2020-Q1", LocalDate.of(2020, 2, 5), "Jr. Lima 200", 30,
                Categoria.SILVER, LocalTime.of(9, 0), LocalTime.of(10, 0), false, exp));
        servicio.crear(new Evento(0, "Evento 2020-Q3 A", LocalDate.of(2020, 8, 1), "Jr. Lima 200", 30,
                Categoria.GOLD, LocalTime.of(9, 0), LocalTime.of(10, 0), true, exp));
        servicio.crear(new Evento(0, "Evento 2020-Q3 B", LocalDate.of(2020, 9, 20), "Jr. Lima 200", 30,
                Categoria.GOLD, LocalTime.of(11, 0), LocalTime.of(12, 0), true, exp));
        servicio.crear(new Evento(0, "Evento 2021-Q1", LocalDate.of(2021, 1, 15), "Jr. Lima 200", 30,
                Categoria.PLATINUM, LocalTime.of(9, 0), LocalTime.of(10, 0), false, exp));

        for (String periodo : new String[]{"2019-Q4", "2020-Q1", "2020-Q3", "2021-Q1"}) {
            System.out.println("Eventos en " + periodo + ":");
            servicio.eventosDePeriodo(periodo).forEach(e -> System.out.println("  " + e));
        }
    }

    // c. Prueba de generación de copia de seguridad (versión corta: cada 2s, 3 veces)
    private static void pruebaBackup(EventoService servicio) throws InterruptedException {
        System.out.println("\n== c. Prueba de backup ==");
        String ruta = "C:/eventos/pruebas";
        Thread hilo = new Thread(new BackupWorker(servicio::listar, ruta, 2, 6));
        hilo.start();
        hilo.join();
        System.out.println("Backup de prueba finalizado, revisar archivos en " + ruta);
    }

    // d. Prueba de reportes (items b, c, d, e, f del punto 1)
    private static void pruebaReportes(EventoService servicio){
        System.out.println("\n== d. Prueba de reportes ==");

        System.out.println("-- Orden ascendente --");
        servicio.ordenarAsc().forEach(System.out::println);

        System.out.println("-- Orden descendente --");
        servicio.ordenarDesc().forEach(System.out::println);

        System.out.println("-- Rango 2020-01-01 a 2020-12-31 --");
        servicio.filtrarPorRango(LocalDate.of(2020, 1, 1), LocalDate.of(2020, 12, 31)).forEach(System.out::println);

        servicio.eventoCapacidadMaxima().ifPresent(e ->
                System.out.println("-- Capacidad máxima: " + servicio.resumenCapacidad(e)));
        servicio.eventoCapacidadMinima().ifPresent(e ->
                System.out.println("-- Capacidad mínima: " + servicio.resumenCapacidad(e)));

        var stats = servicio.estadisticasCosto();
        System.out.printf("-- Costo promedio: %.2f | mínimo: %.2f | máximo: %.2f%n",
                stats.getAverage(), stats.getMin(), stats.getMax());
        System.out.println("-- Eventos sobre el promedio: " + servicio.cantidadSobrePromedio());

        System.out.println("-- Cantidad por día de semana: " + servicio.cantidadPorDiaSemana());
        System.out.println("-- Cantidad por mes: " + servicio.cantidadPorMes());
        servicio.diaSemanaConMasEventos().ifPresent(e ->
                System.out.println("-- Día con más eventos: " + e.getKey() + " (" + e.getValue() + ")"));
        servicio.mesConMasEventos().ifPresent(e ->
                System.out.println("-- Mes con más eventos: " + e.getKey() + " (" + e.getValue() + ")"));
    }
}

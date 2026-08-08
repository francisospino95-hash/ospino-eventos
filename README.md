# Ospino Eventos

Sistema de gestión de eventos en Java, desarrollado como proyecto de curso. Modela
una empresa que organiza eventos tecnológicos: eventos, expositores y asistentes,
con mantenimiento completo y reportes sobre los datos.

## Características

- **CRUD completo de eventos**, con validación para que dos eventos no se traslapen
  en fecha/hora.
- **Persistencia configurable** vía `application.properties`: memoria, archivo de
  texto o base de datos SQLite (patrón Repository + Factory).
- **Reportes**: orden ascendente/descendente por fecha, filtro por rango de fechas,
  evento con capacidad máxima/mínima, estadísticas de costo (promedio/mínimo/máximo
  y cantidad sobre el promedio), día de la semana y mes con más eventos, y consultas
  por periodo trimestral (ej. `2020-Q3`, eventos antiguos/nuevos respecto a un periodo).
- **Backup automático**: un hilo aparte (`BackupWorker`) graba una copia de los
  eventos en memoria cada 10 segundos durante 1 minuto.
- **Registro de asistentes** con la regla de que un asistente solo puede inscribirse
  a un evento, respetando la capacidad del evento.

## Tecnologías

Java 25, streams y lambdas, `parallelStream` para agregaciones, `java.time`,
JDBC (SQLite embebido), hilos (`Thread`/`Runnable`).

## Estructura

```
src/ospino/
├── modelo/       Evento, Expositor, Asistente, Categoria, Ubicacion, Periodo
├── repository/   EventoRepository + implementaciones (Memory/File/Database) + Factory
├── service/      EventoService, BackupWorker, AsistenteService
└── app/          Main (demo completa), Pruebas (casos de prueba)
```

## Cómo ejecutar

1. Abre el proyecto en IntelliJ IDEA (usa el JDK 25 o superior).
2. Corre `src/ospino/app/Main.java` para ver el CRUD y todos los reportes en acción.
3. Corre `src/ospino/app/Pruebas.java` para ver las pruebas puntuales (traslapes,
   periodos, backup, reportes).

La configuración de persistencia y la ruta de backup están en
`resources/application.properties`.

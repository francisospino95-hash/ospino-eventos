
package ospino.service;

import ospino.model.Evento;
import ospino.model.Periodo;
import ospino.repository.EventoRepository;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.DoubleSummaryStatistics;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public class EventoService {

    private final EventoRepository repo;

    public EventoService(EventoRepository repo){
        this.repo = repo;
    }

    // ---------- CRUD ----------

    public Evento crear(Evento e){
        validarSinTraslape(e, -1);
        return repo.save(e);
    }

    public List<Evento> listar(){
        return repo.findAll();
    }

    public Optional<Evento> buscarPorId(int id){
        return repo.findById(id);
    }

    public boolean actualizar(Evento e){
        validarSinTraslape(e, e.getId());
        return repo.update(e);
    }

    public boolean eliminar(int id){
        return repo.deleteById(id);
    }

    private void validarSinTraslape(Evento nuevo, int idAExcluir){
        boolean traslapa = listar().stream()
                .filter(e -> e.getId() != idAExcluir)
                .anyMatch(e -> e.seSolapaCon(nuevo));
        if(traslapa){
            throw new IllegalStateException("El evento '" + nuevo.getNombre() +
                    "' se traslapa con otro evento existente en la misma fecha/hora.");
        }
    }

    // ---------- Listados ordenados y filtrados ----------

    public List<Evento> ordenarAsc(){
        return listar().stream().sorted(Comparator.comparing(Evento::getFecha)).toList();
    }

    public List<Evento> ordenarDesc(){
        return listar().stream().sorted(Comparator.comparing(Evento::getFecha).reversed()).toList();
    }

    public List<Evento> filtrarPorRango(LocalDate inicio, LocalDate fin){
        return listar().stream()
                .filter(e -> !e.getFecha().isBefore(inicio) && !e.getFecha().isAfter(fin))
                .toList();
    }

    // ---------- Capacidad máxima / mínima ----------

    public Optional<Evento> eventoCapacidadMaxima(){
        return listar().stream().max(Comparator.comparingInt(Evento::getCapacidad));
    }

    public Optional<Evento> eventoCapacidadMinima(){
        return listar().stream().min(Comparator.comparingInt(Evento::getCapacidad));
    }

    public String resumenCapacidad(Evento e){
        return String.format("%s | mes:%d | día:%d | día semana:%s | capacidad:%d",
                e.getNombre(), e.getMes(), e.getFecha().getDayOfMonth(), e.getDiaSemana(), e.getCapacidad());
    }

    // ---------- Estadísticas de costo ----------

    public DoubleSummaryStatistics estadisticasCosto(){
        return listar().parallelStream().collect(Collectors.summarizingDouble(Evento::getCosto));
    }

    public long cantidadSobrePromedio(){
        double promedio = estadisticasCosto().getAverage();
        return listar().parallelStream().filter(e -> e.getCosto() > promedio).count();
    }

    // ---------- Conteos por día / mes ----------

    public Map<DayOfWeek, Long> cantidadPorDiaSemana(){
        return listar().parallelStream()
                .collect(Collectors.groupingBy(Evento::getDiaSemana, Collectors.counting()));
    }

    public Map<Integer, Long> cantidadPorMes(){
        return listar().parallelStream()
                .collect(Collectors.groupingBy(Evento::getMes, Collectors.counting()));
    }

    public Optional<Map.Entry<DayOfWeek, Long>> diaSemanaConMasEventos(){
        return cantidadPorDiaSemana().entrySet().stream().max(Map.Entry.comparingByValue());
    }

    public Optional<Map.Entry<Integer, Long>> mesConMasEventos(){
        return cantidadPorMes().entrySet().stream().max(Map.Entry.comparingByValue());
    }

    // ---------- Periodos (trimestres) ----------

    public List<Evento> eventosDePeriodo(String periodoTexto){
        Periodo periodo = Periodo.parse(periodoTexto);
        return listar().stream().filter(e -> e.getPeriodo().equals(periodo)).toList();
    }

    public List<Evento> eventosAntiguosA(String periodoTexto){
        Periodo periodo = Periodo.parse(periodoTexto);
        return listar().stream().filter(e -> e.getPeriodo().compareTo(periodo) < 0).toList();
    }

    public List<Evento> eventosNuevosA(String periodoTexto){
        Periodo periodo = Periodo.parse(periodoTexto);
        return listar().stream().filter(e -> e.getPeriodo().compareTo(periodo) > 0).toList();
    }

    // ---------- Backup en hilo aparte ----------

    public void backup(String rutaCarpeta){
        Thread hiloBackup = new Thread(new BackupWorker(this::listar, rutaCarpeta));
        hiloBackup.setDaemon(true);
        hiloBackup.start();
    }
}

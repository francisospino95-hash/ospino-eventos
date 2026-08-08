
package ospino.service;

import ospino.model.Asistente;
import ospino.model.Evento;

import java.util.ArrayList;
import java.util.List;

/**
 * Registro simple en memoria de asistentes. Un asistente (identificado por su
 * código) solo puede estar registrado en un evento, y un evento no puede
 * recibir más asistentes que su capacidad.
 */
public class AsistenteService {

    private final EventoService eventoService;
    private final List<Asistente> registrados = new ArrayList<>();

    public AsistenteService(EventoService eventoService){
        this.eventoService = eventoService;
    }

    public synchronized Asistente registrar(Asistente asistente){
        boolean yaRegistrado = registrados.stream()
                .anyMatch(a -> a.getCodigo().equals(asistente.getCodigo()));
        if(yaRegistrado){
            throw new IllegalStateException("El asistente " + asistente.getCodigo() +
                    " ya está registrado en otro evento.");
        }

        Evento evento = eventoService.buscarPorId(asistente.getEventoId())
                .orElseThrow(() -> new IllegalArgumentException("No existe el evento " + asistente.getEventoId()));

        long inscritos = registrados.stream()
                .filter(a -> a.getEventoId() == evento.getId())
                .count();
        if(inscritos >= evento.getCapacidad()){
            throw new IllegalStateException("El evento '" + evento.getNombre() + "' ya alcanzó su capacidad máxima.");
        }

        registrados.add(asistente);
        return asistente;
    }

    public List<Asistente> listarPorEvento(int eventoId){
        return registrados.stream().filter(a -> a.getEventoId() == eventoId).toList();
    }

    public List<Asistente> listarTodos(){
        return new ArrayList<>(registrados);
    }
}

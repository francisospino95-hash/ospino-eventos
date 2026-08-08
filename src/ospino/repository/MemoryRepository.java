
package ospino.repository;

import ospino.model.Evento;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

public class MemoryRepository implements EventoRepository {
    private final List<Evento> data = new ArrayList<>();
    private final AtomicInteger secuencia = new AtomicInteger(0);

    @Override
    public synchronized Evento save(Evento e){
        Evento aGuardar = (e.getId() > 0) ? e : e.conId(secuencia.incrementAndGet());
        data.add(aGuardar);
        return aGuardar;
    }

    @Override
    public synchronized List<Evento> findAll(){
        return new ArrayList<>(data);
    }

    @Override
    public synchronized Optional<Evento> findById(int id){
        return data.stream().filter(e -> e.getId() == id).findFirst();
    }

    @Override
    public synchronized boolean update(Evento e){
        for(int i = 0; i < data.size(); i++){
            if(data.get(i).getId() == e.getId()){
                data.set(i, e);
                return true;
            }
        }
        return false;
    }

    @Override
    public synchronized boolean deleteById(int id){
        return data.removeIf(e -> e.getId() == id);
    }
}

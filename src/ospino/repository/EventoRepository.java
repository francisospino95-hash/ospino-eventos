
package ospino.repository;

import ospino.model.Evento;

import java.util.List;
import java.util.Optional;

public interface EventoRepository {
    Evento save(Evento e);
    List<Evento> findAll();
    Optional<Evento> findById(int id);
    boolean update(Evento e);
    boolean deleteById(int id);
}

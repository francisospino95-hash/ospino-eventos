
package ospino.repository;

import ospino.model.Categoria;
import ospino.model.Evento;
import ospino.model.Expositor;

import java.io.*;
import java.nio.file.Files;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Guarda cada evento como una línea de texto separada por "|" en un archivo plano.
 * No es la forma más eficiente, pero es simple y fácil de leer para el curso.
 */
public class FileRepository implements EventoRepository {

    private final File archivo;
    private final AtomicInteger secuencia = new AtomicInteger(0);

    public FileRepository(){
        this("eventos_data.txt");
    }

    public FileRepository(String ruta){
        this.archivo = new File(ruta);
        try {
            if(!archivo.exists()) archivo.createNewFile();
        } catch (IOException ex) {
            ex.printStackTrace();
        }
        // arranca la secuencia después del id más alto ya guardado
        findAll().forEach(e -> {
            if(e.getId() > secuencia.get()) secuencia.set(e.getId());
        });
    }

    private String serializar(Evento e){
        Expositor x = e.getExpositor();
        return String.join("|",
                String.valueOf(e.getId()), e.getNombre(), e.getFecha().toString(),
                e.getDireccion(), String.valueOf(e.getCapacidad()), e.getCategoria().name(),
                e.getHoraIngreso().toString(), e.getHoraSalida().toString(),
                String.valueOf(e.isTemporadaAlta()),
                x.getCodigo(), x.getNombre(), x.getApellidos(),
                String.valueOf(x.getSueldo()), x.getCorreo());
    }

    private Evento deserializar(String linea){
        String[] c = linea.split("\\|", -1);
        Expositor x = new Expositor(c[9], c[10], c[11], Double.parseDouble(c[12]), c[13]);
        return new Evento(Integer.parseInt(c[0]), c[1], LocalDate.parse(c[2]), c[3],
                Integer.parseInt(c[4]), Categoria.valueOf(c[5]),
                LocalTime.parse(c[6]), LocalTime.parse(c[7]), Boolean.parseBoolean(c[8]), x);
    }

    @Override
    public synchronized Evento save(Evento e){
        Evento aGuardar = (e.getId() > 0) ? e : e.conId(secuencia.incrementAndGet());
        try (PrintWriter pw = new PrintWriter(new FileWriter(archivo, true))) {
            pw.println(serializar(aGuardar));
        } catch (IOException ex) {
            ex.printStackTrace();
        }
        return aGuardar;
    }

    @Override
    public synchronized List<Evento> findAll(){
        List<Evento> lista = new ArrayList<>();
        try {
            List<String> lineas = Files.readAllLines(archivo.toPath());
            for(String linea : lineas){
                if(!linea.isBlank()) lista.add(deserializar(linea));
            }
        } catch (IOException ex) {
            ex.printStackTrace();
        }
        return lista;
    }

    @Override
    public synchronized Optional<Evento> findById(int id){
        return findAll().stream().filter(e -> e.getId() == id).findFirst();
    }

    @Override
    public synchronized boolean update(Evento e){
        List<Evento> lista = findAll();
        boolean encontrado = false;
        for(int i = 0; i < lista.size(); i++){
            if(lista.get(i).getId() == e.getId()){
                lista.set(i, e);
                encontrado = true;
                break;
            }
        }
        if(encontrado) reescribir(lista);
        return encontrado;
    }

    @Override
    public synchronized boolean deleteById(int id){
        List<Evento> lista = findAll();
        boolean eliminado = lista.removeIf(e -> e.getId() == id);
        if(eliminado) reescribir(lista);
        return eliminado;
    }

    private void reescribir(List<Evento> lista){
        try (PrintWriter pw = new PrintWriter(new FileWriter(archivo, false))) {
            for(Evento e : lista) pw.println(serializar(e));
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }
}

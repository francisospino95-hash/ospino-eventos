
package ospino.service;

import ospino.model.Evento;

import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.function.Supplier;

/**
 * Hilo que graba copias de seguridad de los eventos en memoria.
 * Se ejecuta cada 10 segundos y se detiene solo a los 60 segundos.
 */
public class BackupWorker implements Runnable {

    private static final DateTimeFormatter FORMATO_NOMBRE = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");

    private final Supplier<List<Evento>> fuenteDeDatos;
    private final String rutaCarpeta;
    private final int intervaloSegundos;
    private final int duracionTotalSegundos;

    public BackupWorker(Supplier<List<Evento>> fuenteDeDatos, String rutaCarpeta){
        this(fuenteDeDatos, rutaCarpeta, 10, 60);
    }

    public BackupWorker(Supplier<List<Evento>> fuenteDeDatos, String rutaCarpeta,
                         int intervaloSegundos, int duracionTotalSegundos){
        this.fuenteDeDatos = fuenteDeDatos;
        this.rutaCarpeta = rutaCarpeta;
        this.intervaloSegundos = intervaloSegundos;
        this.duracionTotalSegundos = duracionTotalSegundos;
    }

    @Override
    public void run(){
        File carpeta = new File(rutaCarpeta);
        if(!carpeta.exists()) carpeta.mkdirs();

        int repeticiones = duracionTotalSegundos / intervaloSegundos;
        for(int i = 0; i < repeticiones; i++){
            grabarCopia(carpeta);
            try {
                Thread.sleep(intervaloSegundos * 1000L);
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                return;
            }
        }
    }

    private void grabarCopia(File carpeta){
        String nombre = "evento" + LocalDateTime.now().format(FORMATO_NOMBRE) + ".txt";
        File archivo = new File(carpeta, nombre);
        try (PrintWriter pw = new PrintWriter(new FileWriter(archivo))) {
            for(Evento e : fuenteDeDatos.get()){
                pw.println(e);
            }
            System.out.println("Backup generado: " + archivo.getAbsolutePath());
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
}

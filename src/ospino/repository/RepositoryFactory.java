
package ospino.repository;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

public class RepositoryFactory {

    public static EventoRepository crear(String rutaProperties){
        Properties props = new Properties();
        try (FileInputStream in = new FileInputStream(rutaProperties)) {
            props.load(in);
        } catch (IOException ex) {
            System.out.println("No se encontró " + rutaProperties + ", se usa memoria por defecto.");
        }
        String tipo = props.getProperty("storage.type", "memory").trim().toLowerCase();

        return switch (tipo) {
            case "file" -> new FileRepository(props.getProperty("file.path", "eventos_data.txt"));
            case "database" -> new DatabaseRepository(props.getProperty("db.url", "jdbc:sqlite:eventos.db"));
            default -> new MemoryRepository();
        };
    }
}

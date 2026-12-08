import java.util.ArrayList;
import java.util.List;

public class Solicitudes {
    private final List<String> libreta = new ArrayList<>();

    public void crearSolicitud(String titulo) {
        // 1. Si no hay título, lanza IllegalArgumentException
        // 2. Guarda el título en la libreta
    }

    public int total() {
        return libreta.size();
    }
}

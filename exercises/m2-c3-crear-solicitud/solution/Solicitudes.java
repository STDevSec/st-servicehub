import java.util.ArrayList;
import java.util.List;

public class Solicitudes {
    private final List<String> libreta = new ArrayList<>();

    public void crearSolicitud(String titulo) {
        revisarTitulo(titulo);
        libreta.add(titulo);
    }

    public int total() {
        return libreta.size();
    }

    private void revisarTitulo(String titulo) {
        if (titulo == null || titulo.isBlank()) {
            throw new IllegalArgumentException("Escribe un título para continuar");
        }
    }
}

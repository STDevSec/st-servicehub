import java.util.List;

public class Caja {
    public static String cobrar(String cliente, List<Integer> precios) {
        int total = 0;
        for (int precio : precios) {
            total = total + precio;
        }

        String texto = "Cliente: " + cliente + "\n";
        texto = texto + "Platillos: " + precios.size() + "\n";
        texto = texto + "Total: $" + total;
        return texto;
    }
}

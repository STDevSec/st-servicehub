import java.util.List;

public class Cuenta {
    public static int sumar(List<Integer> precios) {
        int total = 0;
        for (int precio : precios) {
            total = total + precio;
        }
        return total;
    }
}

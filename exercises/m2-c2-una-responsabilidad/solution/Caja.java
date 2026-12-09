import java.util.List;

public class Caja {
    public static String cobrar(String cliente, List<Integer> precios) {
        int total = Cuenta.sumar(precios);
        return Ticket.escribir(cliente, precios.size(), total);
    }
}

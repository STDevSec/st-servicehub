import java.util.List;

public class Pruebas {
    public static void main(String[] args) {
        comprobar("Dos platillos", "Cliente: Ana\nPlatillos: 2\nTotal: $150",
                Caja.cobrar("Ana", List.of(90, 60)));
        comprobar("Cuenta vacía", "Cliente: Luis\nPlatillos: 0\nTotal: $0",
                Caja.cobrar("Luis", List.of()));
        System.out.println("Todas las pruebas pasaron");
    }

    private static void comprobar(String nombre, String esperado, String recibido) {
        if (!esperado.equals(recibido)) {
            System.out.println("FALLÓ: " + nombre + "\nEsperaba:\n" + esperado + "\nRecibí:\n" + recibido);
            System.exit(1);
        }
        System.out.println("Bien: " + nombre);
    }
}

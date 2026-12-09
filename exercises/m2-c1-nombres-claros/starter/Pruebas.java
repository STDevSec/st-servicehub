public class Pruebas {
    public static void main(String[] args) {
        comprobar("Hay lugar", Reservacion.aceptar(10, 5));
        comprobar("Se llena exacto", Reservacion.aceptar(15, 5));
        comprobar("Ya no caben", !Reservacion.aceptar(18, 3));
        System.out.println("Todas las pruebas pasaron");
    }

    private static void comprobar(String nombre, boolean correcto) {
        if (!correcto) {
            System.out.println("FALLÓ: " + nombre);
            System.exit(1);
        }
        System.out.println("Bien: " + nombre);
    }
}

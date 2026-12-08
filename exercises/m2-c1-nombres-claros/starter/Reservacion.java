public class Reservacion {
    public static boolean aceptar(int a, int b) {
        int c = a + b;
        if (c > 20) {
            return false;
        }
        return true;
    }
}

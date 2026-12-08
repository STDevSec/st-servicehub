public class Reservacion {
    private static final int CUPO_MAXIMO = 20;

    public static boolean aceptar(int personasSentadas, int personasNuevas) {
        int totalPersonas = personasSentadas + personasNuevas;
        return totalPersonas <= CUPO_MAXIMO;
    }
}

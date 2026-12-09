public class Pruebas {
    public static void main(String[] args) {
        Solicitudes solicitudes = new Solicitudes();

        solicitudes.crearSolicitud("No funciona mi impresora");
        comprobar("Con título se guarda", solicitudes.total() == 1);
        comprobar("Con puros espacios se rechaza", seRechaza(solicitudes, "  "));
        comprobar("Sin título se rechaza", seRechaza(solicitudes, null));
        comprobar("Lo rechazado no se guarda", solicitudes.total() == 1);
        System.out.println("Todas las pruebas pasaron");
    }

    private static boolean seRechaza(Solicitudes solicitudes, String titulo) {
        try {
            solicitudes.crearSolicitud(titulo);
            return false;
        } catch (IllegalArgumentException esperado) {
            return true;
        }
    }

    private static void comprobar(String nombre, boolean correcto) {
        if (!correcto) {
            System.out.println("FALLÓ: " + nombre);
            System.exit(1);
        }
        System.out.println("Bien: " + nombre);
    }
}

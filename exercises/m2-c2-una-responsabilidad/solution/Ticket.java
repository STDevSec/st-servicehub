public class Ticket {
    public static String escribir(String cliente, int platillos, int total) {
        return "Cliente: " + cliente + "\n"
                + "Platillos: " + platillos + "\n"
                + "Total: $" + total;
    }
}

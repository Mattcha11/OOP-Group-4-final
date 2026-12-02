/**
 * Entry point for the Java Bus and Jeepney Transportation Management System.
 */
public class Main {
    public static void main(String[] args) {
        new ConsoleUI(new RouteManager()).start();
    }
}

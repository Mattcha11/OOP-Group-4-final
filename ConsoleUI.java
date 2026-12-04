import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;

/**
 * Console menus for commuters and the system administrator.
 */
public class ConsoleUI {
    private static final String ADMIN_PASSWORD = "admin123";

    private final RouteManager manager;
    private final Scanner in = new Scanner(System.in);

    public ConsoleUI(RouteManager manager) {
        this.manager = manager;
    }

    // =====================================================
    //  MAIN MENU
    // =====================================================
    public void start() {
        try {
            runMainMenu();
        } catch (NoSuchElementException e) {
            // Happens when the input stream ends (for example Ctrl+D / Ctrl+Z).
            System.out.println("\nInput ended. Goodbye!");
        } finally {
            in.close();   // always runs, whether the program ends normally or with an error
        }
    }

    private void runMainMenu() {
        UserRole[] roles = UserRole.values();   // the menu is built from the enum
        while (true) {
            header("JAVA BUS AND JEEPNEY TRANSPORTATION MANAGEMENT SYSTEM");
            for (int i = 0; i < roles.length; i++) {
                System.out.println("  " + (i + 1) + ". " + roles[i].getLabel());
            }
            System.out.println("  0. Exit");

            int choice = readInt("Choose: ");
            if (choice == 0) {
                System.out.println("Thank you for using the system. Safe travels!");
                return;
            }
            if (choice < 1 || choice > roles.length) {
                System.out.println("Invalid choice.");
                continue;
            }
            switch (roles[choice - 1]) {
                case COMMUTER: commuterMenu(); break;
                case ADMINISTRATOR: adminLogin(); break;
            }
        }
    }

    // =====================================================
    //  COMMUTER
    // =====================================================
    private void commuterMenu() {
        while (true) {
            header("COMMUTER MENU");
            System.out.println("  1. Search routes (origin -> destination)");
            System.out.println("  2. View route stops");
            System.out.println("  3. View departure schedule");
            System.out.println("  4. Check fare");
            System.out.println("  0. Back");
            switch (readInt("Choose: ")) {
                case 1: searchRoutes(); break;
                case 2: viewStops(); break;
                case 3: viewSchedule(); break;
                case 4: checkFare(); break;
                case 0: return;
                default: System.out.println("Invalid choice.");
            }
        }
    }

    private void searchRoutes() {
        header("ROUTE SEARCH");
        TransportMode mode = askMode(true);
        String origin = readText("Origin: ");
        String destination = readText("Destination: ");

        List<Route> results = manager.search(origin, destination, mode);
        if (results.isEmpty()) {
            System.out.println("\nNo direct route found from " + origin + " to " + destination + ".");
            return;
        }

        System.out.println("\nFound " + results.size() + " direct route(s):\n");
        LocalTime now = LocalTime.now();
        for (Route r : results) {
            LocalTime next = r.nextDeparture(now);
            System.out.println(r);
            System.out.printf("      Fare: PHP %.2f | Next departure: %s%n",
                    r.computeFare(origin, destination),
                    next == null ? "none left today (first trip: "
                            + r.getDepartures().get(0).format(Route.TIME_FORMAT) + ")"
                            : next.format(Route.TIME_FORMAT));
        }

        String pick = readText("\nEnter a route ID to see its stops and schedule (or press Enter to skip): ", true);
        if (!pick.isEmpty()) {
            try {
                Route r = manager.getRoute(pick);
                if (results.contains(r)) {
                    showRouteDetails(r, origin, destination);
                } else {
                    System.out.println("That route is not in the results.");
                }
            } catch (RouteNotFoundException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    private void viewStops() {
        header("ROUTE AND STOP INFORMATION");
        Route r = pickRoute();
        if (r != null) {
            System.out.println("\n" + r);
            System.out.println("Service: " + r.getServiceDescription());
            System.out.println("\nStops in order:\n");
            System.out.print(r.buildDiagram(null, null));
        }
    }

    private void viewSchedule() {
        header("DEPARTURE SCHEDULE");
        Route r = pickRoute();
        if (r != null) {
            printSchedule(r);
        }
    }

    private void checkFare() {
        header("FARE INFORMATION");
        TransportMode mode = askMode(true);
        String origin = readText("Origin: ");
        String destination = readText("Destination: ");

        List<Route> results = manager.search(origin, destination, mode);
        if (results.isEmpty()) {
            System.out.println("\nNo direct route found, so no fare is available.");
            return;
        }
        System.out.println();
        for (Route r : results) {
            System.out.printf("%-8s %-28s PHP %.2f%n", r.getMode().getLabel(), r.getName(),
                    r.computeFare(origin, destination));
        }
    }

    private void showRouteDetails(Route r, String origin, String destination) {
        System.out.println("\n" + r);
        System.out.println("Service: " + r.getServiceDescription());
        System.out.printf("Fare from %s to %s: PHP %.2f%n%n", origin, destination,
                r.computeFare(origin, destination));
        System.out.print(r.buildDiagram(origin, destination));
        printSchedule(r);
    }

    private void printSchedule(Route r) {
        System.out.println("\nDepartures for " + r.getName() + " (from " + r.getStops().get(0) + "):");
        printDepartures(r);
    }

    /** Works with ANY Schedulable (interface), not just routes. */
    private void printDepartures(Schedulable schedule) {
        LocalTime next = schedule.nextDeparture(LocalTime.now());
        for (LocalTime t : schedule.getDepartures()) {
            System.out.println("   " + t.format(Route.TIME_FORMAT) + (t.equals(next) ? "   <-- next trip" : ""));
        }
    }

    // =====================================================
    //  ADMINISTRATOR
    // =====================================================
    private void adminLogin() {
        header("ADMINISTRATOR LOGIN");
        for (int attempt = 1; attempt <= 3; attempt++) {
            if (readText("Password: ").equals(ADMIN_PASSWORD)) {
                adminMenu();
                return;
            }
            System.out.println("Incorrect password (" + attempt + "/3).");
        }
        System.out.println("Too many failed attempts.");
    }

    private void adminMenu() {
        while (true) {
            header("ADMINISTRATOR MENU");
            System.out.println("  1. Add route");
            System.out.println("  2. View all routes");
            System.out.println("  3. Edit route");
            System.out.println("  4. Delete route");
            System.out.println("  5. Summary report");
            System.out.println("  0. Log out");
            switch (readInt("Choose: ")) {
                case 1: addRoute(); break;
                case 2: viewAllRoutes(); break;
                case 3: editRoute(); break;
                case 4: deleteRoute(); break;
                case 5: summaryReport(); break;
                case 0: return;
                default: System.out.println("Invalid choice.");
            }
        }
    }

    private void addRoute() {
        header("ADD ROUTE");
        String name = readText("Route name: ");
        TransportMode mode = askMode(false);
        List<String> stops = readStops();
        List<LocalTime> departures = readDepartures();
        double base = readDouble("Base fare (PHP, for one stop): ");
        double perStop = readDouble("Additional fare per extra stop (PHP): ");

        try {
            Route r;
            if (mode == TransportMode.BUS) {
                boolean aircon = readText("Air-conditioned? (y/n): ").equalsIgnoreCase("y");
                r = manager.addBusRoute(name, stops, departures, base, perStop, aircon);
            } else {
                r = manager.addJeepneyRoute(name, stops, departures, base, perStop);
            }
            System.out.println("\nRoute added with ID " + r.getId() + ".");
        } catch (InvalidRouteException e) {
            System.out.println("\nRoute not added: " + e.getMessage());
        }
    }

    private void viewAllRoutes() {
        header("ALL ROUTES");
        List<Route> all = manager.getAllRoutes();
        if (all.isEmpty()) {
            System.out.println("No routes recorded.");
            return;
        }
        for (Route r : all) {
            System.out.println(r);
            System.out.println("      Service: " + r.getServiceDescription());
            System.out.println("      Stops: " + String.join(" > ", r.getStops()));
            System.out.printf("      Fare: PHP %.2f base + PHP %.2f per extra stop | %d departure(s)%n",
                    r.getBaseFare(), r.getFarePerStop(), r.getDepartures().size());
        }
    }

    private void editRoute() {
        header("EDIT ROUTE");
        Route r = pickRoute();
        if (r == null) return;

        while (true) {
            System.out.println("\nEditing: " + r);
            System.out.println("  1. Name");
            System.out.println("  2. Stops");
            System.out.println("  3. Departure times");
            System.out.println("  4. Fares");
            if (r instanceof BusRoute) {
                System.out.println("  5. Toggle air-conditioning");
            }
            System.out.println("  0. Done");
            int choice = readInt("Choose: ");
            if (choice == 0) return;
            try {
                switch (choice) {
                    case 1: r.setName(readText("New name: ")); break;
                    case 2: r.setStops(readStops()); break;
                    case 3: r.setDepartures(readDepartures()); break;
                    case 4:
                        r.setFares(readDouble("Base fare (PHP): "), readDouble("Fare per extra stop (PHP): "));
                        break;
                    case 5:
                        if (r instanceof BusRoute) {
                            BusRoute bus = (BusRoute) r;
                            bus.setAirconditioned(!bus.isAirconditioned());
                            System.out.println("Air-conditioned is now: " + (bus.isAirconditioned() ? "yes" : "no"));
                            break;
                        }
                        System.out.println("Invalid choice.");
                        continue;
                    default:
                        System.out.println("Invalid choice.");
                        continue;
                }
            } catch (InvalidRouteException e) {
                System.out.println("Could not update: " + e.getMessage());
                continue;
            }
            System.out.println("Updated.");
        }
    }

    private void deleteRoute() {
        header("DELETE ROUTE");
        Route r = pickRoute();
        if (r == null) return;
        String confirm = readText("Delete \"" + r.getName() + "\"? (y/n): ");
        if (confirm.equalsIgnoreCase("y")) {
            try {
                manager.deleteRoute(r.getId());
                System.out.println("Route deleted.");
            } catch (RouteNotFoundException e) {
                System.out.println(e.getMessage());
            }
        } else {
            System.out.println("Cancelled.");
        }
    }

    private void summaryReport() {
        header("SUMMARY REPORT");
        List<Route> all = manager.getAllRoutes();
        int buses = 0, jeeps = 0, totalStops = 0, totalDepartures = 0;
        for (Route r : all) {
            if (r.getMode() == TransportMode.BUS) buses++; else jeeps++;
            totalStops += r.getStops().size();
            totalDepartures += r.getDepartures().size();
        }
        System.out.println("Total routes      : " + all.size());
        System.out.println("  Bus routes      : " + buses);
        System.out.println("  Jeepney routes  : " + jeeps);
        System.out.println("Total stop entries: " + totalStops);
        System.out.println("Total departures  : " + totalDepartures);
        if (!all.isEmpty()) {
            double avg = 0;
            for (Route r : all) avg += r.getBaseFare();
            System.out.printf("Average base fare : PHP %.2f%n", avg / all.size());
        }
    }

    // =====================================================
    //  SHARED HELPERS
    // =====================================================
    private Route pickRoute() {
        List<Route> all = manager.getAllRoutes();
        if (all.isEmpty()) {
            System.out.println("No routes available.");
            return null;
        }
        for (Route r : all) {
            System.out.println(r);
        }
        try {
            return manager.getRoute(readText("\nEnter route ID: "));
        } catch (RouteNotFoundException e) {
            System.out.println(e.getMessage());
            return null;
        }
    }

    /** Ask for a mode. If allowAny is true, the user may choose "any" (returns null). */
    private TransportMode askMode(boolean allowAny) {
        TransportMode[] modes = TransportMode.values();   // the menu is built from the enum
        while (true) {
            System.out.println("Transport mode:");
            for (int i = 0; i < modes.length; i++) {
                System.out.println("  " + (i + 1) + ". " + modes[i].getLabel());
            }
            if (allowAny) System.out.println("  " + (modes.length + 1) + ". Any");

            int c = readInt("Choose: ");
            if (c >= 1 && c <= modes.length) return modes[c - 1];
            if (allowAny && c == modes.length + 1) return null;
            System.out.println("Invalid choice.");
        }
    }

    private List<String> readStops() {
        while (true) {
            String line = readText("Stops in order, separated by commas (e.g. Batangas City, Bauan, Rosario): ");
            List<String> stops = new ArrayList<>();
            for (String s : line.split(",")) {
                if (!s.trim().isEmpty()) {
                    stops.add(s.trim());
                }
            }
            try {
                Route.validateStops(stops);   // throws InvalidRouteException if a rule is broken
                return stops;
            } catch (InvalidRouteException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    private List<LocalTime> readDepartures() {
        while (true) {
            String line = readText("Departure times (24-hour HH:mm, comma-separated, e.g. 06:00, 09:30): ");
            List<LocalTime> times = new ArrayList<>();
            try {
                for (String s : line.split(",")) {
                    if (!s.trim().isEmpty()) {
                        times.add(LocalTime.parse(s.trim().length() == 4 ? "0" + s.trim() : s.trim()));
                    }
                }
                Route.validateDepartures(times);
                Collections.sort(times);
                return times;
            } catch (DateTimeParseException e) {
                System.out.println("Invalid time format. Use HH:mm, for example 06:30.");
            } catch (InvalidRouteException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    private void header(String title) {
        System.out.println("\n==================================================");
        System.out.println(" " + title);
        System.out.println("==================================================");
    }

    private String readText(String prompt) {
        return readText(prompt, false);
    }

    private String readText(String prompt, boolean allowEmpty) {
        while (true) {
            System.out.print(prompt);
            String line = in.nextLine().trim();
            if (!line.isEmpty() || allowEmpty) return line;
            System.out.println("Input cannot be empty.");
        }
    }

    private int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Integer.parseInt(in.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a number.");
            }
        }
    }

    private double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                double v = Double.parseDouble(in.nextLine().trim());
                if (v >= 0) return v;
                System.out.println("Value cannot be negative.");
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid amount.");
            }
        }
    }
}

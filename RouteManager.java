import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Holds every route in the system and provides add / view / update /
 * delete / search operations.
 */
public class RouteManager {
    private final List<Route> routes = new ArrayList<>();

    public RouteManager() {
        try {
            loadSampleData();
        } catch (InvalidRouteException e) {
            // The built-in sample data must always be valid, so a failure here is a
            // programming error. We WRAP the original exception to keep its details.
            throw new IllegalStateException("Built-in sample data is invalid: " + e.getMessage(), e);
        }
    }

    // ---------- CRUD ----------

    public Route addBusRoute(String name, List<String> stops, List<LocalTime> departures,
                             double baseFare, double farePerStop, boolean airconditioned)
            throws InvalidRouteException {
        Route route = new BusRoute(generateId(TransportMode.BUS), name, stops, departures,
                baseFare, farePerStop, airconditioned);
        routes.add(route);
        return route;
    }

    public Route addJeepneyRoute(String name, List<String> stops, List<LocalTime> departures,
                                 double baseFare, double farePerStop)
            throws InvalidRouteException {
        Route route = new JeepneyRoute(generateId(TransportMode.JEEPNEY), name, stops, departures,
                baseFare, farePerStop);
        routes.add(route);
        return route;
    }

    public List<Route> getAllRoutes() {
        return new ArrayList<>(routes);
    }

    /** Finds a route by ID, or THROWS RouteNotFoundException if there is none. */
    public Route getRoute(String id) throws RouteNotFoundException {
        for (Route r : routes) {
            if (r.getId().equalsIgnoreCase(id.trim())) {
                return r;
            }
        }
        throw new RouteNotFoundException(id.trim());
    }

    public void deleteRoute(String id) throws RouteNotFoundException {
        routes.remove(getRoute(id));
    }

    // ---------- searching ----------

    /** Direct routes from origin to destination. mode == null means "any mode". */
    public List<Route> search(String origin, String destination, TransportMode mode) {
        List<Route> results = new ArrayList<>();
        for (Route r : routes) {
            if ((mode == null || r.getMode() == mode) && r.connects(origin, destination)) {
                results.add(r);
            }
        }
        return results;
    }

    // ---------- helpers ----------

    /** Next unused ID for the mode's prefix (checks every route, since a route's mode can be edited). */
    private String generateId(TransportMode mode) {
        String prefix = mode.getIdPrefix();
        int max = 0;
        for (Route r : routes) {
            if (r.getId().startsWith(prefix)) {
                max = Math.max(max, Integer.parseInt(r.getId().substring(prefix.length())));
            }
        }
        return prefix + (max + 1);
    }

    /** Sample Batangas routes so the system is usable right away (fares are illustrative). */
    private void loadSampleData() throws InvalidRouteException {
        addBusRoute("Batangas-Lipa Express",
                Arrays.asList("Batangas City", "Ibaan", "Lipa City", "Tanauan", "Santo Tomas"),
                times("05:00", "07:30", "10:00", "13:00", "16:00", "18:30"), 20, 12, true);

        addBusRoute("Batangas-Rosario Liner",
                Arrays.asList("Batangas City", "Bauan", "San Pascual", "Rosario", "Lipa City"),
                times("05:30", "08:00", "11:00", "14:00", "17:00"), 18, 10, false);

        addJeepneyRoute("Southern Batangas Line",
                Arrays.asList("Batangas City", "Alitagtag", "Taal", "Lemery"),
                times("06:00", "07:00", "09:00", "12:00", "15:00", "17:30"), 14, 9);

        addJeepneyRoute("Lipa-Taysan Loop",
                Arrays.asList("Lipa City", "Rosario", "Taysan"),
                times("06:30", "09:30", "12:30", "15:30", "18:00"), 13, 8);

        addJeepneyRoute("Batangas-San Pascual Jeep",
                Arrays.asList("Batangas City", "Bauan", "San Pascual"),
                times("05:45", "07:15", "10:30", "13:30", "16:30"), 13, 7);
    }

    private List<LocalTime> times(String... values) {
        List<LocalTime> list = new ArrayList<>();
        for (String v : values) {
            list.add(LocalTime.parse(v));
        }
        return list;
    }
}

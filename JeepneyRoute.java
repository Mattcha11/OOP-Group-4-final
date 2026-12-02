import java.time.LocalTime;
import java.util.List;

/**
 * INHERITANCE: a JeepneyRoute IS A Route.
 * POLYMORPHISM: its computeFare rounds differently from BusRoute's.
 */
public class JeepneyRoute extends Route {
    private static final int SEATS = 18;

    public JeepneyRoute(String id, String name, List<String> stops, List<LocalTime> departures,
                        double baseFare, double farePerStop) throws InvalidRouteException {
        super(id, name, TransportMode.JEEPNEY, stops, departures, baseFare, farePerStop);
    }

    /** Jeepney fares are rounded to the nearest PHP 0.25. */
    @Override
    public double computeFare(String origin, String destination) {
        double raw = rawFare(origin, destination);
        if (raw < 0) {
            return -1;
        }
        return Math.round(raw * 4) / 4.0;
    }

    @Override
    public String getServiceDescription() {
        return "Open-air jeepney, about " + SEATS + " passengers";
    }
}

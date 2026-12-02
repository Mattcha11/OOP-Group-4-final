import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * ABSTRACTION (abstract class): the common blueprint for every route.
 * It cannot be created directly; use BusRoute or JeepneyRoute.
 *
 * ENCAPSULATION: all fields are private and reached only through methods.
 */
public abstract class Route implements Schedulable {
    public static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("hh:mm a");

    private final String id;
    private String name;
    private final TransportMode mode;
    private List<String> stops;
    private List<LocalTime> departures;
    private double baseFare;     // fare for travelling one stop
    private double farePerStop;  // added for every extra stop travelled

    protected Route(String id, String name, TransportMode mode, List<String> stops,
                    List<LocalTime> departures, double baseFare, double farePerStop) {
        this.id = id;
        this.name = name;
        this.mode = mode;
        this.stops = new ArrayList<>(stops);
        this.departures = sortedCopy(departures);
        this.baseFare = baseFare;
        this.farePerStop = farePerStop;
    }

    // ---------- abstract methods: each subclass MUST define its own version ----------

    /** Final fare for travelling between two stops; -1 if not a valid trip. */
    public abstract double computeFare(String origin, String destination);

    /** A short description of the type of service (seating, air-conditioning, etc.). */
    public abstract String getServiceDescription();

    // ---------- getters / setters ----------
    public String getId() { return id; }
    public String getName() { return name; }
    public TransportMode getMode() { return mode; }
    public List<String> getStops() { return Collections.unmodifiableList(stops); }
    public double getBaseFare() { return baseFare; }
    public double getFarePerStop() { return farePerStop; }

    public void setName(String name) { this.name = name; }
    public void setStops(List<String> stops) { this.stops = new ArrayList<>(stops); }
    public void setDepartures(List<LocalTime> departures) { this.departures = sortedCopy(departures); }

    public void setFares(double baseFare, double farePerStop) {
        this.baseFare = baseFare;
        this.farePerStop = farePerStop;
    }

    // ---------- Schedulable (interface) ----------
    @Override
    public List<LocalTime> getDepartures() {
        return Collections.unmodifiableList(departures);
    }

    @Override
    public LocalTime nextDeparture(LocalTime now) {
        for (LocalTime t : departures) {
            if (t.isAfter(now)) {
                return t;
            }
        }
        return null;
    }

    // ---------- shared route logic (inherited by every subclass) ----------

    /** Position of a stop in this route (case-insensitive), or -1 if not found. */
    public int indexOfStop(String stopName) {
        for (int i = 0; i < stops.size(); i++) {
            if (stops.get(i).equalsIgnoreCase(stopName.trim())) {
                return i;
            }
        }
        return -1;
    }

    /** True if this route goes directly from origin to destination (in that order). */
    public boolean connects(String origin, String destination) {
        int from = indexOfStop(origin);
        int to = indexOfStop(destination);
        return from >= 0 && to > from;
    }

    /** Distance-based fare before any vehicle-specific rules; -1 if not a valid trip. */
    protected double rawFare(String origin, String destination) {
        if (!connects(origin, destination)) {
            return -1;
        }
        int stopsTravelled = indexOfStop(destination) - indexOfStop(origin);
        return baseFare + farePerStop * (stopsTravelled - 1);
    }

    /** A simple text diagram of the stops. Pass null/null for a plain diagram. */
    public String buildDiagram(String origin, String destination) {
        int from = origin == null ? -1 : indexOfStop(origin);
        int to = destination == null ? -1 : indexOfStop(destination);

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < stops.size(); i++) {
            String marker = "";
            if (i == from) marker = "<< BOARD HERE";
            else if (i == to) marker = "<< GET OFF HERE";

            sb.append(String.format("   (%s) %-18s %s%n", (i == from || i == to) ? "*" : "o",
                    stops.get(i), marker));
            if (i < stops.size() - 1) {
                boolean segmentOnTrip = from >= 0 && to >= 0 && i >= from && i < to;
                sb.append(segmentOnTrip ? "    ||\n" : "    |\n");
            }
        }
        return sb.toString();
    }

    public String getTerminals() {
        return stops.get(0) + " -> " + stops.get(stops.size() - 1);
    }

    private static List<LocalTime> sortedCopy(List<LocalTime> times) {
        List<LocalTime> sorted = new ArrayList<>(times);
        Collections.sort(sorted);
        return sorted;
    }

    @Override
    public String toString() {
        return String.format("[%s] %-8s %s (%s)", id, mode.getLabel(), name, getTerminals());
    }
}

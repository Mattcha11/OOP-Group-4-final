import java.time.LocalTime;
import java.util.List;

/**
 * INHERITANCE: a BusRoute IS A Route.
 * POLYMORPHISM: it overrides computeFare, getServiceDescription and toString.
 */
public class BusRoute extends Route {
    private static final double AIRCON_SURCHARGE = 0.20;  // 20% extra
    private static final int SEATS = 50;

    private boolean airconditioned;

    public BusRoute(String id, String name, List<String> stops, List<LocalTime> departures,
                    double baseFare, double farePerStop, boolean airconditioned)
            throws InvalidRouteException {
        super(id, name, TransportMode.BUS, stops, departures, baseFare, farePerStop);
        this.airconditioned = airconditioned;
    }

    public boolean isAirconditioned() { return airconditioned; }
    public void setAirconditioned(boolean airconditioned) { this.airconditioned = airconditioned; }

    /** Bus fares add an air-con surcharge and are rounded UP to the next whole peso. */
    @Override
    public double computeFare(String origin, String destination) {
        double raw = rawFare(origin, destination);
        if (raw < 0) {
            return -1;
        }
        double total = airconditioned ? raw * (1 + AIRCON_SURCHARGE) : raw;
        return Math.ceil(total);
    }

    @Override
    public String getServiceDescription() {
        return (airconditioned ? "Air-conditioned" : "Ordinary") + " bus, about " + SEATS + " seats";
    }

    @Override
    public String toString() {
        return super.toString() + (airconditioned ? " [A/C]" : "");
    }
}

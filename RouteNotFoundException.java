/**
 * EXCEPTION HANDLING (custom checked exception):
 * thrown when a route ID does not exist in the system.
 */
public class RouteNotFoundException extends Exception {
    private final String routeId;

    public RouteNotFoundException(String routeId) {
        super("Route \"" + routeId + "\" was not found.");
        this.routeId = routeId;
    }

    public String getRouteId() {
        return routeId;
    }
}

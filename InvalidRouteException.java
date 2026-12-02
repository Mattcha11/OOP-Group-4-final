/**
 * EXCEPTION HANDLING (custom checked exception):
 * thrown when route data breaks a rule, for example fewer than two stops
 * or a negative fare. Because it is "checked", the compiler forces every
 * caller to either catch it or declare it with "throws".
 */
public class InvalidRouteException extends Exception {
    public InvalidRouteException(String message) {
        super(message);
    }
}

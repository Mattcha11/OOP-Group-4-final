/**
 * The kinds of public transportation the system supports.
 */
public enum TransportMode {
    BUS("Bus", "B"),
    JEEPNEY("Jeepney", "J");

    private final String label;
    private final String idPrefix;

    TransportMode(String label, String idPrefix) {
        this.label = label;
        this.idPrefix = idPrefix;
    }

    public String getLabel() {
        return label;
    }

    public String getIdPrefix() {
        return idPrefix;
    }

    @Override
    public String toString() {
        return label;
    }
}

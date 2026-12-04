
public enum UserRole {
    COMMUTER("Commuter"),
    ADMINISTRATOR("Administrator");

    private final String label;

    UserRole(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    @Override
    public String toString() {
        return label;
    }
}

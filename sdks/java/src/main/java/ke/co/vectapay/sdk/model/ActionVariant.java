package ke.co.vectapay.sdk.model;

/** Visual/semantic weight of a {@link ResourceAction} — mirrors a button variant, not payment state. */
public enum ActionVariant {
    DEFAULT("default"),
    DESTRUCTIVE("destructive");

    private final String wireValue;

    ActionVariant(String wireValue) {
        this.wireValue = wireValue;
    }

    public static ActionVariant fromWire(String value) {
        for (ActionVariant v : values()) {
            if (v.wireValue.equals(value)) return v;
        }
        throw new IllegalArgumentException("Unknown ActionVariant: " + value);
    }

    public String wireValue() {
        return wireValue;
    }
}

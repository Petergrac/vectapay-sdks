package ke.co.vectapay.sdk.json;

/** The JSON {@code null} literal. A singleton — compare with {@code ==} or {@code instanceof}. */
public final class JsonNull implements JsonValue {
    public static final JsonNull INSTANCE = new JsonNull();

    private JsonNull() {
    }

    @Override
    public String toString() {
        return "null";
    }
}

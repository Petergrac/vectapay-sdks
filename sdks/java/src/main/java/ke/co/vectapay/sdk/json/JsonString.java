package ke.co.vectapay.sdk.json;

/** A JSON string value. */
public final class JsonString implements JsonValue {
    public final String value;

    public JsonString(String value) {
        this.value = value;
    }

    @Override
    public String toString() {
        return value;
    }
}

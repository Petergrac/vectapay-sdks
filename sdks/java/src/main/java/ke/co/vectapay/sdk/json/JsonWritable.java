package ke.co.vectapay.sdk.json;

/**
 * Implemented by request-body types that know how to describe themselves as a plain JSON-shaped
 * structure ({@code Map<String, Object>}, {@code List<Object>}, {@code String}, {@code Number},
 * {@code Boolean}, {@code JsonValue}, or {@code null}) for {@link JsonWriter} to serialize.
 */
public interface JsonWritable {
    Object toJson();
}

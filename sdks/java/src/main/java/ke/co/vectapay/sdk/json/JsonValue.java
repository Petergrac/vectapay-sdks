package ke.co.vectapay.sdk.json;

/**
 * A parsed JSON value. This is a minimal tree scoped to exactly what the VectaPay SDK needs to
 * read and write — not a general-purpose JSON library.
 */
public sealed interface JsonValue permits JsonObject, JsonArray, JsonString, JsonNumber, JsonBoolean, JsonNull {
}

package ke.co.vectapay.sdk.errors;

import ke.co.vectapay.sdk.json.JsonArray;
import ke.co.vectapay.sdk.json.JsonObject;
import ke.co.vectapay.sdk.json.JsonString;
import ke.co.vectapay.sdk.json.JsonValue;
import java.util.List;

/** 400/422 — the request itself is invalid. {@link #getDetails()} holds field-level messages when the backend returns an array. */
public class ValidationError extends VectaPayError {
    public ValidationError(String message, int statusCode, JsonValue response) {
        super(message, statusCode, response);
    }

    public List<String> getDetails() {
        if (getResponse() instanceof JsonObject obj && obj.get("message") instanceof JsonArray arr) {
            return arr.items().stream()
                .map(v -> v instanceof JsonString s ? s.value : v.toString())
                .toList();
        }
        return null;
    }
}

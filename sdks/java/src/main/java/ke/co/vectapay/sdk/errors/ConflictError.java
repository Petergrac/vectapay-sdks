package ke.co.vectapay.sdk.errors;

import ke.co.vectapay.sdk.json.JsonValue;

/** 409 — most often a repeated {@code idempotencyKey}; the original result is on {@link #getResponse()}, not a new payment. */
public class ConflictError extends VectaPayError {
    public ConflictError(String message, int statusCode, JsonValue response) {
        super(message, statusCode, response);
    }
}

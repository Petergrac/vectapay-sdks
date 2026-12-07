package ke.co.vectapay.sdk.errors;

import ke.co.vectapay.sdk.json.JsonValue;

/** 404 — no resource exists at that id. */
public class NotFoundError extends VectaPayError {
    public NotFoundError(String message, int statusCode, JsonValue response) {
        super(message, statusCode, response);
    }
}

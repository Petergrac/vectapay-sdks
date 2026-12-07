package ke.co.vectapay.sdk.errors;

import ke.co.vectapay.sdk.json.JsonValue;

/** 403 — the API key is valid but not permitted to perform this action. */
public class PermissionError extends VectaPayError {
    public PermissionError(String message, int statusCode, JsonValue response) {
        super(message, statusCode, response);
    }
}

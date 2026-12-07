package ke.co.vectapay.sdk.errors;

import ke.co.vectapay.sdk.json.JsonValue;

/** 401 — the API key is missing, invalid, or revoked. */
public class AuthenticationError extends VectaPayError {
    public AuthenticationError(String message, int statusCode, JsonValue response) {
        super(message, statusCode, response);
    }
}

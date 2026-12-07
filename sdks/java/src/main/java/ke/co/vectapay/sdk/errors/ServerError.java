package ke.co.vectapay.sdk.errors;

import ke.co.vectapay.sdk.json.JsonValue;

/** 5xx — something went wrong on the backend. Safe to retry (the SDK already does, up to {@code maxRetries}). */
public class ServerError extends VectaPayError {
    public ServerError(String message, int statusCode, JsonValue response) {
        super(message, statusCode, response);
    }
}

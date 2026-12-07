package ke.co.vectapay.sdk.errors;

import ke.co.vectapay.sdk.json.JsonObject;
import ke.co.vectapay.sdk.json.JsonString;
import ke.co.vectapay.sdk.json.JsonValue;

/**
 * Base type for every error this SDK throws. Unchecked ({@code RuntimeException}) rather than a
 * checked exception: callers of a payments SDK need to handle many call sites, and forcing a
 * {@code try/catch} (or a {@code throws} declaration) on every one of them — as a checked
 * exception would — is more ceremony than value for the common case of "log it and let it
 * propagate." Callers who do want to branch on the failure still can, via {@code instanceof} on
 * the subclasses below (mirroring the TS SDK's error subclass dispatch by HTTP status code).
 */
public class VectaPayError extends RuntimeException {
    private final int statusCode;
    private final transient JsonValue response;

    public VectaPayError(String message, int statusCode, JsonValue response) {
        super(message);
        this.statusCode = statusCode;
        this.response = response;
    }

    /** The HTTP status code, or {@code 0} if no response was received at all. */
    public int getStatusCode() {
        return statusCode;
    }

    /** The parsed response body, if one was received. */
    public JsonValue getResponse() {
        return response;
    }

    /** Dispatches to the right subclass for an HTTP error response, exactly as the TS SDK does. */
    public static VectaPayError fromResponse(int statusCode, JsonValue body, String retryAfterHeader) {
        String message = extractMessage(body, statusCode);
        return switch (statusCode) {
            case 400, 422 -> new ValidationError(message, statusCode, body);
            case 401 -> new AuthenticationError(message, statusCode, body);
            case 403 -> new PermissionError(message, statusCode, body);
            case 404 -> new NotFoundError(message, statusCode, body);
            case 409 -> new ConflictError(message, statusCode, body);
            case 429 -> new RateLimitError(message, statusCode, body, retryAfterHeader);
            default -> statusCode >= 500
                ? new ServerError(message, statusCode, body)
                : new VectaPayError(message, statusCode, body);
        };
    }

    /** No HTTP response was received at all before the client-side timeout elapsed. */
    public static VectaPayError timeout(long timeoutMs) {
        return new TimeoutError("Request timed out after " + timeoutMs + "ms");
    }

    /** No HTTP response was received at all (offline, DNS failure, connection reset, etc.). */
    public static VectaPayError network(String message) {
        return new NetworkError(
            message == null || message.isBlank() ? "Network error — check your internet connection" : message);
    }

    private static String extractMessage(JsonValue body, int statusCode) {
        if (body instanceof JsonObject obj) {
            JsonValue message = obj.get("message");
            if (message instanceof JsonString s) {
                return s.value;
            }
        }
        return "Request failed with status " + statusCode;
    }
}

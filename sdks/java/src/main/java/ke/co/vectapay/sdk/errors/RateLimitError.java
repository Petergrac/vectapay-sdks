package ke.co.vectapay.sdk.errors;

import ke.co.vectapay.sdk.json.JsonValue;

/** 429 — too many requests. {@link #getRetryAfterSeconds()} exposes the {@code Retry-After} header when present. */
public class RateLimitError extends VectaPayError {
    private final String retryAfterHeader;

    public RateLimitError(String message, int statusCode, JsonValue response, String retryAfterHeader) {
        super(message, statusCode, response);
        this.retryAfterHeader = retryAfterHeader;
    }

    public Integer getRetryAfterSeconds() {
        if (retryAfterHeader == null) return null;
        try {
            return Integer.valueOf(retryAfterHeader.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}

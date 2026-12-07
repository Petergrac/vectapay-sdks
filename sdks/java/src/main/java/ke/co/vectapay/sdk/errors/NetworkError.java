package ke.co.vectapay.sdk.errors;

/** Status code {@code 0} — no HTTP response was received at all (offline, DNS failure, connection reset). */
public class NetworkError extends VectaPayError {
    public NetworkError(String message) {
        super(message, 0, null);
    }
}

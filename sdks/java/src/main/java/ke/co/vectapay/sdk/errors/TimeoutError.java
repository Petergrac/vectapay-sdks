package ke.co.vectapay.sdk.errors;

/** The request did not complete before the client-side timeout elapsed. A kind of {@link NetworkError}. */
public class TimeoutError extends NetworkError {
    public TimeoutError(String message) {
        super(message);
    }
}

package ke.co.vectapay.sdk.webhooks;

/** One failure taxonomy across every provider. */
public enum FailureCode {
    CUSTOMER_CANCELLED,
    CUSTOMER_TIMEOUT,
    INSUFFICIENT_FUNDS,
    INVALID_ACCOUNT,
    INVALID_AMOUNT,
    LIMIT_EXCEEDED,
    DUPLICATE_PAYMENT,
    PROVIDER_UNAVAILABLE,
    PROVIDER_REJECTED,
    AUTHENTICATION_FAILED,
    NETWORK_TIMEOUT,
    UNKNOWN;

    public static FailureCode fromWire(String value) {
        try {
            return valueOf(value);
        } catch (IllegalArgumentException e) {
            return UNKNOWN;
        }
    }

    public String wireValue() {
        return name();
    }
}

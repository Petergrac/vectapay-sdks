package ke.co.vectapay.sdk.model;

/** The lifecycle status of a payment as exposed to API callers. */
public enum PublicPaymentStatus {
    INITIATED,
    SUCCESS,
    PENDING,
    FAILED,
    CANCELLED;

    public static PublicPaymentStatus fromWire(String value) {
        return valueOf(value);
    }

    public String wireValue() {
        return name();
    }
}

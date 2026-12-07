package ke.co.vectapay.sdk.model;

/** How a payment reached (or left) the platform. */
public enum PaymentType {
    STK_PUSH,
    C2B_PAYBILL,
    C2B_TILL,
    B2C;

    public static PaymentType fromWire(String value) {
        return valueOf(value);
    }

    public String wireValue() {
        return name();
    }
}

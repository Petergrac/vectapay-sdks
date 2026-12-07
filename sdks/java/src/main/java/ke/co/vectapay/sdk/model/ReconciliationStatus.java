package ke.co.vectapay.sdk.model;

/** Whether an inbound C2B payment has been matched to an invoice/order. */
public enum ReconciliationStatus {
    MATCHED,
    UNMATCHED,
    DISPUTED,
    REFUNDED;

    public static ReconciliationStatus fromWire(String value) {
        return valueOf(value);
    }

    public String wireValue() {
        return name();
    }
}

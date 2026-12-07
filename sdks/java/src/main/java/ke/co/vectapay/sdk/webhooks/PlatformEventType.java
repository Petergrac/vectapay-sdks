package ke.co.vectapay.sdk.webhooks;

/**
 * The canonical outbox/webhook event catalogue. Past tense throughout: an event names something
 * that already happened.
 */
public enum PlatformEventType {
    PAYMENT_INITIATED("payment.initiated"),
    PAYMENT_PENDING("payment.pending"),
    PAYMENT_SUCCEEDED("payment.succeeded"),
    PAYMENT_FAILED("payment.failed"),
    PAYMENT_CANCELLED("payment.cancelled"),
    PAYMENT_EXPIRED("payment.expired"),
    PAYMENT_REVERSED("payment.reversed"),
    PAYMENT_REFUNDED("payment.refunded"),
    PAYMENT_DISPUTED("payment.disputed"),
    PAYMENT_LATE_SUCCESS("payment.late_success"),

    EXPECTED_PAYMENT_SETTLED("expected_payment.settled"),

    PAYOUT_QUEUED("payout.queued"),
    PAYOUT_APPROVED("payout.approved"),
    PAYOUT_SENT("payout.sent"),
    PAYOUT_COMPLETED("payout.completed"),
    PAYOUT_FAILED("payout.failed"),

    SUBSCRIPTION_CREATED("subscription.created"),
    SUBSCRIPTION_ACTIVATED("subscription.activated"),
    SUBSCRIPTION_CHARGE_SUCCEEDED("subscription.charge_succeeded"),
    SUBSCRIPTION_CHARGE_FAILED("subscription.charge_failed"),
    SUBSCRIPTION_RETRY_SCHEDULED("subscription.retry_scheduled"),
    SUBSCRIPTION_DUNNING_STARTED("subscription.dunning_started"),
    SUBSCRIPTION_DUNNING_EXHAUSTED("subscription.dunning_exhausted"),
    SUBSCRIPTION_PAUSED("subscription.paused"),
    SUBSCRIPTION_RESUMED("subscription.resumed"),
    SUBSCRIPTION_CANCELED("subscription.canceled"),
    SUBSCRIPTION_EXPIRED("subscription.expired"),
    SUBSCRIPTION_INITIATED("subscription.initiated"),
    SUBSCRIPTION_PLAN_CHANGED("subscription.plan_changed"),
    SUBSCRIPTION_BILLING_DATE_CHANGED("subscription.billing_date_changed"),
    SUBSCRIPTION_END_SCHEDULED("subscription.end_scheduled"),
    SUBSCRIPTION_END_CLEARED("subscription.end_cleared"),
    SUBSCRIPTION_STANDING_ORDER_REJECTED("subscription.standing_order_rejected"),

    PROVIDER_ACCOUNT_CONNECTED("provider_account.connected"),
    PROVIDER_ACCOUNT_FAILING("provider_account.failing"),
    BALANCE_LOW("balance.low"),

    BILLING_RENEWAL_NOTICE("billing.renewal_notice"),
    BILLING_PAST_DUE_NOTICE("billing.past_due_notice"),

    BUSINESS_STATUS_CHANGED("business.status_changed");

    private final String wireValue;

    PlatformEventType(String wireValue) {
        this.wireValue = wireValue;
    }

    public static PlatformEventType fromWire(String value) {
        for (PlatformEventType type : values()) {
            if (type.wireValue.equals(value)) return type;
        }
        throw new IllegalArgumentException("Unknown PlatformEventType: " + value);
    }

    public String wireValue() {
        return wireValue;
    }

    @Override
    public String toString() {
        return wireValue;
    }
}

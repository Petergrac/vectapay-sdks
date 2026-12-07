package ke.co.vectapay.sdk.webhooks;

import ke.co.vectapay.sdk.json.JsonModel;
import ke.co.vectapay.sdk.json.JsonObject;

/**
 * The payload delivered to your webhook URL. {@link #type()} is one of {@link PlatformEventType}'s
 * {@code PAYMENT_*} or {@code SUBSCRIPTION_*} members — the subscription variants carry a
 * different {@code data} shape than {@link WebhookEventData}, so check {@link #type()} before
 * reading {@link #data()} fields.
 */
public final class WebhookEvent extends JsonModel {
    public WebhookEvent(JsonObject json) {
        super(json);
    }

    public String id() {
        return getString("id");
    }

    public PlatformEventType type() {
        return getEnum("type", PlatformEventType::fromWire);
    }

    /** {@code "test"} for test-mode activity, {@code "live"} for real money. */
    public String environment() {
        return getString("environment");
    }

    public String createdAt() {
        return getString("createdAt");
    }

    public WebhookEventData data() {
        JsonObject obj = getObject("data");
        return obj == null ? null : new WebhookEventData(obj);
    }

    public Boolean test() {
        return getBoolean("test");
    }

    public Boolean manualRetry() {
        return getBoolean("manualRetry");
    }
}

package ke.co.vectapay.sdk.webhooks;

import ke.co.vectapay.sdk.json.JsonModel;
import ke.co.vectapay.sdk.json.JsonObject;
import ke.co.vectapay.sdk.money.MoneyDto;
import java.util.Map;

public final class WebhookEventData extends JsonModel {
    public WebhookEventData(JsonObject json) {
        super(json);
    }

    public String paymentId() {
        return getString("paymentId");
    }

    /** The payment's status at the time this event fired, e.g. {@code "SUCCESS"}. */
    public String status() {
        return getString("status");
    }

    public Direction direction() {
        return getEnum("direction", Direction::fromWire);
    }

    public MoneyDto amount() {
        JsonObject obj = getObject("amount");
        return obj == null ? null : new MoneyDto(obj);
    }

    public String method() {
        return getString("method");
    }

    public String provider() {
        return getString("provider");
    }

    public String reference() {
        return getString("reference");
    }

    public Customer customer() {
        JsonObject obj = getObject("customer");
        return obj == null ? null : new Customer(obj);
    }

    public String completedAt() {
        return getString("completedAt");
    }

    public Failure failure() {
        JsonObject obj = getObject("failure");
        return obj == null ? null : new Failure(obj);
    }

    public Map<String, Object> metadata() {
        return getMetadata("metadata");
    }

    public Map<String, Object> providerDetails() {
        return getMetadata("providerDetails");
    }

    public enum Direction {
        INBOUND("inbound"),
        OUTBOUND("outbound");

        private final String wireValue;

        Direction(String wireValue) {
            this.wireValue = wireValue;
        }

        public static Direction fromWire(String value) {
            for (Direction d : values()) {
                if (d.wireValue.equals(value)) return d;
            }
            throw new IllegalArgumentException("Unknown direction: " + value);
        }
    }

    public static final class Customer extends JsonModel {
        public Customer(JsonObject json) {
            super(json);
        }

        public String phone() {
            return getString("phone");
        }

        public String email() {
            return getString("email");
        }
    }

    public static final class Failure extends JsonModel {
        public Failure(JsonObject json) {
            super(json);
        }

        public FailureCode code() {
            return getEnum("code", FailureCode::fromWire);
        }

        public String message() {
            return getString("message");
        }
    }
}

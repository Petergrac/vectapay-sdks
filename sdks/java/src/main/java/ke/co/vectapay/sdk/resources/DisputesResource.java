package ke.co.vectapay.sdk.resources;

import ke.co.vectapay.sdk.json.JsonModel;
import ke.co.vectapay.sdk.json.JsonObject;
import ke.co.vectapay.sdk.json.JsonValue;
import ke.co.vectapay.sdk.money.MoneyDto;
import ke.co.vectapay.sdk.pagination.ItemsPage;
import ke.co.vectapay.sdk.transport.HttpTransport;
import ke.co.vectapay.sdk.transport.QueryStrings;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

/** Read payment disputes (Paystack). */
public final class DisputesResource {
    private final HttpTransport http;

    public DisputesResource(HttpTransport http) {
        this.http = http;
    }

    public ItemsPage<DisputeResponseDto> list(ListDisputesParams params) {
        String query = QueryStrings.build(params == null ? Map.of() : params.toQueryMap());
        JsonValue result = http.requestWithRetry("GET", "/disputes" + query, null);
        return new ItemsPage<>((JsonObject) result, DisputeResponseDto::new);
    }

    public ItemsPage<DisputeResponseDto> list() {
        return list(null);
    }

    public DisputeResponseDto get(String disputeId) {
        JsonValue result = http.requestWithRetry("GET", "/disputes/" + urlEncode(disputeId), null);
        return new DisputeResponseDto((JsonObject) result);
    }

    private static String urlEncode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    public enum DisputeStatus {
        OPEN,
        RESOLVED;

        public static DisputeStatus fromWire(String value) {
            return valueOf(value);
        }

        public String wireValue() {
            return name();
        }
    }

    public static final class ListDisputesParams {
        private Integer page;
        private Integer pageSize;
        private DisputeStatus status;

        public ListDisputesParams page(Integer page) {
            this.page = page;
            return this;
        }

        public ListDisputesParams pageSize(Integer pageSize) {
            this.pageSize = pageSize;
            return this;
        }

        public ListDisputesParams status(DisputeStatus status) {
            this.status = status;
            return this;
        }

        Map<String, Object> toQueryMap() {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("page", page);
            map.put("pageSize", pageSize);
            map.put("status", status == null ? null : status.wireValue());
            return map;
        }
    }

    public static final class DisputeResponseDto extends JsonModel {
        public DisputeResponseDto(JsonObject json) {
            super(json);
        }

        public String id() {
            return getString("id");
        }

        public String paymentId() {
            return getString("paymentId");
        }

        public String paymentReference() {
            return getString("paymentReference");
        }

        public String provider() {
            return getString("provider");
        }

        public DisputeStatus status() {
            return getEnum("status", DisputeStatus::fromWire);
        }

        /** The provider's own status string, before mapping to {@link #status()}. */
        public String rawStatus() {
            return getString("rawStatus");
        }

        public String reason() {
            return getString("reason");
        }

        public MoneyDto amount() {
            JsonObject obj = getObject("amount");
            return obj == null ? null : new MoneyDto(obj);
        }

        public String evidenceDueAt() {
            return getString("evidenceDueAt");
        }

        public String resolvedAt() {
            return getString("resolvedAt");
        }

        public String createdAt() {
            return getString("createdAt");
        }

        public String updatedAt() {
            return getString("updatedAt");
        }
    }
}

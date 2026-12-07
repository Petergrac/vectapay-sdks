package ke.co.vectapay.sdk.resources;

import ke.co.vectapay.sdk.json.JsonModel;
import ke.co.vectapay.sdk.json.JsonObject;
import ke.co.vectapay.sdk.json.JsonValue;
import ke.co.vectapay.sdk.pagination.ItemsPage;
import ke.co.vectapay.sdk.transport.HttpTransport;
import ke.co.vectapay.sdk.transport.QueryStrings;
import java.util.LinkedHashMap;
import java.util.Map;

/** Read the outbox event log. */
public final class EventLogResource {
    private final HttpTransport http;

    public EventLogResource(HttpTransport http) {
        this.http = http;
    }

    public ItemsPage<EventLogItemDto> list(ListEventLogParams params) {
        String query = QueryStrings.build(params == null ? Map.of() : params.toQueryMap());
        JsonValue result = http.requestWithRetry("GET", "/events" + query, null);
        return new ItemsPage<>((JsonObject) result, EventLogItemDto::new);
    }

    public ItemsPage<EventLogItemDto> list() {
        return list(null);
    }

    public enum OutboxStatus {
        PENDING,
        PUBLISHING,
        PUBLISHED,
        FAILED;

        public static OutboxStatus fromWire(String value) {
            return valueOf(value);
        }

        public String wireValue() {
            return name();
        }
    }

    public static final class ListEventLogParams {
        private Integer page;
        private Integer pageSize;
        private String eventType;

        public ListEventLogParams page(Integer page) {
            this.page = page;
            return this;
        }

        public ListEventLogParams pageSize(Integer pageSize) {
            this.pageSize = pageSize;
            return this;
        }

        public ListEventLogParams eventType(String eventType) {
            this.eventType = eventType;
            return this;
        }

        Map<String, Object> toQueryMap() {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("page", page);
            map.put("pageSize", pageSize);
            map.put("eventType", eventType);
            return map;
        }
    }

    public static final class EventLogItemDto extends JsonModel {
        public EventLogItemDto(JsonObject json) {
            super(json);
        }

        public String id() {
            return getString("id");
        }

        public String aggregateType() {
            return getString("aggregateType");
        }

        public String aggregateId() {
            return getString("aggregateId");
        }

        public String eventType() {
            return getString("eventType");
        }

        public OutboxStatus status() {
            return getEnum("status", OutboxStatus::fromWire);
        }

        public Map<String, Object> payload() {
            return getMetadata("payload");
        }

        public int attempts() {
            return getIntValue("attempts");
        }

        public String lastError() {
            return getString("lastError");
        }

        public String createdAt() {
            return getString("createdAt");
        }

        public String publishedAt() {
            return getString("publishedAt");
        }
    }
}

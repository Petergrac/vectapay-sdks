package ke.co.vectapay.sdk.resources;

import ke.co.vectapay.sdk.json.JsonModel;
import ke.co.vectapay.sdk.json.JsonObject;
import ke.co.vectapay.sdk.json.JsonValue;
import ke.co.vectapay.sdk.money.Money;
import ke.co.vectapay.sdk.money.MoneyDto;
import ke.co.vectapay.sdk.pagination.OffsetPage;
import ke.co.vectapay.sdk.pagination.Pagination;
import ke.co.vectapay.sdk.transport.HttpTransport;
import ke.co.vectapay.sdk.transport.QueryStrings;
import ke.co.vectapay.sdk.transport.RequestBody;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.IntFunction;

/** Pre-declare orders and invoices so incoming Paybill/Till payments match automatically. */
public final class ExpectedPaymentsResource {
    private final HttpTransport http;

    public ExpectedPaymentsResource(HttpTransport http) {
        this.http = http;
    }

    public ExpectedPaymentSummaryDto create(CreateExpectedPaymentRequest request) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("providerAccountId", request.providerAccountId);
        body.put("reference", request.reference);
        body.put("amount", request.amount.toDecimalUnitDecimal());
        body.put("description", request.description);
        body.put("customerName", request.customerName);
        body.put("customerPhone", request.customerPhone);
        JsonValue result = http.requestWithRetry("POST", "/expected-payments", RequestBody.json(body));
        return new ExpectedPaymentSummaryDto((JsonObject) result);
    }

    public OffsetPage<ExpectedPaymentSummaryDto> list(ListExpectedPaymentsParams params) {
        String query = QueryStrings.build(params == null ? Map.of() : params.toQueryMap());
        JsonValue result = http.requestWithRetry("GET", "/expected-payments" + query, null);
        return new OffsetPage<>((JsonObject) result, ExpectedPaymentSummaryDto::new);
    }

    public OffsetPage<ExpectedPaymentSummaryDto> list() {
        return list(new ListExpectedPaymentsParams());
    }

    /** Iterates every expected payment matching {@code params}, fetching pages as needed. */
    public Iterator<ExpectedPaymentSummaryDto> listIterator(ListExpectedPaymentsParams params) {
        IntFunction<OffsetPage<ExpectedPaymentSummaryDto>> fetchPage = page -> {
            ListExpectedPaymentsParams withPage =
                params == null ? new ListExpectedPaymentsParams() : params.copy();
            withPage.page(page);
            return list(withPage);
        };
        return Pagination.iterateOffsetPages(fetchPage);
    }

    public Iterator<ExpectedPaymentSummaryDto> listIterator() {
        return listIterator(new ListExpectedPaymentsParams());
    }

    public ExpectedPaymentDetailDto get(String expectedPaymentId) {
        JsonValue result = http.requestWithRetry(
            "GET", "/expected-payments/" + urlEncode(expectedPaymentId), null);
        return new ExpectedPaymentDetailDto((JsonObject) result);
    }

    public ExpectedPaymentDetailDto update(
        String expectedPaymentId, UpdateExpectedPaymentRequest request) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("amount", request.amount.toDecimalUnitDecimal());
        JsonValue result = http.requestWithRetry(
            "PATCH", "/expected-payments/" + urlEncode(expectedPaymentId), RequestBody.json(body));
        return new ExpectedPaymentDetailDto((JsonObject) result);
    }

    public void cancel(String expectedPaymentId) {
        http.requestWithRetry(
            "POST", "/expected-payments/" + urlEncode(expectedPaymentId) + "/cancel", null);
    }

    private static String urlEncode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    public enum ExpectedPaymentStatus {
        OPEN,
        SETTLED,
        CANCELLED;

        public static ExpectedPaymentStatus fromWire(String value) {
            return valueOf(value);
        }

        public String wireValue() {
            return name();
        }
    }

    // ---------------------------------------------------------------------------------------
    // Request types
    // ---------------------------------------------------------------------------------------

    public static final class CreateExpectedPaymentRequest {
        private final String providerAccountId;
        private final String reference;
        private final Money amount;
        private final String description;
        private final String customerName;
        private final String customerPhone;

        private CreateExpectedPaymentRequest(Builder builder) {
            if (builder.providerAccountId == null) {
                throw new IllegalStateException("providerAccountId is required");
            }
            if (builder.reference == null) throw new IllegalStateException("reference is required");
            if (builder.amount == null) throw new IllegalStateException("amount is required");
            this.providerAccountId = builder.providerAccountId;
            this.reference = builder.reference;
            this.amount = builder.amount;
            this.description = builder.description;
            this.customerName = builder.customerName;
            this.customerPhone = builder.customerPhone;
        }

        public static Builder builder() {
            return new Builder();
        }

        public static final class Builder {
            private String providerAccountId;
            private String reference;
            private Money amount;
            private String description;
            private String customerName;
            private String customerPhone;

            public Builder providerAccountId(String providerAccountId) {
                this.providerAccountId = providerAccountId;
                return this;
            }

            /** What the customer types as the account number on the Paybill/Till prompt. */
            public Builder reference(String reference) {
                this.reference = reference;
                return this;
            }

            public Builder amount(Money amount) {
                this.amount = amount;
                return this;
            }

            public Builder description(String description) {
                this.description = description;
                return this;
            }

            public Builder customerName(String customerName) {
                this.customerName = customerName;
                return this;
            }

            public Builder customerPhone(String customerPhone) {
                this.customerPhone = customerPhone;
                return this;
            }

            public CreateExpectedPaymentRequest build() {
                return new CreateExpectedPaymentRequest(this);
            }
        }
    }

    public static final class UpdateExpectedPaymentRequest {
        private final Money amount;

        private UpdateExpectedPaymentRequest(Builder builder) {
            if (builder.amount == null) throw new IllegalStateException("amount is required");
            this.amount = builder.amount;
        }

        public static Builder builder() {
            return new Builder();
        }

        public static final class Builder {
            private Money amount;

            public Builder amount(Money amount) {
                this.amount = amount;
                return this;
            }

            public UpdateExpectedPaymentRequest build() {
                return new UpdateExpectedPaymentRequest(this);
            }
        }
    }

    public static final class ListExpectedPaymentsParams {
        private ExpectedPaymentStatus status;
        private Integer page;
        private Integer limit;

        public ListExpectedPaymentsParams status(ExpectedPaymentStatus status) {
            this.status = status;
            return this;
        }

        public ListExpectedPaymentsParams page(Integer page) {
            this.page = page;
            return this;
        }

        public ListExpectedPaymentsParams limit(Integer limit) {
            this.limit = limit;
            return this;
        }

        ListExpectedPaymentsParams copy() {
            return new ListExpectedPaymentsParams().status(status).page(page).limit(limit);
        }

        Map<String, Object> toQueryMap() {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("status", status == null ? null : status.wireValue());
            map.put("page", page);
            map.put("limit", limit);
            return map;
        }
    }

    // ---------------------------------------------------------------------------------------
    // Response types
    // ---------------------------------------------------------------------------------------

    public static class ExpectedPaymentSummaryDto extends JsonModel {
        public ExpectedPaymentSummaryDto(JsonObject json) {
            super(json);
        }

        public String id() {
            return getString("id");
        }

        public String providerAccountId() {
            return getString("providerAccountId");
        }

        public String reference() {
            return getString("reference");
        }

        public String description() {
            return getString("description");
        }

        public String customerName() {
            return getString("customerName");
        }

        public String customerPhone() {
            return getString("customerPhone");
        }

        public ExpectedPaymentStatus status() {
            return getEnum("status", ExpectedPaymentStatus::fromWire);
        }

        public MoneyDto expectedAmount() {
            return money("expectedAmount");
        }

        public MoneyDto paidAmount() {
            return money("paidAmount");
        }

        public MoneyDto remainingAmount() {
            return money("remainingAmount");
        }

        public int contributionsCount() {
            return getIntValue("contributionsCount");
        }

        public String createdAt() {
            return getString("createdAt");
        }

        public String settledAt() {
            return getString("settledAt");
        }

        public String cancelledAt() {
            return getString("cancelledAt");
        }

        protected MoneyDto money(String key) {
            JsonObject obj = getObject(key);
            return obj == null ? null : new MoneyDto(obj);
        }
    }

    public static final class ExpectedPaymentDetailDto extends ExpectedPaymentSummaryDto {
        public ExpectedPaymentDetailDto(JsonObject json) {
            super(json);
        }

        public List<ExpectedPaymentContributionDto> contributions() {
            return getList("contributions", ExpectedPaymentContributionDto::new);
        }
    }

    public static final class ExpectedPaymentContributionDto extends JsonModel {
        public ExpectedPaymentContributionDto(JsonObject json) {
            super(json);
        }

        public String paymentId() {
            return getString("paymentId");
        }

        public MoneyDto amount() {
            JsonObject obj = getObject("amount");
            return obj == null ? null : new MoneyDto(obj);
        }

        public String receiptNumber() {
            return getString("receiptNumber");
        }

        public String paidAt() {
            return getString("paidAt");
        }
    }
}

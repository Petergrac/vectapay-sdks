package ke.co.vectapay.sdk.resources;

import ke.co.vectapay.sdk.json.JsonArray;
import ke.co.vectapay.sdk.json.JsonModel;
import ke.co.vectapay.sdk.json.JsonObject;
import ke.co.vectapay.sdk.json.JsonValue;
import ke.co.vectapay.sdk.model.PaymentResponseDto;
import ke.co.vectapay.sdk.model.PaymentType;
import ke.co.vectapay.sdk.model.ProviderEnvironment;
import ke.co.vectapay.sdk.model.PublicPaymentStatus;
import ke.co.vectapay.sdk.model.ReconciliationStatus;
import ke.co.vectapay.sdk.model.ResourceAction;
import ke.co.vectapay.sdk.model.SuccessResponse;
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

/** Collect, list, refund, and check the status of payments. */
public final class PaymentsResource {
    private final HttpTransport http;

    public PaymentsResource(HttpTransport http) {
        this.http = http;
    }

    /**
     * Collects a payment on either rail — {@code customerPhone} sends a mobile-money
     * prompt (M-Pesa STK / Airtel USSD), {@code customerEmail} (no phone) opens a
     * Paystack hosted checkout and returns {@code checkoutRedirectUrl} to send the
     * customer's browser to. A successful response means the prompt was sent or
     * the checkout was created — not that the customer has paid. Listen for the
     * {@code payment.succeeded} webhook to confirm payment.
     */
    public CollectPaymentResult collect(CollectPaymentRequest request) {
        if (request.customerPhone == null && request.customerEmail == null) {
            throw new IllegalStateException(
                "collect() requires customerPhone (mobile money) or customerEmail (Paystack checkout)");
        }
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("phone", request.customerPhone);
        body.put("email", request.customerEmail);
        body.put("amount", request.amount.toDecimalUnitDecimal());
        body.put("accountNumber", request.reference);
        body.put("description", request.description);
        body.put("returnUrl", request.returnUrl);
        body.put("providerAccountId", request.providerAccountId);
        body.put("idempotencyKey", request.idempotencyKey);
        body.put("requestMetadata", request.metadata);
        JsonValue result = http.requestWithRetry("POST", "/payments/collect", RequestBody.json(body));
        return new CollectPaymentResult((JsonObject) result);
    }

    public PaymentDetailsResponse get(String paymentId) {
        JsonValue result = http.requestWithRetry("GET", "/payments/" + urlEncode(paymentId), null);
        return new PaymentDetailsResponse((JsonObject) result);
    }

    public PaymentStatusSnapshot status(String paymentId) {
        JsonValue result = http.requestWithRetry("GET", "/payments/" + urlEncode(paymentId) + "/status", null);
        return new PaymentStatusSnapshot((JsonObject) result);
    }

    /** Live status query by provider payment reference (STK checkout id, Paystack reference, Airtel transaction id). */
    public PaymentStatusQueryResponseDto statusByCheckoutRequestId(String checkoutRequestId) {
        JsonValue result = http.requestWithRetry(
            "GET", "/payments/status-query/" + urlEncode(checkoutRequestId), null);
        return new PaymentStatusQueryResponseDto((JsonObject) result);
    }

    public OffsetPage<PaymentResponseDto> list(ListPaymentsParams params) {
        String query = QueryStrings.build(params == null ? Map.of() : params.toQueryMap());
        JsonValue result = http.requestWithRetry("GET", "/payments" + query, null);
        return new OffsetPage<>((JsonObject) result, PaymentResponseDto::new);
    }

    public OffsetPage<PaymentResponseDto> list() {
        return list(new ListPaymentsParams());
    }

    /** Iterates every payment matching {@code params}, fetching pages as needed. */
    public Iterator<PaymentResponseDto> listIterator(ListPaymentsParams params) {
        IntFunction<OffsetPage<PaymentResponseDto>> fetchPage = page -> {
            ListPaymentsParams withPage = params == null ? new ListPaymentsParams() : params.copy();
            withPage.page(page);
            return list(withPage);
        };
        return Pagination.iterateOffsetPages(fetchPage);
    }

    public Iterator<PaymentResponseDto> listIterator() {
        return listIterator(new ListPaymentsParams());
    }

    public List<PaymentResponseDto> recent() {
        JsonValue result = http.requestWithRetry("GET", "/payments/recent", null);
        return ((JsonArray) result).mapObjects(PaymentResponseDto::new);
    }

    public PaymentSummaryDto summary() {
        JsonValue result = http.requestWithRetry("GET", "/payments/summary", null);
        return new PaymentSummaryDto((JsonObject) result);
    }

    public PaymentResponseDto refund(String paymentId, RefundPaymentRequest request) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("amount", request != null && request.amount != null ? request.amount.toDecimalUnitDecimal() : null);
        body.put("reason", request == null ? null : request.reason);
        JsonValue result = http.requestWithRetry(
            "POST", "/payments/" + urlEncode(paymentId) + "/refund", RequestBody.json(body));
        return new PaymentResponseDto((JsonObject) result);
    }

    public PaymentResponseDto refund(String paymentId) {
        return refund(paymentId, null);
    }

    public SuccessResponse retryWebhook(String paymentId) {
        JsonValue result = http.requestWithRetry(
            "POST", "/payments/" + urlEncode(paymentId) + "/retry-webhook", null);
        return new SuccessResponse((JsonObject) result);
    }

    /** The shape of this response isn't part of the SDK's typed surface — read it via {@link JsonModel#raw()}-style access. */
    public JsonValue webhookDeliveries(String paymentId) {
        return http.requestWithRetry("GET", "/payments/" + urlEncode(paymentId) + "/webhooks", null);
    }

    private static String urlEncode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    // ---------------------------------------------------------------------------------------
    // Request types
    // ---------------------------------------------------------------------------------------

    public static final class CollectPaymentRequest {
        private final String customerPhone;
        private final String customerEmail;
        private final Money amount;
        private final String reference;
        private final String description;
        private final String returnUrl;
        private final String providerAccountId;
        private final String idempotencyKey;
        private final Map<String, Object> metadata;

        private CollectPaymentRequest(Builder builder) {
            if (builder.customerPhone == null && builder.customerEmail == null) {
                throw new IllegalStateException(
                    "customerPhone (mobile money) or customerEmail (Paystack checkout) is required");
            }
            if (builder.amount == null) throw new IllegalStateException("amount is required");
            if (builder.reference == null) throw new IllegalStateException("reference is required");
            if (builder.description == null) throw new IllegalStateException("description is required");
            this.customerPhone = builder.customerPhone;
            this.customerEmail = builder.customerEmail;
            this.amount = builder.amount;
            this.reference = builder.reference;
            this.description = builder.description;
            this.returnUrl = builder.returnUrl;
            this.providerAccountId = builder.providerAccountId;
            this.idempotencyKey = builder.idempotencyKey;
            this.metadata = builder.metadata;
        }

        public static Builder builder() {
            return new Builder();
        }

        public static final class Builder {
            private String customerPhone;
            private String customerEmail;
            private Money amount;
            private String reference;
            private String description;
            private String returnUrl;
            private String providerAccountId;
            private String idempotencyKey;
            private Map<String, Object> metadata;

            /** Kenyan mobile number (254…) — mobile-money push. */
            public Builder customerPhone(String customerPhone) {
                this.customerPhone = customerPhone;
                return this;
            }

            /** Customer email — Paystack hosted checkout. */
            public Builder customerEmail(String customerEmail) {
                this.customerEmail = customerEmail;
                return this;
            }

            public Builder amount(Money amount) {
                this.amount = amount;
                return this;
            }

            /** Shown to the customer on the payment prompt and their statement — your order/invoice number. */
            public Builder reference(String reference) {
                this.reference = reference;
                return this;
            }

            public Builder description(String description) {
                this.description = description;
                return this;
            }

            /** Where Paystack returns the customer's browser after a hosted checkout. */
            public Builder returnUrl(String returnUrl) {
                this.returnUrl = returnUrl;
                return this;
            }

            public Builder providerAccountId(String providerAccountId) {
                this.providerAccountId = providerAccountId;
                return this;
            }

            public Builder idempotencyKey(String idempotencyKey) {
                this.idempotencyKey = idempotencyKey;
                return this;
            }

            public Builder metadata(Map<String, Object> metadata) {
                this.metadata = metadata;
                return this;
            }

            public CollectPaymentRequest build() {
                return new CollectPaymentRequest(this);
            }
        }
    }

    public static final class RefundPaymentRequest {
        private final Money amount;
        private final String reason;

        private RefundPaymentRequest(Money amount, String reason) {
            this.amount = amount;
            this.reason = reason;
        }

        /** Omit the amount to refund the full remaining balance. */
        public static RefundPaymentRequest of(Money amount, String reason) {
            return new RefundPaymentRequest(amount, reason);
        }

        public static RefundPaymentRequest fullRefund(String reason) {
            return new RefundPaymentRequest(null, reason);
        }
    }

    public static final class ListPaymentsParams {
        private PublicPaymentStatus status;
        private String phoneNumber;
        private String accountNumber;
        private String providerAccountId;
        private String startDate;
        private String endDate;
        private Double minAmount;
        private Double maxAmount;
        private Integer page;
        private Integer limit;

        public ListPaymentsParams status(PublicPaymentStatus status) {
            this.status = status;
            return this;
        }

        public ListPaymentsParams phoneNumber(String phoneNumber) {
            this.phoneNumber = phoneNumber;
            return this;
        }

        public ListPaymentsParams accountNumber(String accountNumber) {
            this.accountNumber = accountNumber;
            return this;
        }

        public ListPaymentsParams providerAccountId(String providerAccountId) {
            this.providerAccountId = providerAccountId;
            return this;
        }

        public ListPaymentsParams startDate(String startDate) {
            this.startDate = startDate;
            return this;
        }

        public ListPaymentsParams endDate(String endDate) {
            this.endDate = endDate;
            return this;
        }

        public ListPaymentsParams minAmount(Double minAmount) {
            this.minAmount = minAmount;
            return this;
        }

        public ListPaymentsParams maxAmount(Double maxAmount) {
            this.maxAmount = maxAmount;
            return this;
        }

        public ListPaymentsParams page(Integer page) {
            this.page = page;
            return this;
        }

        public ListPaymentsParams limit(Integer limit) {
            this.limit = limit;
            return this;
        }

        ListPaymentsParams copy() {
            return new ListPaymentsParams()
                .status(status).phoneNumber(phoneNumber).accountNumber(accountNumber)
                .providerAccountId(providerAccountId).startDate(startDate).endDate(endDate)
                .minAmount(minAmount).maxAmount(maxAmount).page(page).limit(limit);
        }

        Map<String, Object> toQueryMap() {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("status", status == null ? null : status.wireValue());
            map.put("phoneNumber", phoneNumber);
            map.put("accountNumber", accountNumber);
            map.put("providerAccountId", providerAccountId);
            map.put("startDate", startDate);
            map.put("endDate", endDate);
            map.put("minAmount", minAmount);
            map.put("maxAmount", maxAmount);
            map.put("page", page);
            map.put("limit", limit);
            return map;
        }
    }

    // ---------------------------------------------------------------------------------------
    // Response types
    // ---------------------------------------------------------------------------------------

    public static final class CollectPaymentResult extends JsonModel {
        public CollectPaymentResult(JsonObject json) {
            super(json);
        }

        public boolean success() {
            return getBooleanValue("success");
        }

        public String message() {
            return getString("message");
        }

        public Data data() {
            JsonObject obj = getObject("data");
            return obj == null ? null : new Data(obj);
        }

        public static final class Data extends JsonModel {
            public Data(JsonObject json) {
                super(json);
            }

            public String merchantRequestId() {
                return getString("merchantRequestId");
            }

            public String checkoutRequestId() {
                return getString("checkoutRequestId");
            }

            public String paymentId() {
                return getString("paymentId");
            }

            public PublicPaymentStatus status() {
                return getEnum("status", PublicPaymentStatus::fromWire);
            }

            public ProviderAccountUsed providerAccountUsed() {
                JsonObject obj = getObject("providerAccountUsed");
                return obj == null ? null : new ProviderAccountUsed(obj);
            }

            /** Set for the Paystack hosted-checkout path — send the browser here. */
            public String checkoutRedirectUrl() {
                return getString("checkoutRedirectUrl");
            }
        }

        public static final class ProviderAccountUsed extends JsonModel {
            public ProviderAccountUsed(JsonObject json) {
                super(json);
            }

            public String id() {
                return getString("id");
            }

            public String name() {
                return getString("name");
            }

            public String environment() {
                return getString("environment");
            }
        }
    }

    public static final class PaymentStatusSnapshot extends JsonModel {
        public PaymentStatusSnapshot(JsonObject json) {
            super(json);
        }

        public PublicPaymentStatus status() {
            return getEnum("status", PublicPaymentStatus::fromWire);
        }

        public String receiptNumber() {
            return getString("receiptNumber");
        }

        public String createdAt() {
            return getString("createdAt");
        }

        public String updatedAt() {
            return getString("updatedAt");
        }
    }

    public static final class PaymentStatusQueryResponseDto extends JsonModel {
        public PaymentStatusQueryResponseDto(JsonObject json) {
            super(json);
        }

        public String paymentId() {
            return getString("paymentId");
        }

        public String checkoutRequestId() {
            return getString("checkoutRequestId");
        }

        public String merchantRequestId() {
            return getString("merchantRequestId");
        }

        public PublicPaymentStatus status() {
            return getEnum("status", PublicPaymentStatus::fromWire);
        }

        public String receiptNumber() {
            return getString("receiptNumber");
        }

        public Integer resultCode() {
            return getInt("resultCode");
        }

        public String resultDescription() {
            return getString("resultDescription");
        }

        public String createdAt() {
            return getString("createdAt");
        }

        public String updatedAt() {
            return getString("updatedAt");
        }

        public String queriedAt() {
            return getString("queriedAt");
        }

        /** {@code "DATABASE"} or {@code "LIVE"}. */
        public String source() {
            return getString("source");
        }
    }

    public static final class PaymentSummaryDto extends JsonModel {
        public PaymentSummaryDto(JsonObject json) {
            super(json);
        }

        public double todayTotal() {
            return getDoubleValue("todayTotal");
        }

        public int todayCount() {
            return getIntValue("todayCount");
        }

        public double successRate() {
            return getDoubleValue("successRate");
        }

        public int pendingCount() {
            return getIntValue("pendingCount");
        }

        public double pendingAmount() {
            return getDoubleValue("pendingAmount");
        }
    }

    public static final class PaymentDetailsResponse extends JsonModel {
        public PaymentDetailsResponse(JsonObject json) {
            super(json);
        }

        public String id() {
            return getString("id");
        }

        public double amount() {
            return getDoubleValue("amount");
        }

        public MoneyDto money() {
            JsonObject obj = getObject("money");
            return obj == null ? null : new MoneyDto(obj);
        }

        public double refundedAmount() {
            return getDoubleValue("refundedAmount");
        }

        public MoneyDto refundedMoney() {
            JsonObject obj = getObject("refundedMoney");
            return obj == null ? null : new MoneyDto(obj);
        }

        public String phoneNumber() {
            return getString("phoneNumber");
        }

        public PublicPaymentStatus status() {
            return getEnum("status", PublicPaymentStatus::fromWire);
        }

        public PaymentType paymentType() {
            return getEnum("paymentType", PaymentType::fromWire);
        }

        public String createdAt() {
            return getString("createdAt");
        }

        public String accountNumber() {
            return getString("accountNumber");
        }

        public String description() {
            return getString("description");
        }

        public String providerAccountId() {
            return getString("providerAccountId");
        }

        public ProviderEnvironment environment() {
            return getEnum("environment", ProviderEnvironment::fromWire);
        }

        public String receiptNumber() {
            return getString("receiptNumber");
        }

        public Integer resultCode() {
            return getInt("resultCode");
        }

        public String resultDescription() {
            return getString("resultDescription");
        }

        public String completedAt() {
            return getString("completedAt");
        }

        public String merchantRequestId() {
            return getString("merchantRequestId");
        }

        public String checkoutRequestId() {
            return getString("checkoutRequestId");
        }

        public String idempotencyKey() {
            return getString("idempotencyKey");
        }

        public String billRefNumber() {
            return getString("billRefNumber");
        }

        public String tillNumber() {
            return getString("tillNumber");
        }

        public String paybillNumber() {
            return getString("paybillNumber");
        }

        public ReconciliationStatus reconciliationStatus() {
            return getEnum("reconciliationStatus", ReconciliationStatus::fromWire);
        }

        public String matchedToInvoiceId() {
            return getString("matchedToInvoiceId");
        }

        public String matchedAt() {
            return getString("matchedAt");
        }

        public String matchedByUserId() {
            return getString("matchedByUserId");
        }

        public Map<String, Object> requestMetadata() {
            return getMetadata("requestMetadata");
        }

        public Map<String, Object> callbackMetadata() {
            return getMetadata("callbackMetadata");
        }

        public String webhookUrl() {
            return getString("webhookUrl");
        }

        public boolean webhookDelivered() {
            return getBooleanValue("webhookDelivered");
        }

        public String updatedAt() {
            return getString("updatedAt");
        }

        public String receivedAt() {
            return getString("receivedAt");
        }

        public List<WebhookLogDto> webhookLogs() {
            return getList("webhookLogs", WebhookLogDto::new);
        }

        public WebhookSummaryDto webhookSummary() {
            JsonObject obj = getObject("webhookSummary");
            return obj == null ? null : new WebhookSummaryDto(obj);
        }

        public PaymentCustomerInfoDto customer() {
            JsonObject obj = getObject("customer");
            return obj == null ? null : new PaymentCustomerInfoDto(obj);
        }

        public PaymentCustomerMetricsDto customerMetrics() {
            JsonObject obj = getObject("customerMetrics");
            return obj == null ? null : new PaymentCustomerMetricsDto(obj);
        }

        public List<PaymentRelationItemDto> relatedPayments() {
            return getList("relatedPayments", PaymentRelationItemDto::new);
        }

        public PaymentRelationsSummaryDto relatedPaymentsSummary() {
            JsonObject obj = getObject("relatedPaymentsSummary");
            return obj == null ? null : new PaymentRelationsSummaryDto(obj);
        }

        public List<CustomerHistoryItemDto> customerHistory() {
            return getList("customerHistory", CustomerHistoryItemDto::new);
        }

        /** Backend-driven allowed-actions contract. */
        public List<ResourceAction> actions() {
            return getList("actions", ResourceAction::new);
        }
    }

    public static final class WebhookLogDto extends JsonModel {
        public WebhookLogDto(JsonObject json) {
            super(json);
        }

        public String id() {
            return getString("id");
        }

        /** {@code "pending"}, {@code "delivered"}, or {@code "failed"}. */
        public String status() {
            return getString("status");
        }

        public int attempts() {
            return getIntValue("attempts");
        }

        public Integer responseCode() {
            return getInt("responseCode");
        }

        public String responseBody() {
            return getString("responseBody");
        }

        public String errorMessage() {
            return getString("errorMessage");
        }

        public Map<String, Object> payload() {
            return getMetadata("payload");
        }

        public String createdAt() {
            return getString("createdAt");
        }
    }

    public static final class WebhookSummaryDto extends JsonModel {
        public WebhookSummaryDto(JsonObject json) {
            super(json);
        }

        public int totalAttempts() {
            return getIntValue("totalAttempts");
        }

        public String firstAttemptAt() {
            return getString("firstAttemptAt");
        }

        public String lastAttemptAt() {
            return getString("lastAttemptAt");
        }

        /** {@code "pending"}, {@code "delivered"}, or {@code "failed"}. */
        public String lastStatus() {
            return getString("lastStatus");
        }
    }

    public static final class PaymentCustomerInfoDto extends JsonModel {
        public PaymentCustomerInfoDto(JsonObject json) {
            super(json);
        }

        public String phoneNumber() {
            return getString("phoneNumber");
        }

        public String name() {
            return getString("name");
        }

        public String email() {
            return getString("email");
        }

        public String externalId() {
            return getString("externalId");
        }
    }

    public static final class PaymentCustomerMetricsDto extends JsonModel {
        public PaymentCustomerMetricsDto(JsonObject json) {
            super(json);
        }

        public int totalPayments() {
            return getIntValue("totalPayments");
        }

        public int successfulPayments() {
            return getIntValue("successfulPayments");
        }

        public int failedPayments() {
            return getIntValue("failedPayments");
        }

        public double totalSpent() {
            return getDoubleValue("totalSpent");
        }

        public String firstSeenAt() {
            return getString("firstSeenAt");
        }

        public String lastSeenAt() {
            return getString("lastSeenAt");
        }
    }

    public static final class RelatedPaymentDto extends JsonModel {
        public RelatedPaymentDto(JsonObject json) {
            super(json);
        }

        public String id() {
            return getString("id");
        }

        public double amount() {
            return getDoubleValue("amount");
        }

        public PublicPaymentStatus status() {
            return getEnum("status", PublicPaymentStatus::fromWire);
        }

        public PaymentType paymentType() {
            return getEnum("paymentType", PaymentType::fromWire);
        }

        public String accountNumber() {
            return getString("accountNumber");
        }

        public String receiptNumber() {
            return getString("receiptNumber");
        }

        public ReconciliationStatus reconciliationStatus() {
            return getEnum("reconciliationStatus", ReconciliationStatus::fromWire);
        }

        public String createdAt() {
            return getString("createdAt");
        }
    }

    public static final class PaymentRelationItemDto extends JsonModel {
        public PaymentRelationItemDto(JsonObject json) {
            super(json);
        }

        public String relationId() {
            return getString("relationId");
        }

        /** {@code "REFUND"} or {@code "DISPUTE"}. */
        public String relationType() {
            return getString("relationType");
        }

        /** {@code "OUTGOING"} or {@code "INCOMING"}. */
        public String direction() {
            return getString("direction");
        }

        public Double amount() {
            return getDouble("amount");
        }

        public String createdAt() {
            return getString("createdAt");
        }

        public RelatedPaymentDto payment() {
            JsonObject obj = getObject("payment");
            return obj == null ? null : new RelatedPaymentDto(obj);
        }
    }

    public static final class PaymentRelationsSummaryDto extends JsonModel {
        public PaymentRelationsSummaryDto(JsonObject json) {
            super(json);
        }

        public int total() {
            return getIntValue("total");
        }

        public int refundCount() {
            return getIntValue("refundCount");
        }

        public int disputeCount() {
            return getIntValue("disputeCount");
        }

        public double totalRefundedAmount() {
            return getDoubleValue("totalRefundedAmount");
        }
    }

    public static final class CustomerHistoryItemDto extends JsonModel {
        public CustomerHistoryItemDto(JsonObject json) {
            super(json);
        }

        public String id() {
            return getString("id");
        }

        public double amount() {
            return getDoubleValue("amount");
        }

        public PublicPaymentStatus status() {
            return getEnum("status", PublicPaymentStatus::fromWire);
        }

        public PaymentType paymentType() {
            return getEnum("paymentType", PaymentType::fromWire);
        }

        public String receiptNumber() {
            return getString("receiptNumber");
        }

        public String accountReference() {
            return getString("accountReference");
        }

        public String createdAt() {
            return getString("createdAt");
        }
    }
}

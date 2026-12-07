package ke.co.vectapay.sdk.resources;

import ke.co.vectapay.sdk.json.JsonModel;
import ke.co.vectapay.sdk.json.JsonObject;
import ke.co.vectapay.sdk.json.JsonValue;
import ke.co.vectapay.sdk.json.JsonWriter;
import ke.co.vectapay.sdk.model.PaymentResponseDto;
import ke.co.vectapay.sdk.model.ProviderEnvironment;
import ke.co.vectapay.sdk.model.ResourceAction;
import ke.co.vectapay.sdk.model.SuccessResponse;
import ke.co.vectapay.sdk.money.Money;
import ke.co.vectapay.sdk.pagination.OffsetPage;
import ke.co.vectapay.sdk.pagination.OffsetPagination;
import ke.co.vectapay.sdk.transport.HttpTransport;
import ke.co.vectapay.sdk.transport.QueryStrings;
import ke.co.vectapay.sdk.transport.RequestBody;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Send single or bulk payouts and track scheduled batches. */
public final class PayoutsResource {
    private final HttpTransport http;

    public PayoutsResource(HttpTransport http) {
        this.http = http;
    }

    public ScheduledSingleB2CResponseDto send(ProviderEnvironment environment, SendPayoutRequest request) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("phoneNumber", request.phone);
        body.put("amount", request.amount.toDecimalUnitDecimal());
        body.put("commandId", request.commandId.wireValue());
        body.put("remarks", request.remarks);
        body.put("occasion", request.occasion);
        body.put("providerAccountId", request.providerAccountId);
        body.put("idempotencyKey", request.idempotencyKey);
        body.put("requestMetadata", request.metadata);
        body.put("temporaryCredentials", request.temporaryCredentials == null ? null : request.temporaryCredentials.toJson());
        JsonValue result = http.requestWithRetry("POST", "/b2c/" + environment.wireValue(), RequestBody.json(body));
        return new ScheduledSingleB2CResponseDto((JsonObject) result);
    }

    public BulkB2CPreviewResponseDto bulkPreview(ProviderEnvironment environment, BulkPayoutRequest request) {
        JsonValue result = http.requestWithRetry(
            "POST", "/b2c/bulk-preview/" + environment.wireValue(), buildBulkForm(request));
        return new BulkB2CPreviewResponseDto((JsonObject) result);
    }

    public BulkB2CResponseDto bulk(ProviderEnvironment environment, BulkPayoutRequest request) {
        JsonValue result = http.requestWithRetry("POST", "/b2c/bulk/" + environment.wireValue(), buildBulkForm(request));
        return new BulkB2CResponseDto((JsonObject) result);
    }

    private static RequestBody buildBulkForm(BulkPayoutRequest request) {
        List<RequestBody.Part> parts = new ArrayList<>();
        String filename = request.filename != null ? request.filename : "payouts.csv";
        parts.add(new RequestBody.FilePart("file", filename, request.fileContent, "text/csv"));
        parts.add(new RequestBody.FieldPart("commandId", request.commandId.wireValue()));
        parts.add(new RequestBody.FieldPart("providerAccountId", request.providerAccountId));
        if (request.metadata != null) {
            parts.add(new RequestBody.FieldPart("requestMetadata", JsonWriter.write(request.metadata)));
        }
        if (request.temporaryCredentials != null) {
            parts.add(new RequestBody.FieldPart("temporaryCredentials", JsonWriter.write(request.temporaryCredentials.toJson())));
        }
        return RequestBody.multipart(parts);
    }

    public AccountBalanceResponseDto getBalance(ProviderEnvironment environment, BalanceQueryParams params) {
        Map<String, Object> body = params == null ? new LinkedHashMap<>() : params.toJson();
        JsonValue result = http.requestWithRetry("POST", "/b2c/balance/" + environment.wireValue(), RequestBody.json(body));
        return new AccountBalanceResponseDto((JsonObject) result);
    }

    public AccountBalanceResponseDto getBalance(ProviderEnvironment environment) {
        return getBalance(environment, null);
    }

    public OffsetPage<PayoutBatchSummaryDto> listBatches(ListBatchesParams params) {
        String query = QueryStrings.build(params == null ? Map.of() : params.toQueryMap());
        JsonValue result = http.requestWithRetry("GET", "/payments/payouts/batches" + query, null);
        return new OffsetPage<>((JsonObject) result, PayoutBatchSummaryDto::new);
    }

    public OffsetPage<PayoutBatchSummaryDto> listBatches() {
        return listBatches(null);
    }

    public PayoutBatchDetailsDto getBatch(String batchId, PageParams pageParams) {
        String query = QueryStrings.build(pageParams == null ? Map.of() : pageParams.toQueryMap());
        JsonValue result = http.requestWithRetry(
            "GET", "/payments/payouts/batches/" + urlEncode(batchId) + "/payments" + query, null);
        return new PayoutBatchDetailsDto((JsonObject) result);
    }

    public PayoutBatchDetailsDto getBatch(String batchId) {
        return getBatch(batchId, null);
    }

    public SuccessResponse retryFailedInBatch(String batchId) {
        JsonValue result = http.requestWithRetry(
            "POST", "/payments/payouts/batches/" + urlEncode(batchId) + "/retry-failed", null);
        return new SuccessResponse((JsonObject) result);
    }

    public SuccessResponse retryPayout(String paymentId) {
        JsonValue result = http.requestWithRetry("POST", "/payments/" + urlEncode(paymentId) + "/retry-payout", null);
        return new SuccessResponse((JsonObject) result);
    }

    public OffsetPage<ScheduledPayoutBatchSummaryDto> listScheduledBatches(ListScheduledBatchesParams params) {
        String query = QueryStrings.build(params == null ? Map.of() : params.toQueryMap());
        JsonValue result = http.requestWithRetry("GET", "/payments/payouts/scheduled-batches" + query, null);
        return new OffsetPage<>((JsonObject) result, ScheduledPayoutBatchSummaryDto::new);
    }

    public OffsetPage<ScheduledPayoutBatchSummaryDto> listScheduledBatches() {
        return listScheduledBatches(null);
    }

    public ScheduledPayoutBatchDetailsDto getScheduledBatch(String batchId, PageParams pageParams) {
        String query = QueryStrings.build(pageParams == null ? Map.of() : pageParams.toQueryMap());
        JsonValue result = http.requestWithRetry(
            "GET", "/payments/payouts/scheduled-batches/" + urlEncode(batchId) + query, null);
        return new ScheduledPayoutBatchDetailsDto((JsonObject) result);
    }

    public ScheduledPayoutBatchDetailsDto getScheduledBatch(String batchId) {
        return getScheduledBatch(batchId, null);
    }

    public ScheduledPayoutBatchActionResponseDto cancelScheduledBatch(String batchId) {
        JsonValue result = http.requestWithRetry("POST", "/b2c/scheduled-batches/" + urlEncode(batchId) + "/cancel", null);
        return new ScheduledPayoutBatchActionResponseDto((JsonObject) result);
    }

    public ScheduledPayoutBatchActionResponseDto resendApproval(String batchId) {
        JsonValue result = http.requestWithRetry(
            "POST", "/b2c/scheduled-batches/" + urlEncode(batchId) + "/resend-approval", null);
        return new ScheduledPayoutBatchActionResponseDto((JsonObject) result);
    }

    public ScheduledPayoutBatchActionResponseDto restoreScheduledBatch(String batchId) {
        JsonValue result = http.requestWithRetry("POST", "/b2c/scheduled-batches/" + urlEncode(batchId) + "/restore", null);
        return new ScheduledPayoutBatchActionResponseDto((JsonObject) result);
    }

    public ScheduledPayoutBatchActionResponseDto refreshRelease(String batchId) {
        JsonValue result = http.requestWithRetry(
            "POST", "/b2c/scheduled-batches/" + urlEncode(batchId) + "/refresh-release", null);
        return new ScheduledPayoutBatchActionResponseDto((JsonObject) result);
    }

    public ScheduledPayoutBatchActionResponseDto executeScheduledBatchNow(String batchId, String confirmationText) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("confirmationText", confirmationText);
        JsonValue result = http.requestWithRetry(
            "POST", "/b2c/scheduled-batches/" + urlEncode(batchId) + "/execute-now", RequestBody.json(body));
        return new ScheduledPayoutBatchActionResponseDto((JsonObject) result);
    }

    public PayoutSummaryDto summary() {
        JsonValue result = http.requestWithRetry("GET", "/payments/payouts/summary", null);
        return new PayoutSummaryDto((JsonObject) result);
    }

    public PayoutBalanceHistoryDto balanceHistory(String providerAccountId, Integer days) {
        Map<String, Object> query = new LinkedHashMap<>();
        query.put("providerAccountId", providerAccountId);
        query.put("days", days);
        JsonValue result = http.requestWithRetry(
            "GET", "/payments/payouts/balance-history" + QueryStrings.build(query), null);
        return new PayoutBalanceHistoryDto((JsonObject) result);
    }

    public PayoutBalanceHistoryDto balanceHistory(String providerAccountId) {
        return balanceHistory(providerAccountId, null);
    }

    private static String urlEncode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    // ---------------------------------------------------------------------------------------
    // Enums
    // ---------------------------------------------------------------------------------------

    public enum B2CCommandId {
        SALARY_PAYMENT("SalaryPayment"),
        BUSINESS_PAYMENT("BusinessPayment"),
        PROMOTION_PAYMENT("PromotionPayment");

        private final String wireValue;

        B2CCommandId(String wireValue) {
            this.wireValue = wireValue;
        }

        public static B2CCommandId fromWire(String value) {
            for (B2CCommandId v : values()) {
                if (v.wireValue.equals(value)) return v;
            }
            throw new IllegalArgumentException("Unknown B2CCommandId: " + value);
        }

        public String wireValue() {
            return wireValue;
        }
    }

    public enum ScheduledPayoutBatchSource {
        BULK_CSV,
        SINGLE;

        public static ScheduledPayoutBatchSource fromWire(String value) {
            return valueOf(value);
        }

        public String wireValue() {
            return name();
        }
    }

    public enum ScheduledPayoutBatchStatus {
        APPROVAL_PENDING,
        SCHEDULED,
        BLOCKED,
        CANCELLED,
        RELEASED;

        public static ScheduledPayoutBatchStatus fromWire(String value) {
            return valueOf(value);
        }

        public String wireValue() {
            return name();
        }
    }

    public enum ScheduledPayoutItemStatus {
        SCHEDULED,
        CANCELLED,
        RELEASED;

        public static ScheduledPayoutItemStatus fromWire(String value) {
            return valueOf(value);
        }

        public String wireValue() {
            return name();
        }
    }

    public enum PayoutApprovalRequestStatus {
        PENDING,
        APPROVED,
        REJECTED,
        EXPIRED,
        CANCELLED;

        public static PayoutApprovalRequestStatus fromWire(String value) {
            return valueOf(value);
        }

        public String wireValue() {
            return name();
        }
    }

    public enum BulkB2CPreviewFieldKey {
        PHONE_NUMBER("phone_number"),
        AMOUNT("amount"),
        REMARKS("remarks"),
        OCCASION("occasion"),
        ROW("row"),
        HEADER("header");

        private final String wireValue;

        BulkB2CPreviewFieldKey(String wireValue) {
            this.wireValue = wireValue;
        }

        public static BulkB2CPreviewFieldKey fromWire(String value) {
            for (BulkB2CPreviewFieldKey v : values()) {
                if (v.wireValue.equals(value)) return v;
            }
            throw new IllegalArgumentException("Unknown BulkB2CPreviewFieldKey: " + value);
        }

        public String wireValue() {
            return wireValue;
        }
    }

    // ---------------------------------------------------------------------------------------
    // Request types
    // ---------------------------------------------------------------------------------------

    public static final class TemporaryB2CCredentials {
        private String initiatorName;
        private String initiatorPassword;
        private String shortCode;

        public TemporaryB2CCredentials initiatorName(String initiatorName) {
            this.initiatorName = initiatorName;
            return this;
        }

        public TemporaryB2CCredentials initiatorPassword(String initiatorPassword) {
            this.initiatorPassword = initiatorPassword;
            return this;
        }

        public TemporaryB2CCredentials shortCode(String shortCode) {
            this.shortCode = shortCode;
            return this;
        }

        Map<String, Object> toJson() {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("initiatorName", initiatorName);
            map.put("initiatorPassword", initiatorPassword);
            map.put("shortCode", shortCode);
            return map;
        }
    }

    public static final class SendPayoutRequest {
        private final String phone;
        private final Money amount;
        private final B2CCommandId commandId;
        private final String remarks;
        private final String occasion;
        private final String providerAccountId;
        private final String idempotencyKey;
        private final Map<String, Object> metadata;
        private final TemporaryB2CCredentials temporaryCredentials;

        private SendPayoutRequest(Builder builder) {
            if (builder.phone == null) throw new IllegalStateException("phone is required");
            if (builder.amount == null) throw new IllegalStateException("amount is required");
            if (builder.commandId == null) throw new IllegalStateException("commandId is required");
            this.phone = builder.phone;
            this.amount = builder.amount;
            this.commandId = builder.commandId;
            this.remarks = builder.remarks;
            this.occasion = builder.occasion;
            this.providerAccountId = builder.providerAccountId;
            this.idempotencyKey = builder.idempotencyKey;
            this.metadata = builder.metadata;
            this.temporaryCredentials = builder.temporaryCredentials;
        }

        public static Builder builder() {
            return new Builder();
        }

        public static final class Builder {
            private String phone;
            private Money amount;
            private B2CCommandId commandId;
            private String remarks;
            private String occasion;
            private String providerAccountId;
            private String idempotencyKey;
            private Map<String, Object> metadata;
            private TemporaryB2CCredentials temporaryCredentials;

            public Builder phone(String phone) {
                this.phone = phone;
                return this;
            }

            public Builder amount(Money amount) {
                this.amount = amount;
                return this;
            }

            public Builder commandId(B2CCommandId commandId) {
                this.commandId = commandId;
                return this;
            }

            public Builder remarks(String remarks) {
                this.remarks = remarks;
                return this;
            }

            public Builder occasion(String occasion) {
                this.occasion = occasion;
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

            public Builder temporaryCredentials(TemporaryB2CCredentials temporaryCredentials) {
                this.temporaryCredentials = temporaryCredentials;
                return this;
            }

            public SendPayoutRequest build() {
                return new SendPayoutRequest(this);
            }
        }
    }

    /** A CSV file with {@code phone_number}, {@code amount}, {@code remarks}, {@code occasion} columns. */
    public static final class BulkPayoutRequest {
        private final byte[] fileContent;
        private final String filename;
        private final B2CCommandId commandId;
        private final String providerAccountId;
        private final Map<String, Object> metadata;
        private final TemporaryB2CCredentials temporaryCredentials;

        private BulkPayoutRequest(Builder builder) {
            if (builder.fileContent == null) throw new IllegalStateException("file is required");
            if (builder.commandId == null) throw new IllegalStateException("commandId is required");
            if (builder.providerAccountId == null) throw new IllegalStateException("providerAccountId is required");
            this.fileContent = builder.fileContent;
            this.filename = builder.filename;
            this.commandId = builder.commandId;
            this.providerAccountId = builder.providerAccountId;
            this.metadata = builder.metadata;
            this.temporaryCredentials = builder.temporaryCredentials;
        }

        public static Builder builder() {
            return new Builder();
        }

        public static final class Builder {
            private byte[] fileContent;
            private String filename;
            private B2CCommandId commandId;
            private String providerAccountId;
            private Map<String, Object> metadata;
            private TemporaryB2CCredentials temporaryCredentials;

            public Builder file(byte[] fileContent) {
                this.fileContent = fileContent;
                return this;
            }

            public Builder filename(String filename) {
                this.filename = filename;
                return this;
            }

            public Builder commandId(B2CCommandId commandId) {
                this.commandId = commandId;
                return this;
            }

            public Builder providerAccountId(String providerAccountId) {
                this.providerAccountId = providerAccountId;
                return this;
            }

            public Builder metadata(Map<String, Object> metadata) {
                this.metadata = metadata;
                return this;
            }

            public Builder temporaryCredentials(TemporaryB2CCredentials temporaryCredentials) {
                this.temporaryCredentials = temporaryCredentials;
                return this;
            }

            public BulkPayoutRequest build() {
                return new BulkPayoutRequest(this);
            }
        }
    }

    public static final class BalanceQueryParams {
        private String providerAccountId;
        private TemporaryB2CCredentials temporaryCredentials;

        public BalanceQueryParams providerAccountId(String providerAccountId) {
            this.providerAccountId = providerAccountId;
            return this;
        }

        public BalanceQueryParams temporaryCredentials(TemporaryB2CCredentials temporaryCredentials) {
            this.temporaryCredentials = temporaryCredentials;
            return this;
        }

        Map<String, Object> toJson() {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("providerAccountId", providerAccountId);
            map.put("temporaryCredentials", temporaryCredentials == null ? null : temporaryCredentials.toJson());
            return map;
        }
    }

    public static final class PageParams {
        private Integer page;
        private Integer limit;

        public PageParams page(Integer page) {
            this.page = page;
            return this;
        }

        public PageParams limit(Integer limit) {
            this.limit = limit;
            return this;
        }

        Map<String, Object> toQueryMap() {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("page", page);
            map.put("limit", limit);
            return map;
        }
    }

    public static final class ListBatchesParams {
        private Integer page;
        private Integer limit;
        private String providerAccountId;

        public ListBatchesParams page(Integer page) {
            this.page = page;
            return this;
        }

        public ListBatchesParams limit(Integer limit) {
            this.limit = limit;
            return this;
        }

        public ListBatchesParams providerAccountId(String providerAccountId) {
            this.providerAccountId = providerAccountId;
            return this;
        }

        Map<String, Object> toQueryMap() {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("page", page);
            map.put("limit", limit);
            map.put("providerAccountId", providerAccountId);
            return map;
        }
    }

    public static final class ListScheduledBatchesParams {
        private Integer page;
        private Integer limit;
        private String providerAccountId;
        private String search;
        private ScheduledPayoutBatchStatus status;

        public ListScheduledBatchesParams page(Integer page) {
            this.page = page;
            return this;
        }

        public ListScheduledBatchesParams limit(Integer limit) {
            this.limit = limit;
            return this;
        }

        public ListScheduledBatchesParams providerAccountId(String providerAccountId) {
            this.providerAccountId = providerAccountId;
            return this;
        }

        public ListScheduledBatchesParams search(String search) {
            this.search = search;
            return this;
        }

        public ListScheduledBatchesParams status(ScheduledPayoutBatchStatus status) {
            this.status = status;
            return this;
        }

        Map<String, Object> toQueryMap() {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("page", page);
            map.put("limit", limit);
            map.put("providerAccountId", providerAccountId);
            map.put("search", search);
            map.put("status", status == null ? null : status.wireValue());
            return map;
        }
    }

    // ---------------------------------------------------------------------------------------
    // Response types
    // ---------------------------------------------------------------------------------------

    public static final class ScheduledSingleB2CResponseDto extends JsonModel {
        public ScheduledSingleB2CResponseDto(JsonObject json) {
            super(json);
        }

        public String batchId() {
            return getString("batchId");
        }

        public ScheduledPayoutBatchSource source() {
            return getEnum("source", ScheduledPayoutBatchSource::fromWire);
        }

        public ScheduledPayoutBatchStatus status() {
            return getEnum("status", ScheduledPayoutBatchStatus::fromWire);
        }

        public String phoneNumber() {
            return getString("phoneNumber");
        }

        public double amount() {
            return getDoubleValue("amount");
        }

        public B2CCommandId commandId() {
            return getEnum("commandId", B2CCommandId::fromWire);
        }

        public String remarks() {
            return getString("remarks");
        }

        public String createdAt() {
            return getString("createdAt");
        }

        public String releaseAt() {
            return getString("releaseAt");
        }

        public boolean approvalRequired() {
            return getBooleanValue("approvalRequired");
        }
    }

    public static final class AccountBalanceResponseDto extends JsonModel {
        public AccountBalanceResponseDto(JsonObject json) {
            super(json);
        }

        public String configId() {
            return getString("configId");
        }

        public String configName() {
            return getString("configName");
        }

        public String shortCode() {
            return getString("shortCode");
        }

        public List<Balance> balances() {
            return getList("balances", Balance::new);
        }

        public String queriedAt() {
            return getString("queriedAt");
        }

        /** {@code "CACHE"} or {@code "DARAJA"}. */
        public String source() {
            return getString("source");
        }

        public static final class Balance extends JsonModel {
            public Balance(JsonObject json) {
                super(json);
            }

            public String accountType() {
                return getString("accountType");
            }

            public double amount() {
                return getDoubleValue("amount");
            }

            public String currency() {
                return getString("currency");
            }
        }
    }

    public static final class BulkB2CValidationErrorDto extends JsonModel {
        public BulkB2CValidationErrorDto(JsonObject json) {
            super(json);
        }

        public int row() {
            return getIntValue("row");
        }

        public String phoneNumber() {
            return getString("phoneNumber");
        }

        public String reason() {
            return getString("reason");
        }

        public List<BulkB2CPreviewFieldKey> fields() {
            List<String> raw = getStringList("fields");
            return raw == null ? null : raw.stream().map(BulkB2CPreviewFieldKey::fromWire).toList();
        }
    }

    public static final class BulkB2CResponseDto extends JsonModel {
        public BulkB2CResponseDto(JsonObject json) {
            super(json);
        }

        public String batchId() {
            return getString("batchId");
        }

        public int totalRows() {
            return getIntValue("totalRows");
        }

        public int validRows() {
            return getIntValue("validRows");
        }

        public int invalidRows() {
            return getIntValue("invalidRows");
        }

        public int queued() {
            return getIntValue("queued");
        }

        public List<BulkB2CValidationErrorDto> errors() {
            return getList("errors", BulkB2CValidationErrorDto::new);
        }

        public int estimatedCompletionSeconds() {
            return getIntValue("estimatedCompletionSeconds");
        }

        public ScheduledPayoutBatchStatus status() {
            return getEnum("status", ScheduledPayoutBatchStatus::fromWire);
        }

        public String releaseAt() {
            return getString("releaseAt");
        }

        public Boolean approvalRequired() {
            return getBoolean("approvalRequired");
        }

        public Integer scheduled() {
            return getInt("scheduled");
        }
    }

    public static final class BulkB2CPreviewRowIssueDto extends JsonModel {
        public BulkB2CPreviewRowIssueDto(JsonObject json) {
            super(json);
        }

        public BulkB2CPreviewFieldKey field() {
            return getEnum("field", BulkB2CPreviewFieldKey::fromWire);
        }

        public String message() {
            return getString("message");
        }
    }

    public static final class BulkB2CPreviewRowDto extends JsonModel {
        public BulkB2CPreviewRowDto(JsonObject json) {
            super(json);
        }

        public int row() {
            return getIntValue("row");
        }

        public String phoneNumber() {
            return getString("phoneNumber");
        }

        public String amount() {
            return getString("amount");
        }

        public String remarks() {
            return getString("remarks");
        }

        public String occasion() {
            return getString("occasion");
        }

        public boolean isValid() {
            return getBooleanValue("isValid");
        }

        public List<BulkB2CPreviewRowIssueDto> issues() {
            return getList("issues", BulkB2CPreviewRowIssueDto::new);
        }
    }

    public static final class BulkB2CPreviewResponseDto extends JsonModel {
        public BulkB2CPreviewResponseDto(JsonObject json) {
            super(json);
        }

        public int totalRows() {
            return getIntValue("totalRows");
        }

        public int validRows() {
            return getIntValue("validRows");
        }

        public int invalidRows() {
            return getIntValue("invalidRows");
        }

        public double totalAmount() {
            return getDoubleValue("totalAmount");
        }

        public int estimatedCompletionSeconds() {
            return getIntValue("estimatedCompletionSeconds");
        }

        public List<SampleRow> sampleRows() {
            return getList("sampleRows", SampleRow::new);
        }

        public List<BulkB2CPreviewRowDto> rows() {
            return getList("rows", BulkB2CPreviewRowDto::new);
        }

        public List<BulkB2CValidationErrorDto> errors() {
            return getList("errors", BulkB2CValidationErrorDto::new);
        }

        public static final class SampleRow extends JsonModel {
            public SampleRow(JsonObject json) {
                super(json);
            }

            public String phoneNumber() {
                return getString("phoneNumber");
            }

            public double amount() {
                return getDoubleValue("amount");
            }

            public String remarks() {
                return getString("remarks");
            }

            public String occasion() {
                return getString("occasion");
            }
        }
    }

    public static final class PayoutBatchSummaryDto extends JsonModel {
        public PayoutBatchSummaryDto(JsonObject json) {
            super(json);
        }

        public String batchId() {
            return getString("batchId");
        }

        public String commandId() {
            return getString("commandId");
        }

        public String providerAccountId() {
            return getString("providerAccountId");
        }

        public String createdAt() {
            return getString("createdAt");
        }

        public String latestActivityAt() {
            return getString("latestActivityAt");
        }

        public int totalRows() {
            return getIntValue("totalRows");
        }

        public double totalAmount() {
            return getDoubleValue("totalAmount");
        }

        public int initiatedCount() {
            return getIntValue("initiatedCount");
        }

        public int pendingCount() {
            return getIntValue("pendingCount");
        }

        public int successCount() {
            return getIntValue("successCount");
        }

        public int failedCount() {
            return getIntValue("failedCount");
        }

        public int inFlightCount() {
            return getIntValue("inFlightCount");
        }

        public int cancelledCount() {
            return getIntValue("cancelledCount");
        }
    }

    public static final class PayoutBatchDetailsDto extends JsonModel {
        public PayoutBatchDetailsDto(JsonObject json) {
            super(json);
        }

        public PayoutBatchSummaryDto batch() {
            JsonObject obj = getObject("batch");
            return obj == null ? null : new PayoutBatchSummaryDto(obj);
        }

        public List<PaymentResponseDto> payments() {
            return getList("payments", PaymentResponseDto::new);
        }

        public OffsetPagination pagination() {
            JsonObject obj = getObject("pagination");
            return obj == null ? null : new OffsetPagination(obj);
        }
    }

    public static final class ScheduledPayoutBatchSummaryDto extends JsonModel {
        public ScheduledPayoutBatchSummaryDto(JsonObject json) {
            super(json);
        }

        public String batchId() {
            return getString("batchId");
        }

        public ScheduledPayoutBatchSource source() {
            return getEnum("source", ScheduledPayoutBatchSource::fromWire);
        }

        public ScheduledPayoutBatchStatus status() {
            return getEnum("status", ScheduledPayoutBatchStatus::fromWire);
        }

        public String commandId() {
            return getString("commandId");
        }

        public String providerAccountId() {
            return getString("providerAccountId");
        }

        public String createdAt() {
            return getString("createdAt");
        }

        public String releaseAt() {
            return getString("releaseAt");
        }

        public String latestActivityAt() {
            return getString("latestActivityAt");
        }

        public int totalRows() {
            return getIntValue("totalRows");
        }

        public double totalAmount() {
            return getDoubleValue("totalAmount");
        }

        public double reservedAmount() {
            return getDoubleValue("reservedAmount");
        }

        public int holdWindowHours() {
            return getIntValue("holdWindowHours");
        }

        public boolean approvalRequired() {
            return getBooleanValue("approvalRequired");
        }

        public String approvedAt() {
            return getString("approvedAt");
        }

        public PayoutApprovalRequestStatus approvalStatus() {
            return getEnum("approvalStatus", PayoutApprovalRequestStatus::fromWire);
        }

        public Double projectedBalanceAfterReserve() {
            return getDouble("projectedBalanceAfterReserve");
        }

        public Double projectedDailyExposure() {
            return getDouble("projectedDailyExposure");
        }

        public String statusReason() {
            return getString("statusReason");
        }

        /** Backend-driven allowed-actions contract. */
        public List<ResourceAction> actions() {
            return getList("actions", ResourceAction::new);
        }
    }

    public static final class ScheduledPayoutBatchItemDto extends JsonModel {
        public ScheduledPayoutBatchItemDto(JsonObject json) {
            super(json);
        }

        public int rowNumber() {
            return getIntValue("rowNumber");
        }

        public String phoneNumber() {
            return getString("phoneNumber");
        }

        public double amount() {
            return getDoubleValue("amount");
        }

        public String remarks() {
            return getString("remarks");
        }

        public String occasion() {
            return getString("occasion");
        }

        public ScheduledPayoutItemStatus status() {
            return getEnum("status", ScheduledPayoutItemStatus::fromWire);
        }

        public String executionPaymentId() {
            return getString("executionPaymentId");
        }
    }

    public static final class ScheduledPayoutBatchDetailsDto extends JsonModel {
        public ScheduledPayoutBatchDetailsDto(JsonObject json) {
            super(json);
        }

        public ScheduledPayoutBatchSummaryDto batch() {
            JsonObject obj = getObject("batch");
            return obj == null ? null : new ScheduledPayoutBatchSummaryDto(obj);
        }

        public List<ScheduledPayoutBatchItemDto> items() {
            return getList("items", ScheduledPayoutBatchItemDto::new);
        }

        public OffsetPagination pagination() {
            JsonObject obj = getObject("pagination");
            return obj == null ? null : new OffsetPagination(obj);
        }
    }

    public static final class ScheduledPayoutBatchActionResponseDto extends JsonModel {
        public ScheduledPayoutBatchActionResponseDto(JsonObject json) {
            super(json);
        }

        public String batchId() {
            return getString("batchId");
        }

        public ScheduledPayoutBatchStatus status() {
            return getEnum("status", ScheduledPayoutBatchStatus::fromWire);
        }

        public String releaseAt() {
            return getString("releaseAt");
        }

        public boolean approvalRequired() {
            return getBooleanValue("approvalRequired");
        }

        public boolean approvalRequested() {
            return getBooleanValue("approvalRequested");
        }

        /** {@code "CANCELLED"}, {@code "APPROVAL_RESENT"}, {@code "RESTORED"}, {@code "REFRESHED"}, or {@code "EXECUTED_NOW"}. */
        public String action() {
            return getString("action");
        }
    }

    public static final class PayoutSummaryDto extends JsonModel {
        public PayoutSummaryDto(JsonObject json) {
            super(json);
        }

        public int totalSentCount() {
            return getIntValue("totalSentCount");
        }

        public double totalSentAmount() {
            return getDoubleValue("totalSentAmount");
        }

        public int windowSentCount() {
            return getIntValue("windowSentCount");
        }

        public double windowSentAmount() {
            return getDoubleValue("windowSentAmount");
        }

        public int todaySentCount() {
            return getIntValue("todaySentCount");
        }

        public double todaySentAmount() {
            return getDoubleValue("todaySentAmount");
        }

        public int monthSentCount() {
            return getIntValue("monthSentCount");
        }

        public double monthSentAmount() {
            return getDoubleValue("monthSentAmount");
        }

        public int inFlightCount() {
            return getIntValue("inFlightCount");
        }

        public double inFlightAmount() {
            return getDoubleValue("inFlightAmount");
        }

        public int failedCount() {
            return getIntValue("failedCount");
        }

        public double failedAmount() {
            return getDoubleValue("failedAmount");
        }

        public int bulkQueuedCount() {
            return getIntValue("bulkQueuedCount");
        }

        public double bulkQueuedAmount() {
            return getDoubleValue("bulkQueuedAmount");
        }

        public int heldScheduledCount() {
            return getIntValue("heldScheduledCount");
        }

        public double heldReservedAmount() {
            return getDoubleValue("heldReservedAmount");
        }

        public double todayCommittedAmount() {
            return getDoubleValue("todayCommittedAmount");
        }

        public double todayReservedAmount() {
            return getDoubleValue("todayReservedAmount");
        }

        public double dailyLimit() {
            return getDoubleValue("dailyLimit");
        }

        public double remainingDailyCapacity() {
            return getDoubleValue("remainingDailyCapacity");
        }

        public Double workingBalance() {
            return getDouble("workingBalance");
        }

        public Double projectedAvailableBalance() {
            return getDouble("projectedAvailableBalance");
        }

        public double lowBalanceThreshold() {
            return getDoubleValue("lowBalanceThreshold");
        }

        public boolean isLowBalance() {
            return getBooleanValue("isLowBalance");
        }

        public double successRate() {
            return getDoubleValue("successRate");
        }
    }

    public static final class PayoutBalanceHistoryPointDto extends JsonModel {
        public PayoutBalanceHistoryPointDto(JsonObject json) {
            super(json);
        }

        public String capturedAt() {
            return getString("capturedAt");
        }

        public Double workingBalance() {
            return getDouble("workingBalance");
        }

        public Double utilityBalance() {
            return getDouble("utilityBalance");
        }

        public Double totalBalance() {
            return getDouble("totalBalance");
        }
    }

    public static final class PayoutBalanceHistorySummaryDto extends JsonModel {
        public PayoutBalanceHistorySummaryDto(JsonObject json) {
            super(json);
        }

        public int capturedCount() {
            return getIntValue("capturedCount");
        }

        public String firstCapturedAt() {
            return getString("firstCapturedAt");
        }

        public String lastCapturedAt() {
            return getString("lastCapturedAt");
        }

        public Double latestWorkingBalance() {
            return getDouble("latestWorkingBalance");
        }

        public Double latestUtilityBalance() {
            return getDouble("latestUtilityBalance");
        }

        public Double latestTotalBalance() {
            return getDouble("latestTotalBalance");
        }

        public Double lowestWorkingBalance() {
            return getDouble("lowestWorkingBalance");
        }

        public Double highestWorkingBalance() {
            return getDouble("highestWorkingBalance");
        }
    }

    public static final class PayoutBalanceHistoryDto extends JsonModel {
        public PayoutBalanceHistoryDto(JsonObject json) {
            super(json);
        }

        public String configId() {
            return getString("configId");
        }

        public String configName() {
            return getString("configName");
        }

        public String shortCode() {
            return getString("shortCode");
        }

        public int windowDays() {
            return getIntValue("windowDays");
        }

        /** {@code "snapshot"} or {@code "day"}. */
        public String granularity() {
            return getString("granularity");
        }

        public List<PayoutBalanceHistoryPointDto> points() {
            return getList("points", PayoutBalanceHistoryPointDto::new);
        }

        public PayoutBalanceHistorySummaryDto summary() {
            JsonObject obj = getObject("summary");
            return obj == null ? null : new PayoutBalanceHistorySummaryDto(obj);
        }
    }
}

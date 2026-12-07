package ke.co.vectapay.sdk.resources;

import ke.co.vectapay.sdk.json.JsonModel;
import ke.co.vectapay.sdk.json.JsonObject;
import ke.co.vectapay.sdk.json.JsonValue;
import ke.co.vectapay.sdk.model.PaymentResponseDto;
import ke.co.vectapay.sdk.transport.HttpTransport;
import ke.co.vectapay.sdk.transport.RequestBody;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

/** Match or dispute unreconciled C2B payments. */
public final class ReconciliationResource {
    private final HttpTransport http;

    public ReconciliationResource(HttpTransport http) {
        this.http = http;
    }

    public ReconciliationSummaryDto summary() {
        JsonValue result = http.requestWithRetry("GET", "/payments/reconciliation/summary", null);
        return new ReconciliationSummaryDto((JsonObject) result);
    }

    public MerchantReconciliationSummaryDto merchantSummary() {
        JsonValue result = http.requestWithRetry("GET", "/payments/reconciliation/merchant-summary", null);
        return new MerchantReconciliationSummaryDto((JsonObject) result);
    }

    public PaymentResponseDto match(String paymentId, ReconcilePaymentRequest request) {
        JsonValue result = http.requestWithRetry(
            "POST", "/payments/" + urlEncode(paymentId) + "/reconciliation/match", RequestBody.json(toBody(request)));
        return new PaymentResponseDto((JsonObject) result);
    }

    public PaymentResponseDto match(String paymentId) {
        return match(paymentId, null);
    }

    public PaymentResponseDto dispute(String paymentId, ReconcilePaymentRequest request) {
        JsonValue result = http.requestWithRetry(
            "POST", "/payments/" + urlEncode(paymentId) + "/reconciliation/dispute", RequestBody.json(toBody(request)));
        return new PaymentResponseDto((JsonObject) result);
    }

    public PaymentResponseDto dispute(String paymentId) {
        return dispute(paymentId, null);
    }

    private static Map<String, Object> toBody(ReconcilePaymentRequest request) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("matchedToInvoiceId", request == null ? null : request.matchedToInvoiceId);
        body.put("note", request == null ? null : request.note);
        return body;
    }

    private static String urlEncode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    public static final class ReconcilePaymentRequest {
        private String matchedToInvoiceId;
        private String note;

        public ReconcilePaymentRequest matchedToInvoiceId(String matchedToInvoiceId) {
            this.matchedToInvoiceId = matchedToInvoiceId;
            return this;
        }

        public ReconcilePaymentRequest note(String note) {
            this.note = note;
            return this;
        }
    }

    public static final class ReconciliationSummaryDto extends JsonModel {
        public ReconciliationSummaryDto(JsonObject json) {
            super(json);
        }

        public int totalC2BCount() {
            return getIntValue("totalC2BCount");
        }

        public double totalC2BAmount() {
            return getDoubleValue("totalC2BAmount");
        }

        public int matchedCount() {
            return getIntValue("matchedCount");
        }

        public double matchedAmount() {
            return getDoubleValue("matchedAmount");
        }

        public int unmatchedCount() {
            return getIntValue("unmatchedCount");
        }

        public double unmatchedAmount() {
            return getDoubleValue("unmatchedAmount");
        }

        public int disputedCount() {
            return getIntValue("disputedCount");
        }

        public double disputedAmount() {
            return getDoubleValue("disputedAmount");
        }

        public int refundedCount() {
            return getIntValue("refundedCount");
        }

        public double refundedAmount() {
            return getDoubleValue("refundedAmount");
        }
    }

    public static final class MerchantReconciliationSummaryDto extends JsonModel {
        public MerchantReconciliationSummaryDto(JsonObject json) {
            super(json);
        }

        public int paymentsInCount() {
            return getIntValue("paymentsInCount");
        }

        public double paymentsInAmount() {
            return getDoubleValue("paymentsInAmount");
        }

        public int matchedCount() {
            return getIntValue("matchedCount");
        }

        public double matchedAmount() {
            return getDoubleValue("matchedAmount");
        }

        public int unmatchedCount() {
            return getIntValue("unmatchedCount");
        }

        public double unmatchedAmount() {
            return getDoubleValue("unmatchedAmount");
        }

        public int disputedCount() {
            return getIntValue("disputedCount");
        }

        public double disputedAmount() {
            return getDoubleValue("disputedAmount");
        }

        public int refundedCount() {
            return getIntValue("refundedCount");
        }

        public double refundedAmount() {
            return getDoubleValue("refundedAmount");
        }

        public int needsReviewCount() {
            return getIntValue("needsReviewCount");
        }

        public double needsReviewAmount() {
            return getDoubleValue("needsReviewAmount");
        }

        public int awaitingBalanceCount() {
            return getIntValue("awaitingBalanceCount");
        }
    }
}

package ke.co.vectapay.sdk.model;

import ke.co.vectapay.sdk.json.JsonModel;
import ke.co.vectapay.sdk.json.JsonObject;
import ke.co.vectapay.sdk.money.MoneyDto;
import java.util.Map;

/** A payment as returned by list/refund/reconciliation endpoints. */
public final class PaymentResponseDto extends JsonModel {
    public PaymentResponseDto(JsonObject json) {
        super(json);
    }

    public String id() {
        return getString("id");
    }

    public String phoneNumber() {
        return getString("phoneNumber");
    }

    /** Legacy major-unit numeric amount — prefer {@link #money()}. */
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

    public String merchantRequestId() {
        return getString("merchantRequestId");
    }

    public String checkoutRequestId() {
        return getString("checkoutRequestId");
    }

    public PublicPaymentStatus status() {
        return getEnum("status", PublicPaymentStatus::fromWire);
    }

    public PaymentType paymentType() {
        return getEnum("paymentType", PaymentType::fromWire);
    }

    public ReconciliationStatus reconciliationStatus() {
        return getEnum("reconciliationStatus", ReconciliationStatus::fromWire);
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

    public boolean webhookDelivered() {
        return getBooleanValue("webhookDelivered");
    }

    public String createdAt() {
        return getString("createdAt");
    }

    public String updatedAt() {
        return getString("updatedAt");
    }
}

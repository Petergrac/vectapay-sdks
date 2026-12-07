package ke.co.vectapay.sdk.smoketest;

import ke.co.vectapay.sdk.VectaPayClient;
import ke.co.vectapay.sdk.money.Money;
import ke.co.vectapay.sdk.transport.VectaPayClientConfig;
import ke.co.vectapay.sdk.utils.AmountValidation;
import ke.co.vectapay.sdk.utils.PhoneNumbers;
import ke.co.vectapay.sdk.webhooks.WebhookEvent;
import ke.co.vectapay.sdk.webhooks.WebhookHandler;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

/**
 * Exercises phone formatting, money conversion, and — most importantly — webhook signature
 * verification, computed independently of {@link WebhookHandler}'s own hashing code so this
 * actually validates the verifier against a signature it did not produce itself.
 */
public final class SmokeTest {
    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) throws Exception {
        System.out.println("== VectaPay Java SDK smoke test ==\n");

        phoneNumberFormatting();
        moneyConversion();
        webhookSignatureVerification();
        clientConstruction();

        System.out.println();
        if (failed == 0) {
            System.out.println("All " + passed + " checks passed.");
        } else {
            System.out.println(passed + " passed, " + failed + " FAILED.");
            System.exit(1);
        }
    }

    private static void phoneNumberFormatting() {
        System.out.println("-- Phone number formatting --");
        check("0712345678 -> 254712345678", () ->
            PhoneNumbers.formatPhoneNumber("0712345678").equals("254712345678"));
        check("+254712345678 -> 254712345678", () ->
            PhoneNumbers.formatPhoneNumber("+254712345678").equals("254712345678"));
        check("712345678 -> 254712345678", () ->
            PhoneNumbers.formatPhoneNumber("712345678").equals("254712345678"));
        check("254712345678 -> 254712345678", () ->
            PhoneNumbers.formatPhoneNumber("254712345678").equals("254712345678"));
        check("0112345678 (Airtel-range 01) -> 254112345678", () ->
            PhoneNumbers.formatPhoneNumber("0112345678").equals("254112345678"));
        check("invalid phone number throws", () -> {
            try {
                PhoneNumbers.formatPhoneNumber("not-a-phone");
                return false;
            } catch (IllegalArgumentException e) {
                return true;
            }
        });
        System.out.println();
    }

    private static void moneyConversion() {
        System.out.println("-- Money conversion round-trip --");
        Money fiveHundred = Money.of(50000);
        check("Money.of(50000) is 50000/KES", () ->
            fiveHundred.amount().equals("50000") && fiveHundred.currency().equals("KES"));
        check("Money.of(50000) -> 500.00 major units", () ->
            fiveHundred.toDecimalUnitDecimal().compareTo(new BigDecimal("500.00")) == 0);
        check("Money.of(\"123450\") -> 1234.50 major units", () ->
            Money.of("123450").toDecimalUnitDecimal().compareTo(new BigDecimal("1234.50")) == 0);
        check("non-integer amount string throws", () -> {
            try {
                Money.of("12.50");
                return false;
            } catch (IllegalArgumentException e) {
                return true;
            }
        });
        check("AmountValidation accepts the KES 10-150,000 boundary inclusive", () -> {
            AmountValidation.validateAmount(Money.of(1000));      // KES 10
            AmountValidation.validateAmount(Money.of(15_000_000)); // KES 150,000
            return true;
        });
        check("AmountValidation rejects below KES 10", () -> {
            try {
                AmountValidation.validateAmount(Money.of(500)); // KES 5
                return false;
            } catch (IllegalArgumentException e) {
                return true;
            }
        });
        check("AmountValidation rejects above KES 150,000", () -> {
            try {
                AmountValidation.validateAmount(Money.of(15_000_100)); // KES 150,001
                return false;
            } catch (IllegalArgumentException e) {
                return true;
            }
        });
        System.out.println();
    }

    private static void webhookSignatureVerification() throws NoSuchAlgorithmException, InvalidKeyException {
        System.out.println("-- Webhook signature verification (the part most likely to have a subtle bug) --");

        String secret = "whsec_test_secret_12345";
        String payload = """
            {"id":"evt_test_1","type":"payment.succeeded","createdAt":"2026-08-26T10:15:00Z",\
            "data":{"paymentId":"pay_abc123","status":"SUCCESS","direction":"inbound",\
            "amount":{"amount":"50000","currency":"KES","formatted":"KES 500.00"},\
            "method":"STK_PUSH","provider":"MPESA","reference":"INV-001",\
            "customer":{"phone":"254712345678","email":null},\
            "completedAt":"2026-08-26T10:15:32Z","failure":null,\
            "metadata":{"orderId":"ORD-123"},"providerDetails":null},"test":true}""";
        String failedPayload = """
            {"id":"evt_test_2","type":"payment.failed","createdAt":"2026-08-26T11:00:00Z",\
            "data":{"paymentId":"pay_def456","status":"FAILED","direction":"inbound",\
            "amount":{"amount":"20000","currency":"KES","formatted":"KES 200.00"},\
            "method":"STK_PUSH","provider":"MPESA","reference":"INV-002",\
            "customer":{"phone":"254733445566","email":null},\
            "completedAt":null,\
            "failure":{"code":"INSUFFICIENT_FUNDS","message":"The customer does not have enough funds."},\
            "metadata":null,"providerDetails":null},"test":true}""";

        String signature = computeSignatureIndependently(payload, secret);
        String failedSignature = computeSignatureIndependently(failedPayload, secret);
        System.out.println("  computed signature: " + signature);

        WebhookHandler handler = new WebhookHandler(secret);

        check("verifySignature accepts a correctly-signed payload", () ->
            handler.verifySignature(payload, signature));

        check("verifySignature rejects a tampered payload under the original signature", () ->
            !handler.verifySignature(payload.replace("50000", "99999"), signature));

        check("verifySignature rejects the right payload verified under the wrong secret", () ->
            !new WebhookHandler("wrong_secret").verifySignature(payload, signature));

        check("verifySignature rejects a header missing the v1= version prefix", () ->
            !handler.verifySignature(payload, signature.replace("v1=", "")));

        check("verifySignature rejects non-hex garbage after v1=", () ->
            !handler.verifySignature(payload, "v1=not-valid-hex"));

        check("parseEvent returns a fully-typed WebhookEvent for a payment.succeeded payload", () -> {
            WebhookEvent event = handler.parseEvent(payload, signature);
            return event.id().equals("evt_test_1")
                && event.data().paymentId().equals("pay_abc123")
                && event.data().amount().amount().equals("50000")
                && Boolean.TRUE.equals(event.test());
        });

        check("parseEvent decodes a FailureCode enum member on a payment.failed payload", () -> {
            WebhookEvent event = handler.parseEvent(failedPayload, failedSignature);
            return event.data().failure() != null
                && event.data().failure().code() == ke.co.vectapay.sdk.webhooks.FailureCode.INSUFFICIENT_FUNDS;
        });

        check("parseEvent throws on an invalid signature", () -> {
            try {
                handler.parseEvent(payload, "v1=" + "00".repeat(32));
                return false;
            } catch (IllegalArgumentException e) {
                return true;
            }
        });

        System.out.println();
    }

    /**
     * Computes the signature the same way the backend would, using {@link Mac} directly —
     * deliberately NOT calling into {@link WebhookHandler}'s own hashing code, so the checks above
     * actually validate the SDK's verifier against a signature it did not produce itself.
     */
    private static String computeSignatureIndependently(String payload, String secret)
        throws NoSuchAlgorithmException, InvalidKeyException {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
        byte[] hash = mac.doFinal(payload.getBytes(StandardCharsets.UTF_8));
        return "v1=" + HexFormat.of().formatHex(hash);
    }

    private static void clientConstruction() {
        System.out.println("-- Client construction --");
        check("VectaPayClient constructs and wires up all eight resources", () -> {
            VectaPayClient client = new VectaPayClient(VectaPayClientConfig.builder()
                .apiKey("pk_test_dummy_key_for_smoke_test")
                .build());
            return client.payments != null && client.expectedPayments != null
                && client.payouts != null && client.analytics != null
                && client.reconciliation != null && client.disputes != null && client.eventLog != null
                && client.subscriptions != null;
        });
        check("VectaPayClient rejects an empty API key", () -> {
            try {
                VectaPayClientConfig.builder().apiKey("").build();
                return false;
            } catch (IllegalArgumentException e) {
                return true;
            }
        });
        System.out.println();
    }

    private interface Assertion {
        boolean check() throws Exception;
    }

    private static void check(String description, Assertion assertion) {
        try {
            if (assertion.check()) {
                System.out.println("  [PASS] " + description);
                passed++;
            } else {
                System.out.println("  [FAIL] " + description);
                failed++;
            }
        } catch (Exception e) {
            System.out.println("  [FAIL] " + description + " (threw " + e + ")");
            failed++;
        }
    }
}

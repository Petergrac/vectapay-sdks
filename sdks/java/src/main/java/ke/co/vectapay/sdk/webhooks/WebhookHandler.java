package ke.co.vectapay.sdk.webhooks;

import ke.co.vectapay.sdk.json.JsonObject;
import ke.co.vectapay.sdk.json.JsonParser;
import ke.co.vectapay.sdk.json.JsonValue;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

/**
 * Verifies and parses webhook deliveries. Always verify before trusting a payload — without it,
 * anyone can POST a fake payment confirmation to your endpoint.
 *
 * <p>Deviation from the TS SDK: {@code parseEvent} there takes an already-{@code JSON.parse}'d
 * object and re-serializes it with {@code JSON.stringify} to check the signature, because that's
 * what a JS webhook framework typically hands you. A Java HTTP server (Servlet, HttpExchange, or
 * similar) typically hands you the exact raw request body text instead, so this port's
 * {@link #parseEvent(String, String)} verifies directly against that raw string and only parses
 * it afterward — no re-serialization step, and no risk of the signature check silently drifting
 * from what was actually signed due to key ordering or number formatting differences.
 *
 * <pre>{@code
 * WebhookHandler webhooks = new WebhookHandler(System.getenv("VECTAPAY_WEBHOOK_SECRET"));
 *
 * // rawBody is the exact bytes of the HTTP request body, decoded as UTF-8 — read it before any
 * // JSON parsing happens.
 * String signature = request.getHeader("X-Signature");
 * WebhookEvent event = webhooks.parseEvent(rawBody, signature); // throws if invalid
 * }</pre>
 */
public final class WebhookHandler {
    private static final String SIGNATURE_VERSION = "v1";
    private static final String HMAC_ALGORITHM = "HmacSHA256";

    private final String webhookSecret;

    public WebhookHandler(String webhookSecret) {
        this.webhookSecret = webhookSecret;
    }

    /** Verifies the {@code X-Signature: v1=<hex>} header against the raw request body string. */
    public boolean verifySignature(String payload, String receivedSignature) {
        if (receivedSignature == null) return false;
        int separator = receivedSignature.indexOf('=');
        if (separator < 0) return false;
        String version = receivedSignature.substring(0, separator);
        String hex = receivedSignature.substring(separator + 1);
        if (!SIGNATURE_VERSION.equals(version) || hex.isEmpty()) return false;

        byte[] receivedSigBytes;
        try {
            receivedSigBytes = hexToBytes(hex);
        } catch (IllegalArgumentException e) {
            return false;
        }

        byte[] expectedSig = hmacSha256(webhookSecret, payload);

        // MessageDigest.isEqual is constant-time in modern JDKs — do not replace with a hand-rolled
        // byte-by-byte loop or a short-circuiting equals() call.
        return MessageDigest.isEqual(expectedSig, receivedSigBytes);
    }

    /** Verifies the signature and returns the typed event. Throws if the signature does not match. */
    public WebhookEvent parseEvent(String rawBody, String signature) {
        if (!verifySignature(rawBody, signature)) {
            throw new IllegalArgumentException("Invalid webhook signature");
        }
        JsonValue parsed = JsonParser.parse(rawBody);
        if (!(parsed instanceof JsonObject obj)) {
            throw new IllegalArgumentException("Invalid webhook payload: expected a JSON object");
        }
        return new WebhookEvent(obj);
    }

    private static byte[] hmacSha256(String secret, String payload) {
        try {
            Mac mac = Mac.getInstance(HMAC_ALGORITHM);
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), HMAC_ALGORITHM));
            return mac.doFinal(payload.getBytes(StandardCharsets.UTF_8));
        } catch (NoSuchAlgorithmException | InvalidKeyException e) {
            throw new IllegalStateException("HmacSHA256 is unavailable in this JVM", e);
        }
    }

    private static byte[] hexToBytes(String hex) {
        if (hex.length() % 2 != 0 || !hex.matches("[0-9a-fA-F]+")) {
            throw new IllegalArgumentException("Invalid hex string");
        }
        byte[] bytes = new byte[hex.length() / 2];
        for (int i = 0; i < hex.length(); i += 2) {
            bytes[i / 2] = (byte) Integer.parseInt(hex.substring(i, i + 2), 16);
        }
        return bytes;
    }
}

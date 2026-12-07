package ke.co.vectapay.sdk.money;

import java.math.BigDecimal;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * An amount to send to the API: an integer <b>minor units</b> value plus an ISO-4217 currency
 * code — e.g. {@code Money.of(50000)} is KES 500.00. Never a float, never a decimal amount.
 *
 * <p>The platform's request DTOs currently take major-unit decimal numbers on the wire (e.g.
 * {@code 500.00}), not minor-unit strings. {@link #toDecimalUnitDecimal()} converts at this SDK's
 * boundary — every resource method calls it while building the request body, so callers only ever
 * handle minor units. A {@code Money} is never serialized as-is; it is always converted first.
 */
public final class Money {
    private static final Pattern DIGITS_ONLY = Pattern.compile("^\\d+$");
    private static final Map<String, Integer> MINOR_UNIT_EXPONENT = Map.of("KES", 2);

    private final String amount;
    private final String currency;

    private Money(String amount, String currency) {
        if (!DIGITS_ONLY.matcher(amount).matches()) {
            throw new IllegalArgumentException(
                "Money.amount must be an integer minor-units string, got \"" + amount + "\"");
        }
        this.amount = amount;
        this.currency = currency;
    }

    /** Builds a {@code Money} from a minor-unit integer (cents) in KES. */
    public static Money of(long amountMinor) {
        return of(amountMinor, "KES");
    }

    /** Builds a {@code Money} from a minor-unit integer (cents) in the given ISO-4217 currency. */
    public static Money of(long amountMinor, String currency) {
        return new Money(Long.toString(amountMinor), currency);
    }

    /** Builds a {@code Money} from an already-stringified minor-unit integer, in KES. */
    public static Money of(String amountMinor) {
        return of(amountMinor, "KES");
    }

    /** Builds a {@code Money} from an already-stringified minor-unit integer. */
    public static Money of(String amountMinor, String currency) {
        return new Money(amountMinor, currency);
    }

    public String amount() {
        return amount;
    }

    public String currency() {
        return currency;
    }

    /**
     * Converts to the major-unit decimal number the backend's REST DTOs expect on the wire (e.g.
     * {@code "50000"} minor units of KES becomes {@code 500.00}). Uses {@link BigDecimal}, never a
     * {@code double}, so no precision is lost in the conversion.
     */
    public BigDecimal toDecimalUnitDecimal() {
        int exponent = MINOR_UNIT_EXPONENT.getOrDefault(currency, 2);
        return new BigDecimal(amount).movePointLeft(exponent);
    }

    @Override
    public String toString() {
        return amount + " " + currency;
    }
}

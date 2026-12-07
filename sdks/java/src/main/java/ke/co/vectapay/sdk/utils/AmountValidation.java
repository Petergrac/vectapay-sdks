package ke.co.vectapay.sdk.utils;

import ke.co.vectapay.sdk.money.Money;
import java.math.BigDecimal;

/** Validates amounts against {@code payments.collect()}'s current KES range. The backend is the final authority. */
public final class AmountValidation {
    private static final BigDecimal COLLECT_MIN_KES = BigDecimal.valueOf(10);
    private static final BigDecimal COLLECT_MAX_KES = BigDecimal.valueOf(150_000);

    private AmountValidation() {
    }

    /**
     * Throws if {@code amount} falls outside the range {@code payments.collect()} currently
     * accepts (KES 10–150,000).
     */
    public static void validateAmount(Money amount) {
        BigDecimal major = amount.toDecimalUnitDecimal();
        if (major.compareTo(COLLECT_MIN_KES) < 0) {
            throw new IllegalArgumentException("Amount must be at least KES " + COLLECT_MIN_KES);
        }
        if (major.compareTo(COLLECT_MAX_KES) > 0) {
            throw new IllegalArgumentException("Amount must not exceed KES 150,000");
        }
    }
}

package ke.co.vectapay.sdk.json;

import java.math.BigDecimal;

/** A JSON number, keeping the exact source text so integer and decimal precision are never lost. */
public final class JsonNumber implements JsonValue {
    public final String raw;

    public JsonNumber(String raw) {
        this.raw = raw;
    }

    public static JsonNumber of(long value) {
        return new JsonNumber(Long.toString(value));
    }

    public static JsonNumber of(BigDecimal value) {
        return new JsonNumber(value.stripTrailingZeros().toPlainString());
    }

    public int intValue() {
        return (int) doubleValue();
    }

    public long longValue() {
        return bigDecimalValue().longValue();
    }

    public double doubleValue() {
        return Double.parseDouble(raw);
    }

    public BigDecimal bigDecimalValue() {
        return new BigDecimal(raw);
    }

    @Override
    public String toString() {
        return raw;
    }
}

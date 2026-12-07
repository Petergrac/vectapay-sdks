package ke.co.vectapay.sdk.money;

import ke.co.vectapay.sdk.json.JsonModel;
import ke.co.vectapay.sdk.json.JsonObject;

/**
 * The shape every API response carries for a money amount. {@code amount} is the exact integer
 * minor-units string (e.g. {@code "123450"} = KES 1,234.50); {@code formatted} is the display
 * string. Render {@link #formatted()} as-is — never format money yourself in application code.
 */
public final class MoneyDto extends JsonModel {
    public MoneyDto(JsonObject json) {
        super(json);
    }

    public String amount() {
        return getString("amount");
    }

    public String currency() {
        return getString("currency");
    }

    public String formatted() {
        return getString("formatted");
    }
}

package ke.co.vectapay.sdk.json;

import java.math.BigDecimal;
import java.util.Map;

/**
 * Serializes plain Java values and {@link JsonValue} trees to JSON text. Accepts {@code Map} (for
 * objects — keys are stringified, {@code null} values are dropped exactly like
 * {@code JSON.stringify} drops {@code undefined}/omits keys, matching the TS SDK's request-building
 * pattern of spreading optional fields that may be {@code undefined}), {@code Iterable} (for
 * arrays), {@code String}, {@code Number} ({@link BigDecimal} is stripped of trailing zeros so
 * {@code 500.00} serializes as {@code 500}, matching what a JS {@code Number} would produce),
 * {@code Boolean}, {@code null}, {@link JsonWritable}, and {@link JsonValue} itself.
 */
public final class JsonWriter {
    private JsonWriter() {
    }

    public static String write(Object value) {
        StringBuilder sb = new StringBuilder();
        writeValue(value, sb);
        return sb.toString();
    }

    @SuppressWarnings("unchecked")
    private static void writeValue(Object value, StringBuilder sb) {
        if (value == null || value instanceof JsonNull) {
            sb.append("null");
        } else if (value instanceof JsonWritable writable) {
            writeValue(writable.toJson(), sb);
        } else if (value instanceof JsonObject obj) {
            sb.append('{');
            boolean first = true;
            for (Map.Entry<String, JsonValue> entry : obj.entrySet()) {
                if (!first) sb.append(',');
                first = false;
                writeString(entry.getKey(), sb);
                sb.append(':');
                writeValue(entry.getValue(), sb);
            }
            sb.append('}');
        } else if (value instanceof JsonArray arr) {
            sb.append('[');
            for (int i = 0; i < arr.size(); i++) {
                if (i > 0) sb.append(',');
                writeValue(arr.get(i), sb);
            }
            sb.append(']');
        } else if (value instanceof JsonString s) {
            writeString(s.value, sb);
        } else if (value instanceof JsonNumber n) {
            sb.append(n.raw);
        } else if (value instanceof JsonBoolean b) {
            sb.append(b.value);
        } else if (value instanceof Map<?, ?> map) {
            sb.append('{');
            boolean first = true;
            for (Map.Entry<?, ?> entry : map.entrySet()) {
                if (entry.getValue() == null) continue; // omitted, like an `undefined` field in TS
                if (!first) sb.append(',');
                first = false;
                writeString(String.valueOf(entry.getKey()), sb);
                sb.append(':');
                writeValue(entry.getValue(), sb);
            }
            sb.append('}');
        } else if (value instanceof Iterable<?> iterable) {
            sb.append('[');
            boolean first = true;
            for (Object item : iterable) {
                if (!first) sb.append(',');
                first = false;
                writeValue(item, sb);
            }
            sb.append(']');
        } else if (value instanceof String s) {
            writeString(s, sb);
        } else if (value instanceof BigDecimal bd) {
            sb.append(bd.stripTrailingZeros().toPlainString());
        } else if (value instanceof Boolean b) {
            sb.append(b);
        } else if (value instanceof Number n) {
            sb.append(n);
        } else if (value instanceof Enum<?> e) {
            writeString(e.toString(), sb);
        } else {
            throw new IllegalArgumentException("Cannot serialize value of type " + value.getClass());
        }
    }

    private static void writeString(String s, StringBuilder sb) {
        sb.append('"');
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '"' -> sb.append("\\\"");
                case '\\' -> sb.append("\\\\");
                case '\b' -> sb.append("\\b");
                case '\f' -> sb.append("\\f");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                default -> {
                    if (c < 0x20) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
                }
            }
        }
        sb.append('"');
    }
}

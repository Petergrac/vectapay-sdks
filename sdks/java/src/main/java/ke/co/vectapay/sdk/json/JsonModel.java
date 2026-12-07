package ke.co.vectapay.sdk.json;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * Base class for typed read-only views over a parsed {@link JsonObject}.
 *
 * <p>The TS SDK's {@code request<T>()} does not validate or reconstruct response bodies — it
 * parses the HTTP response as JSON and returns it cast to the declared interface type (see
 * {@code core.ts}'s {@code request()}: {@code return data as T;}). A {@code JsonModel} subclass is
 * the Java equivalent of that same trust boundary: it wraps the raw parsed object and exposes
 * named, typed accessor methods over it, without re-validating that the backend actually sent
 * every field. Every response DTO in this SDK extends it.
 */
public abstract class JsonModel {
    protected final JsonObject json;

    protected JsonModel(JsonObject json) {
        this.json = json;
    }

    /** The underlying parsed JSON object, for callers who need a field this DTO doesn't expose. */
    public JsonObject raw() {
        return json;
    }

    protected String getString(String key) {
        JsonValue v = json.get(key);
        if (v instanceof JsonNull) return null;
        if (v instanceof JsonString s) return s.value;
        return v.toString();
    }

    protected Integer getInt(String key) {
        JsonValue v = json.get(key);
        if (v instanceof JsonNull) return null;
        return ((JsonNumber) v).intValue();
    }

    protected int getIntValue(String key) {
        Integer v = getInt(key);
        return v == null ? 0 : v;
    }

    protected Long getLong(String key) {
        JsonValue v = json.get(key);
        if (v instanceof JsonNull) return null;
        return ((JsonNumber) v).longValue();
    }

    protected long getLongValue(String key) {
        Long v = getLong(key);
        return v == null ? 0L : v;
    }

    protected Double getDouble(String key) {
        JsonValue v = json.get(key);
        if (v instanceof JsonNull) return null;
        return ((JsonNumber) v).doubleValue();
    }

    protected double getDoubleValue(String key) {
        Double v = getDouble(key);
        return v == null ? 0.0 : v;
    }

    protected BigDecimal getBigDecimal(String key) {
        JsonValue v = json.get(key);
        if (v instanceof JsonNull) return null;
        return ((JsonNumber) v).bigDecimalValue();
    }

    protected Boolean getBoolean(String key) {
        JsonValue v = json.get(key);
        if (v instanceof JsonNull) return null;
        return ((JsonBoolean) v).value;
    }

    protected boolean getBooleanValue(String key) {
        Boolean v = getBoolean(key);
        return v != null && v;
    }

    protected JsonObject getObject(String key) {
        JsonValue v = json.get(key);
        if (v instanceof JsonNull) return null;
        return (JsonObject) v;
    }

    protected JsonArray getArray(String key) {
        JsonValue v = json.get(key);
        if (v instanceof JsonNull) return null;
        return (JsonArray) v;
    }

    protected <T> List<T> getList(String key, Function<JsonObject, T> mapper) {
        JsonArray arr = getArray(key);
        return arr == null ? null : arr.mapObjects(mapper);
    }

    protected List<String> getStringList(String key) {
        JsonArray arr = getArray(key);
        return arr == null ? null : arr.asStringList();
    }

    protected <E extends Enum<E>> E getEnum(String key, Function<String, E> fromWire) {
        String value = getString(key);
        return value == null ? null : fromWire.apply(value);
    }

    /** Reads a `Record<string, unknown>`-shaped field as a plain, JSON-shaped Java object graph. */
    protected Map<String, Object> getMetadata(String key) {
        JsonObject obj = getObject(key);
        return obj == null ? null : (Map<String, Object>) toPlain(obj);
    }

    /** Converts a {@link JsonValue} into plain Java values: Map, List, String, Number, Boolean, or null. */
    public static Object toPlain(JsonValue value) {
        if (value == null || value instanceof JsonNull) return null;
        if (value instanceof JsonString s) return s.value;
        if (value instanceof JsonBoolean b) return b.value;
        if (value instanceof JsonNumber n) return n.bigDecimalValue();
        if (value instanceof JsonArray arr) {
            List<Object> list = new ArrayList<>();
            for (JsonValue item : arr.items()) list.add(toPlain(item));
            return list;
        }
        if (value instanceof JsonObject obj) {
            Map<String, Object> map = new LinkedHashMap<>();
            for (Map.Entry<String, JsonValue> entry : obj.entrySet()) {
                map.put(entry.getKey(), toPlain(entry.getValue()));
            }
            return map;
        }
        throw new IllegalArgumentException("Unknown JsonValue type: " + value.getClass());
    }

    @Override
    public String toString() {
        return json.toString();
    }
}

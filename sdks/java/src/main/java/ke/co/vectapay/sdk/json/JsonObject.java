package ke.co.vectapay.sdk.json;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/** A JSON object. Preserves insertion order, same as a parsed JS object would. */
public final class JsonObject implements JsonValue {
    private final LinkedHashMap<String, JsonValue> members;

    public JsonObject() {
        this.members = new LinkedHashMap<>();
    }

    public JsonObject(Map<String, JsonValue> members) {
        this.members = new LinkedHashMap<>(members);
    }

    public JsonObject put(String key, JsonValue value) {
        members.put(key, value == null ? JsonNull.INSTANCE : value);
        return this;
    }

    /** Returns the value at {@code key}, or {@link JsonNull#INSTANCE} if absent. Never returns Java {@code null}. */
    public JsonValue get(String key) {
        return members.getOrDefault(key, JsonNull.INSTANCE);
    }

    public boolean has(String key) {
        JsonValue v = members.get(key);
        return v != null && !(v instanceof JsonNull);
    }

    public Set<Map.Entry<String, JsonValue>> entrySet() {
        return Collections.unmodifiableSet(members.entrySet());
    }

    public Set<String> keySet() {
        return Collections.unmodifiableSet(members.keySet());
    }

    public int size() {
        return members.size();
    }

    @Override
    public String toString() {
        return JsonWriter.write(this);
    }
}

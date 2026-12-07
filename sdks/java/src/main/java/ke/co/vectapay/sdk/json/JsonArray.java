package ke.co.vectapay.sdk.json;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

/** A JSON array. */
public final class JsonArray implements JsonValue {
    private final List<JsonValue> items;

    public JsonArray() {
        this.items = new ArrayList<>();
    }

    public JsonArray(List<JsonValue> items) {
        this.items = new ArrayList<>(items);
    }

    public JsonArray add(JsonValue value) {
        items.add(value);
        return this;
    }

    public int size() {
        return items.size();
    }

    public JsonValue get(int index) {
        return items.get(index);
    }

    /** An unmodifiable view of the underlying elements. */
    public List<JsonValue> items() {
        return Collections.unmodifiableList(items);
    }

    /** Maps every element — assumed to be a {@link JsonObject} — through {@code mapper}. */
    public <T> List<T> mapObjects(Function<JsonObject, T> mapper) {
        return items.stream()
            .map(v -> mapper.apply((JsonObject) v))
            .collect(Collectors.toList());
    }

    /** Reads every element as a JSON string. */
    public List<String> asStringList() {
        return items.stream()
            .map(v -> v instanceof JsonString s ? s.value : v.toString())
            .collect(Collectors.toList());
    }

    @Override
    public String toString() {
        return JsonWriter.write(this);
    }
}

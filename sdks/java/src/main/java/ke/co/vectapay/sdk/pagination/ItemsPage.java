package ke.co.vectapay.sdk.pagination;

import ke.co.vectapay.sdk.json.JsonModel;
import ke.co.vectapay.sdk.json.JsonObject;
import java.util.List;
import java.util.function.Function;

/** The {@code {items: T[], total, page, pageSize}} list shape used by disputes and the event log. */
public final class ItemsPage<T> extends JsonModel {
    private final Function<JsonObject, T> itemMapper;

    public ItemsPage(JsonObject json, Function<JsonObject, T> itemMapper) {
        super(json);
        this.itemMapper = itemMapper;
    }

    public List<T> items() {
        return getList("items", itemMapper);
    }

    public int total() {
        return getIntValue("total");
    }

    public int page() {
        return getIntValue("page");
    }

    public int pageSize() {
        return getIntValue("pageSize");
    }
}

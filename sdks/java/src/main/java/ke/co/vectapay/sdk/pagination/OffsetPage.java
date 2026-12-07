package ke.co.vectapay.sdk.pagination;

import ke.co.vectapay.sdk.json.JsonModel;
import ke.co.vectapay.sdk.json.JsonObject;
import java.util.List;
import java.util.function.Function;

/** The {@code {data: T[], pagination: {...}}} list shape used by payments and payout batches. */
public final class OffsetPage<T> extends JsonModel {
    private final Function<JsonObject, T> itemMapper;

    public OffsetPage(JsonObject json, Function<JsonObject, T> itemMapper) {
        super(json);
        this.itemMapper = itemMapper;
    }

    public List<T> data() {
        return getList("data", itemMapper);
    }

    public OffsetPagination pagination() {
        return new OffsetPagination(getObject("pagination"));
    }
}

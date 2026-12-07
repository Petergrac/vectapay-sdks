package ke.co.vectapay.sdk.pagination;

import ke.co.vectapay.sdk.json.JsonModel;
import ke.co.vectapay.sdk.json.JsonObject;

public final class OffsetPagination extends JsonModel {
    public OffsetPagination(JsonObject json) {
        super(json);
    }

    public int total() {
        return getIntValue("total");
    }

    public int currentPage() {
        return getIntValue("currentPage");
    }

    public boolean hasNext() {
        return getBooleanValue("hasNext");
    }

    public boolean hasPrevious() {
        return getBooleanValue("hasPrevious");
    }

    public int totalPages() {
        return getIntValue("totalPages");
    }
}

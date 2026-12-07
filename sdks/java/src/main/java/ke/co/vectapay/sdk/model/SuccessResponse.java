package ke.co.vectapay.sdk.model;

import ke.co.vectapay.sdk.json.JsonModel;
import ke.co.vectapay.sdk.json.JsonObject;

/** The {@code {success: boolean}} shape a handful of action endpoints return. */
public final class SuccessResponse extends JsonModel {
    public SuccessResponse(JsonObject json) {
        super(json);
    }

    public boolean success() {
        return getBooleanValue("success");
    }
}

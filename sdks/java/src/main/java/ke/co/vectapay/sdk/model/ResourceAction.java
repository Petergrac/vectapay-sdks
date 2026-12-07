package ke.co.vectapay.sdk.model;

import ke.co.vectapay.sdk.json.JsonModel;
import ke.co.vectapay.sdk.json.JsonObject;

/**
 * The backend-driven "allowed actions" contract: a resource's response carries the actions its
 * current state actually allows, so the caller renders the list rather than re-deriving the
 * eligibility rule itself.
 */
public final class ResourceAction extends JsonModel {
    public ResourceAction(JsonObject json) {
        super(json);
    }

    public String id() {
        return getString("id");
    }

    public String label() {
        return getString("label");
    }

    public ActionVariant variant() {
        return getEnum("variant", ActionVariant::fromWire);
    }

    public boolean confirm() {
        return getBooleanValue("confirm");
    }

    /** {@code "required"} when set — whether a reason must be supplied to perform this action. */
    public String reason() {
        return getString("reason");
    }
}

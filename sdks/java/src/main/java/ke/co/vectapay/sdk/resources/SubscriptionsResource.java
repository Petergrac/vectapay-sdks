package ke.co.vectapay.sdk.resources;

import ke.co.vectapay.sdk.json.JsonObject;
import ke.co.vectapay.sdk.json.JsonValue;
import ke.co.vectapay.sdk.transport.HttpTransport;
import ke.co.vectapay.sdk.transport.QueryStrings;
import ke.co.vectapay.sdk.transport.RequestBody;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

/** Recurring billing — plans, customer subscriptions, per-period charges. */
public final class SubscriptionsResource {
    private final HttpTransport http;

    public SubscriptionsResource(HttpTransport http) {
        this.http = http;
    }

    /** Operations overview — counts, MRR, next due charge. */
    public JsonValue overview() {
        return http.requestWithRetry("GET", "/subscriptions/overview", null);
    }

    /** Paginated charge attempts across subscriptions. */
    public JsonValue listAttempts(Map<String, Object> params) {
        String query = QueryStrings.build(params == null ? Map.of() : params);
        return http.requestWithRetry("GET", "/subscriptions/attempts" + query, null);
    }

    /** Revenue analytics — MRR, churn, retry recovery, failure reasons. */
    public JsonValue analytics() {
        return http.requestWithRetry("GET", "/subscriptions/analytics", null);
    }

    /** Audit feed — every subscription action with actor + outcome. */
    public JsonValue audit(Map<String, Object> params) {
        String query = QueryStrings.build(params == null ? Map.of() : params);
        return http.requestWithRetry("GET", "/subscriptions/audit" + query, null);
    }

    /** Lists merchant plans, optionally filtered by draft/active/archived. */
    public JsonValue listPlans(Map<String, Object> params) {
        String query = QueryStrings.build(params == null ? Map.of() : params);
        return http.requestWithRetry("GET", "/subscriptions/plans" + query, null);
    }

    /** Creates a merchant plan — one offering customers can subscribe to. */
    public JsonValue createPlan(Map<String, Object> request) {
        return http.requestWithRetry("POST", "/subscriptions/plans", RequestBody.json(bodyOf(request)));
    }

    /** Updates a merchant plan (code, pricing, retry policy, flags). */
    public JsonValue updatePlan(String planId, Map<String, Object> request) {
        return http.requestWithRetry(
            "PATCH", "/subscriptions/plans/" + urlEncode(planId), RequestBody.json(bodyOf(request)));
    }

    /** Lists customer subscriptions with cursor pagination + filters. */
    public JsonValue list(Map<String, Object> params) {
        String query = QueryStrings.build(params == null ? Map.of() : params);
        return http.requestWithRetry("GET", "/subscriptions" + query, null);
    }

    /** Reads one customer subscription. */
    public JsonValue get(String subscriptionId) {
        return http.requestWithRetry("GET", "/subscriptions/" + urlEncode(subscriptionId), null);
    }

    /** Puts a customer on a plan (or on inline amount/interval pricing). */
    public JsonValue create(Map<String, Object> request) {
        return http.requestWithRetry("POST", "/subscriptions", RequestBody.json(bodyOf(request)));
    }

    /** Subscription timeline — record plus recent events + attempts. */
    public JsonValue activity(String subscriptionId) {
        return http.requestWithRetry(
            "GET", "/subscriptions/" + urlEncode(subscriptionId) + "/activity", null);
    }

    /** Runs an operator repair pass (queue due attempts, recover stuck ones). */
    public JsonValue repair(Map<String, Object> request) {
        return http.requestWithRetry(
            "POST", "/subscriptions/repair", RequestBody.json(bodyOf(request)));
    }

    /** Pauses billing — nothing is charged while paused. */
    public JsonValue pause(String subscriptionId, Map<String, Object> request) {
        return http.requestWithRetry(
            "POST",
            "/subscriptions/" + urlEncode(subscriptionId) + "/pause",
            RequestBody.json(bodyOf(request)));
    }

    /** Resumes a paused subscription. */
    public JsonValue resume(String subscriptionId, Map<String, Object> request) {
        return http.requestWithRetry(
            "POST",
            "/subscriptions/" + urlEncode(subscriptionId) + "/resume",
            RequestBody.json(bodyOf(request)));
    }

    /** Cancels now, or at period end with cancelAtPeriodEnd=true. */
    public JsonValue cancel(String subscriptionId, Map<String, Object> request) {
        return http.requestWithRetry(
            "POST",
            "/subscriptions/" + urlEncode(subscriptionId) + "/cancel",
            RequestBody.json(bodyOf(request)));
    }

    /**
     * Moves a subscription to another plan. The change takes effect at the next billing boundary;
     * there is no mid-period proration and no credit is issued.
     */
    public JsonValue changePlan(String subscriptionId, Map<String, Object> request) {
        return http.requestWithRetry(
            "POST",
            "/subscriptions/" + urlEncode(subscriptionId) + "/change-plan",
            RequestBody.json(bodyOf(request)));
    }

    /** Moves the next billing date (reschedules the pending charge attempt). */
    public JsonValue changeBillingDate(String subscriptionId, Map<String, Object> request) {
        return http.requestWithRetry(
            "POST",
            "/subscriptions/" + urlEncode(subscriptionId) + "/change-billing-date",
            RequestBody.json(bodyOf(request)));
    }

    /** Registers an M-Pesa Ratiba standing order (M-Pesa accounts only). */
    public JsonValue enableStandingOrder(String subscriptionId, Map<String, Object> request) {
        return http.requestWithRetry(
            "POST",
            "/subscriptions/" + urlEncode(subscriptionId) + "/standing-order",
            RequestBody.json(bodyOf(request)));
    }

    /** Schedules a future end date (max 2 years out). */
    public JsonValue scheduleEnd(String subscriptionId, Map<String, Object> request) {
        return http.requestWithRetry(
            "POST",
            "/subscriptions/" + urlEncode(subscriptionId) + "/schedule-end",
            RequestBody.json(bodyOf(request)));
    }

    /** Clears a previously scheduled end date. */
    public JsonValue clearEnd(String subscriptionId, Map<String, Object> request) {
        return http.requestWithRetry(
            "POST",
            "/subscriptions/" + urlEncode(subscriptionId) + "/clear-end",
            RequestBody.json(bodyOf(request)));
    }

    /** Queues an operator retry for the current billing period. */
    public JsonValue retryCharge(String subscriptionId, Map<String, Object> request) {
        return http.requestWithRetry(
            "POST",
            "/subscriptions/" + urlEncode(subscriptionId) + "/retry-charge",
            RequestBody.json(bodyOf(request)));
    }

    /** Charges one billing period — card (email) or mobile_money (phone). */
    public JsonValue initiateCharge(String subscriptionId, Map<String, Object> request) {
        return http.requestWithRetry(
            "POST",
            "/subscriptions/" + urlEncode(subscriptionId) + "/initiate-charge",
            RequestBody.json(bodyOf(request)));
    }

    /** One-off throttled status lookup — a support tool, not a poll target. */
    public JsonValue chargeStatus(String subscriptionId, String checkoutRequestId) {
        Map<String, Object> query = new LinkedHashMap<>();
        query.put("checkoutRequestId", checkoutRequestId);
        return http.requestWithRetry(
            "GET",
            "/subscriptions/" + urlEncode(subscriptionId) + "/charge-status"
                + QueryStrings.build(query),
            null);
    }

    private static Map<String, Object> bodyOf(Map<String, Object> request) {
        return request == null ? new LinkedHashMap<>() : request;
    }

    private static String urlEncode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}

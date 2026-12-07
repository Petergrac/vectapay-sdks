using System.Text.Json;
using VectaPay.Sdk;

namespace VectaPay.Sdk.Resources;

/// <summary>Recurring billing — plans, customer subscriptions, per-period charges.</summary>
public sealed class SubscriptionsResource
{
    private readonly VectaPayHttpTransport _http;

    internal SubscriptionsResource(VectaPayHttpTransport http) => _http = http;

    /// <summary>Operations overview — counts, MRR, next due charge.</summary>
    public Task<JsonElement> OverviewAsync(CancellationToken cancellationToken = default) =>
        _http.RequestWithRetryAsync<JsonElement>(HttpMethod.Get, "/subscriptions/overview", null, cancellationToken);

    /// <summary>Paginated charge attempts across subscriptions.</summary>
    public Task<JsonElement> ListAttemptsAsync(
        Dictionary<string, object?>? parameters = null, CancellationToken cancellationToken = default) =>
        _http.RequestWithRetryAsync<JsonElement>(
            HttpMethod.Get, $"/subscriptions/attempts{QueryString.Build(parameters)}", null, cancellationToken);

    /// <summary>Revenue analytics — MRR, churn, retry recovery, failure reasons.</summary>
    public Task<JsonElement> AnalyticsAsync(CancellationToken cancellationToken = default) =>
        _http.RequestWithRetryAsync<JsonElement>(HttpMethod.Get, "/subscriptions/analytics", null, cancellationToken);

    /// <summary>Audit feed — every subscription action with actor + outcome.</summary>
    public Task<JsonElement> AuditAsync(
        Dictionary<string, object?>? parameters = null, CancellationToken cancellationToken = default) =>
        _http.RequestWithRetryAsync<JsonElement>(
            HttpMethod.Get, $"/subscriptions/audit{QueryString.Build(parameters)}", null, cancellationToken);

    /// <summary>Lists merchant plans, optionally filtered by draft/active/archived.</summary>
    public Task<JsonElement> ListPlansAsync(
        Dictionary<string, object?>? parameters = null, CancellationToken cancellationToken = default) =>
        _http.RequestWithRetryAsync<JsonElement>(
            HttpMethod.Get, $"/subscriptions/plans{QueryString.Build(parameters)}", null, cancellationToken);

    /// <summary>Creates a merchant plan — one offering customers can subscribe to.</summary>
    public Task<JsonElement> CreatePlanAsync(
        Dictionary<string, object?> request, CancellationToken cancellationToken = default) =>
        _http.RequestWithRetryAsync<JsonElement>(HttpMethod.Post, "/subscriptions/plans", request, cancellationToken);

    /// <summary>Updates a merchant plan (code, pricing, retry policy, flags).</summary>
    public Task<JsonElement> UpdatePlanAsync(
        string planId, Dictionary<string, object?> request, CancellationToken cancellationToken = default) =>
        _http.RequestWithRetryAsync<JsonElement>(
            HttpMethod.Patch, $"/subscriptions/plans/{Uri.EscapeDataString(planId)}", request, cancellationToken);

    /// <summary>Lists customer subscriptions with cursor pagination + filters.</summary>
    public Task<JsonElement> ListAsync(
        Dictionary<string, object?>? parameters = null, CancellationToken cancellationToken = default) =>
        _http.RequestWithRetryAsync<JsonElement>(
            HttpMethod.Get, $"/subscriptions{QueryString.Build(parameters)}", null, cancellationToken);

    /// <summary>Subscription timeline — record plus recent events + attempts.</summary>
    public Task<JsonElement> ActivityAsync(string subscriptionId, CancellationToken cancellationToken = default) =>
        _http.RequestWithRetryAsync<JsonElement>(
            HttpMethod.Get, $"/subscriptions/{Uri.EscapeDataString(subscriptionId)}/activity", null, cancellationToken);

    /// <summary>Reads one customer subscription.</summary>
    public Task<JsonElement> GetAsync(string subscriptionId, CancellationToken cancellationToken = default) =>
        _http.RequestWithRetryAsync<JsonElement>(
            HttpMethod.Get, $"/subscriptions/{Uri.EscapeDataString(subscriptionId)}", null, cancellationToken);

    /// <summary>Puts a customer on a plan (or on inline amount/interval pricing).</summary>
    public Task<JsonElement> CreateAsync(
        Dictionary<string, object?> request, CancellationToken cancellationToken = default) =>
        _http.RequestWithRetryAsync<JsonElement>(HttpMethod.Post, "/subscriptions", request, cancellationToken);

    /// <summary>Runs an operator repair pass (queue due attempts, recover stuck ones).</summary>
    public Task<JsonElement> RepairAsync(
        Dictionary<string, object?> request, CancellationToken cancellationToken = default) =>
        _http.RequestWithRetryAsync<JsonElement>(HttpMethod.Post, "/subscriptions/repair", request, cancellationToken);

    /// <summary>Pauses billing — nothing is charged while paused.</summary>
    public Task<JsonElement> PauseAsync(
        string subscriptionId, Dictionary<string, object?>? request = null, CancellationToken cancellationToken = default) =>
        _http.RequestWithRetryAsync<JsonElement>(
            HttpMethod.Post, $"/subscriptions/{Uri.EscapeDataString(subscriptionId)}/pause", request, cancellationToken);

    /// <summary>Resumes a paused subscription.</summary>
    public Task<JsonElement> ResumeAsync(
        string subscriptionId, Dictionary<string, object?>? request = null, CancellationToken cancellationToken = default) =>
        _http.RequestWithRetryAsync<JsonElement>(
            HttpMethod.Post, $"/subscriptions/{Uri.EscapeDataString(subscriptionId)}/resume", request, cancellationToken);

    /// <summary>Cancels now, or at period end with cancelAtPeriodEnd=true.</summary>
    public Task<JsonElement> CancelAsync(
        string subscriptionId, Dictionary<string, object?>? request = null, CancellationToken cancellationToken = default) =>
        _http.RequestWithRetryAsync<JsonElement>(
            HttpMethod.Post, $"/subscriptions/{Uri.EscapeDataString(subscriptionId)}/cancel", request, cancellationToken);

    /// <summary>Moves a subscription to another plan. The change takes effect at the next billing boundary; there is no mid-period proration and no credit is issued.</summary>
    public Task<JsonElement> ChangePlanAsync(
        string subscriptionId, Dictionary<string, object?> request, CancellationToken cancellationToken = default) =>
        _http.RequestWithRetryAsync<JsonElement>(
            HttpMethod.Post, $"/subscriptions/{Uri.EscapeDataString(subscriptionId)}/change-plan", request, cancellationToken);

    /// <summary>Moves the next billing date (reschedules the pending charge attempt).</summary>
    public Task<JsonElement> ChangeBillingDateAsync(
        string subscriptionId, Dictionary<string, object?> request, CancellationToken cancellationToken = default) =>
        _http.RequestWithRetryAsync<JsonElement>(
            HttpMethod.Post, $"/subscriptions/{Uri.EscapeDataString(subscriptionId)}/change-billing-date", request, cancellationToken);

    /// <summary>Registers an M-Pesa Ratiba standing order (M-Pesa accounts only).</summary>
    public Task<JsonElement> EnableStandingOrderAsync(
        string subscriptionId, Dictionary<string, object?> request, CancellationToken cancellationToken = default) =>
        _http.RequestWithRetryAsync<JsonElement>(
            HttpMethod.Post, $"/subscriptions/{Uri.EscapeDataString(subscriptionId)}/standing-order", request, cancellationToken);

    /// <summary>Schedules a future end date (max 2 years out).</summary>
    public Task<JsonElement> ScheduleEndAsync(
        string subscriptionId, Dictionary<string, object?> request, CancellationToken cancellationToken = default) =>
        _http.RequestWithRetryAsync<JsonElement>(
            HttpMethod.Post, $"/subscriptions/{Uri.EscapeDataString(subscriptionId)}/schedule-end", request, cancellationToken);

    /// <summary>Clears a previously scheduled end date.</summary>
    public Task<JsonElement> ClearEndAsync(
        string subscriptionId, Dictionary<string, object?>? request = null, CancellationToken cancellationToken = default) =>
        _http.RequestWithRetryAsync<JsonElement>(
            HttpMethod.Post, $"/subscriptions/{Uri.EscapeDataString(subscriptionId)}/clear-end", request, cancellationToken);

    /// <summary>Queues an operator retry for the current billing period.</summary>
    public Task<JsonElement> RetryChargeAsync(
        string subscriptionId, Dictionary<string, object?> request, CancellationToken cancellationToken = default) =>
        _http.RequestWithRetryAsync<JsonElement>(
            HttpMethod.Post, $"/subscriptions/{Uri.EscapeDataString(subscriptionId)}/retry-charge", request, cancellationToken);

    /// <summary>Charges one billing period — card (email) or mobile_money (phone).</summary>
    public Task<JsonElement> InitiateChargeAsync(
        string subscriptionId, Dictionary<string, object?> request, CancellationToken cancellationToken = default) =>
        _http.RequestWithRetryAsync<JsonElement>(
            HttpMethod.Post, $"/subscriptions/{Uri.EscapeDataString(subscriptionId)}/initiate-charge", request, cancellationToken);

    /// <summary>One-off throttled status lookup — a support tool, not a poll target.</summary>
    public Task<JsonElement> ChargeStatusAsync(
        string subscriptionId, string checkoutRequestId, CancellationToken cancellationToken = default) =>
        _http.RequestWithRetryAsync<JsonElement>(
            HttpMethod.Get,
            $"/subscriptions/{Uri.EscapeDataString(subscriptionId)}/charge-status{QueryString.Build(new Dictionary<string, object?> { ["checkoutRequestId"] = checkoutRequestId })}",
            null, cancellationToken);
}
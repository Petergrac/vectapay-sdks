using VectaPay.Sdk.Models;

namespace VectaPay.Sdk.Resources;

public sealed record ReconcilePaymentRequest
{
    public string? MatchedToInvoiceId { get; init; }
    public string? Note { get; init; }
}

/// <summary>Match or dispute unreconciled C2B payments.</summary>
public sealed class ReconciliationResource
{
    private readonly VectaPayHttpTransport _http;

    internal ReconciliationResource(VectaPayHttpTransport http) => _http = http;

    public Task<ReconciliationSummaryDto> SummaryAsync(CancellationToken cancellationToken = default) =>
        _http.RequestWithRetryAsync<ReconciliationSummaryDto>(HttpMethod.Get, "/payments/reconciliation/summary", null, cancellationToken);

    public Task<MerchantReconciliationSummaryDto> MerchantSummaryAsync(CancellationToken cancellationToken = default) =>
        _http.RequestWithRetryAsync<MerchantReconciliationSummaryDto>(HttpMethod.Get, "/payments/reconciliation/merchant-summary", null, cancellationToken);

    public Task<PaymentResponseDto> MatchAsync(
        string paymentId,
        ReconcilePaymentRequest? request = null,
        CancellationToken cancellationToken = default) =>
        _http.RequestWithRetryAsync<PaymentResponseDto>(
            HttpMethod.Post,
            $"/payments/{paymentId}/reconciliation/match",
            request ?? new ReconcilePaymentRequest(),
            cancellationToken);

    public Task<PaymentResponseDto> DisputeAsync(
        string paymentId,
        ReconcilePaymentRequest? request = null,
        CancellationToken cancellationToken = default) =>
        _http.RequestWithRetryAsync<PaymentResponseDto>(
            HttpMethod.Post,
            $"/payments/{paymentId}/reconciliation/dispute",
            request ?? new ReconcilePaymentRequest(),
            cancellationToken);
}

using VectaPay.Sdk.Models;

namespace VectaPay.Sdk.Resources;

public sealed record ListDisputesParams
{
    public int? Page { get; init; }
    public int? PageSize { get; init; }
    public DisputeStatus? Status { get; init; }
}

/// <summary>Read payment disputes (Paystack).</summary>
public sealed class DisputesResource
{
    private readonly VectaPayHttpTransport _http;

    internal DisputesResource(VectaPayHttpTransport http) => _http = http;

    public Task<PaginatedDisputesDto> ListAsync(ListDisputesParams? parameters = null, CancellationToken cancellationToken = default) =>
        _http.RequestWithRetryAsync<PaginatedDisputesDto>(HttpMethod.Get, $"/disputes{QueryString.Build(parameters)}", null, cancellationToken);

    public Task<DisputeResponseDto> GetAsync(string disputeId, CancellationToken cancellationToken = default) =>
        _http.RequestWithRetryAsync<DisputeResponseDto>(HttpMethod.Get, $"/disputes/{disputeId}", null, cancellationToken);
}

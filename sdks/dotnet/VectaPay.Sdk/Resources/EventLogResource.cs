using VectaPay.Sdk.Models;

namespace VectaPay.Sdk.Resources;

public sealed record ListEventLogParams
{
    public int? Page { get; init; }
    public int? PageSize { get; init; }
    public string? EventType { get; init; }
}

/// <summary>Read the outbox event log.</summary>
public sealed class EventLogResource
{
    private readonly VectaPayHttpTransport _http;

    internal EventLogResource(VectaPayHttpTransport http) => _http = http;

    public Task<PaginatedEventLogDto> ListAsync(ListEventLogParams? parameters = null, CancellationToken cancellationToken = default) =>
        _http.RequestWithRetryAsync<PaginatedEventLogDto>(HttpMethod.Get, $"/events{QueryString.Build(parameters)}", null, cancellationToken);
}

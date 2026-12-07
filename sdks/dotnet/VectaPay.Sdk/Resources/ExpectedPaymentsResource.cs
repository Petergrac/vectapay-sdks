using System.Text.Json;
using VectaPay.Sdk.Models;

namespace VectaPay.Sdk.Resources;

public sealed record CreateExpectedPaymentRequest
{
    public required string ProviderAccountId { get; init; }
    /// <summary>What the customer types as the account number on the Paybill/Till prompt.</summary>
    public required string Reference { get; init; }
    public required MoneyInput Amount { get; init; }
    public string? Description { get; init; }
    public string? CustomerName { get; init; }
    public string? CustomerPhone { get; init; }
}

public sealed record UpdateExpectedPaymentRequest
{
    public required MoneyInput Amount { get; init; }
}

public sealed record ListExpectedPaymentsParams
{
    public ExpectedPaymentStatus? Status { get; init; }
    public int? Page { get; init; }
    public int? Limit { get; init; }
}

/// <summary>Pre-declare orders and invoices so incoming Paybill/Till payments match automatically.</summary>
public sealed class ExpectedPaymentsResource
{
    private readonly VectaPayHttpTransport _http;

    internal ExpectedPaymentsResource(VectaPayHttpTransport http) => _http = http;

    public Task<ExpectedPaymentSummaryDto> CreateAsync(
        CreateExpectedPaymentRequest request,
        CancellationToken cancellationToken = default)
    {
        var body = new Dictionary<string, object?>
        {
            ["providerAccountId"] = request.ProviderAccountId,
            ["reference"] = request.Reference,
            ["amount"] = Money.ToMajorUnitNumber(request.Amount),
            ["description"] = request.Description,
            ["customerName"] = request.CustomerName,
            ["customerPhone"] = request.CustomerPhone,
        };
        return _http.RequestWithRetryAsync<ExpectedPaymentSummaryDto>(
            HttpMethod.Post, "/expected-payments", body, cancellationToken);
    }

    public Task<PaginatedExpectedPaymentsDto> ListAsync(
        ListExpectedPaymentsParams? parameters = null,
        CancellationToken cancellationToken = default) =>
        _http.RequestWithRetryAsync<PaginatedExpectedPaymentsDto>(
            HttpMethod.Get, $"/expected-payments{QueryString.Build(parameters)}", null, cancellationToken);

    /// <summary>Iterates every expected payment matching <paramref name="parameters"/>, fetching pages as needed.</summary>
    public IAsyncEnumerable<ExpectedPaymentSummaryDto> ListIterator(
        ListExpectedPaymentsParams? parameters = null,
        CancellationToken cancellationToken = default)
    {
        var basis = parameters ?? new ListExpectedPaymentsParams();
        return Pagination.IterateOffsetPagesAsync<ExpectedPaymentSummaryDto>(
            async page =>
            {
                var result = await ListAsync(basis with { Page = page }, cancellationToken).ConfigureAwait(false);
                return new OffsetPage<ExpectedPaymentSummaryDto>(result.Data, result.Pagination);
            },
            startPage: 1,
            cancellationToken);
    }

    public Task<ExpectedPaymentDetailDto> GetAsync(
        string expectedPaymentId,
        CancellationToken cancellationToken = default) =>
        _http.RequestWithRetryAsync<ExpectedPaymentDetailDto>(
            HttpMethod.Get,
            $"/expected-payments/{Uri.EscapeDataString(expectedPaymentId)}",
            null,
            cancellationToken);

    public Task<ExpectedPaymentDetailDto> UpdateAsync(
        string expectedPaymentId,
        UpdateExpectedPaymentRequest request,
        CancellationToken cancellationToken = default)
    {
        var body = new Dictionary<string, object?>
        {
            ["amount"] = Money.ToMajorUnitNumber(request.Amount),
        };
        return _http.RequestWithRetryAsync<ExpectedPaymentDetailDto>(
            HttpMethod.Patch,
            $"/expected-payments/{Uri.EscapeDataString(expectedPaymentId)}",
            body,
            cancellationToken);
    }

    public Task CancelAsync(string expectedPaymentId, CancellationToken cancellationToken = default) =>
        _http.RequestWithRetryAsync<JsonElement>(
            HttpMethod.Post,
            $"/expected-payments/{Uri.EscapeDataString(expectedPaymentId)}/cancel",
            null,
            cancellationToken);
}

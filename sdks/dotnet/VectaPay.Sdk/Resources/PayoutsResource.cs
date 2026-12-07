using System.Net.Http.Headers;
using System.Text;
using System.Text.Json;
using VectaPay.Sdk.Models;

namespace VectaPay.Sdk.Resources;

public sealed record SendPayoutRequest
{
    public required string Phone { get; init; }
    public required MoneyInput Amount { get; init; }
    public required B2CCommandId CommandId { get; init; }
    public string? Remarks { get; init; }
    public string? Occasion { get; init; }
    public string? ProviderAccountId { get; init; }
    public string? IdempotencyKey { get; init; }
    public Dictionary<string, object?>? Metadata { get; init; }
    public TemporaryB2CCredentialsInput? TemporaryCredentials { get; init; }
}

/// <summary>A CSV file (`phone_number`, `amount`, `remarks`, `occasion` columns) plus the form fields sent alongside it.</summary>
public sealed record BulkPayoutRequest
{
    public required Stream File { get; init; }
    public string FileName { get; init; } = "payouts.csv";
    public required B2CCommandId CommandId { get; init; }
    public required string ProviderAccountId { get; init; }
    public Dictionary<string, object?>? Metadata { get; init; }
    public TemporaryB2CCredentialsInput? TemporaryCredentials { get; init; }
}

public sealed record BalanceQueryParams
{
    public string? ProviderAccountId { get; init; }
    public TemporaryB2CCredentialsInput? TemporaryCredentials { get; init; }
}

public record ListBatchesParams
{
    public int? Page { get; init; }
    public int? Limit { get; init; }
    public string? ProviderAccountId { get; init; }
}

public sealed record ListScheduledBatchesParams : ListBatchesParams
{
    public string? Search { get; init; }
    public ScheduledPayoutBatchStatus? Status { get; init; }
}

/// <summary>Send single or bulk payouts and track scheduled batches.</summary>
public sealed class PayoutsResource
{
    private readonly VectaPayHttpTransport _http;

    internal PayoutsResource(VectaPayHttpTransport http) => _http = http;

    public Task<ScheduledSingleB2CResponseDto> SendAsync(
        ProviderEnvironment environment,
        SendPayoutRequest request,
        CancellationToken cancellationToken = default)
    {
        var body = new Dictionary<string, object?>
        {
            ["phoneNumber"] = request.Phone,
            ["amount"] = Money.ToMajorUnitNumber(request.Amount),
            ["commandId"] = request.CommandId,
            ["remarks"] = request.Remarks,
            ["occasion"] = request.Occasion,
            ["providerAccountId"] = request.ProviderAccountId,
            ["idempotencyKey"] = request.IdempotencyKey,
            ["requestMetadata"] = request.Metadata,
            ["temporaryCredentials"] = request.TemporaryCredentials,
        };
        return _http.RequestWithRetryAsync<ScheduledSingleB2CResponseDto>(
            HttpMethod.Post,
            $"/b2c/{JsonDefaults.ToWireString(environment)}",
            body,
            cancellationToken);
    }

    public Task<BulkB2CPreviewResponseDto> BulkPreviewAsync(
        ProviderEnvironment environment,
        BulkPayoutRequest request,
        CancellationToken cancellationToken = default) =>
        _http.RequestWithRetryAsync<BulkB2CPreviewResponseDto>(
            HttpMethod.Post,
            $"/b2c/bulk-preview/{JsonDefaults.ToWireString(environment)}",
            BuildBulkForm(request),
            cancellationToken);

    public Task<BulkB2CResponseDto> BulkAsync(
        ProviderEnvironment environment,
        BulkPayoutRequest request,
        CancellationToken cancellationToken = default) =>
        _http.RequestWithRetryAsync<BulkB2CResponseDto>(
            HttpMethod.Post,
            $"/b2c/bulk/{JsonDefaults.ToWireString(environment)}",
            BuildBulkForm(request),
            cancellationToken);

    private static MultipartFormDataContent BuildBulkForm(BulkPayoutRequest request)
    {
        var form = new MultipartFormDataContent();

        var fileContent = new StreamContent(request.File);
        fileContent.Headers.ContentType = new MediaTypeHeaderValue("text/csv");
        form.Add(fileContent, "file", request.FileName);

        form.Add(new StringContent(JsonDefaults.ToWireString(request.CommandId)), "commandId");
        form.Add(new StringContent(request.ProviderAccountId), "providerAccountId");

        if (request.Metadata is not null)
        {
            form.Add(new StringContent(JsonSerializer.Serialize(request.Metadata, JsonDefaults.Options), Encoding.UTF8, "application/json"), "requestMetadata");
        }

        if (request.TemporaryCredentials is not null)
        {
            form.Add(new StringContent(JsonSerializer.Serialize(request.TemporaryCredentials, JsonDefaults.Options), Encoding.UTF8, "application/json"), "temporaryCredentials");
        }

        return form;
    }

    public Task<AccountBalanceResponseDto> GetBalanceAsync(
        ProviderEnvironment environment,
        BalanceQueryParams? parameters = null,
        CancellationToken cancellationToken = default) =>
        _http.RequestWithRetryAsync<AccountBalanceResponseDto>(
            HttpMethod.Post,
            $"/b2c/balance/{JsonDefaults.ToWireString(environment)}",
            parameters ?? new BalanceQueryParams(),
            cancellationToken);

    public Task<PaginatedPayoutBatchesDto> ListBatchesAsync(ListBatchesParams? parameters = null, CancellationToken cancellationToken = default) =>
        _http.RequestWithRetryAsync<PaginatedPayoutBatchesDto>(
            HttpMethod.Get,
            $"/payments/payouts/batches{QueryString.Build(parameters)}",
            null,
            cancellationToken);

    public Task<PayoutBatchDetailsDto> GetBatchAsync(
        string batchId,
        int? page = null,
        int? limit = null,
        CancellationToken cancellationToken = default) =>
        _http.RequestWithRetryAsync<PayoutBatchDetailsDto>(
            HttpMethod.Get,
            $"/payments/payouts/batches/{batchId}/payments{QueryString.Build(new { page, limit })}",
            null,
            cancellationToken);

    public Task<SuccessResult> RetryFailedInBatchAsync(string batchId, CancellationToken cancellationToken = default) =>
        _http.RequestWithRetryAsync<SuccessResult>(HttpMethod.Post, $"/payments/payouts/batches/{batchId}/retry-failed", null, cancellationToken);

    public Task<SuccessResult> RetryPayoutAsync(string paymentId, CancellationToken cancellationToken = default) =>
        _http.RequestWithRetryAsync<SuccessResult>(HttpMethod.Post, $"/payments/{paymentId}/retry-payout", null, cancellationToken);

    public Task<PaginatedScheduledPayoutBatchesDto> ListScheduledBatchesAsync(
        ListScheduledBatchesParams? parameters = null,
        CancellationToken cancellationToken = default) =>
        _http.RequestWithRetryAsync<PaginatedScheduledPayoutBatchesDto>(
            HttpMethod.Get,
            $"/payments/payouts/scheduled-batches{QueryString.Build(parameters)}",
            null,
            cancellationToken);

    public Task<ScheduledPayoutBatchDetailsDto> GetScheduledBatchAsync(
        string batchId,
        int? page = null,
        int? limit = null,
        CancellationToken cancellationToken = default) =>
        _http.RequestWithRetryAsync<ScheduledPayoutBatchDetailsDto>(
            HttpMethod.Get,
            $"/payments/payouts/scheduled-batches/{batchId}{QueryString.Build(new { page, limit })}",
            null,
            cancellationToken);

    public Task<ScheduledPayoutBatchActionResponseDto> CancelScheduledBatchAsync(string batchId, CancellationToken cancellationToken = default) =>
        _http.RequestWithRetryAsync<ScheduledPayoutBatchActionResponseDto>(HttpMethod.Post, $"/b2c/scheduled-batches/{batchId}/cancel", null, cancellationToken);

    public Task<ScheduledPayoutBatchActionResponseDto> ResendApprovalAsync(string batchId, CancellationToken cancellationToken = default) =>
        _http.RequestWithRetryAsync<ScheduledPayoutBatchActionResponseDto>(HttpMethod.Post, $"/b2c/scheduled-batches/{batchId}/resend-approval", null, cancellationToken);

    public Task<ScheduledPayoutBatchActionResponseDto> RestoreScheduledBatchAsync(string batchId, CancellationToken cancellationToken = default) =>
        _http.RequestWithRetryAsync<ScheduledPayoutBatchActionResponseDto>(HttpMethod.Post, $"/b2c/scheduled-batches/{batchId}/restore", null, cancellationToken);

    public Task<ScheduledPayoutBatchActionResponseDto> RefreshReleaseAsync(string batchId, CancellationToken cancellationToken = default) =>
        _http.RequestWithRetryAsync<ScheduledPayoutBatchActionResponseDto>(HttpMethod.Post, $"/b2c/scheduled-batches/{batchId}/refresh-release", null, cancellationToken);

    public Task<ScheduledPayoutBatchActionResponseDto> ExecuteScheduledBatchNowAsync(
        string batchId,
        string confirmationText,
        CancellationToken cancellationToken = default) =>
        _http.RequestWithRetryAsync<ScheduledPayoutBatchActionResponseDto>(
            HttpMethod.Post,
            $"/b2c/scheduled-batches/{batchId}/execute-now",
            new { confirmationText },
            cancellationToken);

    public Task<PayoutSummaryDto> SummaryAsync(CancellationToken cancellationToken = default) =>
        _http.RequestWithRetryAsync<PayoutSummaryDto>(HttpMethod.Get, "/payments/payouts/summary", null, cancellationToken);

    public Task<PayoutBalanceHistoryDto> BalanceHistoryAsync(
        string providerAccountId,
        int? days = null,
        CancellationToken cancellationToken = default) =>
        _http.RequestWithRetryAsync<PayoutBalanceHistoryDto>(
            HttpMethod.Get,
            $"/payments/payouts/balance-history{QueryString.Build(new { providerAccountId, days })}",
            null,
            cancellationToken);
}

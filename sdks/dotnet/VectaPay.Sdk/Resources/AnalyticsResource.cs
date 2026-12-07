using System.Runtime.Serialization;
using VectaPay.Sdk.Models;

namespace VectaPay.Sdk.Resources;

public record AnalyticsQueryParams
{
    public string? ProviderAccountId { get; init; }
    public string? StartDate { get; init; }
    public string? EndDate { get; init; }
}

public enum AnalyticsGroupBy
{
    [EnumMember(Value = "day")] Day,
    [EnumMember(Value = "week")] Week,
    [EnumMember(Value = "month")] Month,
}

public sealed record VolumeOverTimeQueryParams : AnalyticsQueryParams
{
    public AnalyticsGroupBy? GroupBy { get; init; }
}

public sealed record RevenueByHourQueryParams : AnalyticsQueryParams
{
    public int? Weekday { get; init; }
}

/// <summary>Revenue, volume, and status-distribution reporting.</summary>
public sealed class AnalyticsResource
{
    private readonly VectaPayHttpTransport _http;

    internal AnalyticsResource(VectaPayHttpTransport http) => _http = http;

    public Task<AnalyticsSummaryDto> SummaryAsync(AnalyticsQueryParams? parameters = null, CancellationToken cancellationToken = default) =>
        _http.RequestWithRetryAsync<AnalyticsSummaryDto>(HttpMethod.Get, $"/payments/analytics/summary{QueryString.Build(parameters)}", null, cancellationToken);

    public Task<IReadOnlyList<VolumeOverTimeDto>> VolumeOverTimeAsync(
        VolumeOverTimeQueryParams? parameters = null,
        CancellationToken cancellationToken = default) =>
        _http.RequestWithRetryAsync<IReadOnlyList<VolumeOverTimeDto>>(
            HttpMethod.Get,
            $"/payments/analytics/volume-over-time{QueryString.Build(parameters)}",
            null,
            cancellationToken);

    public Task<IReadOnlyList<StatusDistributionDto>> StatusDistributionAsync(
        AnalyticsQueryParams? parameters = null,
        CancellationToken cancellationToken = default) =>
        _http.RequestWithRetryAsync<IReadOnlyList<StatusDistributionDto>>(
            HttpMethod.Get,
            $"/payments/analytics/status-distribution{QueryString.Build(parameters)}",
            null,
            cancellationToken);

    public Task<IReadOnlyList<RevenueByWeekdayDto>> RevenueByWeekdayAsync(
        AnalyticsQueryParams? parameters = null,
        CancellationToken cancellationToken = default) =>
        _http.RequestWithRetryAsync<IReadOnlyList<RevenueByWeekdayDto>>(
            HttpMethod.Get,
            $"/payments/analytics/revenue-by-weekday{QueryString.Build(parameters)}",
            null,
            cancellationToken);

    public Task<IReadOnlyList<RevenueByHourDto>> RevenueByHourAsync(
        RevenueByHourQueryParams? parameters = null,
        CancellationToken cancellationToken = default) =>
        _http.RequestWithRetryAsync<IReadOnlyList<RevenueByHourDto>>(
            HttpMethod.Get,
            $"/payments/analytics/revenue-by-hour{QueryString.Build(parameters)}",
            null,
            cancellationToken);

    public Task<IReadOnlyList<RevenueByWeekdayHourDto>> RevenueByWeekdayHourAsync(
        AnalyticsQueryParams? parameters = null,
        CancellationToken cancellationToken = default) =>
        _http.RequestWithRetryAsync<IReadOnlyList<RevenueByWeekdayHourDto>>(
            HttpMethod.Get,
            $"/payments/analytics/revenue-by-weekday-hour{QueryString.Build(parameters)}",
            null,
            cancellationToken);

    public Task<IReadOnlyList<CustomerMetricsDto>> TopCustomersAsync(
        AnalyticsQueryParams? parameters = null,
        CancellationToken cancellationToken = default) =>
        _http.RequestWithRetryAsync<IReadOnlyList<CustomerMetricsDto>>(
            HttpMethod.Get,
            $"/payments/analytics/top-customers{QueryString.Build(parameters)}",
            null,
            cancellationToken);
}

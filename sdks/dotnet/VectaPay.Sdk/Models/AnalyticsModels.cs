namespace VectaPay.Sdk.Models;

public sealed record AnalyticsPeriodMetrics
{
    public required int TotalPayments { get; init; }
    public required decimal TotalRevenue { get; init; }
    public required decimal RefundedAmount { get; init; }
    public required decimal NetRevenue { get; init; }
    public required double SuccessRate { get; init; }
    public required decimal AvgPaymentValue { get; init; }
    public required int ActiveCustomers { get; init; }
    public required int SuccessfulPayments { get; init; }
    public required int FailedPayments { get; init; }
    public required int PendingPayments { get; init; }
    public required decimal PendingAmount { get; init; }
}

public sealed record AnalyticsPeriodComparison
{
    public required double TotalPaymentsChange { get; init; }
    public required double TotalRevenueChange { get; init; }
    public required double RefundedAmountChange { get; init; }
    public required double NetRevenueChange { get; init; }
    public required double SuccessRateChange { get; init; }
    public required double AvgPaymentValueChange { get; init; }
    public required double ActiveCustomersChange { get; init; }
    public required double SuccessfulPaymentsChange { get; init; }
    public required double FailedPaymentsChange { get; init; }
    public required double PendingPaymentsChange { get; init; }
    public required double PendingAmountChange { get; init; }
}

public sealed record AnalyticsSummaryDto
{
    public required int TotalPayments { get; init; }
    public required decimal TotalRevenue { get; init; }
    public required decimal RefundedAmount { get; init; }
    public required decimal NetRevenue { get; init; }
    public required double SuccessRate { get; init; }
    public required decimal AvgPaymentValue { get; init; }
    public required int ActiveCustomers { get; init; }
    public required int SuccessfulPayments { get; init; }
    public required int FailedPayments { get; init; }
    public required int PendingPayments { get; init; }
    public required decimal PendingAmount { get; init; }
    public required AnalyticsPeriodMetrics PreviousPeriod { get; init; }
    public required AnalyticsPeriodComparison PeriodComparison { get; init; }
}

public sealed record StatusDistributionDto
{
    public required PublicPaymentStatus Status { get; init; }
    public required int Count { get; init; }
    public required double Percentage { get; init; }
    public required decimal TotalAmount { get; init; }
}

public sealed record RevenueByWeekdayDto
{
    public required string Day { get; init; }
    public required int DayOrder { get; init; }
    public required int PaymentCount { get; init; }
    public required decimal TotalRevenue { get; init; }
    public required int SuccessCount { get; init; }
}

public sealed record RevenueByHourDto
{
    public required int Hour { get; init; }
    public required string Label { get; init; }
    public required int PaymentCount { get; init; }
    public required decimal TotalRevenue { get; init; }
    public required int SuccessCount { get; init; }
}

public sealed record RevenueByWeekdayHourDto
{
    public required int DayOrder { get; init; }
    public required string Day { get; init; }
    public required int Hour { get; init; }
    public required string Label { get; init; }
    public required int PaymentCount { get; init; }
    public required decimal TotalRevenue { get; init; }
    public required int SuccessCount { get; init; }
}

public sealed record CustomerMetricsDto
{
    public required string PhoneNumber { get; init; }
    public string? Name { get; init; }
    public required int PaymentCount { get; init; }
    public required decimal TotalSpent { get; init; }
    public required string LastPaymentDate { get; init; }
    public required double SuccessRate { get; init; }
}

public sealed record VolumeOverTimeDto
{
    public required string Period { get; init; }
    public required int PaymentCount { get; init; }
    public required decimal TotalAmount { get; init; }
    public required int SuccessCount { get; init; }
    public required int FailedCount { get; init; }
    public required int PendingCount { get; init; }
}

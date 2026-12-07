namespace VectaPay.Sdk.Models;

public sealed record ExpectedPaymentContributionDto
{
    public required string PaymentId { get; init; }
    public required MoneyDto Amount { get; init; }
    public string? ReceiptNumber { get; init; }
    public required string PaidAt { get; init; }
}

public record ExpectedPaymentSummaryDto
{
    public required string Id { get; init; }
    public required string ProviderAccountId { get; init; }
    public required string Reference { get; init; }
    public string? Description { get; init; }
    public string? CustomerName { get; init; }
    public string? CustomerPhone { get; init; }
    public required ExpectedPaymentStatus Status { get; init; }
    public required MoneyDto ExpectedAmount { get; init; }
    public required MoneyDto PaidAmount { get; init; }
    public required MoneyDto RemainingAmount { get; init; }
    public required int ContributionsCount { get; init; }
    public required string CreatedAt { get; init; }
    public string? SettledAt { get; init; }
    public string? CancelledAt { get; init; }
}

public sealed record ExpectedPaymentDetailDto : ExpectedPaymentSummaryDto
{
    public required IReadOnlyList<ExpectedPaymentContributionDto> Contributions { get; init; }
}

public sealed record PaginatedExpectedPaymentsDto(
    IReadOnlyList<ExpectedPaymentSummaryDto> Data,
    OffsetPagination Pagination);

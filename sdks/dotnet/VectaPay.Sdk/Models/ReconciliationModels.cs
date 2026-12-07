namespace VectaPay.Sdk.Models;

public sealed record ReconciliationSummaryDto
{
    public required int TotalC2BCount { get; init; }
    public required decimal TotalC2BAmount { get; init; }
    public required int MatchedCount { get; init; }
    public required decimal MatchedAmount { get; init; }
    public required int UnmatchedCount { get; init; }
    public required decimal UnmatchedAmount { get; init; }
    public required int DisputedCount { get; init; }
    public required decimal DisputedAmount { get; init; }
    public required int RefundedCount { get; init; }
    public required decimal RefundedAmount { get; init; }
}

public sealed record MerchantReconciliationSummaryDto
{
    public required int PaymentsInCount { get; init; }
    public required decimal PaymentsInAmount { get; init; }
    public required int MatchedCount { get; init; }
    public required decimal MatchedAmount { get; init; }
    public required int UnmatchedCount { get; init; }
    public required decimal UnmatchedAmount { get; init; }
    public required int DisputedCount { get; init; }
    public required decimal DisputedAmount { get; init; }
    public required int RefundedCount { get; init; }
    public required decimal RefundedAmount { get; init; }
    public required int NeedsReviewCount { get; init; }
    public required decimal NeedsReviewAmount { get; init; }
    public required int AwaitingBalanceCount { get; init; }
}

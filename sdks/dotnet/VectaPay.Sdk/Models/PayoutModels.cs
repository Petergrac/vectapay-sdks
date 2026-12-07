namespace VectaPay.Sdk.Models;

/// <summary>Overrides the provider account's stored Daraja initiator credentials for a single call — used to send a payout without saving credentials to the provider account first.</summary>
public sealed record TemporaryB2CCredentialsInput
{
    public string? InitiatorName { get; init; }
    public string? InitiatorPassword { get; init; }
    public string? ShortCode { get; init; }
}

public sealed record ScheduledSingleB2CResponseDto
{
    public required string BatchId { get; init; }
    public required ScheduledPayoutBatchSource Source { get; init; }
    public required ScheduledPayoutBatchStatus Status { get; init; }
    public required string PhoneNumber { get; init; }
    public required decimal Amount { get; init; }
    public required B2CCommandId CommandId { get; init; }
    public string? Remarks { get; init; }
    public required string CreatedAt { get; init; }
    public required string ReleaseAt { get; init; }
    public required bool ApprovalRequired { get; init; }
}

public sealed record BulkB2CValidationErrorDto
{
    public required int Row { get; init; }
    public required string PhoneNumber { get; init; }
    public required string Reason { get; init; }
    public required IReadOnlyList<BulkB2CPreviewFieldKey> Fields { get; init; }
}

public sealed record BulkB2CResponseDto
{
    public required int TotalRows { get; init; }
    public required int ValidRows { get; init; }
    public required int InvalidRows { get; init; }
    public required int Queued { get; init; }
    public required IReadOnlyList<BulkB2CValidationErrorDto> Errors { get; init; }
    public required int EstimatedCompletionSeconds { get; init; }
    public ScheduledPayoutBatchStatus? Status { get; init; }
    public string? ReleaseAt { get; init; }
    public bool? ApprovalRequired { get; init; }
    public int? Scheduled { get; init; }
}

public sealed record BulkB2CPreviewRowIssueDto
{
    public required BulkB2CPreviewFieldKey Field { get; init; }
    public required string Message { get; init; }
}

public sealed record BulkB2CPreviewRowDto
{
    public required int Row { get; init; }
    public required string PhoneNumber { get; init; }

    /// <summary>The raw CSV cell text, not yet parsed to a number — kept as a string so an unparsable amount can still be shown to the caller.</summary>
    public required string Amount { get; init; }
    public required string Remarks { get; init; }
    public required string Occasion { get; init; }
    public required bool IsValid { get; init; }
    public required IReadOnlyList<BulkB2CPreviewRowIssueDto> Issues { get; init; }
}

public sealed record BulkB2CPreviewSampleRowDto
{
    public required string PhoneNumber { get; init; }
    public required decimal Amount { get; init; }
    public string? Remarks { get; init; }
    public string? Occasion { get; init; }
}

public sealed record BulkB2CPreviewResponseDto
{
    public required int TotalRows { get; init; }
    public required int ValidRows { get; init; }
    public required int InvalidRows { get; init; }
    public required decimal TotalAmount { get; init; }
    public required int EstimatedCompletionSeconds { get; init; }
    public required IReadOnlyList<BulkB2CPreviewSampleRowDto> SampleRows { get; init; }
    public required IReadOnlyList<BulkB2CPreviewRowDto> Rows { get; init; }
    public required IReadOnlyList<BulkB2CValidationErrorDto> Errors { get; init; }
}

public sealed record AccountBalanceLineDto
{
    public required string AccountType { get; init; }
    public required decimal Amount { get; init; }
    public required string Currency { get; init; }
}

public sealed record AccountBalanceResponseDto
{
    public required string ConfigId { get; init; }
    public required string ConfigName { get; init; }
    public required string ShortCode { get; init; }
    public required IReadOnlyList<AccountBalanceLineDto> Balances { get; init; }
    public required string QueriedAt { get; init; }
    public required BalanceSource Source { get; init; }
}

public sealed record PayoutBatchSummaryDto
{
    public required string BatchId { get; init; }
    public string? CommandId { get; init; }
    public required string ProviderAccountId { get; init; }
    public required string CreatedAt { get; init; }
    public required string LatestActivityAt { get; init; }
    public required int TotalRows { get; init; }
    public required decimal TotalAmount { get; init; }
    public required int InitiatedCount { get; init; }
    public required int PendingCount { get; init; }
    public required int SuccessCount { get; init; }
    public required int FailedCount { get; init; }
    public required int InFlightCount { get; init; }
    public required int CancelledCount { get; init; }
}

public sealed record PaginatedPayoutBatchesDto(IReadOnlyList<PayoutBatchSummaryDto> Data, OffsetPagination Pagination);

public sealed record PayoutBatchDetailsDto(PayoutBatchSummaryDto Batch, IReadOnlyList<PaymentResponseDto> Payments, OffsetPagination Pagination);

public sealed record ScheduledPayoutBatchSummaryDto
{
    public required string BatchId { get; init; }
    public required ScheduledPayoutBatchSource Source { get; init; }
    public required ScheduledPayoutBatchStatus Status { get; init; }
    public required string CommandId { get; init; }
    public required string ProviderAccountId { get; init; }
    public required string CreatedAt { get; init; }
    public required string ReleaseAt { get; init; }
    public required string LatestActivityAt { get; init; }
    public required int TotalRows { get; init; }
    public required decimal TotalAmount { get; init; }
    public required decimal ReservedAmount { get; init; }
    public required int HoldWindowHours { get; init; }
    public required bool ApprovalRequired { get; init; }
    public string? ApprovedAt { get; init; }
    public PayoutApprovalRequestStatus? ApprovalStatus { get; init; }
    public decimal? ProjectedBalanceAfterReserve { get; init; }
    public decimal? ProjectedDailyExposure { get; init; }
    public string? StatusReason { get; init; }

    /// <summary>Backend-driven allowed-actions contract — render this list rather than re-deriving eligibility client-side.</summary>
    public required IReadOnlyList<ResourceAction> Actions { get; init; }
}

public sealed record ScheduledPayoutBatchItemDto
{
    public required int RowNumber { get; init; }
    public required string PhoneNumber { get; init; }
    public required decimal Amount { get; init; }
    public string? Remarks { get; init; }
    public string? Occasion { get; init; }
    public required ScheduledPayoutItemStatus Status { get; init; }
    public string? ExecutionPaymentId { get; init; }
}

public sealed record PaginatedScheduledPayoutBatchesDto(IReadOnlyList<ScheduledPayoutBatchSummaryDto> Data, OffsetPagination Pagination);

public sealed record ScheduledPayoutBatchDetailsDto(ScheduledPayoutBatchSummaryDto Batch, IReadOnlyList<ScheduledPayoutBatchItemDto> Items, OffsetPagination Pagination);

public sealed record ScheduledPayoutBatchActionResponseDto
{
    public required string BatchId { get; init; }
    public required ScheduledPayoutBatchStatus Status { get; init; }
    public string? ReleaseAt { get; init; }
    public required bool ApprovalRequired { get; init; }
    public required bool ApprovalRequested { get; init; }
    public required ScheduledPayoutBatchActionKind Action { get; init; }
}

public sealed record PayoutSummaryDto
{
    public required int TotalSentCount { get; init; }
    public required decimal TotalSentAmount { get; init; }
    public required int WindowSentCount { get; init; }
    public required decimal WindowSentAmount { get; init; }
    public required int TodaySentCount { get; init; }
    public required decimal TodaySentAmount { get; init; }
    public required int MonthSentCount { get; init; }
    public required decimal MonthSentAmount { get; init; }
    public required int InFlightCount { get; init; }
    public required decimal InFlightAmount { get; init; }
    public required int FailedCount { get; init; }
    public required decimal FailedAmount { get; init; }
    public required int BulkQueuedCount { get; init; }
    public required decimal BulkQueuedAmount { get; init; }
    public required int HeldScheduledCount { get; init; }
    public required decimal HeldReservedAmount { get; init; }
    public required decimal TodayCommittedAmount { get; init; }
    public required decimal TodayReservedAmount { get; init; }
    public required decimal DailyLimit { get; init; }
    public required decimal RemainingDailyCapacity { get; init; }
    public decimal? WorkingBalance { get; init; }
    public decimal? ProjectedAvailableBalance { get; init; }
    public required decimal LowBalanceThreshold { get; init; }
    public required bool IsLowBalance { get; init; }
    public required double SuccessRate { get; init; }
}

public sealed record PayoutBalanceHistoryPointDto
{
    public required string CapturedAt { get; init; }
    public decimal? WorkingBalance { get; init; }
    public decimal? UtilityBalance { get; init; }
    public decimal? TotalBalance { get; init; }
}

public sealed record PayoutBalanceHistorySummaryDto
{
    public required int CapturedCount { get; init; }
    public string? FirstCapturedAt { get; init; }
    public string? LastCapturedAt { get; init; }
    public decimal? LatestWorkingBalance { get; init; }
    public decimal? LatestUtilityBalance { get; init; }
    public decimal? LatestTotalBalance { get; init; }
    public decimal? LowestWorkingBalance { get; init; }
    public decimal? HighestWorkingBalance { get; init; }
}

public sealed record PayoutBalanceHistoryDto
{
    public required string ConfigId { get; init; }
    public required string ConfigName { get; init; }
    public required string ShortCode { get; init; }
    public required int WindowDays { get; init; }
    public required BalanceHistoryGranularity Granularity { get; init; }
    public required IReadOnlyList<PayoutBalanceHistoryPointDto> Points { get; init; }
    public required PayoutBalanceHistorySummaryDto Summary { get; init; }
}

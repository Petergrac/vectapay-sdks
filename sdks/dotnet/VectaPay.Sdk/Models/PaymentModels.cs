namespace VectaPay.Sdk.Models;

public sealed record PaymentResponseDto
{
    public required string Id { get; init; }
    public required string PhoneNumber { get; init; }
    public required decimal Amount { get; init; }
    public required MoneyDto Money { get; init; }
    public required decimal RefundedAmount { get; init; }
    public required MoneyDto RefundedMoney { get; init; }
    public required string AccountNumber { get; init; }
    public string? Description { get; init; }
    public required string ProviderAccountId { get; init; }
    public required ProviderEnvironment Environment { get; init; }
    public string? MerchantRequestId { get; init; }
    public string? CheckoutRequestId { get; init; }
    public required PublicPaymentStatus Status { get; init; }
    public required PaymentType PaymentType { get; init; }
    public ReconciliationStatus? ReconciliationStatus { get; init; }
    public string? BillRefNumber { get; init; }
    public string? TillNumber { get; init; }
    public string? PaybillNumber { get; init; }
    public string? MatchedToInvoiceId { get; init; }
    public string? MatchedAt { get; init; }
    public string? MatchedByUserId { get; init; }
    public Dictionary<string, object?>? RequestMetadata { get; init; }
    public Dictionary<string, object?>? CallbackMetadata { get; init; }
    public string? MpesaReceiptNumber { get; init; }
    public int? ResultCode { get; init; }
    public string? ResultDescription { get; init; }
    public string? CompletedAt { get; init; }
    public required bool WebhookDelivered { get; init; }
    public required string CreatedAt { get; init; }
    public required string UpdatedAt { get; init; }
}

public sealed record PaginatedPaymentsDto(IReadOnlyList<PaymentResponseDto> Data, OffsetPagination Pagination);

public sealed record PaymentStatusQueryResponseDto
{
    public required string PaymentId { get; init; }
    public required string CheckoutRequestId { get; init; }
    public string? MerchantRequestId { get; init; }
    public required PublicPaymentStatus Status { get; init; }
    public string? MpesaReceiptNumber { get; init; }
    public int? ResultCode { get; init; }
    public string? ResultDescription { get; init; }
    public required string CreatedAt { get; init; }
    public required string UpdatedAt { get; init; }
    public required string QueriedAt { get; init; }
    public required StatusQuerySource Source { get; init; }
}

public sealed record PaymentSummaryDto
{
    public required decimal TodayTotal { get; init; }
    public required int TodayCount { get; init; }
    public required double SuccessRate { get; init; }
    public required int PendingCount { get; init; }
    public required decimal PendingAmount { get; init; }
}

public sealed record WebhookLogDto
{
    public required string Id { get; init; }
    public required WebhookDeliveryStatus Status { get; init; }
    public required int Attempts { get; init; }
    public int? ResponseCode { get; init; }
    public string? ResponseBody { get; init; }
    public string? ErrorMessage { get; init; }
    public required Dictionary<string, object?> Payload { get; init; }
    public required string CreatedAt { get; init; }
}

public sealed record WebhookSummaryDto
{
    public required int TotalAttempts { get; init; }
    public required string FirstAttemptAt { get; init; }
    public required string LastAttemptAt { get; init; }
    public required WebhookDeliveryStatus LastStatus { get; init; }
}

public sealed record PaymentCustomerInfoDto
{
    public required string PhoneNumber { get; init; }
    public string? Name { get; init; }
    public string? Email { get; init; }
    public string? ExternalId { get; init; }
}

public sealed record PaymentCustomerMetricsDto
{
    public required int TotalPayments { get; init; }
    public required int SuccessfulPayments { get; init; }
    public required int FailedPayments { get; init; }
    public required decimal TotalSpent { get; init; }
    public string? FirstSeenAt { get; init; }
    public string? LastSeenAt { get; init; }
}

public sealed record RelatedPaymentDto
{
    public required string Id { get; init; }
    public required decimal Amount { get; init; }
    public required PublicPaymentStatus Status { get; init; }
    public required PaymentType PaymentType { get; init; }
    public required string AccountNumber { get; init; }
    public string? MpesaReceiptNumber { get; init; }
    public ReconciliationStatus? ReconciliationStatus { get; init; }
    public required string CreatedAt { get; init; }
}

public sealed record PaymentRelationItemDto
{
    public required string RelationId { get; init; }
    public required PaymentRelationType RelationType { get; init; }
    public required PaymentRelationDirection Direction { get; init; }
    public decimal? Amount { get; init; }
    public required string CreatedAt { get; init; }
    public required RelatedPaymentDto Payment { get; init; }
}

public sealed record PaymentRelationsSummaryDto
{
    public required int Total { get; init; }
    public required int RefundCount { get; init; }
    public required int DisputeCount { get; init; }
    public required decimal TotalRefundedAmount { get; init; }
}

public sealed record CustomerHistoryItemDto
{
    public required string Id { get; init; }
    public required decimal Amount { get; init; }
    public required PublicPaymentStatus Status { get; init; }
    public required PaymentType PaymentType { get; init; }
    public string? MpesaReceiptNumber { get; init; }
    public required string AccountReference { get; init; }
    public required string CreatedAt { get; init; }
}

public sealed record PaymentDetailsResponse
{
    public required string Id { get; init; }
    public required decimal Amount { get; init; }
    public required MoneyDto Money { get; init; }
    public required decimal RefundedAmount { get; init; }
    public required MoneyDto RefundedMoney { get; init; }
    public required string PhoneNumber { get; init; }
    public required PublicPaymentStatus Status { get; init; }
    public required PaymentType PaymentType { get; init; }
    public required string CreatedAt { get; init; }
    public required string AccountNumber { get; init; }
    public string? Description { get; init; }
    public required string ProviderAccountId { get; init; }
    public required ProviderEnvironment Environment { get; init; }
    public string? MpesaReceiptNumber { get; init; }
    public int? ResultCode { get; init; }
    public string? ResultDescription { get; init; }
    public string? CompletedAt { get; init; }
    public string? MerchantRequestId { get; init; }
    public string? CheckoutRequestId { get; init; }
    public string? IdempotencyKey { get; init; }
    public string? BillRefNumber { get; init; }
    public string? TillNumber { get; init; }
    public string? PaybillNumber { get; init; }
    public ReconciliationStatus? ReconciliationStatus { get; init; }
    public string? MatchedToInvoiceId { get; init; }
    public string? MatchedAt { get; init; }
    public string? MatchedByUserId { get; init; }
    public Dictionary<string, object?>? RequestMetadata { get; init; }
    public Dictionary<string, object?>? CallbackMetadata { get; init; }
    public string? WebhookUrl { get; init; }
    public required bool WebhookDelivered { get; init; }
    public required string UpdatedAt { get; init; }
    public string? ReceivedAt { get; init; }
    public IReadOnlyList<WebhookLogDto>? WebhookLogs { get; init; }
    public WebhookSummaryDto? WebhookSummary { get; init; }
    public PaymentCustomerInfoDto? Customer { get; init; }
    public PaymentCustomerMetricsDto? CustomerMetrics { get; init; }
    public IReadOnlyList<PaymentRelationItemDto>? RelatedPayments { get; init; }
    public PaymentRelationsSummaryDto? RelatedPaymentsSummary { get; init; }
    public required IReadOnlyList<CustomerHistoryItemDto> CustomerHistory { get; init; }

    /// <summary>Backend-driven allowed-actions contract — render this list rather than re-deriving eligibility client-side.</summary>
    public required IReadOnlyList<ResourceAction> Actions { get; init; }
}

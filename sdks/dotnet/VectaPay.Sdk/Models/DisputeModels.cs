namespace VectaPay.Sdk.Models;

public sealed record DisputeResponseDto
{
    public required string Id { get; init; }
    public required string PaymentId { get; init; }
    public string? PaymentReference { get; init; }
    public required string Provider { get; init; }
    public required DisputeStatus Status { get; init; }
    public required string RawStatus { get; init; }
    public string? Reason { get; init; }
    public required MoneyDto Amount { get; init; }
    public string? EvidenceDueAt { get; init; }
    public string? ResolvedAt { get; init; }
    public required string CreatedAt { get; init; }
    public required string UpdatedAt { get; init; }
}

public sealed record PaginatedDisputesDto(IReadOnlyList<DisputeResponseDto> Items, int Total, int Page, int PageSize);

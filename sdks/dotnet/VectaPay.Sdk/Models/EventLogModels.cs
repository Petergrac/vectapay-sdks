using System.Runtime.Serialization;

namespace VectaPay.Sdk.Models;

public enum OutboxStatus
{
    [EnumMember(Value = "PENDING")] Pending,
    [EnumMember(Value = "PUBLISHING")] Publishing,
    [EnumMember(Value = "PUBLISHED")] Published,
    [EnumMember(Value = "FAILED")] Failed,
}

public sealed record EventLogItemDto
{
    public required string Id { get; init; }
    public required string AggregateType { get; init; }
    public required string AggregateId { get; init; }
    public required string EventType { get; init; }
    public required OutboxStatus Status { get; init; }
    public required Dictionary<string, object?> Payload { get; init; }
    public required int Attempts { get; init; }
    public string? LastError { get; init; }
    public required string CreatedAt { get; init; }
    public string? PublishedAt { get; init; }
}

public sealed record PaginatedEventLogDto(IReadOnlyList<EventLogItemDto> Items, int Total, int Page, int PageSize);

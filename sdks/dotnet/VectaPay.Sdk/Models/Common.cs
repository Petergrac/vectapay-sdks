namespace VectaPay.Sdk.Models;

/// <summary>
/// The backend-driven "allowed actions" contract: a resource's response carries the actions its
/// current state actually allows, so callers render the list rather than re-deriving eligibility
/// rules themselves.
/// </summary>
public sealed record ResourceAction
{
    public required string Id { get; init; }
    public required string Label { get; init; }
    public required ResourceActionVariant Variant { get; init; }
    public required bool Confirm { get; init; }

    /// <summary>Only meaningful value today is <c>"required"</c>.</summary>
    public string? Reason { get; init; }
}

public sealed record SuccessResult(bool Success);

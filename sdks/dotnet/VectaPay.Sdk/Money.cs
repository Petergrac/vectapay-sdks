using System.Globalization;
using System.Text.RegularExpressions;

namespace VectaPay.Sdk;

/// <summary>Integer minor units as a string, e.g. <c>new MoneyInput("50000", "KES")</c> is KES 500.00. Build one with <see cref="Money.Of(long, string)"/>.</summary>
public sealed record MoneyInput(string Amount, string Currency);

/// <summary>The shape every API response carries for a money amount — mirrors the backend's <c>Money</c> value object. <c>Amount</c> is the exact integer minor-units string; <c>Formatted</c> is the display string. Render <c>Formatted</c> as-is; never format money yourself.</summary>
public sealed record MoneyDto(string Amount, string Currency, string Formatted);

/// <summary>Builds request amounts and converts them to the major-unit decimal number the backend's request DTOs currently expect on the wire.</summary>
public static class Money
{
    private static readonly IReadOnlyDictionary<string, int> MinorUnitExponents = new Dictionary<string, int>
    {
        ["KES"] = 2,
    };

    private static readonly Regex IntegerString = new("^\\d+$", RegexOptions.Compiled);

    /// <summary>Builds a <see cref="MoneyInput"/> from a minor-unit integer (cents) — the shape every amount field takes.</summary>
    public static MoneyInput Of(long amountMinor, string currency = "KES") =>
        new(amountMinor.ToString(CultureInfo.InvariantCulture), currency);

    /// <summary>Builds a <see cref="MoneyInput"/> from an already-stringified minor-unit integer.</summary>
    public static MoneyInput Of(string amountMinor, string currency = "KES") => new(amountMinor, currency);

    // The platform's own request DTOs still take major-unit decimal numbers today (e.g. `500.00`), not
    // minor-unit strings — this converts at the SDK boundary so integrators never handle that split.
    // Uses decimal (never double) so no floating-point rounding error is introduced converting money.
    public static decimal ToMajorUnitNumber(MoneyInput money)
    {
        ArgumentNullException.ThrowIfNull(money);
        if (!IntegerString.IsMatch(money.Amount))
        {
            throw new ArgumentException($"Money.Amount must be an integer minor-units string, got \"{money.Amount}\"", nameof(money));
        }

        var exponent = MinorUnitExponents.GetValueOrDefault(money.Currency, 2);
        decimal divisor = 1m;
        for (var i = 0; i < exponent; i++) divisor *= 10m;

        return decimal.Parse(money.Amount, NumberStyles.Integer, CultureInfo.InvariantCulture) / divisor;
    }
}

using System.Text.RegularExpressions;

namespace VectaPay.Sdk;

public static class Utils
{
    private static readonly Regex StripPunctuation = new(@"[\s\-()+]", RegexOptions.Compiled);
    private static readonly Regex KenyanPhoneRegex = new("^254[17]\\d{8}$", RegexOptions.Compiled);
    private static readonly Regex LeadingZeroRegex = new("^0[17]\\d{8}$", RegexOptions.Compiled);
    private static readonly Regex ShortFormRegex = new("^[17]\\d{8}$", RegexOptions.Compiled);

    /// <summary>Normalizes a Kenyan phone number to <c>254XXXXXXXXX</c>. Accepts <c>0712345678</c>, <c>+254712345678</c>, <c>712345678</c>, or <c>254712345678</c>. Throws <see cref="ArgumentException"/> if it can't normalize.</summary>
    public static string FormatPhoneNumber(string phone)
    {
        var normalized = NormalizeKenyanPhoneNumber(phone);
        if (normalized is null)
        {
            throw new ArgumentException(
                $"Invalid phone number: \"{phone}\". Expected a Kenyan number in any of these formats: 0712345678, +254712345678, 254712345678.");
        }

        return normalized;
    }

    private static string? NormalizeKenyanPhoneNumber(string phone)
    {
        var cleaned = StripPunctuation.Replace(phone, string.Empty).Trim();
        if (cleaned.Length == 0) return null;

        if (KenyanPhoneRegex.IsMatch(cleaned)) return cleaned;
        if (LeadingZeroRegex.IsMatch(cleaned)) return "254" + cleaned[1..];
        if (ShortFormRegex.IsMatch(cleaned)) return "254" + cleaned;

        return null;
    }

    private const int CollectMinKes = 10;
    private const int CollectMaxKes = 150_000;

    /// <summary>Validates against the <c>payments.collect()</c> endpoint's current KES range (10–150,000). Describes today's behavior for that one endpoint, not a provider-wide limit — the backend is the final authority.</summary>
    public static void ValidateAmount(MoneyInput amount)
    {
        var major = Money.ToMajorUnitNumber(amount);
        if (major < CollectMinKes)
        {
            throw new ArgumentException($"Amount must be at least KES {CollectMinKes}");
        }

        if (major > CollectMaxKes)
        {
            throw new ArgumentException($"Amount must not exceed KES {CollectMaxKes:N0}");
        }
    }
}

using System.Text.Json;
using System.Text.Json.Serialization;
using VectaPay.Sdk.Serialization;

namespace VectaPay.Sdk;

/// <summary>
/// The single <see cref="JsonSerializerOptions"/> instance used for every request body, response
/// body, query string, and webhook payload in the SDK — camelCase wire names (matching the backend's
/// DTOs), enum members mapped via <see cref="EnumMemberJsonConverterFactory"/>, and optional
/// properties omitted rather than written as <c>null</c> so request bodies match what the backend's
/// class-validator DTOs expect for an absent field.
/// </summary>
public static class JsonDefaults
{
    public static JsonSerializerOptions Options { get; } = CreateOptions();

    private static JsonSerializerOptions CreateOptions()
    {
        var options = new JsonSerializerOptions
        {
            PropertyNamingPolicy = JsonNamingPolicy.CamelCase,
            PropertyNameCaseInsensitive = true,
            DefaultIgnoreCondition = JsonIgnoreCondition.WhenWritingNull,
        };
        options.Converters.Add(new EnumMemberJsonConverterFactory());
        return options;
    }

    /// <summary>The exact wire string for an enum value — e.g. <c>ProviderEnvironment.Sandbox</c> → <c>"SANDBOX"</c> — for the cases (URL segments, multipart form fields) that need the raw token rather than a JSON-quoted string.</summary>
    internal static string ToWireString<T>(T value) where T : struct, Enum =>
        EnumMemberJsonConverter<T>.GetWireValue(value);
}

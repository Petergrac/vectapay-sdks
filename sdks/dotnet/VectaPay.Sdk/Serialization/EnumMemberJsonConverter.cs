using System.Reflection;
using System.Runtime.Serialization;
using System.Text.Json;
using System.Text.Json.Serialization;

namespace VectaPay.Sdk.Serialization;

/// <summary>
/// Serializes any enum as the string on its <see cref="EnumMemberAttribute"/> (falling back to the
/// member name when absent) instead of the default camelCase-transformed member name. VectaPay's
/// wire enums use a mix of casings the platform doesn't otherwise follow —
/// <c>PublicPaymentStatus</c> is upper snake case, <c>PlatformEventType</c> is dotted lower case,
/// <c>B2CCommandId</c> is PascalCase — so each C# enum member is annotated with the exact wire value
/// and this converter reads it via reflection rather than guessing from a naming policy.
/// </summary>
public sealed class EnumMemberJsonConverterFactory : JsonConverterFactory
{
    public override bool CanConvert(Type typeToConvert) => typeToConvert.IsEnum;

    public override JsonConverter CreateConverter(Type typeToConvert, JsonSerializerOptions options)
    {
        var converterType = typeof(EnumMemberJsonConverter<>).MakeGenericType(typeToConvert);
        return (JsonConverter)Activator.CreateInstance(converterType)!;
    }
}

internal sealed class EnumMemberJsonConverter<T> : JsonConverter<T>
    where T : struct, Enum
{
    private static readonly Dictionary<string, T> FromWireValue = new(StringComparer.Ordinal);
    private static readonly Dictionary<T, string> ToWireValue = new();

    static EnumMemberJsonConverter()
    {
        foreach (var field in typeof(T).GetFields(BindingFlags.Public | BindingFlags.Static))
        {
            var value = (T)field.GetValue(null)!;
            var wireValue = field.GetCustomAttribute<EnumMemberAttribute>()?.Value ?? field.Name;
            FromWireValue[wireValue] = value;
            ToWireValue[value] = wireValue;
        }
    }

    public static string GetWireValue(T value) =>
        ToWireValue.TryGetValue(value, out var wireValue) ? wireValue : value.ToString();

    public override T Read(ref Utf8JsonReader reader, Type typeToConvert, JsonSerializerOptions options)
    {
        var raw = reader.GetString();
        if (raw is not null && FromWireValue.TryGetValue(raw, out var value)) return value;
        throw new JsonException($"\"{raw}\" is not a recognized value for enum {typeof(T).Name}.");
    }

    public override void Write(Utf8JsonWriter writer, T value, JsonSerializerOptions options) =>
        writer.WriteStringValue(GetWireValue(value));
}

using System.Globalization;
using System.Text.Json;

namespace VectaPay.Sdk;

/// <summary>
/// Base exception for every failed VectaPay API call. <see cref="StatusCode"/> is the HTTP status
/// (<c>0</c> means no response was received at all — offline, DNS failure, timeout) and
/// <see cref="Response"/> is the parsed response body, when one was received, as a
/// <see cref="JsonElement"/>.
/// </summary>
public class VectaPayError : Exception
{
    public VectaPayError(string message, int statusCode, object? response = null)
        : base(message)
    {
        StatusCode = statusCode;
        Response = response;
    }

    public int StatusCode { get; }

    public object? Response { get; }

    /// <summary>Builds the concrete subclass for an HTTP error response, dispatching on <paramref name="statusCode"/>.</summary>
    public static VectaPayError FromResponse(int statusCode, JsonElement body, string? retryAfterHeader = null)
    {
        var message = TryGetMessage(body) ?? $"Request failed with status {statusCode}";

        return statusCode switch
        {
            400 or 422 => new ValidationError(message, statusCode, body),
            401 => new AuthenticationError(message, statusCode, body),
            403 => new PermissionError(message, statusCode, body),
            404 => new NotFoundError(message, statusCode, body),
            409 => new ConflictError(message, statusCode, body),
            429 => new RateLimitError(message, statusCode, body, retryAfterHeader),
            >= 500 => new ServerError(message, statusCode, body),
            _ => new VectaPayError(message, statusCode, body),
        };
    }

    public static VectaPayError Timeout(int timeoutMs) =>
        new TimeoutError($"Request timed out after {timeoutMs}ms");

    public static VectaPayError Network(string message) =>
        new NetworkError(string.IsNullOrEmpty(message) ? "Network error — check your internet connection" : message);

    private static string? TryGetMessage(JsonElement body)
    {
        if (body.ValueKind != JsonValueKind.Object) return null;
        if (!body.TryGetProperty("message", out var messageEl)) return null;
        return messageEl.ValueKind == JsonValueKind.String ? messageEl.GetString() : null;
    }
}

/// <summary>400/422 — the request itself is invalid. <see cref="Details"/> holds field-level messages when the backend returns an array.</summary>
public sealed class ValidationError : VectaPayError
{
    public ValidationError(string message, int statusCode, object? response = null)
        : base(message, statusCode, response)
    {
    }

    public IReadOnlyList<string>? Details
    {
        get
        {
            if (Response is not JsonElement { ValueKind: JsonValueKind.Object } body) return null;
            if (!body.TryGetProperty("message", out var messageEl) || messageEl.ValueKind != JsonValueKind.Array) return null;
            return messageEl.EnumerateArray()
                .Select(el => el.ValueKind == JsonValueKind.String ? el.GetString() ?? string.Empty : el.GetRawText())
                .ToList();
        }
    }
}

public sealed class AuthenticationError : VectaPayError
{
    public AuthenticationError(string message, int statusCode, object? response = null)
        : base(message, statusCode, response)
    {
    }
}

public sealed class PermissionError : VectaPayError
{
    public PermissionError(string message, int statusCode, object? response = null)
        : base(message, statusCode, response)
    {
    }
}

public sealed class NotFoundError : VectaPayError
{
    public NotFoundError(string message, int statusCode, object? response = null)
        : base(message, statusCode, response)
    {
    }
}

/// <summary>409 — most often a repeated <c>idempotencyKey</c>; the original result is on <see cref="VectaPayError.Response"/>, not a new payment.</summary>
public sealed class ConflictError : VectaPayError
{
    public ConflictError(string message, int statusCode, object? response = null)
        : base(message, statusCode, response)
    {
    }
}

public sealed class RateLimitError : VectaPayError
{
    public RateLimitError(string message, int statusCode, object? response, string? retryAfterHeader)
        : base(message, statusCode, response)
    {
        RetryAfterSeconds = double.TryParse(retryAfterHeader, NumberStyles.Float, CultureInfo.InvariantCulture, out var seconds)
            ? seconds
            : null;
    }

    public double? RetryAfterSeconds { get; }
}

public sealed class ServerError : VectaPayError
{
    public ServerError(string message, int statusCode, object? response = null)
        : base(message, statusCode, response)
    {
    }
}

/// <summary><see cref="VectaPayError.StatusCode"/> is always 0 — no HTTP response was received at all (offline, DNS failure, connection reset).</summary>
public class NetworkError : VectaPayError
{
    public NetworkError(string message) : base(message, 0)
    {
    }
}

public sealed class TimeoutError : NetworkError
{
    public TimeoutError(string message) : base(message)
    {
    }
}

using System.Security.Cryptography;
using System.Text;
using System.Text.Json;
using VectaPay.Sdk.Models;

namespace VectaPay.Sdk;

public sealed record WebhookCustomer
{
    public string? Phone { get; init; }
    public string? Email { get; init; }
}

public sealed record WebhookFailure
{
    public required FailureCode Code { get; init; }
    public string? Message { get; init; }
}

public sealed record WebhookEventData
{
    public required string PaymentId { get; init; }
    public required string Status { get; init; }
    public required PaymentDirection Direction { get; init; }
    public required MoneyDto Amount { get; init; }
    public required string Method { get; init; }
    public required string Provider { get; init; }
    public string? Reference { get; init; }
    public required WebhookCustomer Customer { get; init; }
    public string? CompletedAt { get; init; }
    public WebhookFailure? Failure { get; init; }
    public Dictionary<string, object?>? Metadata { get; init; }
    public Dictionary<string, object?>? ProviderDetails { get; init; }
}

/// <summary>
/// The payload delivered to your webhook URL. <see cref="Type"/> is one of <see cref="PlatformEventType"/>'s
/// <c>Payment*</c> or <c>Subscription*</c> members — the subscription variants carry a different <c>Data</c>
/// shape than <see cref="WebhookEventData"/> describes, so narrow on <see cref="Type"/> before trusting
/// <see cref="Data"/>'s fields for a subscription event.
/// </summary>
public sealed record WebhookEvent
{
    public required string Id { get; init; }
    public required PlatformEventType Type { get; init; }
    /// <summary><c>"test"</c> for test-mode activity, <c>"live"</c> for real money.</summary>
    public string? Environment { get; init; }
    public required string CreatedAt { get; init; }
    public required WebhookEventData Data { get; init; }
    public bool? Test { get; init; }
    public bool? ManualRetry { get; init; }
}

/// <summary>Thrown by <see cref="WebhookHandler.ParseEvent"/> when the signature does not match the payload.</summary>
public sealed class WebhookSignatureException : Exception
{
    public WebhookSignatureException(string message) : base(message)
    {
    }
}

/// <summary>
/// Verifies and parses webhook deliveries. Always verify before trusting a payload — without it,
/// anyone can POST a fake payment confirmation to your endpoint.
/// </summary>
/// <example>
/// <code>
/// var webhooks = new WebhookHandler(Environment.GetEnvironmentVariable("VECTAPAY_WEBHOOK_SECRET")!);
///
/// app.MapPost("/webhooks/vectapay", async (HttpRequest request) =>
/// {
///     using var reader = new StreamReader(request.Body);
///     var rawBody = await reader.ReadToEndAsync();
///     var signature = request.Headers["X-Signature"].ToString();
///
///     WebhookEvent webhookEvent;
///     try
///     {
///         webhookEvent = webhooks.ParseEvent(rawBody, signature);
///     }
///     catch (WebhookSignatureException)
///     {
///         return Results.BadRequest(new { error = "Invalid signature" });
///     }
///
///     return Results.Ok(new { received = true }); // ack fast, process async
/// });
/// </code>
/// </example>
public sealed class WebhookHandler
{
    private const string SignatureVersion = "v1";
    private readonly byte[] _secretBytes;

    public WebhookHandler(string webhookSecret)
    {
        ArgumentException.ThrowIfNullOrEmpty(webhookSecret);
        _secretBytes = Encoding.UTF8.GetBytes(webhookSecret);
    }

    /// <summary>Verifies the <c>X-Signature: v1=&lt;hex&gt;</c> header against the raw request body string.</summary>
    public bool VerifySignature(string payload, string receivedSignature)
    {
        ArgumentNullException.ThrowIfNull(payload);
        ArgumentNullException.ThrowIfNull(receivedSignature);

        var parts = receivedSignature.Split('=', 2);
        if (parts.Length != 2 || parts[0] != SignatureVersion || parts[1].Length == 0) return false;

        byte[] receivedSignatureBytes;
        try
        {
            receivedSignatureBytes = Convert.FromHexString(parts[1]);
        }
        catch (FormatException)
        {
            return false;
        }

        using var hmac = new HMACSHA256(_secretBytes);
        var expectedSignatureBytes = hmac.ComputeHash(Encoding.UTF8.GetBytes(payload));

        return CryptographicOperations.FixedTimeEquals(expectedSignatureBytes, receivedSignatureBytes);
    }

    /// <summary>Verifies the signature and deserializes the payload. Throws <see cref="WebhookSignatureException"/> if the signature does not match.</summary>
    public WebhookEvent ParseEvent(string payload, string signature)
    {
        if (!VerifySignature(payload, signature))
        {
            throw new WebhookSignatureException("Invalid webhook signature");
        }

        return JsonSerializer.Deserialize<WebhookEvent>(payload, JsonDefaults.Options)
            ?? throw new WebhookSignatureException("Webhook payload deserialized to null");
    }
}

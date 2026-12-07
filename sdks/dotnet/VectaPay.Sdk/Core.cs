using System.Net.Http.Headers;
using System.Text;
using System.Text.Json;
using System.Text.Json.Nodes;

namespace VectaPay.Sdk;

public sealed class RetryConfig
{
    public int MaxRetries { get; init; } = 3;
    public int InitialDelayMs { get; init; } = 1000;
    public int MaxDelayMs { get; init; } = 10_000;
    public double BackoffMultiplier { get; init; } = 2;
}

public sealed class VectaPayClientConfig
{
    /// <summary>Get this from the dashboard → API Keys. Starts with <c>pk_test_</c> or <c>pk_live_</c>.</summary>
    public required string ApiKey { get; init; }

    /// <summary>Overrides the API base URL, including any path prefix — every resource method's path is appended to this as-is. Only needed when self-hosting. Defaults to <c>https://api.vectapay.co.ke/api/v1</c>.</summary>
    public string BaseUrl { get; init; } = "https://api.vectapay.co.ke/api/v1";

    /// <summary>Request timeout, in milliseconds. Defaults to 30000.</summary>
    public int TimeoutMs { get; init; } = 30_000;

    /// <summary>Logs every request/response to stderr. Disable in production. Defaults to false.</summary>
    public bool Debug { get; init; }

    public RetryConfig RetryConfig { get; init; } = new();
}

/// <summary>Builds a `?a=b&amp;c=d` query string from an object's serialized properties, skipping any that are null or absent.</summary>
public static class QueryString
{
    public static string Build(object? parameters)
    {
        if (parameters is null) return string.Empty;

        var node = JsonSerializer.SerializeToNode(parameters, parameters.GetType(), JsonDefaults.Options) as JsonObject;
        if (node is null || node.Count == 0) return string.Empty;

        var pairs = new List<string>();
        foreach (var (key, value) in node)
        {
            if (value is null) continue;

            string? stringValue = value.GetValueKind() switch
            {
                JsonValueKind.String => value.GetValue<string>(),
                JsonValueKind.Number => value.ToJsonString(),
                JsonValueKind.True => "true",
                JsonValueKind.False => "false",
                _ => null, // nested objects/arrays are never valid query values for this API's params
            };
            if (stringValue is null) continue;

            pairs.Add($"{Uri.EscapeDataString(key)}={Uri.EscapeDataString(stringValue)}");
        }

        return pairs.Count > 0 ? "?" + string.Join("&", pairs) : string.Empty;
    }
}

/// <summary>
/// The HTTP transport shared by every resource. Retries network errors, 429s, and 5xx responses with
/// exponential backoff (honoring a `Retry-After` header on 429 instead of the backoff formula when
/// present) — any other 4xx means the request itself is wrong, and retrying it changes nothing.
/// </summary>
public sealed class VectaPayHttpTransport : IDisposable
{
    private readonly HttpClient _httpClient;
    private readonly string _apiKey;
    private readonly string _baseUrl;
    private readonly int _timeoutMs;
    private readonly bool _debug;
    private readonly RetryConfig _retryConfig;

    public VectaPayHttpTransport(VectaPayClientConfig config)
    {
        ArgumentNullException.ThrowIfNull(config);
        if (string.IsNullOrEmpty(config.ApiKey))
        {
            throw new ArgumentException("API key is required", nameof(config));
        }

        if (!config.ApiKey.StartsWith("pk_test_", StringComparison.Ordinal) &&
            !config.ApiKey.StartsWith("pk_live_", StringComparison.Ordinal))
        {
            Console.Error.WriteLine(
                "[VectaPayClient] API key should start with pk_test_ or pk_live_. Get your key from the dashboard → API Keys.");
        }

        _apiKey = config.ApiKey;
        _baseUrl = config.BaseUrl;
        _timeoutMs = config.TimeoutMs;
        _debug = config.Debug;
        _retryConfig = config.RetryConfig;
        // Timeout is enforced per-request via a linked CancellationTokenSource instead of
        // HttpClient.Timeout, so each retry attempt gets a fresh timeout window of its own.
        _httpClient = new HttpClient { Timeout = System.Threading.Timeout.InfiniteTimeSpan };
    }

    public Task<T> RequestWithRetryAsync<T>(
        HttpMethod method,
        string path,
        object? body = null,
        CancellationToken cancellationToken = default) =>
        RequestWithRetryAsync<T>(method, path, body, attempt: 0, cancellationToken);

    private async Task<T> RequestWithRetryAsync<T>(
        HttpMethod method,
        string path,
        object? body,
        int attempt,
        CancellationToken cancellationToken)
    {
        try
        {
            return await RequestAsync<T>(method, path, body, cancellationToken).ConfigureAwait(false);
        }
        catch (VectaPayError error)
        {
            var isRetryable = error.StatusCode == 0 || error.StatusCode == 429 || error.StatusCode >= 500;
            var hasAttemptsLeft = attempt < _retryConfig.MaxRetries;

            if (!isRetryable || !hasAttemptsLeft) throw;

            int? retryAfterMs = error is RateLimitError { RetryAfterSeconds: { } seconds }
                ? (int)Math.Round(seconds * 1000)
                : null;
            var delay = retryAfterMs ?? (int)Math.Min(
                _retryConfig.InitialDelayMs * Math.Pow(_retryConfig.BackoffMultiplier, attempt),
                _retryConfig.MaxDelayMs);

            Log($"Request failed with {error.StatusCode}, retrying ({attempt + 1}/{_retryConfig.MaxRetries}) in {delay}ms");
            await Task.Delay(delay, cancellationToken).ConfigureAwait(false);
            return await RequestWithRetryAsync<T>(method, path, body, attempt + 1, cancellationToken).ConfigureAwait(false);
        }
    }

    public async Task<T> RequestAsync<T>(
        HttpMethod method,
        string path,
        object? body = null,
        CancellationToken cancellationToken = default)
    {
        var url = _baseUrl + path;
        Log($"→ {method} {url}");

        using var timeoutCts = new CancellationTokenSource(TimeSpan.FromMilliseconds(_timeoutMs));
        using var linkedCts = CancellationTokenSource.CreateLinkedTokenSource(cancellationToken, timeoutCts.Token);

        var isCallerOwnedContent = body is HttpContent;
        var content = BuildRequestContent(body);

        using var request = new HttpRequestMessage(method, url) { Content = content };
        request.Headers.Authorization = new AuthenticationHeaderValue("ApiKey", _apiKey);

        HttpResponseMessage response;
        try
        {
            response = await _httpClient.SendAsync(request, linkedCts.Token).ConfigureAwait(false);
        }
        catch (OperationCanceledException) when (!cancellationToken.IsCancellationRequested)
        {
            throw VectaPayError.Timeout(_timeoutMs);
        }
        catch (HttpRequestException ex)
        {
            throw VectaPayError.Network(ex.Message);
        }
        finally
        {
            // Caller-owned HttpContent (MultipartFormDataContent for the bulk-payout file upload) must
            // survive this call so a retry attempt can resend it — detach it before `request`'s
            // `using` disposes it below.
            if (isCallerOwnedContent) request.Content = null;
        }

        using (response)
        {
            var raw = await response.Content.ReadAsStringAsync(cancellationToken).ConfigureAwait(false);
            Log($"← {(int)response.StatusCode} {url}");

            JsonElement data;
            try
            {
                data = string.IsNullOrEmpty(raw) ? default : JsonDocument.Parse(raw).RootElement;
            }
            catch (JsonException ex)
            {
                throw VectaPayError.Network($"Invalid JSON response: {ex.Message}");
            }

            if (!response.IsSuccessStatusCode)
            {
                var retryAfter = response.Headers.TryGetValues("Retry-After", out var values) ? values.FirstOrDefault() : null;
                throw VectaPayError.FromResponse((int)response.StatusCode, data, retryAfter);
            }

            if (typeof(T) == typeof(JsonElement)) return (T)(object)data;

            try
            {
                return data.Deserialize<T>(JsonDefaults.Options)
                    ?? throw new VectaPayError("Response body deserialized to null", (int)response.StatusCode, data);
            }
            catch (JsonException ex)
            {
                throw new VectaPayError($"Failed to parse response body as {typeof(T).Name}: {ex.Message}", (int)response.StatusCode, data);
            }
        }
    }

    private static HttpContent? BuildRequestContent(object? body)
    {
        if (body is null) return null;
        if (body is HttpContent httpContent) return httpContent;

        // A Dictionary<string, object?> is how resource methods assemble a request body field-by-field
        // (mirroring the TS SDK's object literals); System.Text.Json's null-ignore option only applies
        // to typed properties, not dictionary entries, so an optional field left null here is stripped
        // out explicitly to match the TS SDK omitting the key entirely for an undefined value.
        var sanitized = body is IDictionary<string, object?> dict
            ? dict.Where(kv => kv.Value is not null).ToDictionary(kv => kv.Key, kv => kv.Value)
            : body;

        var json = JsonSerializer.Serialize(sanitized, JsonDefaults.Options);
        return new StringContent(json, Encoding.UTF8, "application/json");
    }

    private void Log(string message)
    {
        if (_debug) Console.Error.WriteLine($"[VectaPayClient] {message}");
    }

    public void Dispose() => _httpClient.Dispose();
}

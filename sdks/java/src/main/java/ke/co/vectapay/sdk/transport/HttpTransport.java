package ke.co.vectapay.sdk.transport;

import ke.co.vectapay.sdk.errors.RateLimitError;
import ke.co.vectapay.sdk.errors.VectaPayError;
import ke.co.vectapay.sdk.json.JsonNull;
import ke.co.vectapay.sdk.json.JsonParser;
import ke.co.vectapay.sdk.json.JsonValue;
import ke.co.vectapay.sdk.json.JsonWriter;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.UUID;

/**
 * Sends requests to the VectaPay API and maps the response to a {@link JsonValue} or a
 * {@link VectaPayError}. The Java equivalent of {@code core.ts}'s {@code HttpClient} — renamed to
 * avoid a name clash with {@link java.net.http.HttpClient}, which it wraps.
 *
 * <p>Calls are synchronous/blocking. The TS SDK is {@code Promise}-based because JavaScript has no
 * other way to do I/O; Java does not share that constraint, and a small SDK like this one is
 * simpler to use — and to retry — as a plain blocking call. Callers who need concurrency can run
 * calls on their own executor.
 */
public final class HttpTransport {
    private final String apiKey;
    private final String baseUrl;
    private final long timeoutMs;
    private final boolean debug;
    private final RetryConfig retryConfig;
    private final HttpClient httpClient;

    public HttpTransport(VectaPayClientConfig config) {
        String apiKey = config.apiKey();
        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalArgumentException("API key is required");
        }
        if (!apiKey.startsWith("pk_test_") && !apiKey.startsWith("pk_live_")) {
            System.err.println(
                "[VectaPayClient] API key should start with pk_test_ or pk_live_. Get your key from the dashboard → API Keys.");
        }

        this.apiKey = apiKey;
        this.baseUrl = config.baseUrl();
        this.timeoutMs = config.timeoutMs();
        this.debug = config.debug();
        this.retryConfig = config.retryConfig();
        this.httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofMillis(timeoutMs))
            .build();
    }

    /**
     * Retries network errors, 429s, and 5xx responses — any other 4xx means the request itself is
     * wrong, and retrying it changes nothing.
     */
    public JsonValue requestWithRetry(String method, String path, RequestBody body) {
        return requestWithRetry(method, path, body, 0);
    }

    private JsonValue requestWithRetry(String method, String path, RequestBody body, int attempt) {
        try {
            return request(method, path, body);
        } catch (VectaPayError error) {
            boolean isRetryable = error.getStatusCode() == 0
                || error.getStatusCode() == 429
                || error.getStatusCode() >= 500;
            boolean hasAttemptsLeft = attempt < retryConfig.maxRetries();

            if (isRetryable && hasAttemptsLeft) {
                Long retryAfterMs = error instanceof RateLimitError rateLimitError
                    && rateLimitError.getRetryAfterSeconds() != null
                    ? rateLimitError.getRetryAfterSeconds() * 1000L
                    : null;
                long delay = retryAfterMs != null
                    ? retryAfterMs
                    : Math.min(
                        (long) (retryConfig.initialDelayMs() * Math.pow(retryConfig.backoffMultiplier(), attempt)),
                        retryConfig.maxDelayMs());
                log("debug", "Request failed with " + error.getStatusCode() + ", retrying ("
                    + (attempt + 1) + "/" + retryConfig.maxRetries() + ") in " + delay + "ms");
                sleep(delay);
                return requestWithRetry(method, path, body, attempt + 1);
            }

            throw error;
        }
    }

    public JsonValue request(String method, String path, RequestBody body) {
        URI uri = URI.create(baseUrl + path);
        log("debug", "→ " + method + " " + uri);

        HttpRequest.Builder requestBuilder = HttpRequest.newBuilder(uri)
            .timeout(Duration.ofMillis(timeoutMs))
            .header("Authorization", "ApiKey " + apiKey);

        if (body instanceof RequestBody.Multipart multipart) {
            String boundary = "----VectaPaySdkBoundary" + UUID.randomUUID();
            byte[] multipartBytes = buildMultipartBody(multipart.parts(), boundary);
            requestBuilder
                .header("Content-Type", "multipart/form-data; boundary=" + boundary)
                .method(method, HttpRequest.BodyPublishers.ofByteArray(multipartBytes));
        } else if (body instanceof RequestBody.Json json && json.payload() != null) {
            String jsonText = JsonWriter.write(json.payload());
            requestBuilder
                .header("Content-Type", "application/json")
                .method(method, HttpRequest.BodyPublishers.ofString(jsonText, StandardCharsets.UTF_8));
        } else {
            requestBuilder.method(method, HttpRequest.BodyPublishers.noBody());
        }

        HttpResponse<String> response;
        try {
            response = httpClient.send(requestBuilder.build(), HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        } catch (HttpTimeoutException e) {
            throw VectaPayError.timeout(timeoutMs);
        } catch (IOException e) {
            throw VectaPayError.network(e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw VectaPayError.network(e.getMessage());
        }

        JsonValue data = parseBody(response.body());
        log("debug", "← " + response.statusCode() + " " + uri);

        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            String retryAfter = response.headers().firstValue("retry-after").orElse(null);
            throw VectaPayError.fromResponse(response.statusCode(), data, retryAfter);
        }

        return data;
    }

    private static JsonValue parseBody(String body) {
        if (body == null || body.isBlank()) {
            return JsonNull.INSTANCE;
        }
        return JsonParser.parse(body);
    }

    private static byte[] buildMultipartBody(List<RequestBody.Part> parts, String boundary) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try {
            for (RequestBody.Part part : parts) {
                out.write(("--" + boundary + "\r\n").getBytes(StandardCharsets.UTF_8));
                if (part instanceof RequestBody.FieldPart field) {
                    out.write(("Content-Disposition: form-data; name=\"" + field.name() + "\"\r\n\r\n")
                        .getBytes(StandardCharsets.UTF_8));
                    out.write(field.value().getBytes(StandardCharsets.UTF_8));
                    out.write("\r\n".getBytes(StandardCharsets.UTF_8));
                } else if (part instanceof RequestBody.FilePart file) {
                    out.write(("Content-Disposition: form-data; name=\"" + file.name()
                        + "\"; filename=\"" + file.filename() + "\"\r\n").getBytes(StandardCharsets.UTF_8));
                    out.write(("Content-Type: " + file.contentType() + "\r\n\r\n").getBytes(StandardCharsets.UTF_8));
                    out.write(file.content());
                    out.write("\r\n".getBytes(StandardCharsets.UTF_8));
                }
            }
            out.write(("--" + boundary + "--\r\n").getBytes(StandardCharsets.UTF_8));
        } catch (IOException e) {
            // ByteArrayOutputStream never throws IOException in practice.
            throw new IllegalStateException(e);
        }
        return out.toByteArray();
    }

    private void sleep(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private void log(String level, String message) {
        if (debug || "error".equals(level)) {
            System.err.println("[VectaPayClient] " + message);
        }
    }
}

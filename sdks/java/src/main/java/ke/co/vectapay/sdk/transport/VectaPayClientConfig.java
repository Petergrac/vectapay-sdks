package ke.co.vectapay.sdk.transport;

/**
 * Configuration for a {@code VectaPayClient}. Build with {@link #builder()}.
 */
public final class VectaPayClientConfig {
    public static final String DEFAULT_BASE_URL = "https://api.vectapay.co.ke/api/v1";
    public static final long DEFAULT_TIMEOUT_MS = 30_000;

    private final String apiKey;
    private final String baseUrl;
    private final long timeoutMs;
    private final boolean debug;
    private final RetryConfig retryConfig;

    private VectaPayClientConfig(Builder builder) {
        if (builder.apiKey == null || builder.apiKey.isBlank()) {
            throw new IllegalArgumentException("API key is required");
        }
        this.apiKey = builder.apiKey;
        this.baseUrl = builder.baseUrl != null ? builder.baseUrl : DEFAULT_BASE_URL;
        this.timeoutMs = builder.timeoutMs;
        this.debug = builder.debug;
        this.retryConfig = builder.retryConfig != null ? builder.retryConfig : RetryConfig.defaults();
    }

    public static Builder builder() {
        return new Builder();
    }

    public String apiKey() {
        return apiKey;
    }

    public String baseUrl() {
        return baseUrl;
    }

    public long timeoutMs() {
        return timeoutMs;
    }

    public boolean debug() {
        return debug;
    }

    public RetryConfig retryConfig() {
        return retryConfig;
    }

    public static final class Builder {
        private String apiKey;
        private String baseUrl;
        private long timeoutMs = DEFAULT_TIMEOUT_MS;
        private boolean debug = false;
        private RetryConfig retryConfig;

        /** Get this from the dashboard → API Keys. Starts with {@code pk_test_} or {@code pk_live_}. */
        public Builder apiKey(String apiKey) {
            this.apiKey = apiKey;
            return this;
        }

        /**
         * Overrides the API base URL, including any path prefix — every resource method's path is
         * appended to this as-is. Only needed when self-hosting. Defaults to
         * {@value #DEFAULT_BASE_URL}.
         */
        public Builder baseUrl(String baseUrl) {
            this.baseUrl = baseUrl;
            return this;
        }

        /** Defaults to 30000ms. */
        public Builder timeoutMs(long timeoutMs) {
            this.timeoutMs = timeoutMs;
            return this;
        }

        /** Logs every request/response to stderr. Disable in production. Defaults to {@code false}. */
        public Builder debug(boolean debug) {
            this.debug = debug;
            return this;
        }

        public Builder retryConfig(RetryConfig retryConfig) {
            this.retryConfig = retryConfig;
            return this;
        }

        public VectaPayClientConfig build() {
            return new VectaPayClientConfig(this);
        }
    }
}

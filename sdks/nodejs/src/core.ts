import { RateLimitError, VectaPayError } from "./errors";

export interface RetryConfig {
  maxRetries?: number;
  initialDelay?: number;
  maxDelay?: number;
  backoffMultiplier?: number;
}

export interface VectaPayClientConfig {
  /** Get this from the dashboard → API Keys. Starts with `pk_test_` or `pk_live_`. */
  apiKey: string;
  /**
   * Override the API base URL, including any path prefix — every resource method's path is
   * appended to this as-is. Only needed when self-hosting.
   * @default "https://api.vectapay.co.ke/api/v1"
   */
  baseUrl?: string;
  /** @default 30000 */
  timeout?: number;
  /** Logs every request/response to the console. Disable in production. @default false */
  debug?: boolean;
  retryConfig?: RetryConfig;
}

export function buildQueryString(params: object = {}): string {
  const search = new URLSearchParams();
  for (const [key, value] of Object.entries(
    params as Record<string, unknown>,
  )) {
    if (
      typeof value === "string" ||
      typeof value === "number" ||
      typeof value === "boolean"
    ) {
      search.append(key, String(value));
    }
  }
  const query = search.toString();
  return query ? `?${query}` : "";
}

export class HttpClient {
  private readonly apiKey: string;
  private readonly baseUrl: string;
  private readonly timeout: number;
  private readonly debug: boolean;
  private readonly retryConfig: Required<RetryConfig>;

  constructor(config: VectaPayClientConfig) {
    if (!config.apiKey) {
      throw new Error("API key is required");
    }
    if (
      !config.apiKey.startsWith("pk_test_") &&
      !config.apiKey.startsWith("pk_live_")
    ) {
      console.warn(
        "[VectaPayClient] API key should start with pk_test_ or pk_live_. Get your key from the dashboard → API Keys.",
      );
    }

    this.apiKey = config.apiKey;
    this.baseUrl = config.baseUrl ?? "https://api.vectapay.co.ke/api/v1";
    this.timeout = config.timeout ?? 30_000;
    this.debug = config.debug ?? false;
    this.retryConfig = {
      maxRetries: config.retryConfig?.maxRetries ?? 3,
      initialDelay: config.retryConfig?.initialDelay ?? 1000,
      maxDelay: config.retryConfig?.maxDelay ?? 10_000,
      backoffMultiplier: config.retryConfig?.backoffMultiplier ?? 2,
    };
  }

  // Retries network errors, 429s, and 5xx responses — any other 4xx means the request itself is
  // wrong, and retrying it changes nothing.
  async requestWithRetry<T>(
    method: string,
    path: string,
    body?: unknown,
    attempt = 0,
  ): Promise<T> {
    try {
      return await this.request<T>(method, path, body);
    } catch (error) {
      const isRetryable =
        error instanceof VectaPayError &&
        (error.statusCode === 0 ||
          error.statusCode === 429 ||
          error.statusCode >= 500);
      const hasAttemptsLeft = attempt < this.retryConfig.maxRetries;

      if (isRetryable && hasAttemptsLeft) {
        const retryAfterMs =
          error instanceof RateLimitError &&
          error.retryAfterSeconds !== undefined
            ? error.retryAfterSeconds * 1000
            : undefined;
        const delay =
          retryAfterMs ??
          Math.min(
            this.retryConfig.initialDelay *
              this.retryConfig.backoffMultiplier ** attempt,
            this.retryConfig.maxDelay,
          );
        this.log(
          "debug",
          `Request failed with ${error.statusCode}, retrying (${attempt + 1}/${this.retryConfig.maxRetries}) in ${delay}ms`,
        );
        await this.sleep(delay);
        return this.requestWithRetry<T>(method, path, body, attempt + 1);
      }

      throw error;
    }
  }

  async request<T>(method: string, path: string, body?: unknown): Promise<T> {
    const url = `${this.baseUrl}${path}`;
    const isFormData =
      typeof FormData !== "undefined" && body instanceof FormData;
    this.log("debug", `→ ${method} ${url}`, body);

    const controller = new AbortController();
    const timeoutId = setTimeout(() => controller.abort(), this.timeout);

    try {
      const response = await fetch(url, {
        method,
        headers: {
          Authorization: `ApiKey ${this.apiKey}`,
          ...(isFormData ? {} : { "Content-Type": "application/json" }),
        },
        body:
          body === undefined
            ? undefined
            : isFormData
              ? body
              : JSON.stringify(body),
        signal: controller.signal,
        ...(isFormData ? {} : { keepalive: true }),
      });

      clearTimeout(timeoutId);
      const text = await response.text();
      let data: unknown;
      try {
        data = text ? JSON.parse(text) : undefined;
      } catch {
        // A non-JSON error body is still useful for the error message.
        data = text;
      }
      this.log("debug", `← ${response.status} ${url}`, data);

      if (!response.ok) {
        throw VectaPayError.fromResponse(response.status, data, {
          retryAfter: response.headers.get("retry-after"),
        });
      }

      return data as T;
    } catch (error) {
      clearTimeout(timeoutId);

      if (error instanceof VectaPayError) throw error;

      if ((error as Error).name === "AbortError") {
        throw VectaPayError.timeout(this.timeout);
      }

      throw VectaPayError.network((error as Error).message);
    }
  }

  private sleep(ms: number): Promise<void> {
    return new Promise((resolve) => setTimeout(resolve, ms));
  }

  private log(
    level: "info" | "error" | "debug",
    message: string,
    data?: unknown,
  ) {
    if (this.debug || level === "error") {
      console[level](`[VectaPayClient] ${message}`, data ?? "");
    }
  }
}

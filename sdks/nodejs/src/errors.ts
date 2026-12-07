interface ErrorHeaders {
  retryAfter?: string | null;
}

export class VectaPayError extends Error {
  constructor(
    message: string,
    public readonly statusCode: number,
    public readonly response?: unknown,
  ) {
    super(message);
    this.name = "VectaPayError";
  }

  static fromResponse(
    statusCode: number,
    body: unknown,
    headers: ErrorHeaders = {},
  ): VectaPayError {
    const message =
      (body as { message?: string })?.message ??
      `Request failed with status ${statusCode}`;

    switch (statusCode) {
      case 400:
      case 422:
        return new ValidationError(message, statusCode, body);
      case 401:
        return new AuthenticationError(message, statusCode, body);
      case 403:
        return new PermissionError(message, statusCode, body);
      case 404:
        return new NotFoundError(message, statusCode, body);
      case 409:
        return new ConflictError(message, statusCode, body);
      case 429:
        return new RateLimitError(
          message,
          statusCode,
          body,
          headers.retryAfter,
        );
      default:
        return statusCode >= 500
          ? new ServerError(message, statusCode, body)
          : new VectaPayError(message, statusCode, body);
    }
  }

  static timeout(timeoutMs: number): VectaPayError {
    return new TimeoutError(`Request timed out after ${timeoutMs}ms`);
  }

  static network(message: string): VectaPayError {
    return new NetworkError(
      message || "Network error — check your internet connection",
    );
  }
}

/** 400/422 — the request itself is invalid. `details` holds field-level messages when the backend returns an array. */
export class ValidationError extends VectaPayError {
  constructor(message: string, statusCode: number, response?: unknown) {
    super(message, statusCode, response);
    this.name = "ValidationError";
  }

  get details(): string[] | undefined {
    const raw = (this.response as { message?: unknown })?.message;
    return Array.isArray(raw) ? raw : undefined;
  }
}

export class AuthenticationError extends VectaPayError {
  constructor(message: string, statusCode: number, response?: unknown) {
    super(message, statusCode, response);
    this.name = "AuthenticationError";
  }
}

export class PermissionError extends VectaPayError {
  constructor(message: string, statusCode: number, response?: unknown) {
    super(message, statusCode, response);
    this.name = "PermissionError";
  }
}

export class NotFoundError extends VectaPayError {
  constructor(message: string, statusCode: number, response?: unknown) {
    super(message, statusCode, response);
    this.name = "NotFoundError";
  }
}

/** 409 — this `idempotencyKey` was already used for a request with different parameters (a
 *  different amount, method, or reference). Reusing the same key for a genuinely identical
 *  request never throws this — you get the original result back instead. Pick a new key for a
 *  new request. */
export class ConflictError extends VectaPayError {
  constructor(message: string, statusCode: number, response?: unknown) {
    super(message, statusCode, response);
    this.name = "ConflictError";
  }
}

export class RateLimitError extends VectaPayError {
  constructor(
    message: string,
    statusCode: number,
    response?: unknown,
    private readonly retryAfterHeader?: string | null,
  ) {
    super(message, statusCode, response);
    this.name = "RateLimitError";
  }

  get retryAfterSeconds(): number | undefined {
    const parsed = Number(this.retryAfterHeader);
    return Number.isFinite(parsed) ? parsed : undefined;
  }
}

export class ServerError extends VectaPayError {
  constructor(message: string, statusCode: number, response?: unknown) {
    super(message, statusCode, response);
    this.name = "ServerError";
  }
}

/** statusCode 0 — no HTTP response was received at all (offline, DNS failure, connection reset). */
export class NetworkError extends VectaPayError {
  constructor(message: string) {
    super(message, 0);
    this.name = "NetworkError";
  }
}

export class TimeoutError extends NetworkError {
  constructor(message: string) {
    super(message);
    this.name = "TimeoutError";
  }
}

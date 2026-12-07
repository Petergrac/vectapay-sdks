import {
  VectaPayClient,
  money,
  ValidationError,
  ConflictError,
  RateLimitError,
  VectaPayError,
} from "../src";

// Network errors, 429s, and 5xx responses are already retried automatically (see
// VectaPayClientConfig.retryConfig) — this only needs to handle errors the client gives up on,
// or that are never retryable in the first place (4xx other than 429).
const vectapay = new VectaPayClient({
  apiKey: process.env.VECTAPAY_API_KEY!,
  retryConfig: { maxRetries: 3 },
});

export async function collectWithErrorHandling() {
  try {
    return await vectapay.payments.collect({
      customer: { phone: "254712345678" },
      amount: money(50_000),
      reference: "ORDER-1043",
      description: "Order #1043",
      idempotencyKey: "order-1043-attempt-1",
    });
  } catch (error) {
    if (error instanceof ValidationError) {
      // Field-level messages, when the backend returns an array.
      console.error("invalid request", error.details ?? error.message);
    } else if (error instanceof ConflictError) {
      // Same idempotencyKey reused with different parameters — pick a new key for a new request.
      console.error(
        "idempotency key already used for a different request",
        error.message,
      );
    } else if (error instanceof RateLimitError) {
      console.error(`rate limited, retry after ${error.retryAfterSeconds}s`);
    } else if (error instanceof VectaPayError) {
      console.error(`request failed (${error.statusCode})`, error.message);
    }
    throw error;
  }
}

import { FailureCode, PlatformEventType } from "@vectapay/contracts";
import type { MoneyDto } from "./money";

// Re-exported as values — @vectapay/contracts is a private workspace package, so this is the only
// way an external consumer gets the runtime enums to compare `event.type` / `failure.code` against.
export { FailureCode, PlatformEventType };

export interface WebhookEventData {
  paymentId: string;
  status: string;
  direction: "inbound" | "outbound";
  amount: MoneyDto;
  method: string;
  provider: string;
  reference: string | null;
  customer: { phone: string | null; email: string | null };
  completedAt: string | null;
  failure: { code: FailureCode; message: string | null } | null;
  metadata: Record<string, unknown> | null;
  providerDetails: Record<string, unknown> | null;
}

export type SubscriptionWebhookEventType =
  | PlatformEventType.SUBSCRIPTION_CREATED
  | PlatformEventType.SUBSCRIPTION_ACTIVATED
  | PlatformEventType.SUBSCRIPTION_CHARGE_SUCCEEDED
  | PlatformEventType.SUBSCRIPTION_CHARGE_FAILED
  | PlatformEventType.SUBSCRIPTION_RETRY_SCHEDULED
  | PlatformEventType.SUBSCRIPTION_DUNNING_STARTED
  | PlatformEventType.SUBSCRIPTION_DUNNING_EXHAUSTED
  | PlatformEventType.SUBSCRIPTION_PAUSED
  | PlatformEventType.SUBSCRIPTION_RESUMED
  | PlatformEventType.SUBSCRIPTION_CANCELED
  | PlatformEventType.SUBSCRIPTION_EXPIRED
  | PlatformEventType.SUBSCRIPTION_INITIATED
  | PlatformEventType.SUBSCRIPTION_PLAN_CHANGED
  | PlatformEventType.SUBSCRIPTION_BILLING_DATE_CHANGED
  | PlatformEventType.SUBSCRIPTION_END_SCHEDULED
  | PlatformEventType.SUBSCRIPTION_END_CLEARED
  | PlatformEventType.SUBSCRIPTION_STANDING_ORDER_REJECTED;

/** Every merchant webhook event that is not a `subscription.*` event. */
export type PaymentWebhookEventType = Exclude<
  PlatformEventType,
  SubscriptionWebhookEventType
>;

/** The `data` object of a `subscription.*` webhook. */
export interface SubscriptionWebhookEventData {
  businessId: string;
  subscriptionId: string;
  customerId: string;
  customerDisplayName: string | null;
  customerPhoneNumber: string | null;
  customerEmail: string | null;
  planId: string | null;
  planCode: string | null;
  planName: string | null;
  status: string;
  amount: MoneyDto;
  billingInterval: string;
  intervalCount: number;
  nextBillingAt: string | null;
  trialEndsAt: string | null;
  graceEndsAt: string | null;
  cancelAtPeriodEnd: boolean;
  externalReference: string | null;
  eventPayload: Record<string, unknown> | null;
}

interface WebhookEventBase {
  id: string;
  /** `"test"` for activity from test mode, `"live"` for real money. */
  environment: "test" | "live";
  createdAt: string;
  /** Set only on deliveries sent by the webhook simulator. */
  test?: boolean;
  /** Set on a re-send triggered for a payment rather than an automatic retry. */
  manualRetry?: boolean;
}

export interface PaymentWebhookEvent extends WebhookEventBase {
  type: PaymentWebhookEventType;
  data: WebhookEventData;
}

export interface SubscriptionWebhookEvent extends WebhookEventBase {
  type: SubscriptionWebhookEventType;
  data: SubscriptionWebhookEventData;
}

/**
 * The payload delivered to your webhook URL. Payment and subscription events share the same
 * `{ id, type, environment, createdAt, data }` envelope; their `data` shapes differ. Use
 * `isSubscriptionWebhookEvent()` (or a `switch` on `type`) to narrow before reading `data`.
 */
export type WebhookEvent = PaymentWebhookEvent | SubscriptionWebhookEvent;

/** Narrows a webhook to its subscription variant. */
export function isSubscriptionWebhookEvent(
  event: WebhookEvent,
): event is SubscriptionWebhookEvent {
  return event.type.startsWith("subscription.");
}

const SIGNATURE_VERSION = "v1";

/**
 * Verifies and parses webhook deliveries. Always verify before trusting a payload — without it,
 * anyone can POST a fake payment confirmation to your endpoint.
 *
 * @example
 * ```typescript
 * const webhooks = new WebhookHandler(process.env.VECTAPAY_WEBHOOK_SECRET!);
 *
 * app.post('/webhooks/vectapay', express.raw({ type: 'application/json' }), async (req, res) => {
 *   const signature = req.headers['x-signature'] as string;
 *   let event;
 *   try {
 *     event = await webhooks.parseEvent(JSON.parse(req.body), signature);
 *   } catch {
 *     return res.status(400).json({ error: 'Invalid signature' });
 *   }
 *   res.status(200).json({ received: true }); // ack fast, process async
 * });
 * ```
 */
export class WebhookHandler {
  constructor(private readonly webhookSecret: string) {}

  /** Verifies the `X-Signature: v1=<hex>` header against the raw request body string. */
  async verifySignature(
    payload: string,
    receivedSignature: string,
  ): Promise<boolean> {
    const [version, hex] = receivedSignature.split("=");
    if (version !== SIGNATURE_VERSION || !hex) return false;

    let receivedSigBytes: Uint8Array;
    try {
      receivedSigBytes = hexToBytes(hex);
    } catch {
      return false;
    }

    const encoder = new TextEncoder();
    const key = await crypto.subtle.importKey(
      "raw",
      encoder.encode(this.webhookSecret),
      { name: "HMAC", hash: "SHA-256" },
      false,
      ["sign"],
    );
    const expectedSig = await crypto.subtle.sign(
      "HMAC",
      key,
      encoder.encode(payload),
    );

    return constantTimeEqual(new Uint8Array(expectedSig), receivedSigBytes);
  }

  /** Verifies the signature and returns the typed event. Throws if the signature does not match. */
  async parseEvent(body: unknown, signature: string): Promise<WebhookEvent> {
    const payload = JSON.stringify(body);
    if (!(await this.verifySignature(payload, signature))) {
      throw new Error("Invalid webhook signature");
    }
    return body as WebhookEvent;
  }
}

function constantTimeEqual(a: Uint8Array, b: Uint8Array): boolean {
  if (a.length !== b.length) return false;
  let diff = 0;
  for (let i = 0; i < a.length; i++) diff |= a[i] ^ b[i];
  return diff === 0;
}

function hexToBytes(hex: string): Uint8Array {
  if (hex.length % 2 !== 0 || !/^[0-9a-fA-F]+$/.test(hex)) {
    throw new Error("Invalid hex string");
  }
  const bytes = new Uint8Array(hex.length / 2);
  for (let i = 0; i < hex.length; i += 2) {
    bytes[i / 2] = parseInt(hex.slice(i, i + 2), 16);
  }
  return bytes;
}

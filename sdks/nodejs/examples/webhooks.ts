import {
  WebhookHandler,
  PlatformEventType,
  isSubscriptionWebhookEvent,
} from "../src";

const webhooks = new WebhookHandler(process.env.VECTAPAY_WEBHOOK_SECRET!);

// A minimal, framework-agnostic handler — swap in your actual request/response types
// (Express, Fastify, a Next.js Route Handler, ...). The important part is always the same:
// verify against the *raw* body string before trusting anything in the payload.
export async function handleWebhookRequest(
  rawBody: string,
  signatureHeader: string,
): Promise<{ status: number; body: unknown }> {
  let event;
  try {
    event = await webhooks.parseEvent(JSON.parse(rawBody), signatureHeader);
  } catch {
    return { status: 400, body: { error: "Invalid signature" } };
  }

  if (isSubscriptionWebhookEvent(event)) {
    switch (event.type) {
      case PlatformEventType.SUBSCRIPTION_CHARGE_SUCCEEDED:
        console.log(
          "subscription paid",
          event.data.subscriptionId,
          event.data.amount,
        );
        break;
      case PlatformEventType.SUBSCRIPTION_CANCELED:
        console.log("subscription canceled", event.data.subscriptionId);
        break;
      default:
        console.log("unhandled subscription event", event.type);
    }
    return { status: 200, body: { received: true } };
  }

  switch (event.type) {
    case PlatformEventType.PAYMENT_SUCCEEDED:
      console.log("paid", event.data.paymentId, event.data.amount);
      break;
    case PlatformEventType.PAYMENT_FAILED:
      console.log("failed", event.data.paymentId, event.data.failure?.code);
      break;
    default:
      console.log("unhandled event type", event.type);
  }

  // Acknowledge fast; do any slow work (emails, ledger updates) after responding.
  return { status: 200, body: { received: true } };
}

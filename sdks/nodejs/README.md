# @vectapay/sdk

Official TypeScript SDK for [VectaPay](https://vectapay.co.ke) — collect mobile money payments,
send payouts, and read analytics/reconciliation data across M-Pesa, Airtel Money, and Paystack.

Source and issues: <https://github.com/Petergrac/vectapay-sdks>.

```bash
npm install @vectapay/sdk
```

Requires Node.js 18 or later (the SDK uses the built-in `fetch`).

## Quickstart

```typescript
import { VectaPayClient, money } from "@vectapay/sdk";

const vectapay = new VectaPayClient({ apiKey: process.env.VECTAPAY_API_KEY! });

const payment = await vectapay.payments.collect({
  customer: { phone: "254712345678" },
  amount: money(50000), // KES 500.00 — integer minor units
  reference: "INV-001",
  description: "Payment for invoice INV-001",
});

console.log(payment.data.status); // "PENDING" — the prompt was sent, not paid
```

A successful `collect()` means the prompt was sent, not that the customer paid. Listen for the
`payment.succeeded` webhook to confirm money in.

## Webhooks

```typescript
import { WebhookHandler } from "@vectapay/sdk";

const webhooks = new WebhookHandler(process.env.VECTAPAY_WEBHOOK_SECRET!);

// Verify the raw request body before parsing — do not re-serialize a parsed body.
if (!(await webhooks.verifySignature(rawBody, signature))) {
  return response.status(400).send("Invalid signature");
}

const event = await webhooks.parseEvent(JSON.parse(rawBody), signature);
```

## Money

Amounts are always integer minor units (`money(50000)` is KES 500.00). The SDK converts to the
provider's expected units at the API boundary. Never pass floats.

## Resources

`payments`, `payouts`, `subscriptions`, `analytics`, `reconciliation`, `disputes`, `eventLog`, and
`expectedPayments` — the eight namespaces reachable with an API key.

Examples live in the [repository](https://github.com/Petergrac/vectapay-sdks/tree/main/sdks/nodejs/examples).

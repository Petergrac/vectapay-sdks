/**
 * VectaPay SDK — collect payments over mobile money or Paystack checkout,
 * manage subscriptions, send payouts, and read analytics/reconciliation data.
 *
 * @example
 * ```typescript
 * import { VectaPayClient, money } from '@vectapay/sdk';
 *
 * const vectapay = new VectaPayClient({ apiKey: process.env.VECTAPAY_API_KEY! });
 *
 * // Mobile money (M-Pesa STK / Airtel USSD prompt)
 * const payment = await vectapay.payments.collect({
 *   customer: { phone: '254712345678' },
 *   amount: money(50000), // KES 500.00
 *   reference: 'INV-001',
 *   description: 'Payment for invoice INV-001',
 * });
 *
 * // Paystack hosted checkout (card / bank / M-Pesa without Daraja) —
 * // redirect the customer's browser to data.checkoutRedirectUrl.
 * const checkout = await vectapay.payments.collect({
 *   customer: { email: 'buyer@example.com' },
 *   amount: money(50000),
 *   reference: 'INV-002',
 *   description: 'Payment for invoice INV-002',
 *   returnUrl: 'https://shop.example.com/payments/return',
 * });
 * ```
 */

export * from "./core";
export * from "./errors";
export * from "./money";
export * from "./pagination";
export * from "./utils";
export * from "./webhooks";

export * from "./client";
export * from "./resources/analytics";
export * from "./resources/disputes";
export * from "./resources/event-log";
export * from "./resources/expected-payments";
export * from "./resources/payments";
export * from "./resources/payouts";
export * from "./resources/reconciliation";
export * from "./resources/subscriptions";

import { VectaPayClient } from "./client";
export default VectaPayClient;

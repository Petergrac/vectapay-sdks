import { VectaPayClient, money, PublicPaymentStatus } from "../src";

const vectapay = new VectaPayClient({ apiKey: process.env.VECTAPAY_API_KEY! });

export async function collectPayment() {
  const result = await vectapay.payments.collect({
    customer: { phone: "254712345678" },
    amount: money(150_000), // KES 1,500.00 in minor units
    reference: "ORDER-1042",
    description: "Order #1042",
    idempotencyKey: "order-1042-attempt-1",
  });

  // A successful response only means the prompt was sent — listen for the `payment.succeeded`
  // webhook (see webhooks.ts) to confirm the customer actually paid.
  console.log(result.data.paymentId, result.data.status);
  return result;
}

export async function checkStatus(paymentId: string) {
  const payment = await vectapay.payments.get(paymentId);
  const status = await vectapay.payments.status(paymentId);
  if (status.status === PublicPaymentStatus.SUCCESS) {
    console.log("paid", payment.id, status.receiptNumber);
  }
  return status;
}

export async function listRecentFailures() {
  const page = await vectapay.payments.list({
    status: PublicPaymentStatus.FAILED,
    limit: 50,
  });
  console.log(`${page.pagination.total} failed payments`);
  return page;
}

export async function iterateAllSuccessfulPayments() {
  // Walks every page automatically — see pagination.ts for the lower-level iterator helpers.
  const paymentIds: string[] = [];
  for await (const payment of vectapay.payments.listIterator({
    status: PublicPaymentStatus.SUCCESS,
  })) {
    paymentIds.push(payment.id);
  }
  return paymentIds;
}

export async function refundPayment(paymentId: string) {
  // Omitting `amount` refunds the full remaining balance.
  return vectapay.payments.refund(paymentId, {
    reason: "Customer requested cancellation",
  });
}

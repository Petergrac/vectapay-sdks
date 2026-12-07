import { VectaPayClient } from "../src";

const vectapay = new VectaPayClient({ apiKey: process.env.VECTAPAY_API_KEY! });

export async function monthlySummary() {
  const summary = await vectapay.analytics.summary({
    startDate: "2026-08-01",
    endDate: "2026-08-31",
  });
  console.log(summary);
  return summary;
}

export async function volumeByWeek() {
  return vectapay.analytics.volumeOverTime({ groupBy: "week" });
}

export async function reconcileUnmatchedPayments() {
  const summary = await vectapay.reconciliation.summary();
  console.log(`${summary.unmatchedCount} payments need reconciliation`);
  return summary;
}

export async function matchPaymentToOrder(paymentId: string, orderRef: string) {
  return vectapay.reconciliation.match(paymentId, {
    matchedReference: orderRef,
  });
}

export async function disputePayment(paymentId: string, note: string) {
  return vectapay.reconciliation.dispute(paymentId, { note });
}

export async function listOpenDisputes() {
  return vectapay.disputes.list({ status: "OPEN" });
}

export async function recentEvents() {
  return vectapay.eventLog.list({ eventType: "payment.succeeded" });
}

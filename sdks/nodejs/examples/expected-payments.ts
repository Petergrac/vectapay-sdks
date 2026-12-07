import { VectaPayClient, money } from "../src";

const vectapay = new VectaPayClient({ apiKey: process.env.VECTAPAY_API_KEY! });

// Pre-declares an invoice so an incoming Paybill/Till payment referencing "INV-2044" is matched
// to it automatically, instead of landing as an unmatched C2B payment for manual reconciliation.
export async function createInvoice() {
  const invoice = await vectapay.expectedPayments.create({
    providerAccountId: "acct_123",
    reference: "INV-2044",
    amount: money(250_000), // KES 2,500.00
    description: "Consulting — September",
    customerName: "Jane Wanjiru",
    customerPhone: "254712345678",
  });
  console.log(invoice.id, invoice.status);
  return invoice;
}

export async function listOpenInvoices() {
  return vectapay.expectedPayments.list({ status: "OPEN" });
}

export async function cancelInvoice(expectedPaymentId: string) {
  return vectapay.expectedPayments.cancel(expectedPaymentId);
}

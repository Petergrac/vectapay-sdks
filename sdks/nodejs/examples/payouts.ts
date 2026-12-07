import { VectaPayClient, money, ProviderEnvironment } from "../src";

const vectapay = new VectaPayClient({ apiKey: process.env.VECTAPAY_API_KEY! });

export async function sendSinglePayout() {
  const result = await vectapay.payouts.send(ProviderEnvironment.PRODUCTION, {
    phone: "254712345678",
    amount: money(500_00), // KES 500.00
    commandId: "BusinessPayment",
    remarks: "October commission payout",
    idempotencyKey: "commission-oct-254712345678",
  });
  console.log(result);
  return result;
}

export async function sendBulkPayout(csv: Blob) {
  // `csv` needs phone_number, amount, remarks, occasion columns.
  const preview = await vectapay.payouts.bulkPreview(
    ProviderEnvironment.PRODUCTION,
    { file: csv, commandId: "SalaryPayment", providerAccountId: "acct_123" },
  );
  console.log(`${preview.totalRows} rows, previewed before committing`);

  return vectapay.payouts.bulk(ProviderEnvironment.PRODUCTION, {
    file: csv,
    commandId: "SalaryPayment",
    providerAccountId: "acct_123",
  });
}

export async function checkBalance() {
  const balance = await vectapay.payouts.getBalance(
    ProviderEnvironment.PRODUCTION,
    { providerAccountId: "acct_123" },
  );
  console.log(balance);
  return balance;
}

export async function listRecentBatches() {
  return vectapay.payouts.listBatches({ limit: 20 });
}

export async function retryFailedPayoutsInBatch(batchId: string) {
  return vectapay.payouts.retryFailedInBatch(batchId);
}

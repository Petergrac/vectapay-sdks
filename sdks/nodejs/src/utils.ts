import { normalizeKenyanPhoneNumber } from "@vectapay/contracts";
import { toDecimalUnitNumber, type MoneyInput } from "./money";

/**
 * Normalizes a Kenyan phone number to `254XXXXXXXXX`. Accepts `0712345678`, `+254712345678`,
 * `712345678`, or `254712345678`.
 */
export function formatPhoneNumber(phone: string): string {
  const normalized = normalizeKenyanPhoneNumber(phone);
  if (!normalized) {
    throw new Error(
      `Invalid phone number: "${phone}". Expected a Kenyan number in any of these formats: 0712345678, +254712345678, 254712345678.`,
    );
  }
  return normalized;
}

const COLLECT_MIN_KES = 10;
const COLLECT_MAX_KES = 150_000;

/** Validates against `payments.collect()`'s current KES range. The backend is the final authority. */
export function validateAmount(amount: MoneyInput): void {
  const major = toDecimalUnitNumber(amount);
  if (major < COLLECT_MIN_KES) {
    throw new Error(`Amount must be at least KES ${COLLECT_MIN_KES}`);
  }
  if (major > COLLECT_MAX_KES) {
    throw new Error(
      `Amount must not exceed KES ${COLLECT_MAX_KES.toLocaleString()}`,
    );
  }
}

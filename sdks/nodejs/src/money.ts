export type { MoneyDto } from "@vectapay/contracts";

/** Integer minor units as a string, e.g. `{ amount: "50000", currency: "KES" }` is KES 500.00. */
export interface MoneyInput {
  amount: string;
  currency: string;
}

const MINOR_UNIT_EXPONENT: Record<string, number> = { KES: 2 };

/** Builds a `MoneyInput` from a minor-unit integer (cents) — the shape every amount field takes. */
export function money(
  amountMinor: number | string,
  currency = "KES",
): MoneyInput {
  return { amount: String(amountMinor), currency };
}

// The platform's own request DTOs still take major-unit decimal numbers today (e.g. `500.00`), not
// minor-unit strings — this converts at the SDK boundary so integrators never handle that split.
export function toDecimalUnitNumber({ amount, currency }: MoneyInput): number {
  if (!/^\d+$/.test(amount)) {
    throw new TypeError(
      `Money.amount must be an integer minor-units string, got "${amount}"`,
    );
  }
  const exponent = MINOR_UNIT_EXPONENT[currency] ?? 2;
  return Number(amount) / 10 ** exponent;
}

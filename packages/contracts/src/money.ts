/**
 * The shape every API response carries for a money amount. `amount` is the exact integer
 * minor-units string (e.g. `"123450"` = KES 1,234.50); `formatted` is the display string —
 * render it as-is and never format money yourself.
 */
export interface MoneyDto {
  amount: string;
  currency: string;
  formatted: string;
}

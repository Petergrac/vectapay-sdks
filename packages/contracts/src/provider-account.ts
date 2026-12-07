export enum PaymentProvider {
  MPESA = "MPESA",
  AIRTEL = "AIRTEL",
  PAYSTACK = "PAYSTACK",
}

export enum ProviderEnvironment {
  SANDBOX = "SANDBOX",
  PRODUCTION = "PRODUCTION",
}

export enum ProviderHealth {
  HEALTHY = "HEALTHY",
  DEGRADED = "DEGRADED",
  FAILING = "FAILING",
  UNVERIFIED = "UNVERIFIED",
}

/**
 * What a provider account can do. Callers ask "can this provider do X?" instead of assuming
 * every provider supports everything.
 */
export interface ProviderCapabilitySet {
  collection: {
    push: boolean;
    pull: boolean;
    recurring: boolean;
    refund: boolean;
  };
  disbursement: {
    single: boolean;
    bulk: boolean;
    balanceQuery: boolean;
  };
  statusQuery: boolean;
  webhookSignature: "hmac" | "ip-allowlist" | "none";
  currencies: readonly string[];
  limits: {
    /** Minor-unit integers serialised as strings — bigint does not survive JSON as-is. */
    minMinor: string;
    maxMinor: string;
    dailyMaxMinor?: string;
  };
  requiresCustomerPhone: boolean;
  requiresCustomerEmail: boolean;
  disputes: boolean;
}

/**
 * One connected payment method, any provider.
 */
export interface ProviderAccountResponseDto {
  id: string;
  name: string;
  provider: PaymentProvider;
  environment: ProviderEnvironment;
  isActive: boolean;
  isDefault: boolean;
  health: ProviderHealth;
  lastVerifiedAt: string | null;
  lastFailureAt: string | null;
  lastFailureReason: string | null;
  capabilities: ProviderCapabilitySet | null;
  hasCredentials: boolean;
  webhookUrl: string;
  /** M-Pesa only: which STK/C2B command this account uses. Null for other providers
   *  and for accounts created before the setting existed. */
  transactionType: "PAYBILL" | "TILL" | null;
  /** M-Pesa only: separate receiving store/till number, when different from the shortcode. */
  partyB: string | null;
  businessId: string;
  createdAt: string;
  updatedAt: string;
}

export interface CreateProviderAccountDto {
  provider: PaymentProvider;
  name: string;
  environment?: ProviderEnvironment;
  /** Provider-shaped — validated and narrowed by that provider's own strategy. Merchant-created
   * accounts always need them; only the platform's hidden test line stores an empty set. */
  credentials?: Record<string, unknown>;
  settings?: Record<string, unknown>;
  /** M-Pesa only: PAYBILL uses CustomerPayBillOnline, TILL (Buy Goods) uses
   *  CustomerBuyGoodsOnline. Wrong type = Daraja refuses STK. */
  transactionType?: "PAYBILL" | "TILL";
  /** M-Pesa only, TILL: the receiving store/till number when the shortcode is the Head Office. */
  partyB?: string;
  isActive?: boolean;
  isDefault?: boolean;
  /** Owner/admin only — create on behalf of another business the caller owns. */
  businessId?: string;
}

export interface UpdateProviderAccountDto {
  name?: string;
  /** Replaces the stored credentials wholesale when provided — re-validated by the strategy. */
  credentials?: Record<string, unknown>;
  /**
   * Paystack only, and only together with `credentials`: test and live keys are different key
   * pairs, so the environment follows the keys that are stored.
   */
  environment?: ProviderEnvironment;
  settings?: Record<string, unknown>;
  transactionType?: "PAYBILL" | "TILL";
  partyB?: string;
  isActive?: boolean;
  isDefault?: boolean;
}

/**
 * The address VectaPay sends Paystack API calls from. Paystack checks every request that uses a
 * merchant's secret key against that merchant's own IP allowlist, so a merchant who has enabled
 * allowlisting must add `egressIp` to the Test and/or Live list. Null when the deployment doesn't
 * publish an address.
 */
export interface PaystackNetworkInfoDto {
  egressIp: string | null;
}

/**
 * Result of pointing Safaricom's registerurl endpoint at this M-Pesa account's callback routes —
 * required before a paybill/till can receive real C2B traffic. M-Pesa-only.
 */
export interface C2BUrlRegistrationResult {
  accepted: boolean;
  providerReference: string;
  description: string;
}

/**
 * One `PayoutPolicyConfig` row's resolved values (`apps/backend/.../payouts/services/b2c-policy-config.service.ts`),
 * always populated — unset fields already carry the platform default, never null, by the time this
 * leaves the backend. All money fields are major-unit KES numbers.
 */
export interface PayoutPolicySnapshot {
  holdWindowHours: number;
  dailyLimit: number;
  singleApprovalThreshold: number;
  lowBalanceAlertThreshold: number;
  lowBalanceAlertCooldownMs: number;
}

/**
 * Full-replace body for `PUT /provider-accounts/:id/payout-policy` — an omitted or `null` field
 * clears that override back to the platform default rather than leaving a stale value behind.
 */
export interface UpdatePayoutPolicyDto {
  holdWindowHours?: number | null;
  dailyLimit?: number | null;
  singleApprovalThreshold?: number | null;
  lowBalanceAlertThreshold?: number | null;
  lowBalanceAlertCooldownHours?: number | null;
}

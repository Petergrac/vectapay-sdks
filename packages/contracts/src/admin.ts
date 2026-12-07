import { PaymentProvider } from "./provider-account";
import type { ProviderEnvironment, ProviderHealth } from "./provider-account";
import type { BusinessStatus } from "./business";
import type { BusinessBillingOverview, BillingInvoicesPage } from "./billing";
import {
  BillingCheckoutSessionStatus,
  BillingDiscountType,
  BillingInterval,
  BillingPaymentAttemptStatus,
  BillingRefundStatus,
  BillingSupportLevel,
  BusinessPlanSubscriptionStatus,
  PlatformBillingCollectionType,
} from "./billing";

/**
 * M-Pesa only — it is the only provider whose sandbox can prompt a real handset. Airtel has no
 * merchant-facing test mode at all, and Paystack's test mode is the merchant's own key pair.
 */
export const SANDBOX_POOL_PROVIDERS = [PaymentProvider.MPESA] as const;

export interface SandboxCredentialResponseDto {
  id: string;
  provider: PaymentProvider;
  label: string;
  isActive: boolean;
  createdAt: string;
  updatedAt: string;
}

export interface CreateSandboxCredentialDto {
  provider: PaymentProvider;
  label: string;
  /** Provider-shaped raw credentials — M-Pesa: consumerKey/consumerSecret/shortCode/passKey;
   *  Airtel: clientId/clientSecret/disbursementPin?. Never echoed back once saved. */
  credentials: Record<string, unknown>;
}

export interface UpdateSandboxCredentialDto {
  label?: string;
  isActive?: boolean;
  credentials?: Record<string, unknown>;
}

export interface BillingCredentialResponseDto {
  id: string;
  name: string;
  displayName: string;
  provider: PaymentProvider;
  environment: ProviderEnvironment;
  isActive: boolean;
  isDefault: boolean;
  callbackUrl: string | null;
  /** M-Pesa only: paybill keeps CustomerPayBillOnline, buy_goods (till) uses
   *  CustomerBuyGoodsOnline. Null means the profile predates this setting. */
  collectionType: PlatformBillingCollectionType | null;
  /** M-Pesa only: receiving store/till number when different from the shortcode. */
  partyB: string | null;
  updatedAt: string;
}

export interface UpsertBillingCredentialDto {
  provider: PaymentProvider;
  environment: ProviderEnvironment;
  name: string;
  displayName: string;
  credentials: Record<string, unknown>;
  callbackUrl?: string;
  isDefault?: boolean;
  collectionType?: PlatformBillingCollectionType;
  partyB?: string;
}

/** Re-entering an MFA code for one of the console's step-up-gated actions — credential rotation,
 * refunds, and closing a business (`18-phase-10-platform-admin.md` "Making destructive actions
 * safe"). `POST admin/step-up/verify` exchanges a fresh code for a 10-minute `stepUpToken`, sent
 * back as the `x-step-up-token` header on the gated request itself. */
export interface VerifyStepUpInput {
  code: string;
}

export interface StepUpVerifiedDto {
  stepUpToken: string;
}

export type PlatformUserRole = "NONE" | "SUPPORT" | "ADMIN" | "OWNER";

export interface PlatformUserResponseDto {
  id: string;
  email: string;
  username: string;
  firstName: string | null;
  lastName: string | null;
  avatar: string | null;
  platformRole: PlatformUserRole;
  isActive: boolean;
  isEmailVerified: boolean;
  createdAt: string;
  lastLoginAt: string | null;
}

export interface UpdateUserRoleDto {
  platformRole: PlatformUserRole;
}

export interface PlatformUserPageDto {
  items: PlatformUserResponseDto[];
  total: number;
  page: number;
  limit: number;
}

export interface SetUserActiveDto {
  isActive: boolean;
}

export interface WorkspaceMembershipDto {
  businessId: string;
  businessName: string;
  role: string;
  status: string;
  soleOwner: boolean;
}

export interface SessionDto {
  id: string;
  ip: string | null;
  userAgent: string | null;
  lastUsedAt: string | null;
  createdAt: string;
  expiresAt: string;
}

export interface PlatformUserDetailResponseDto extends PlatformUserResponseDto {
  memberships: WorkspaceMembershipDto[];
  sessions: SessionDto[];
}

export interface BusinessSummaryResponseDto {
  id: string;
  name: string;
  subscriptionTier: string;
  status: BusinessStatus;
  canSignIn: boolean;
  canCollect: boolean;
  canPayout: boolean;
  canUseApi: boolean;
  statusReason: string | null;
  statusChangedAt: string | null;
  restrictedUntil: string | null;
  createdAt: string;
}

export interface SetBusinessStatusDto {
  status: BusinessStatus;
  reason: string;
  canSignIn: boolean;
  canCollect: boolean;
  canPayout: boolean;
  canUseApi: boolean;
  restrictedUntil?: string;
}

export interface BusinessSummaryPageDto {
  items: BusinessSummaryResponseDto[];
  total: number;
  page: number;
  limit: number;
}

export interface BusinessMemberSummaryDto {
  membershipId: string;
  userId: string;
  email: string;
  username: string;
  firstName: string | null;
  lastName: string | null;
  role: string;
  status: string;
}

export interface MaskedProviderAccountDto {
  id: string;
  provider: PaymentProvider;
  environment: ProviderEnvironment;
  isActive: boolean;
  isDefault: boolean;
  health: ProviderHealth;
  hasCredentials: boolean;
  lastVerifiedAt: string | null;
  lastFailureAt: string | null;
  lastFailureReason: string | null;
}

export interface BusinessRecentPaymentDto {
  id: string;
  direction: string;
  method: string;
  status: string;
  money: { amount: string; currency: string; formatted: string };
  reference: string | null;
  createdAt: string;
}

export interface BusinessDetailResponseDto extends BusinessSummaryResponseDto {
  phoneNumber: string | null;
  logoUrl: string | null;
  supportEmail: string | null;
  developerModeEnabled: boolean;
  members: BusinessMemberSummaryDto[];
  providerAccounts: MaskedProviderAccountDto[];
  recentPayments: BusinessRecentPaymentDto[];
  billing: BusinessBillingOverview;
  invoices: BillingInvoicesPage;
}

/** The console is internal, English, and precise (§10.3) — these mirror the backend's own
 *  `PaymentStatus`/`PaymentMethod`/`PaymentDirection` enums verbatim, unlike the simplified
 *  `PublicPaymentStatus` merchants see. */
export type PlatformPaymentStatus =
  | "INITIATED"
  | "PENDING"
  | "SUCCEEDED"
  | "FAILED"
  | "CANCELLED"
  | "EXPIRED"
  | "REVERSED";

export type PlatformPaymentMethod =
  | "MOBILE_MONEY_PUSH"
  | "MOBILE_MONEY_PULL"
  | "CARD"
  | "BANK_TRANSFER";

export type PlatformPaymentDirection = "INBOUND" | "OUTBOUND";

interface MoneyDto {
  amount: string;
  currency: string;
  formatted: string;
}

export interface PlatformPaymentSummaryDto {
  id: string;
  businessId: string;
  businessName: string | null;
  provider: PaymentProvider;
  method: PlatformPaymentMethod;
  direction: PlatformPaymentDirection;
  status: PlatformPaymentStatus;
  amount: MoneyDto;
  reference: string | null;
  providerPaymentId: string | null;
  customerPhone: string | null;
  customerEmail: string | null;
  createdAt: string;
}

export interface PlatformPaymentPageDto {
  items: PlatformPaymentSummaryDto[];
  total: number;
  page: number;
  limit: number;
}

export interface PaymentEventDto {
  id: string;
  type: string;
  fromStatus: PlatformPaymentStatus | null;
  toStatus: PlatformPaymentStatus | null;
  data: Record<string, unknown> | null;
  actor: string;
  occurredAt: string;
}

export interface ProviderWebhookReceiptDto {
  id: string;
  provider: PaymentProvider;
  providerEventId: string | null;
  rawPayload: unknown;
  headers: unknown;
  signatureValid: boolean;
  status: string;
  processedAt: string | null;
  error: string | null;
  receivedAt: string;
}

export interface WebhookDeliveryDto {
  id: string;
  event: string;
  status: string;
  attempts: number;
  isManualRetry: boolean;
  responseCode: number | null;
  errorMessage: string | null;
  lastAttemptAt: string | null;
  createdAt: string;
}

export interface PlatformPaymentDetailDto extends PlatformPaymentSummaryDto {
  feeMinor: MoneyDto;
  refundedMinor: MoneyDto;
  failureCode: string | null;
  failureMessage: string | null;
  providerMetadata: Record<string, unknown> | null;
  events: PaymentEventDto[];
  webhookReceipts: ProviderWebhookReceiptDto[];
  webhookDeliveries: WebhookDeliveryDto[];
}

export interface PlatformPlanAdminDto {
  id: string;
  code: string;
  name: string;
  description: string | null;
  tier: string;
  isActive: boolean;
  /** Raw minor units — for populating the edit form. Use `monthlyPrice`/`yearlyPrice` to display. */
  monthlyPriceMinor: number | null;
  yearlyPriceMinor: number | null;
  monthlyPrice: MoneyDto | null;
  yearlyPrice: MoneyDto | null;
  currency: string;
  requiresQuote: boolean;
  commercialVersion: number;
  paymentLimit: number | null;
  overageFeeMinor: number | null;
  supportsCustomBranding: boolean;
  supportsCustomDomain: boolean;
  supportLevel: BillingSupportLevel;
  sortOrder: number;
  featureFlags: Record<string, unknown> | null;
  activeSubscriberCount: number;
}

export interface PlatformPlanRevisionDto {
  id: string;
  commercialVersion: number;
  changedByUserId: string;
  reason: string;
  before: Record<string, unknown> | null;
  after: Record<string, unknown>;
  affectedSubscriptionCount: number;
  createdAt: string;
}

export interface PlatformPlanDetailDto extends PlatformPlanAdminDto {
  revisions: PlatformPlanRevisionDto[];
}

export interface CreatePlatformPlanDto {
  code: string;
  name: string;
  description?: string;
  tier: string;
  monthlyPriceMinor?: number;
  yearlyPriceMinor?: number;
  currency: string;
  requiresQuote: boolean;
  paymentLimit?: number;
  overageFeeMinor?: number;
  supportsCustomBranding: boolean;
  supportsCustomDomain: boolean;
  supportLevel: BillingSupportLevel;
  sortOrder?: number;
  featureFlags?: Record<string, unknown>;
}

export interface UpdatePlatformPlanDto {
  name?: string;
  description?: string;
  tier?: string;
  monthlyPriceMinor?: number;
  yearlyPriceMinor?: number;
  currency?: string;
  requiresQuote?: boolean;
  paymentLimit?: number;
  overageFeeMinor?: number | null;
  supportsCustomBranding?: boolean;
  supportsCustomDomain?: boolean;
  supportLevel?: BillingSupportLevel;
  sortOrder?: number;
  featureFlags?: Record<string, unknown>;
  reason: string;
}

export interface SetPlatformPlanActiveDto {
  isActive: boolean;
  reason: string;
}

export interface ReorderPlatformPlansDto {
  order: { id: string; sortOrder: number }[];
}

export interface PlatformDiscountCodeAdminDto {
  id: string;
  code: string;
  name: string;
  description: string | null;
  isActive: boolean;
  featured: boolean;
  discountType: BillingDiscountType;
  amountOff: string | null;
  percentageOff: string | null;
  currency: string;
  targetPlanId: string | null;
  targetPlanName: string | null;
  maxRedemptions: number | null;
  maxRedemptionsPerBusiness: number | null;
  startsAt: string | null;
  expiresAt: string | null;
  redemptionCount: number;
  createdAt: string;
}

export interface CreateDiscountCodeDto {
  code: string;
  name: string;
  description?: string;
  discountType: BillingDiscountType;
  amountOff?: number;
  percentageOff?: number;
  currency?: string;
  targetPlanId?: string;
  featured?: boolean;
  maxRedemptions?: number;
  expiresAt?: string;
}

export interface UpdateDiscountCodeDto {
  name?: string;
  description?: string | null;
  discountType?: BillingDiscountType;
  amountOff?: number | null;
  percentageOff?: number | null;
  currency?: string;
  targetPlanId?: string | null;
  featured?: boolean;
  maxRedemptions?: number | null;
  expiresAt?: string | null;
  reason: string;
}

export interface SetDiscountCodeActiveDto {
  isActive: boolean;
  reason: string;
}

export interface BillingTroubleSummaryDto {
  businessId: string;
  businessName: string;
  planId: string;
  planName: string;
  status: BusinessPlanSubscriptionStatus;
  statusReason: string | null;
  currentPeriodEnd: string;
  autoCollectionEnabled: boolean;
  hasBillingPhoneNumber: boolean;
  failedAttemptCount: number;
  lastFailureReason: string | null;
  lastFailureAt: string | null;
  amountDue: MoneyDto | null;
  dueInvoiceId: string | null;
}

export interface BillingTroublePageDto {
  items: BillingTroubleSummaryDto[];
  total: number;
  page: number;
  limit: number;
}

export interface BillingRefundDto {
  id: string;
  status: BillingRefundStatus;
  amount: MoneyDto;
  reason: string;
  initiatedAt: string;
  completedAt: string | null;
}

export interface BillingPaymentAttemptDto {
  id: string;
  sessionId: string;
  status: BillingPaymentAttemptStatus;
  amount: MoneyDto | null;
  collectionType: string | null;
  phoneNumber: string | null;
  failureReason: string | null;
  callbackResultDescription: string | null;
  receiptNumber: string | null;
  initiatedAt: string;
  failedAt: string | null;
  completedAt: string | null;
  refund: BillingRefundDto | null;
}

export interface BillingCreditLedgerEntryDto {
  id: string;
  amount: MoneyDto;
  balanceAfter: MoneyDto;
  reason: string;
  grantedByEmail: string | null;
  createdAt: string;
}

export interface LatestCheckoutSessionDto {
  id: string;
  status: BillingCheckoutSessionStatus;
  createdAt: string;
  expiresAt: string;
}

export interface BillingTroubleDetailDto extends BillingTroubleSummaryDto {
  currentPeriodStart: string;
  billingPhoneNumber: string | null;
  trialEndsAt: string | null;
  recentAttempts: BillingPaymentAttemptDto[];
  creditBalance: MoneyDto;
  creditLedger: BillingCreditLedgerEntryDto[];
  latestCheckoutSession: LatestCheckoutSessionDto | null;
}

export interface IssueCreditInput {
  amount: number;
  reason: string;
}

export interface RetryCheckoutInput {
  reason: string;
}

export interface CompPlanInput {
  planCode: string;
  billingInterval: BillingInterval;
  reason: string;
}

export interface GrantTrialInput {
  days: number;
  reason: string;
}

export interface RefundAttemptInput {
  amount?: number;
  reason: string;
}

export interface CircuitBreakerOverrideDto {
  providerAccountId: string;
  businessName: string | null;
  providerAccountName: string | null;
  provider: string | null;
  reason: string;
  actorUserId: string;
  trippedAt: string;
}

export interface TripCircuitBreakerDto {
  providerAccountId: string;
  reason: string;
  durationMinutes?: number;
}

export interface ResetCircuitBreakerDto {
  reason: string;
}

export interface ProviderAccountSearchResultDto {
  id: string;
  businessId: string;
  businessName: string;
  provider: string;
  name: string;
  environment: string;
  health: string;
}

export interface QueueDepthDto {
  name: string;
  label: string;
  waiting: number;
  active: number;
  failed: number;
  delayed: number;
}

export interface OutboxLagDto {
  pendingCount: number;
  failedCount: number;
  publishingCount: number;
  oldestPendingAgeSeconds: number | null;
}

export interface ProviderErrorRateDto {
  provider: string;
  totalCount: number;
  succeededCount: number;
  failedCount: number;
  successRate: number | null;
}

export interface OutboxFailedMessageDto {
  id: string;
  aggregateType: string;
  eventType: string;
  attempts: number;
  lastError: string | null;
  createdAt: string;
}

export interface PlatformHealthSnapshotDto {
  circuitBreakerOverrides: CircuitBreakerOverrideDto[];
  queues: QueueDepthDto[];
  outbox: OutboxLagDto;
  outboxFailedMessages: OutboxFailedMessageDto[];
  errorRates: ProviderErrorRateDto[];
}

export type PlatformAlertCategory =
  | "rejected_callback"
  | "unapplied_payment"
  | "amount_mismatch"
  | "stuck_attempt"
  | "stuck_webhook_receipt"
  | "refund_unresolved"
  | "failover_fired";

export type PlatformAlertSeverity = "critical" | "warning";

export interface PlatformAlertAmountDto {
  amount: string;
  currency: string;
  formatted: string;
}

export interface PlatformAlertDto {
  id: string;
  category: PlatformAlertCategory;
  severity: PlatformAlertSeverity;
  title: string;
  detail: string;
  businessId: string | null;
  businessName: string | null;
  occurredAt: string;
  ageSeconds: number;
  amount: PlatformAlertAmountDto | null;
  link: string | null;
  /** Receipt behind a callback-shaped alert; opens the raw provider payload in the console. */
  receiptId: string | null;
}

export interface PlatformAlertFeedDto {
  items: PlatformAlertDto[];
  generatedAt: string;
}

export interface PlatformWebhookReceiptDetailDto {
  id: string;
  provider: PaymentProvider;
  providerAccountId: string | null;
  providerEventId: string | null;
  rawPayload: Record<string, unknown>;
  headers: Record<string, unknown>;
  sourceIp: string | null;
  signatureValid: boolean;
  status: string;
  paymentId: string | null;
  processedAt: string | null;
  error: string | null;
  receivedAt: string;
}

export interface PlatformAuditLogItemDto {
  id: string;
  action: string;
  resource: string | null;
  resourceId: string | null;
  userId: string | null;
  actorEmail: string | null;
  actorType: string | null;
  httpMethod: string | null;
  path: string | null;
  statusCode: number | null;
  success: boolean | null;
  outcome: string | null;
  severity: string | null;
  errorCode: string | null;
  errorMessage: string | null;
  message: string | null;
  ip: string | null;
  userAgent: string | null;
  metadata: Record<string, unknown> | null;
  occurredAt: string;
}

export interface PlatformAuditLogPageDto {
  items: PlatformAuditLogItemDto[];
  total: number;
  page: number;
  limit: number;
}

export interface PlatformFeatureFlagDto {
  key: string;
  enabled: boolean;
  description: string | null;
  updatedByUserId: string | null;
  updatedAt: string;
}

export interface UpsertFeatureFlagInput {
  enabled: boolean;
  description?: string;
  reason: string;
}

export interface PlatformMaintenanceModeStatusDto {
  enabled: boolean;
  reason: string | null;
  enabledByUserId: string | null;
  enabledAt: string | null;
}

export type PlatformAdminSessionMode = "READ_ONLY" | "ACT_AS";

export interface OpenPlatformAdminSessionInput {
  businessId: string;
  reason: string;
}

export interface PlatformAdminSessionDto {
  id: string;
  businessId: string;
  mode: PlatformAdminSessionMode;
  reason: string;
  startedAt: string;
  expiresAt: string;
}

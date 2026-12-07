import type { MoneyDto } from "./money";
import { PaymentProvider } from "./provider-account";

export enum BillingInterval {
  MONTHLY = "monthly",
  YEARLY = "yearly",
}

export enum BillingUsagePeriod {
  MONTHLY = "monthly",
}

export enum BillingPlanChangeKind {
  UPGRADE = "upgrade",
  DOWNGRADE = "downgrade",
  LATERAL = "lateral",
  INVOICE_PAYMENT = "invoice_payment",
}

export enum BillingPlanActivationMode {
  IMMEDIATE_AFTER_PAYMENT = "immediate_after_payment",
  NEXT_RENEWAL = "next_renewal",
}

export enum BillingReferenceCodeStatus {
  NONE = "none",
  APPLIED = "applied",
  INVALID = "invalid",
  INELIGIBLE = "ineligible",
}

export enum BillingDiscountType {
  FIXED_AMOUNT = "fixed_amount",
  PERCENTAGE = "percentage",
}

export enum PlatformBillingCollectionType {
  PAYBILL = "paybill",
  BUY_GOODS = "buy_goods",
}

export enum BillingCheckoutSessionStatus {
  PENDING = "pending",
  SUCCEEDED = "succeeded",
  FAILED = "failed",
  CANCELLED = "cancelled",
  EXPIRED = "expired",
}

export enum BillingPaymentAttemptStatus {
  INITIATED = "initiated",
  PENDING_CALLBACK = "pending_callback",
  /** Handed to the provider but the outcome was ambiguous (timeout, 5xx). It may still be paid:
   *  it blocks retry/failover until the session expires and never releases reservations. */
  UNKNOWN = "unknown",
  SUCCEEDED = "succeeded",
  FAILED = "failed",
  CANCELLED = "cancelled",
  EXPIRED = "expired",
}

export enum BillingRefundStatus {
  PENDING = "pending",
  SUCCEEDED = "succeeded",
  FAILED = "failed",
}

export enum BusinessPlanSubscriptionStatus {
  TRIALING = "trialing",
  ACTIVE = "active",
  PAST_DUE = "past_due",
  CANCELED = "canceled",
  EXPIRED = "expired",
  SUSPENDED = "suspended",
}

export enum BillingSupportLevel {
  BASIC = "basic",
  PRIORITY = "priority",
  DEDICATED = "dedicated",
}

export enum BillingInvoiceStatus {
  DRAFT = "draft",
  OPEN = "open",
  PAID = "paid",
  VOID = "void",
  PAST_DUE = "past_due",
  UNCOLLECTIBLE = "uncollectible",
}

export enum BillingInvoiceType {
  SUBSCRIPTION_ACTIVATION = "subscription_activation",
  SUBSCRIPTION_RENEWAL = "subscription_renewal",
  PLAN_CHANGE = "plan_change",
  TRIAL_CONVERSION = "trial_conversion",
  MANUAL_ADJUSTMENT = "manual_adjustment",
  USAGE_OVERAGE = "usage_overage",
}

export enum BillingEventType {
  SUBSCRIPTION_CREATED = "subscription_created",
  PLAN_CHANGE_SCHEDULED = "plan_change_scheduled",
  PLAN_CHANGE_APPLIED = "plan_change_applied",
  CANCELLATION_SCHEDULED = "cancellation_scheduled",
  RENEWAL_RESUMED = "renewal_resumed",
  INVOICE_CREATED = "invoice_created",
  PAYMENT_COLLECTION_INITIATED = "payment_collection_initiated",
  PAYMENT_COLLECTION_FAILED = "payment_collection_failed",
  PAYMENT_COLLECTION_UNKNOWN = "payment_collection_unknown",
  INVOICE_VOIDED = "invoice_voided",
  INVOICE_MARKED_PAID = "invoice_marked_paid",
  INVOICE_MARKED_UNCOLLECTIBLE = "invoice_marked_uncollectible",
  SUBSCRIPTION_PAST_DUE = "subscription_past_due",
  SUBSCRIPTION_SUSPENDED = "subscription_suspended",
  SUBSCRIPTION_CANCELED = "subscription_canceled",
  SUBSCRIPTION_EXPIRED = "subscription_expired",
  ENTITLEMENT_SNAPSHOT_REFRESHED = "entitlement_snapshot_refreshed",
  USAGE_OVERAGE_INVOICED = "usage_overage_invoiced",
}

export interface BillingPlanPrice {
  interval: BillingInterval;
  amount: number | null;
  money: MoneyDto | null;
  currency: string;
  customPricing: boolean;
}

/** Advertised on the plan card — the offer's own terms, never a pre-computed discounted total.
 *  Redeeming it still requires typing `code` into the Reference code field at checkout. */
export interface FeaturedDiscount {
  code: string;
  name: string;
  discountType: BillingDiscountType;
  amountOff: MoneyDto | null;
  percentageOff: number | null;
}

export interface BillingPlan {
  id: string;
  code: string;
  name: string;
  description: string | null;
  tier: string;
  isActive: boolean;
  paymentLimit: number | null;
  overageFeeMinor: number | null;
  supportsCustomBranding: boolean;
  supportsCustomDomain: boolean;
  supportLevel: BillingSupportLevel;
  sortOrder: number;
  featureFlags: Record<string, unknown> | null;
  pricing: BillingPlanPrice[];
  featuredDiscount: FeaturedDiscount | null;
}

export interface BillingAccountProfile {
  id: string | null;
  legalBusinessName: string | null;
  billingEmail: string | null;
  financeEmail: string | null;
  taxId: string | null;
  currency: string;
  timezone: string;
  billingPhoneNumber: string | null;
  autoCollectionEnabled: boolean;
  autoCollectionAuthorizedAt: string | null;
  preferredCollectionProvider: PaymentProvider;
  availableCreditAmount: number;
  availableCreditMoney: MoneyDto;
  availableCreditCurrency: string;
}

export interface UpdateBillingAccountInput {
  legalBusinessName?: string | null;
  billingEmail?: string | null;
  financeEmail?: string | null;
  taxId?: string | null;
  currency?: string | null;
  timezone?: string | null;
  billingPhoneNumber?: string | null;
  autoCollectionEnabled?: boolean;
  preferredCollectionProvider?: PaymentProvider;
}

export interface BillingEntitlement {
  businessId: string;
  tier: string;
  planCode: string;
  subscriptionStatus: BusinessPlanSubscriptionStatus;
  paymentLimit: number | null;
  customBrandingEnabled: boolean;
  customDomainEnabled: boolean;
  supportLevel: BillingSupportLevel;
  featureFlags: Record<string, unknown> | null;
}

export interface BusinessUsageSummary {
  period: BillingUsagePeriod;
  periodKey: string;
  periodStart: string;
  periodEnd: string;
  refreshedAt: string;
  totalPayments: number;
  successfulPayments: number;
  failedPayments: number;
  pendingPayments: number;
  incomingPayments: number;
  payoutPayments: number;
  successfulIncomingPayments: number;
  successfulIncomingVolume: number;
  successfulPayoutVolume: number;
  paymentLimit: number | null;
  remainingPayments: number | null;
  usagePercent: number | null;
  isOverLimit: boolean;
  overagePayments: number;
  overageFee: MoneyDto | null;
  projectedOverageCharge: MoneyDto | null;
  lastPaymentAt: string | null;
}

export interface BillingPendingPlanChange {
  planId: string;
  code: string;
  name: string;
  billingInterval: BillingInterval;
  effectiveAt: string | null;
  requestedAt: string | null;
}

export interface CurrentBusinessPlanSubscription {
  id: string | null;
  planId: string | null;
  status: BusinessPlanSubscriptionStatus;
  billingInterval: BillingInterval;
  autoRenew: boolean;
  cancelAtPeriodEnd: boolean;
  startsAt: string | null;
  currentPeriodStart: string | null;
  currentPeriodEnd: string | null;
  trialEndsAt: string | null;
  canceledAt: string | null;
  endedAt: string | null;
  externalReference: string | null;
  statusReason: string | null;
  pendingChange: BillingPendingPlanChange | null;
  plan: BillingPlan;
}

export interface BusinessBillingOverview {
  businessId: string;
  businessName: string;
  businessPhoneNumber: string | null;
  workspaceSupportEmail: string | null;
  receiptFooter: string | null;
  billingAccount: BillingAccountProfile;
  currentSubscription: CurrentBusinessPlanSubscription;
  entitlements: BillingEntitlement;
  usage: BusinessUsageSummary;
}

export interface BillingInvoiceLineItem {
  id: string;
  description: string;
  quantity: number;
  unitAmount: number;
  unitMoney: MoneyDto;
  lineTotalAmount: number;
  lineTotalMoney: MoneyDto;
  sortOrder: number;
  metadata: Record<string, unknown> | null;
}

export interface BillingInvoiceSummary {
  id: string;
  invoiceNumber: string;
  status: BillingInvoiceStatus;
  type: BillingInvoiceType;
  summary: string;
  currency: string;
  subtotalAmount: number;
  subtotalMoney: MoneyDto;
  taxAmount: number;
  taxMoney: MoneyDto;
  totalAmount: number;
  totalMoney: MoneyDto;
  paidAmount: number;
  paidMoney: MoneyDto;
  outstandingMoney: MoneyDto;
  dueAt: string | null;
  issuedAt: string | null;
  paidAt: string | null;
  periodStart: string | null;
  periodEnd: string | null;
  createdAt: string;
}

export interface BillingInvoiceDetail extends BillingInvoiceSummary {
  subscriptionId: string | null;
  externalReference: string | null;
  metadata: Record<string, unknown> | null;
  lineItems: BillingInvoiceLineItem[];
  /** The provider that settled this invoice, from its successful payment attempt. Null while
   *  unpaid, and for invoices an admin marked paid without a checkout attempt. */
  paidViaProvider: PaymentProvider | null;
}

export interface BillingInvoicesPage {
  items: BillingInvoiceSummary[];
  nextCursor: string | null;
  hasMore: boolean;
}

export interface BillingEventActor {
  id: string;
  username: string | null;
  email: string | null;
  firstName: string | null;
  lastName: string | null;
  fullName: string | null;
}

export interface BillingEvent {
  id: string;
  type: BillingEventType;
  summary: string;
  actorUserId: string | null;
  actorRole: string | null;
  actor: BillingEventActor | null;
  invoiceId: string | null;
  subscriptionId: string | null;
  idempotencyKey: string | null;
  metadata: Record<string, unknown> | null;
  createdAt: string;
}

export interface BillingEventsPage {
  items: BillingEvent[];
  nextCursor: string | null;
  hasMore: boolean;
}

export interface BillingPlanChangePreviewPlan {
  planId: string;
  code: string;
  name: string;
  billingInterval: BillingInterval;
  amount: number | null;
  currency: string;
}

export interface BillingPlanChangePreview {
  kind: BillingPlanChangeKind;
  activationMode: BillingPlanActivationMode;
  paymentRequired: boolean;
  effectiveAt: string | null;
  amountDelta: number | null;
  chargeAmount: number | null;
  chargeCurrency: string | null;
  referenceCode: string | null;
  referenceCodeStatus: BillingReferenceCodeStatus;
  referenceCodeMessage: string | null;
  discountName: string | null;
  discountAmount: number;
  prorationCreditAmount: number;
  existingCreditBalanceAmount: number;
  totalCreditAppliedAmount: number;
  remainingCreditBalanceAmount: number;
  currentPlan: BillingPlanChangePreviewPlan;
  targetPlan: BillingPlanChangePreviewPlan;
  existingPendingChange: BillingPendingPlanChange | null;
}

export interface PreviewBillingPlanChangeInput {
  planCode: string;
  billingInterval: BillingInterval;
  referenceCode?: string | null;
}

export interface ApplyBillingPlanChangeInput extends PreviewBillingPlanChangeInput {
  idempotencyKey?: string;
}

export interface BeginBillingPlanCheckoutInput extends PreviewBillingPlanChangeInput {
  phoneNumber?: string;
  idempotencyKey?: string;
  /** Opt-in to automatic renewal payments. Never enabled implicitly by a checkout. */
  authorizeAutoCollection?: boolean;
}

export interface RetryBillingCheckoutInput {
  phoneNumber?: string | null;
  referenceCode?: string | null;
  idempotencyKey?: string;
  authorizeAutoCollection?: boolean;
}

export interface PayBillingInvoiceInput {
  phoneNumber?: string | null;
  idempotencyKey?: string;
}

export interface BillingCheckoutAttempt {
  id: string;
  status: BillingPaymentAttemptStatus;
  maskedPhoneNumber: string | null;
  receiptNumber: string | null;
  authorizationUrl: string | null;
  initiatedAt: string;
  confirmedAt: string | null;
  failureReason: string | null;
}

export interface BillingCheckoutSession {
  id: string;
  invoiceId: string;
  subscriptionId: string | null;
  status: BillingCheckoutSessionStatus;
  changeKind: BillingPlanChangeKind;
  activationMode: BillingPlanActivationMode;
  billingInterval: BillingInterval;
  amount: number;
  money: MoneyDto;
  currency: string;
  maskedPhoneNumber: string | null;
  collectionProvider: PaymentProvider;
  externalReference: string;
  collectionType: PlatformBillingCollectionType;
  collectionDisplayName: string;
  collectionShortCode: string;
  targetPlanCode: string;
  targetPlanName: string;
  initiatedAt: string;
  confirmedAt: string | null;
  completedAt: string | null;
  expiresAt: string | null;
  failureReason: string | null;
  latestAttempt: BillingCheckoutAttempt | null;
}

export interface BillingPlanActionInput {
  idempotencyKey?: string;
}

export interface BillingInvoiceMutationResult {
  invoiceId: string;
  eventId: string;
  status: BillingInvoiceStatus;
  paidAmount: number;
  paidAt: string | null;
  message: string;
}

export interface MarkBillingInvoicePaidInput {
  amount?: number;
  externalReference?: string | null;
  note: string;
  idempotencyKey?: string;
}

export interface VoidBillingInvoiceInput {
  reason: string;
  idempotencyKey?: string;
}

export interface MarkBillingInvoiceUncollectibleInput {
  reason: string;
  idempotencyKey?: string;
}

export interface BillingPlanMutationResult {
  subscriptionId: string | null;
  eventId: string;
  invoiceId: string | null;
  status: BusinessPlanSubscriptionStatus;
  autoRenew: boolean;
  cancelAtPeriodEnd: boolean;
  pendingChange: BillingPendingPlanChange | null;
  effectiveAt: string | null;
  message: string;
}

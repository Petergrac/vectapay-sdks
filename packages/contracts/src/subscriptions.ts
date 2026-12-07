import type { MoneyDto } from "./money";

export enum MerchantSubscriptionPlanStatus {
  DRAFT = "draft",
  ACTIVE = "active",
  ARCHIVED = "archived",
}

export enum RecurringInterval {
  DAILY = "daily",
  WEEKLY = "weekly",
  MONTHLY = "monthly",
  YEARLY = "yearly",
}

export enum CustomerSubscriptionStatus {
  DRAFT = "draft",
  TRIALING = "trialing",
  ACTIVE = "active",
  PAST_DUE = "past_due",
  PAUSED = "paused",
  CANCELED = "canceled",
  EXPIRED = "expired",
}

/**
 * Which rail decides how a renewal is collected.
 * - `AUTOMATIC` — a stored card mandate is on file; the charge is a silent push, no customer
 *   interaction needed.
 * - `CUSTOMER_APPROVAL` — the customer must approve each cycle (M-Pesa/Airtel STK, or a Paystack
 *   subscription that hasn't captured a reusable card yet).
 * - `STANDING_ORDER` — an M-Pesa Ratiba mandate: the customer approves a recurring debit once via
 *   a PIN prompt, and Safaricom executes every future cycle on its own schedule. The platform never
 *   pushes a charge for this mode.
 */
export enum CustomerSubscriptionChargeMode {
  AUTOMATIC = "automatic",
  CUSTOMER_APPROVAL = "customer_approval",
  STANDING_ORDER = "standing_order",
}

/**
 * Lifecycle of the M-Pesa Ratiba mandate itself — registering one is async: the customer must
 * approve it via a PIN prompt before it exists. Independent of `CustomerSubscriptionStatus`, which
 * tracks the subscription's own billing state.
 */
export enum StandingOrderStatus {
  PENDING_CONSENT = "pending_consent",
  ACTIVE = "active",
  REJECTED = "rejected",
}

export enum SubscriptionChargeAttemptStatus {
  PENDING = "pending",
  PROCESSING = "processing",
  SUCCEEDED = "succeeded",
  FAILED = "failed",
  ABANDONED = "abandoned",
  VOIDED = "voided",
}

export enum SubscriptionEventType {
  CREATED = "created",
  ACTIVATED = "activated",
  CHARGE_SCHEDULED = "charge_scheduled",
  CHARGE_RETRY_SCHEDULED = "charge_retry_scheduled",
  CHARGE_SUCCEEDED = "charge_succeeded",
  CHARGE_FAILED = "charge_failed",
  DUNNING_STARTED = "dunning_started",
  DUNNING_EXHAUSTED = "dunning_exhausted",
  PAUSED = "paused",
  RESUMED = "resumed",
  CANCELED = "canceled",
  EXPIRED = "expired",
  CHARGE_REMINDER_SENT = "charge_reminder_sent",
  PLAN_CHANGED = "plan_changed",
  BILLING_DATE_CHANGED = "billing_date_changed",
  END_SCHEDULED = "end_scheduled",
  END_CLEARED = "end_cleared",
  STANDING_ORDER_ENABLED = "standing_order_enabled",
  STANDING_ORDER_REJECTED = "standing_order_rejected",
}

export enum SubscriptionEventActorType {
  SYSTEM = "system",
  USER = "user",
  CUSTOMER = "customer",
  API = "api",
}

export enum SubscriptionRepairOperation {
  QUEUE_DUE_ATTEMPTS = "queue_due_attempts",
  RECOVER_PROCESSING_ATTEMPTS = "recover_processing_attempts",
  RECONCILE_FINALIZED_ATTEMPTS = "reconcile_finalized_attempts",
  RETRY_STALE_INITIATED_ATTEMPTS = "retry_stale_initiated_attempts",
  RECONCILE_PENDING_PAYMENTS = "reconcile_pending_payments",
  FINALIZE_PERIOD_END_CANCELLATIONS = "finalize_period_end_cancellations",
  EXPIRE_PAST_DUE_SUBSCRIPTIONS = "expire_past_due_subscriptions",
  RESCHEDULE_STUCK_SUBSCRIPTIONS = "reschedule_stuck_subscriptions",
}

export interface MerchantSubscriptionPlan {
  id: string;
  code: string;
  name: string;
  description: string | null;
  status: MerchantSubscriptionPlanStatus;
  billingInterval: RecurringInterval;
  intervalCount: number;
  amount: number;
  currency: string;
  trialPeriodDays: number | null;
  gracePeriodDays: number | null;
  retryOffsetHours: number[];
  allowPause: boolean;
  allowCustomerCancel: boolean;
  metadata: Record<string, unknown> | null;
  createdAt: string;
  updatedAt: string;
}

export interface ListCustomerSubscriptionsQuery {
  customerId?: string;
  /** Exact match on the merchant's own reference for the subscription. */
  externalReference?: string;
  cursor?: string;
  limit?: number;
  status?: CustomerSubscriptionStatus;
  search?: string;
}

export interface CustomerSubscriptionRecord {
  id: string;
  customerId: string;
  customerDisplayName: string | null;
  customerAvatarUrl: string;
  customerPhoneNumber: string | null;
  customerEmail: string | null;
  planId: string | null;
  planCode: string | null;
  planName: string | null;
  status: CustomerSubscriptionStatus;
  billingInterval: RecurringInterval;
  intervalCount: number;
  money: MoneyDto;
  startAt: string;
  nextBillingAt: string | null;
  trialEndsAt: string | null;
  graceEndsAt: string | null;
  pausedAt: string | null;
  resumeAt: string | null;
  canceledAt: string | null;
  endedAt: string | null;
  cancelAtPeriodEnd: boolean;
  cancellationReason: string | null;
  externalReference: string | null;
  chargeMode: CustomerSubscriptionChargeMode;
  standingOrderReference: string | null;
  standingOrderStatus: StandingOrderStatus | null;
  metadata: Record<string, unknown> | null;
  allowPause: boolean;
  allowCustomerCancel: boolean;
  createdAt: string;
  updatedAt: string;
}

export interface CustomerSubscriptionsPage {
  items: CustomerSubscriptionRecord[];
  nextCursor: string | null;
  hasMore: boolean;
  total: number;
}

export interface CreateCustomerSubscriptionInput {
  customerId: string;
  planId?: string | null;
  amount?: number;
  /** Subscriptions are KES-only. */
  currency?: "KES" | null;
  billingInterval?: RecurringInterval;
  intervalCount?: number;
  startAt?: string | null;
  trialPeriodDays?: number | null;
  externalReference?: string | null;
  metadata?: Record<string, unknown> | null;
  idempotencyKey?: string | null;
}

export interface CreateMerchantSubscriptionPlanInput {
  code: string;
  name: string;
  description?: string | null;
  status?: MerchantSubscriptionPlanStatus;
  billingInterval: RecurringInterval;
  intervalCount?: number;
  amount: number;
  /** Subscriptions are KES-only. */
  currency?: "KES" | null;
  trialPeriodDays?: number | null;
  gracePeriodDays?: number | null;
  retryOffsetHours?: number[];
  allowPause?: boolean;
  allowCustomerCancel?: boolean;
  metadata?: Record<string, unknown> | null;
}

export interface UpdateMerchantSubscriptionPlanInput {
  code?: string;
  name?: string;
  description?: string | null;
  status?: MerchantSubscriptionPlanStatus;
  billingInterval?: RecurringInterval;
  intervalCount?: number;
  amount?: number;
  /** Subscriptions are KES-only. */
  currency?: "KES" | null;
  trialPeriodDays?: number | null;
  gracePeriodDays?: number | null;
  retryOffsetHours?: number[];
  allowPause?: boolean;
  allowCustomerCancel?: boolean;
  metadata?: Record<string, unknown> | null;
}

export interface PauseCustomerSubscriptionInput {
  reason?: string | null;
  idempotencyKey?: string | null;
}

export interface ResumeCustomerSubscriptionInput {
  idempotencyKey?: string | null;
}

export interface CancelCustomerSubscriptionInput {
  reason?: string | null;
  cancelAtPeriodEnd?: boolean;
  idempotencyKey?: string | null;
}

export interface CustomerSubscriptionMutationResult {
  subscription: CustomerSubscriptionRecord;
  eventId: string | null;
  message: string;
  idempotent: boolean;
}

export interface SubscriptionOperationsOverview {
  totalSubscriptions: number;
  activeSubscriptions: number;
  trialingSubscriptions: number;
  pastDueSubscriptions: number;
  pausedSubscriptions: number;
  cancelAtPeriodEndSubscriptions: number;
  dueChargeAttempts: number;
  processingChargeAttempts: number;
  failedChargeAttempts: number;
  monthlyRecurringRevenue: number;
  upcomingRenewalAmount: number;
  upcomingRenewalCount: number;
  nextDueChargeAt: string | null;
}

export interface SubscriptionStatusBreakdownItem {
  status: CustomerSubscriptionStatus;
  count: number;
  monthlyRecurringRevenue: number;
}

export interface SubscriptionRevenueTrendPoint {
  periodStart: string;
  periodLabel: string;
  successfulChargeCount: number;
  successfulChargeRevenue: number;
  failedChargeCount: number;
  failedChargeRevenue: number;
  newSubscriptions: number;
  churnedSubscriptions: number;
  recoveredSubscriptions: number;
}

export interface SubscriptionFailureReason {
  failureCode: string | null;
  failureReason: string;
  count: number;
}

export interface SubscriptionAuditRecord {
  id: string;
  action: string;
  message: string | null;
  severity: string | null;
  outcome: string | null;
  actorType: string | null;
  actorUserId: string | null;
  actorDisplayName: string;
  actorAvatarUrl: string;
  occurredAt: string;
  metadata: Record<string, unknown> | null;
}

export interface SubscriptionAnalytics {
  generatedAt: string;
  activeSubscriptionCount: number;
  projectedMonthlyRevenue: number;
  projectedQuarterlyRevenue: number;
  averageRevenuePerActiveSubscription: number;
  churnedSubscriptionsLast30Days: number;
  recoveredSubscriptionsLast30Days: number;
  dunningStartedLast30Days: number;
  dunningExhaustedLast30Days: number;
  recoveryRateLast30Days: number;
  churnRateLast30Days: number;
  statusBreakdown: SubscriptionStatusBreakdownItem[];
  revenueTrend: SubscriptionRevenueTrendPoint[];
  topFailureReasons: SubscriptionFailureReason[];
  supportFeed: SubscriptionAuditRecord[];
}

export interface SubscriptionAuditPage {
  items: SubscriptionAuditRecord[];
  nextCursor: string | null;
  hasMore: boolean;
  total: number;
}

export interface ListSubscriptionChargeAttemptsQuery {
  cursor?: string;
  limit?: number;
  status?: SubscriptionChargeAttemptStatus;
  subscriptionId?: string;
  search?: string;
}

export interface SubscriptionChargeAttemptRecord {
  id: string;
  subscriptionId: string;
  customerId: string | null;
  customerDisplayName: string | null;
  customerAvatarUrl: string | null;
  customerPhoneNumber: string | null;
  planName: string | null;
  subscriptionStatus: CustomerSubscriptionStatus;
  attemptStatus: SubscriptionChargeAttemptStatus;
  paymentId: string | null;
  paymentStatus: string | null;
  receiptNumber: string | null;
  money: MoneyDto;
  scheduledFor: string;
  attemptedAt: string | null;
  completedAt: string | null;
  retryNumber: number;
  failureCode: string | null;
  failureReason: string | null;
  createdAt: string;
}

export interface SubscriptionChargeAttemptsPage {
  items: SubscriptionChargeAttemptRecord[];
  nextCursor: string | null;
  hasMore: boolean;
  total: number;
}

export interface SubscriptionActivityEvent {
  id: string;
  eventType: SubscriptionEventType;
  actorType: SubscriptionEventActorType;
  actorUserId: string | null;
  actorCustomerId: string | null;
  idempotencyKey: string | null;
  payload: Record<string, unknown> | null;
  createdAt: string;
}

export interface SubscriptionActivity {
  subscription: CustomerSubscriptionRecord;
  recentEvents: SubscriptionActivityEvent[];
  recentChargeAttempts: SubscriptionChargeAttemptRecord[];
}

export interface RetryCustomerSubscriptionChargeInput {
  reason: string;
  idempotencyKey?: string | null;
}

/** Rails a merchant's own checkout can offer for a subscription charge. */
export type InitiateSubscriptionChargeMethod = "card" | "mobile_money";

export interface InitiateSubscriptionChargeInput {
  /** `card` goes through Paystack's hosted checkout; `mobile_money` pushes an STK prompt. */
  method: InitiateSubscriptionChargeMethod;
  /** Required for `mobile_money`; ignored for `card`. */
  phone?: string | null;
  /** Required for `card` (Paystack needs it); optional for `mobile_money`. Phone is never required for card. */
  email?: string | null;
  /** Explicit routing override — must be an active account belonging to this business. */
  providerAccountId?: string | null;
  /** Where the provider returns the customer's browser after a hosted checkout. */
  returnUrl?: string | null;
  idempotencyKey?: string | null;
}

/**
 * Outcome of a merchant-initiated charge.
 *
 * `succeeded` is only ever a stored-mandate (silent card) charge. Everything else is `pending`:
 * an STK prompt is on the customer's phone, or the customer still has to finish a hosted checkout
 * at `checkoutRedirectUrl`. Settle from the `subscription.charge.*` webhooks — `charge-status` is a
 * single manual lookup, not a poll target.
 */
export interface InitiateSubscriptionChargeResult {
  chargeStatus: "succeeded" | "pending" | "failed";
  message: string;
  subscriptionId: string;
  chargeAttemptId: string | null;
  chargeAttemptStatus: SubscriptionChargeAttemptStatus | null;
  /** Deterministic period key this charge runs under — pass it to the charge-status endpoint. */
  checkoutRequestId: string | null;
  /** Signed proof for the public status page; only the browser return flow needs it. */
  statusToken: string | null;
  paymentId: string | null;
  provider: string | null;
  /** Set when the rail is a hosted checkout: send the customer's browser here to pay. */
  checkoutRedirectUrl: string | null;
  failureCode: string | null;
  failureMessage: string | null;
  idempotent: boolean;
}

export interface RetryCustomerSubscriptionChargeResult {
  message: string;
  subscriptionId: string;
  chargeAttemptId: string;
  chargeAttemptStatus: SubscriptionChargeAttemptStatus;
  scheduledFor: string;
  /** Deterministic period key this charge runs under — pass it to the charge-status endpoint. */
  checkoutRequestId: string | null;
  paymentId: string | null;
  provider: string | null;
  /** Set when the rail is a hosted checkout: send the customer's browser here to pay. */
  checkoutRedirectUrl: string | null;
  idempotent: boolean;
}

/**
 * Live state of one queued charge. A subscription charge is initiated by a worker, so the provider's
 * checkout URL does not exist when a retry is queued — poll this until it appears or the charge
 * settles.
 */
export interface SubscriptionChargeStatus {
  subscriptionId: string;
  checkoutRequestId: string;
  paymentId: string | null;
  provider: string | null;
  status: string | null;
  isFinal: boolean;
  isSuccessful: boolean;
  failureCode: string | null;
  failureMessage: string | null;
  receiptNumber: string | null;
  checkoutRedirectUrl: string | null;
  chargeAttemptId: string | null;
  chargeAttemptStatus: SubscriptionChargeAttemptStatus | null;
  money: MoneyDto | null;
  nextBillingAt: string | null;
}

export interface RunSubscriptionRepairInput {
  operation: SubscriptionRepairOperation;
  reason: string;
  limit?: number;
}

export interface SubscriptionRepairRunResult {
  operation: SubscriptionRepairOperation;
  processedCount: number;
  message: string;
  auditLogId: string | null;
  auditedAt: string;
}

// ─── Phase 1: Contract-first foundation ────────────────────────────────────────

/**
 * Allowed subscription actions keyed by the subscription's current status.
 * Both the UI (button visibility) and the backend (route guard) must use the
 * exact same contract so no rule lives in only one layer.
 */
export type SubscriptionAction =
  | "pause"
  | "resume"
  | "cancel"
  | "retry_payment"
  | "edit_plan"
  | "activate"
  | "archive"
  | "extend_trial"
  | "change_next_billing_date"
  | "change_plan"
  | "schedule_end"
  | "clear_end"
  | "enable_standing_order";

/**
 * Per-status allowed-action set.
 * Import in the UI to drive button visibility and in the backend to guard
 * mutation endpoints.
 */
export const ALLOWED_ACTIONS_BY_STATUS: Record<
  CustomerSubscriptionStatus,
  ReadonlySet<SubscriptionAction>
> = {
  [CustomerSubscriptionStatus.DRAFT]: new Set<SubscriptionAction>([
    "edit_plan",
    "activate",
    "archive",
    "enable_standing_order",
  ]),
  [CustomerSubscriptionStatus.TRIALING]: new Set<SubscriptionAction>([
    "extend_trial",
    "pause",
    "cancel",
    "change_next_billing_date",
    "change_plan",
    "schedule_end",
    "enable_standing_order",
  ]),
  [CustomerSubscriptionStatus.ACTIVE]: new Set<SubscriptionAction>([
    "pause",
    "cancel",
    "change_next_billing_date",
    "retry_payment",
    "change_plan",
    "schedule_end",
    "clear_end",
    "enable_standing_order",
  ]),
  [CustomerSubscriptionStatus.PAST_DUE]: new Set<SubscriptionAction>([
    "retry_payment",
    "cancel",
    "change_next_billing_date",
    "enable_standing_order",
  ]),
  [CustomerSubscriptionStatus.PAUSED]: new Set<SubscriptionAction>([
    "resume",
    "cancel",
    "enable_standing_order",
  ]),
  [CustomerSubscriptionStatus.CANCELED]: new Set<SubscriptionAction>([]),
  [CustomerSubscriptionStatus.EXPIRED]: new Set<SubscriptionAction>([]),
};

/**
 * User-facing status labels.
 * "past_due" is rendered as friendly copy everywhere.
 */
export const SUBSCRIPTION_STATUS_LABELS: Record<
  CustomerSubscriptionStatus,
  string
> = {
  [CustomerSubscriptionStatus.DRAFT]: "Draft",
  [CustomerSubscriptionStatus.TRIALING]: "Trialing",
  [CustomerSubscriptionStatus.ACTIVE]: "Active",
  [CustomerSubscriptionStatus.PAST_DUE]: "Needs attention",
  [CustomerSubscriptionStatus.PAUSED]: "Paused",
  [CustomerSubscriptionStatus.CANCELED]: "Canceled",
  [CustomerSubscriptionStatus.EXPIRED]: "Expired",
};

/**
 * User-facing event descriptions — plain language everywhere.
 * Replaces any ad-hoc switch/case in UI-only helpers.
 */
export const SUBSCRIPTION_EVENT_LABELS: Record<SubscriptionEventType, string> =
  {
    [SubscriptionEventType.CREATED]: "Subscription created",
    [SubscriptionEventType.ACTIVATED]: "Subscription activated",
    [SubscriptionEventType.CHARGE_SCHEDULED]: "Next charge scheduled",
    [SubscriptionEventType.CHARGE_RETRY_SCHEDULED]: "Automatic retry scheduled",
    [SubscriptionEventType.CHARGE_SUCCEEDED]: "Charge succeeded",
    [SubscriptionEventType.CHARGE_FAILED]: "Charge failed",
    [SubscriptionEventType.DUNNING_STARTED]: "Payment recovery started",
    [SubscriptionEventType.DUNNING_EXHAUSTED]: "Payment recovery exhausted",
    [SubscriptionEventType.PAUSED]: "Subscription paused",
    [SubscriptionEventType.RESUMED]: "Subscription resumed",
    [SubscriptionEventType.CANCELED]: "Subscription canceled",
    [SubscriptionEventType.EXPIRED]: "Subscription expired",
    [SubscriptionEventType.CHARGE_REMINDER_SENT]:
      "Upcoming charge reminder sent",
    [SubscriptionEventType.PLAN_CHANGED]: "Plan changed",
    [SubscriptionEventType.BILLING_DATE_CHANGED]: "Billing date changed",
    [SubscriptionEventType.END_SCHEDULED]: "End date scheduled",
    [SubscriptionEventType.END_CLEARED]: "End date cleared",
    [SubscriptionEventType.STANDING_ORDER_ENABLED]: "Standing order requested",
    [SubscriptionEventType.STANDING_ORDER_REJECTED]:
      "Standing order not approved",
  };

// ─── Phase 1: Shared cache-key registry ────────────────────────────────────────

/**
 * Single source of truth for every subscription cache key.
 *
 * The frontend should build TanStack Query keys from these constants.
 * The backend should use the same constants when reading or busting Redis
 * (or any other shared cache) so that invalidation is consistent across pods.
 */
export const SUBSCRIPTION_CACHE_KEYS = {
  ROOT: "subscriptions",

  PLANS: "subscriptions:plans",
  OVERVIEW: "subscriptions:overview",
  ANALYTICS: "subscriptions:analytics",
  ATTEMPTS: "subscriptions:attempts",
  AUDIT: "subscriptions:audit",
  ACTIVITY: "subscriptions:activity",

  /** Builds a detail key: `subscriptions:detail:${subscriptionId}` */
  detail: (subscriptionId: string): string =>
    `subscriptions:detail:${subscriptionId}`,

  /** Builds a workspace-list key: `subscriptions:list:workspace` */
  workspaceList: (): string => "subscriptions:list:workspace",
} as const;

/**
 * Every mutation must declare which cache keys become stale so both the
 * backend Redis layer and the frontend TanStack invalidation layer can
 * react off the exact same list.
 */
export const MUTATION_AFFECTED_RESOURCES: Record<
  | "pause"
  | "resume"
  | "cancel"
  | "retry_charge"
  | "create_subscription"
  | "create_plan"
  | "update_plan"
  | "repair"
  | "change_plan"
  | "change_billing_date"
  | "schedule_end"
  | "clear_end"
  | "enable_standing_order",
  ReadonlyArray<string>
> = {
  pause: [
    SUBSCRIPTION_CACHE_KEYS.ROOT,
    SUBSCRIPTION_CACHE_KEYS.OVERVIEW,
    SUBSCRIPTION_CACHE_KEYS.ANALYTICS,
    SUBSCRIPTION_CACHE_KEYS.ATTEMPTS,
  ],
  resume: [
    SUBSCRIPTION_CACHE_KEYS.ROOT,
    SUBSCRIPTION_CACHE_KEYS.OVERVIEW,
    SUBSCRIPTION_CACHE_KEYS.ANALYTICS,
    SUBSCRIPTION_CACHE_KEYS.ATTEMPTS,
  ],
  cancel: [
    SUBSCRIPTION_CACHE_KEYS.ROOT,
    SUBSCRIPTION_CACHE_KEYS.OVERVIEW,
    SUBSCRIPTION_CACHE_KEYS.ANALYTICS,
    SUBSCRIPTION_CACHE_KEYS.ATTEMPTS,
  ],
  retry_charge: [
    SUBSCRIPTION_CACHE_KEYS.ROOT,
    SUBSCRIPTION_CACHE_KEYS.OVERVIEW,
    SUBSCRIPTION_CACHE_KEYS.ANALYTICS,
    SUBSCRIPTION_CACHE_KEYS.ATTEMPTS,
  ],
  create_subscription: [
    SUBSCRIPTION_CACHE_KEYS.ROOT,
    SUBSCRIPTION_CACHE_KEYS.OVERVIEW,
    SUBSCRIPTION_CACHE_KEYS.ANALYTICS,
    SUBSCRIPTION_CACHE_KEYS.PLANS,
  ],
  create_plan: [SUBSCRIPTION_CACHE_KEYS.PLANS],
  update_plan: [SUBSCRIPTION_CACHE_KEYS.PLANS],
  repair: [
    SUBSCRIPTION_CACHE_KEYS.ROOT,
    SUBSCRIPTION_CACHE_KEYS.OVERVIEW,
    SUBSCRIPTION_CACHE_KEYS.ANALYTICS,
    SUBSCRIPTION_CACHE_KEYS.ATTEMPTS,
    SUBSCRIPTION_CACHE_KEYS.AUDIT,
  ],
  change_plan: [
    SUBSCRIPTION_CACHE_KEYS.ROOT,
    SUBSCRIPTION_CACHE_KEYS.OVERVIEW,
    SUBSCRIPTION_CACHE_KEYS.ANALYTICS,
    SUBSCRIPTION_CACHE_KEYS.PLANS,
  ],
  change_billing_date: [
    SUBSCRIPTION_CACHE_KEYS.ROOT,
    SUBSCRIPTION_CACHE_KEYS.OVERVIEW,
  ],
  schedule_end: [
    SUBSCRIPTION_CACHE_KEYS.ROOT,
    SUBSCRIPTION_CACHE_KEYS.OVERVIEW,
  ],
  clear_end: [SUBSCRIPTION_CACHE_KEYS.ROOT, SUBSCRIPTION_CACHE_KEYS.OVERVIEW],
  enable_standing_order: [
    SUBSCRIPTION_CACHE_KEYS.ROOT,
    SUBSCRIPTION_CACHE_KEYS.OVERVIEW,
  ],
};

// ─── Phase 1: Tier visibility contract ─────────────────────────────────────────

export type SubscriptionFeatureTier = "free" | "starter" | "pro";

/**
 * Which features are visible to each plan tier.
 * The UI checks this map before rendering gated components.
 * The backend checks it before serving gated data.
 */
export const SUBSCRIPTION_FEATURE_TIER_MAP: Record<
  SubscriptionFeatureTier,
  ReadonlySet<string>
> = {
  free: new Set<string>([
    "core_subscription_management",
    "basic_portal",
    "simple_retry",
  ]),
  starter: new Set<string>([
    "core_subscription_management",
    "basic_portal",
    "simple_retry",
    "customer_portal_improvements",
    "rich_search_filters",
    "basic_analytics",
    "recovery_presets",
  ]),
  pro: new Set<string>([
    "core_subscription_management",
    "basic_portal",
    "simple_retry",
    "customer_portal_improvements",
    "rich_search_filters",
    "basic_analytics",
    "recovery_presets",
    "advanced_analytics",
    "plan_change_flows",
    "billing_date_changes",
    "notes_and_tags",
    "reliability_scoring",
    "deeper_reporting",
  ]),
};

// ─── Phase 2: Subscription lifecycle capability gaps ───────────────────────────

/** Moves the subscription to another plan at the next billing boundary. */
export interface ChangeSubscriptionPlanInput {
  targetPlanId: string;
  reason?: string | null;
  idempotencyKey?: string | null;
}

/** Moves the next billing date without changing the price. */
export interface ChangeBillingDateInput {
  newDate: string; // ISO 8601
  idempotencyKey?: string | null;
}

/** Sets a future date on which billing stops. */
export interface ScheduleSubscriptionEndInput {
  endAt: string; // ISO 8601 — max 2 years from now
  idempotencyKey?: string | null;
}

/** Removes a scheduled end date. */
export interface ClearSubscriptionEndInput {
  idempotencyKey?: string | null;
}

/** Registers an M-Pesa Ratiba mandate. Only available for
 * an M-Pesa `ProviderAccount`; the customer approves it via a PIN prompt on their phone, so the
 * result is a subscription in `standingOrderStatus: "pending_consent"`, not an immediately-active
 * mandate. */
export interface EnableStandingOrderInput {
  providerAccountId: string;
  idempotencyKey?: string | null;
}

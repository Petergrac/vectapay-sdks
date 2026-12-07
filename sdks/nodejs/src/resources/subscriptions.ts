import type {
  ChangeBillingDateInput,
  ChangeSubscriptionPlanInput,
  ClearSubscriptionEndInput,
  CreateCustomerSubscriptionInput,
  CreateMerchantSubscriptionPlanInput,
  CustomerSubscriptionMutationResult,
  CustomerSubscriptionRecord,
  CustomerSubscriptionsPage,
  CustomerSubscriptionStatus,
  EnableStandingOrderInput,
  InitiateSubscriptionChargeInput,
  InitiateSubscriptionChargeResult,
  ListCustomerSubscriptionsQuery,
  ListSubscriptionChargeAttemptsQuery,
  MerchantSubscriptionPlan,
  MerchantSubscriptionPlanStatus,
  RetryCustomerSubscriptionChargeInput,
  RetryCustomerSubscriptionChargeResult,
  RunSubscriptionRepairInput,
  ScheduleSubscriptionEndInput,
  SubscriptionAnalytics,
  SubscriptionAuditPage,
  SubscriptionChargeAttemptsPage,
  SubscriptionChargeStatus,
  SubscriptionActivity,
  SubscriptionOperationsOverview,
  SubscriptionRepairRunResult,
  UpdateMerchantSubscriptionPlanInput,
} from "@vectapay/contracts";
import { buildQueryString, type HttpClient } from "../core";

export type {
  ChangeBillingDateInput,
  ChangeSubscriptionPlanInput,
  ClearSubscriptionEndInput,
  CreateCustomerSubscriptionInput,
  CreateMerchantSubscriptionPlanInput,
  CustomerSubscriptionMutationResult,
  CustomerSubscriptionRecord,
  CustomerSubscriptionsPage,
  InitiateSubscriptionChargeInput,
  InitiateSubscriptionChargeResult,
  ListCustomerSubscriptionsQuery,
  ListSubscriptionChargeAttemptsQuery,
  MerchantSubscriptionPlan,
  RetryCustomerSubscriptionChargeInput,
  RetryCustomerSubscriptionChargeResult,
  RunSubscriptionRepairInput,
  ScheduleSubscriptionEndInput,
  SubscriptionAnalytics,
  SubscriptionAuditPage,
  SubscriptionChargeAttemptsPage,
  SubscriptionChargeStatus,
  SubscriptionActivity,
  SubscriptionOperationsOverview,
  SubscriptionRepairRunResult,
  UpdateMerchantSubscriptionPlanInput,
};

export interface PauseSubscriptionInput {
  reason?: string | null;
  idempotencyKey?: string | null;
}

export interface ResumeSubscriptionInput {
  idempotencyKey?: string | null;
}

export interface CancelSubscriptionInput {
  reason?: string | null;
  cancelAtPeriodEnd?: boolean;
  idempotencyKey?: string | null;
}
/**
 * Recurring billing — plans, customer subscriptions, and per-period charges.
 * 1. `createPlan()` once per offering. 2. `create()` per customer.
 * 3. `initiateCharge()` per cycle from the merchant checkout:
 * `card` needs `email` (returns `checkoutRedirectUrl`), `mobile_money`
 * needs `phone` (STK prompt). Settle from webhooks, not `chargeStatus`.
 */
export class SubscriptionsResource {
  constructor(private readonly http: HttpClient) {}

  /** Operations overview — counts, MRR, next due charge. */
  overview(): Promise<SubscriptionOperationsOverview> {
    return this.http.requestWithRetry("GET", "/subscriptions/overview");
  }

  /** Paginated charge attempts across subscriptions. */
  listAttempts(
    params: ListSubscriptionChargeAttemptsQuery = {},
  ): Promise<SubscriptionChargeAttemptsPage> {
    return this.http.requestWithRetry(
      "GET",
      `/subscriptions/attempts${buildQueryString(params)}`,
    );
  }

  /** Revenue analytics — MRR, churn, retry recovery, failure reasons. */
  analytics(): Promise<SubscriptionAnalytics> {
    return this.http.requestWithRetry("GET", "/subscriptions/analytics");
  }

  /** Audit feed — every subscription action with actor + outcome. */
  audit(
    params: { cursor?: string; limit?: number } = {},
  ): Promise<SubscriptionAuditPage> {
    return this.http.requestWithRetry(
      "GET",
      `/subscriptions/audit${buildQueryString(params)}`,
    );
  }

  /** Lists merchant plans, optionally filtered by status. */
  listPlans(
    params: {
      status?: MerchantSubscriptionPlanStatus;
      includeAll?: boolean;
    } = {},
  ): Promise<MerchantSubscriptionPlan[]> {
    return this.http.requestWithRetry(
      "GET",
      `/subscriptions/plans${buildQueryString(params)}`,
    );
  }

  /**
   * Creates a merchant plan — one offering customers can subscribe to.
   * `amount` is in major units: `1500` means KES 1,500, not 1,500 cents.
   */
  createPlan(
    request: CreateMerchantSubscriptionPlanInput,
  ): Promise<MerchantSubscriptionPlan> {
    return this.http.requestWithRetry("POST", "/subscriptions/plans", request);
  }

  /** Updates a merchant plan (code, pricing, retry policy, flags). */
  updatePlan(
    planId: string,
    request: UpdateMerchantSubscriptionPlanInput,
  ): Promise<MerchantSubscriptionPlan> {
    return this.http.requestWithRetry(
      "PATCH",
      `/subscriptions/plans/${planId}`,
      request,
    );
  }

  /** Lists customer subscriptions with cursor pagination + filters. */
  list(
    params: ListCustomerSubscriptionsQuery = {},
  ): Promise<CustomerSubscriptionsPage> {
    return this.http.requestWithRetry(
      "GET",
      `/subscriptions${buildQueryString(params)}`,
    );
  }

  /** Subscription timeline — record plus recent events + charge attempts. */
  activity(subscriptionId: string): Promise<SubscriptionActivity> {
    return this.http.requestWithRetry(
      "GET",
      `/subscriptions/${subscriptionId}/activity`,
    );
  }

  /** Reads one customer subscription. */
  get(subscriptionId: string): Promise<CustomerSubscriptionRecord> {
    return this.http.requestWithRetry(
      "GET",
      `/subscriptions/${subscriptionId}`,
    );
  }

  /**
   * Puts a customer on a plan (or on inline amount/interval pricing).
   *
   * `customerId` must already exist — create the customer in the dashboard first; the SDK does not
   * expose a customers resource yet. A custom `amount` is in major units: `1500` means KES 1,500.
   * Pass an `externalReference` to key the subscription to your own user/workspace id.
   */
  create(
    request: CreateCustomerSubscriptionInput,
  ): Promise<CustomerSubscriptionMutationResult> {
    return this.http.requestWithRetry("POST", "/subscriptions", request);
  }

  /** Runs an operator repair pass (queue due attempts, recover stuck ones). */
  repair(
    request: RunSubscriptionRepairInput,
  ): Promise<SubscriptionRepairRunResult> {
    return this.http.requestWithRetry("POST", "/subscriptions/repair", request);
  }

  /** Pauses billing — nothing is charged while paused. */
  pause(
    subscriptionId: string,
    request: PauseSubscriptionInput = {},
  ): Promise<CustomerSubscriptionMutationResult> {
    return this.http.requestWithRetry(
      "POST",
      `/subscriptions/${subscriptionId}/pause`,
      request,
    );
  }

  /** Resumes a paused subscription. */
  resume(
    subscriptionId: string,
    request: ResumeSubscriptionInput = {},
  ): Promise<CustomerSubscriptionMutationResult> {
    return this.http.requestWithRetry(
      "POST",
      `/subscriptions/${subscriptionId}/resume`,
      request,
    );
  }

  /** Cancels now, or at period end with `cancelAtPeriodEnd: true`. */
  cancel(
    subscriptionId: string,
    request: CancelSubscriptionInput = {},
  ): Promise<CustomerSubscriptionMutationResult> {
    return this.http.requestWithRetry(
      "POST",
      `/subscriptions/${subscriptionId}/cancel`,
      request,
    );
  }
  /**
   * Moves a subscription to another plan. The change takes effect at the next billing boundary;
   * there is no mid-period proration and no credit is issued.
   */
  changePlan(
    subscriptionId: string,
    request: ChangeSubscriptionPlanInput,
  ): Promise<CustomerSubscriptionMutationResult> {
    return this.http.requestWithRetry(
      "POST",
      `/subscriptions/${subscriptionId}/change-plan`,
      request,
    );
  }

  /** Moves the next billing date (reschedules the pending charge attempt). */
  changeBillingDate(
    subscriptionId: string,
    request: ChangeBillingDateInput,
  ): Promise<CustomerSubscriptionMutationResult> {
    return this.http.requestWithRetry(
      "POST",
      `/subscriptions/${subscriptionId}/change-billing-date`,
      request,
    );
  }

  /** Registers an M-Pesa Ratiba standing order (M-Pesa accounts only). */
  enableStandingOrder(
    subscriptionId: string,
    request: EnableStandingOrderInput,
  ): Promise<CustomerSubscriptionMutationResult> {
    return this.http.requestWithRetry(
      "POST",
      `/subscriptions/${subscriptionId}/standing-order`,
      request,
    );
  }

  /** Schedules a future end date (max 2 years out). */
  scheduleEnd(
    subscriptionId: string,
    request: ScheduleSubscriptionEndInput,
  ): Promise<CustomerSubscriptionMutationResult> {
    return this.http.requestWithRetry(
      "POST",
      `/subscriptions/${subscriptionId}/schedule-end`,
      request,
    );
  }

  /** Clears a previously scheduled end date. */
  clearEnd(
    subscriptionId: string,
    request: ClearSubscriptionEndInput = {},
  ): Promise<CustomerSubscriptionMutationResult> {
    return this.http.requestWithRetry(
      "POST",
      `/subscriptions/${subscriptionId}/clear-end`,
      request,
    );
  }

  /** Queues an operator retry for the current billing period. */
  retryCharge(
    subscriptionId: string,
    request: RetryCustomerSubscriptionChargeInput,
  ): Promise<RetryCustomerSubscriptionChargeResult> {
    return this.http.requestWithRetry(
      "POST",
      `/subscriptions/${subscriptionId}/retry-charge`,
      request,
    );
  }

  /**
   * Charges one billing period — `card` or `mobile_money`. Settle from webhooks; do not poll
   * `chargeStatus`.
   *
   * A card-only subscription (customer has an email but no phone) is not auto-charged by the
   * scheduler until a reusable card has been captured. Call this for each period until then; after
   * the first reusable card charge, renewal becomes automatic.
   */
  initiateCharge(
    subscriptionId: string,
    request: InitiateSubscriptionChargeInput,
  ): Promise<InitiateSubscriptionChargeResult> {
    return this.http.requestWithRetry(
      "POST",
      `/subscriptions/${subscriptionId}/initiate-charge`,
      request,
    );
  }

  /** One-off throttled status lookup — a support tool, not a poll target. */
  chargeStatus(
    subscriptionId: string,
    checkoutRequestId: string,
  ): Promise<SubscriptionChargeStatus> {
    return this.http.requestWithRetry(
      "GET",
      `/subscriptions/${subscriptionId}/charge-status${buildQueryString({ checkoutRequestId })}`,
    );
  }

  /** Filters subscriptions by status — convenience over `list({ status })`. */
  listByStatus(
    status: CustomerSubscriptionStatus,
    params: Omit<ListCustomerSubscriptionsQuery, "status"> = {},
  ): Promise<CustomerSubscriptionsPage> {
    return this.list({ ...params, status });
  }

  /** Finds subscriptions by your own exact `externalReference`. */
  listByExternalReference(
    externalReference: string,
    params: Omit<ListCustomerSubscriptionsQuery, "externalReference"> = {},
  ): Promise<CustomerSubscriptionsPage> {
    return this.list({ ...params, externalReference });
  }
}

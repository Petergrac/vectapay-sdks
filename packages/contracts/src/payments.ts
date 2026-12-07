import { PublicPaymentStatus } from "./dashboard";
import type { ResourceAction } from "./actions";
import type { MoneyDto } from "./money";
import { PaymentProvider, ProviderEnvironment } from "./provider-account";

/**
 * How the money was collected — named for the *rail mechanism*, never for a provider. `CARD`,
 * `BANK_TRANSFER` and `HOSTED_CHECKOUT` exist because a Paystack/Airtel collection is neither an
 * M-Pesa STK push nor a C2B paybill: before they existed, every non-mobile-money method was
 * reported as `STK_PUSH`, which is why a card payment used to render as "M-Pesa payment request".
 */
export type PaymentType =
  | "STK_PUSH"
  | "C2B_PAYBILL"
  | "C2B_TILL"
  | "B2C"
  | "CARD"
  | "BANK_TRANSFER"
  | "HOSTED_CHECKOUT";

export type ReconciliationStatus =
  | "MATCHED"
  | "UNMATCHED"
  | "DISPUTED"
  | "REFUNDED"
  | "UNDERPAID"
  | "OVERPAID"
  | "CURRENCY_MISMATCH"
  | "UNVERIFIED";

export interface PaymentResponseDto {
  id: string;
  /** The payer's MSISDN, empty string for a rail that identifies the payer by email instead
   *  (Paystack). Read `payerEmail` alongside it — see `payerLabel` in the web app. */
  phoneNumber: string;
  amount: number;
  money: MoneyDto;
  refundedAmount: number;
  refundedMoney: MoneyDto;
  accountNumber: string;
  description: string | null;
  providerAccountId: string;
  /** The provider that processed this specific attempt. */
  provider: PaymentProvider;
  environment: ProviderEnvironment;
  merchantRequestId: string | null;
  checkoutRequestId: string | null;
  status: PublicPaymentStatus;
  paymentType: PaymentType;
  reconciliationStatus: ReconciliationStatus | null;
  billRefNumber: string | null;
  tillNumber: string | null;
  paybillNumber: string | null;
  matchedReference: string | null;
  matchedAt: string | null;
  matchedByUserId: string | null;
  requestMetadata: Record<string, unknown> | null;
  callbackMetadata: Record<string, unknown> | null;
  /** The provider's own confirmation code — Safaricom's M-Pesa receipt number, or Paystack's
   *  transaction reference. Renamed from `mpesaReceiptNumber`; use `receiptLabel` for the
   *  heading to show above it. */
  receiptNumber?: string | null;
  /** What the payer paid with, the provider's email when there is no phone number. Optional so
   *  hand-built test fixtures stay valid; the mapper always populates it. */
  payerEmail?: string | null;
  /** Heading for `receiptNumber` — "M-Pesa Receipt", "Paystack Reference", "Receipt". */
  receiptLabel?: string;
  /** Display name of the rail that collected this payment — "M-Pesa", "Airtel Money",
   *  "Paystack checkout", "Card", "Bank transfer". */
  paymentMethodLabel?: string;
  resultCode?: number | null;
  resultDescription?: string | null;
  completedAt?: string | null;
  webhookDelivered: boolean;
  createdAt: string;
  updatedAt: string;
}

export type B2CCommandId =
  | "SalaryPayment"
  | "BusinessPayment"
  | "PromotionPayment";

export type ScheduledPayoutBatchSource = "BULK_CSV" | "SINGLE";
export type ScheduledPayoutBatchStatus =
  | "APPROVAL_PENDING"
  | "SCHEDULED"
  | "BLOCKED"
  | "CANCELLED"
  | "RELEASED";
export type ScheduledPayoutItemStatus = "SCHEDULED" | "CANCELLED" | "RELEASED";
export type PayoutApprovalRequestStatus =
  | "PENDING"
  | "APPROVED"
  | "REJECTED"
  | "EXPIRED"
  | "CANCELLED";

export interface TemporaryB2CCredentialsInput {
  initiatorName?: string;
  initiatorPassword?: string;
  shortCode?: string;
}

export interface InitiateB2CDto {
  phoneNumber: string;
  amount: number;
  commandId: B2CCommandId;
  remarks?: string;
  occasion?: string;
  providerAccountId?: string;
  idempotencyKey?: string;
  requestMetadata?: Record<string, unknown>;
  temporaryCredentials?: TemporaryB2CCredentialsInput;
}

export interface BulkB2CRowDto {
  phoneNumber: string;
  amount: number;
  remarks?: string;
  occasion?: string;
}

export interface BulkB2CDto {
  commandId: B2CCommandId;
  providerAccountId: string;
  requestMetadata?: Record<string, unknown>;
  temporaryCredentials?: TemporaryB2CCredentialsInput;
}

export interface QueryB2CBalanceDto {
  providerAccountId?: string;
  temporaryCredentials?: TemporaryB2CCredentialsInput;
}

export interface ScheduledSingleB2CResponseDto {
  batchId: string;
  source: ScheduledPayoutBatchSource;
  status: ScheduledPayoutBatchStatus;
  phoneNumber: string;
  amount: number;
  commandId: B2CCommandId;
  remarks: string | null;
  createdAt: string;
  releaseAt: string;
  approvalRequired: boolean;
}

export type BulkB2CPreviewFieldKey =
  | "phone_number"
  | "amount"
  | "remarks"
  | "occasion"
  | "row"
  | "header";

export interface BulkB2CValidationErrorDto {
  row: number;
  phoneNumber: string;
  reason: string;
  fields: BulkB2CPreviewFieldKey[];
}

export interface BulkB2CResponseDto {
  batchId: string;
  totalRows: number;
  validRows: number;
  invalidRows: number;
  queued: number;
  errors: BulkB2CValidationErrorDto[];
  estimatedCompletionSeconds: number;
  status?: ScheduledPayoutBatchStatus;
  releaseAt?: string;
  approvalRequired?: boolean;
  scheduled?: number;
}

export interface BulkB2CPreviewRowIssueDto {
  field: BulkB2CPreviewFieldKey;
  message: string;
}

export interface BulkB2CPreviewRowDto {
  row: number;
  phoneNumber: string;
  amount: string;
  remarks: string;
  occasion: string;
  isValid: boolean;
  issues: BulkB2CPreviewRowIssueDto[];
}

export interface BulkB2CPreviewResponseDto {
  totalRows: number;
  validRows: number;
  invalidRows: number;
  totalAmount: number;
  estimatedCompletionSeconds: number;
  sampleRows: {
    phoneNumber: string;
    amount: number;
    remarks?: string;
    occasion?: string;
  }[];
  rows: BulkB2CPreviewRowDto[];
  errors: BulkB2CValidationErrorDto[];
}

export interface AccountBalanceResponseDto {
  configId: string;
  configName: string;
  shortCode: string | null;
  balances: {
    accountType: string;
    amount: number;
    currency: string;
  }[];
  queriedAt: string;
  source: "CACHE" | "LIVE";
}

export interface PayoutApprovalPreviewDto {
  approvalRequestId: string;
  batchId: string;
  businessId: string;
  businessName: string;
  source: ScheduledPayoutBatchSource;
  sourceLabel: string;
  batchStatus: ScheduledPayoutBatchStatus;
  approvalStatus: PayoutApprovalRequestStatus;
  totalRows: number;
  totalAmount: number;
  releaseAt: string;
  expiresAt: string;
  requestedAt: string;
  reviewedAt: string | null;
  approvedAt: string | null;
  requestedByName: string | null;
  providerAccountId: string;
  providerAccountName: string | null;
  shortCode: string | null;
  reasons: string[];
  statusReason: string | null;
  canApprove: boolean;
  canReject: boolean;
  requiresStepUp: boolean;
}

export interface PayoutApprovalStepUpChallengeResponseDto {
  challengeId: string | null;
  maskedDestination: string | null;
  expiresAt: string | null;
  previewCode: string | null;
}

export interface PayoutApprovalStepUpVerifyResponseDto {
  stepUpToken: string;
}

export interface PayoutApprovalActionResponseDto {
  batchId: string;
  businessId: string;
  status: ScheduledPayoutBatchStatus;
  approvalStatus: PayoutApprovalRequestStatus;
  releaseAt: string;
  latestActivityAt: string;
  statusReason: string | null;
  action: "APPROVED" | "REJECTED";
}

export interface ListPayoutBalanceHistoryQueryDto {
  providerAccountId: string;
  days?: number;
}

export interface PayoutBalanceHistoryPointDto {
  capturedAt: string;
  workingBalance: number | null;
  utilityBalance: number | null;
  totalBalance: number | null;
}

export interface PayoutBalanceHistorySummaryDto {
  capturedCount: number;
  firstCapturedAt: string | null;
  lastCapturedAt: string | null;
  latestWorkingBalance: number | null;
  latestUtilityBalance: number | null;
  latestTotalBalance: number | null;
  lowestWorkingBalance: number | null;
  highestWorkingBalance: number | null;
}

export interface PayoutBalanceHistoryDto {
  configId: string;
  configName: string;
  shortCode: string;
  windowDays: number;
  granularity: "snapshot" | "day";
  points: PayoutBalanceHistoryPointDto[];
  summary: PayoutBalanceHistorySummaryDto;
}

export interface PaymentStatusQueryResponseDto {
  paymentId: string;
  checkoutRequestId: string;
  merchantRequestId: string | null;
  status: PublicPaymentStatus;
  receiptNumber: string | null;
  resultCode: number | null;
  resultDescription: string | null;
  createdAt: string;
  updatedAt: string;
  queriedAt: string;
  source: "DATABASE" | "DARAJA";
}

export type ReportType =
  | "PAYMENT_SUMMARY"
  | "FAILED_PAYMENTS"
  | "DAILY_SETTLEMENT"
  | "CUSTOMER_ACTIVITY"
  | "RECONCILIATION_SUMMARY";

export type ReportScheduleFrequency = "daily" | "weekly" | "monthly";

export type ReportScheduleRunStatus =
  | "success"
  | "failed"
  | "skipped"
  | "pending";

export interface ReportAutomationSchedule {
  id: string;
  businessId: string;
  reportType: ReportType;
  frequency: ReportScheduleFrequency;
  recipientEmails: string[];
  timeZone: string;
  sendHour: number;
  sendMinute: number;
  dayOfWeek: number | null;
  dayOfMonth: number | null;
  previewRowLimit: number;
  enabled: boolean;
  lastRunAt: string | null;
  lastRunStatus: ReportScheduleRunStatus | null;
  lastRunMessage: string | null;
  lastReportPeriodStart: string | null;
  lastReportPeriodEnd: string | null;
  nextRunAt: string;
  createdAt: string;
  updatedAt: string;
}

export interface CreateReportAutomationScheduleInput {
  reportType: ReportType;
  frequency: ReportScheduleFrequency;
  recipientEmails: string[];
  timeZone?: string | null;
  sendHour?: number;
  sendMinute?: number;
  dayOfWeek?: number | null;
  dayOfMonth?: number | null;
  previewRowLimit?: number;
  enabled?: boolean;
}

export interface UpdateReportAutomationScheduleInput {
  reportType?: ReportType;
  frequency?: ReportScheduleFrequency;
  recipientEmails?: string[];
  timeZone?: string | null;
  sendHour?: number;
  sendMinute?: number;
  dayOfWeek?: number | null;
  dayOfMonth?: number | null;
  previewRowLimit?: number;
  enabled?: boolean;
}

export interface PaginatedPaymentsDto {
  data: PaymentResponseDto[];
  pagination: {
    total: number;
    currentPage: number;
    hasNext: boolean;
    hasPrevious: boolean;
    totalPages: number;
  };
}

export interface PayoutBatchSummaryDto {
  batchId: string;
  commandId: string | null;
  providerAccountId: string;
  createdAt: string;
  latestActivityAt: string;
  totalRows: number;
  totalAmount: number;
  initiatedCount: number;
  pendingCount: number;
  successCount: number;
  failedCount: number;
  inFlightCount: number;
  cancelledCount: number;
}

export interface PaginatedPayoutBatchesDto {
  data: PayoutBatchSummaryDto[];
  pagination: {
    total: number;
    currentPage: number;
    hasNext: boolean;
    hasPrevious: boolean;
    totalPages: number;
  };
}

export interface PayoutBatchDetailsDto {
  batch: PayoutBatchSummaryDto;
  payments: PaymentResponseDto[];
  pagination: {
    total: number;
    currentPage: number;
    hasNext: boolean;
    hasPrevious: boolean;
    totalPages: number;
  };
}

export interface ListScheduledPayoutBatchesQueryDto {
  page?: number;
  limit?: number;
  search?: string;
  providerAccountId?: string;
  status?: ScheduledPayoutBatchStatus;
}

export interface ScheduledPayoutBatchSummaryDto {
  batchId: string;
  source: ScheduledPayoutBatchSource;
  status: ScheduledPayoutBatchStatus;
  commandId: string;
  providerAccountId: string;
  createdAt: string;
  releaseAt: string;
  latestActivityAt: string;
  totalRows: number;
  totalAmount: number;
  reservedAmount: number;
  holdWindowHours: number;
  approvalRequired: boolean;
  approvedAt: string | null;
  approvalStatus: PayoutApprovalRequestStatus | null;
  projectedBalanceAfterReserve: number | null;
  projectedDailyExposure: number | null;
  statusReason: string | null;
  /** Backend-driven allowed-actions contract — see `docs/plan/09-phase-6-design-system.md` §6.2. */
  actions: ResourceAction[];
}

export interface ScheduledPayoutBatchItemDto {
  rowNumber: number;
  phoneNumber: string;
  amount: number;
  remarks: string | null;
  occasion: string | null;
  status: ScheduledPayoutItemStatus;
  executionPaymentId: string | null;
}

export interface PaginatedScheduledPayoutBatchesDto {
  data: ScheduledPayoutBatchSummaryDto[];
  pagination: {
    total: number;
    currentPage: number;
    hasNext: boolean;
    hasPrevious: boolean;
    totalPages: number;
  };
}

export interface ScheduledPayoutBatchDetailsDto {
  batch: ScheduledPayoutBatchSummaryDto;
  items: ScheduledPayoutBatchItemDto[];
  pagination: {
    total: number;
    currentPage: number;
    hasNext: boolean;
    hasPrevious: boolean;
    totalPages: number;
  };
}

export interface ExecuteScheduledPayoutNowDto {
  confirmationText: string;
}

export interface ScheduledPayoutBatchActionResponseDto {
  batchId: string;
  status: ScheduledPayoutBatchStatus;
  releaseAt: string | null;
  approvalRequired: boolean;
  approvalRequested: boolean;
  action:
    | "CANCELLED"
    | "APPROVAL_RESENT"
    | "RESTORED"
    | "REFRESHED"
    | "EXECUTED_NOW";
}

export interface WebhookLogDto {
  id: string;
  status: "pending" | "delivered" | "failed";
  attempts: number;
  responseCode: number | null;
  responseBody: string | null;
  errorMessage: string | null;
  payload: Record<string, unknown>;
  createdAt: string;
}

export interface WebhookSummaryDto {
  totalAttempts: number;
  firstAttemptAt: string;
  lastAttemptAt: string;
  lastStatus: "pending" | "delivered" | "failed";
}

export interface PaymentCustomerInfoDto {
  phoneNumber: string;
  name: string | null;
  email: string | null;
  externalId: string | null;
}

export interface PaymentCustomerMetricsDto {
  totalPayments: number;
  successfulPayments: number;
  failedPayments: number;
  totalSpent: number;
  firstSeenAt: string | null;
  lastSeenAt: string | null;
}

export interface RelatedPaymentDto {
  id: string;
  amount: number;
  status: "PENDING" | "SUCCESS" | "FAILED" | "CANCELLED" | "INITIATED";
  paymentType: PaymentType;
  accountNumber: string;
  receiptNumber: string | null;
  reconciliationStatus: ReconciliationStatus | null;
  createdAt: string;
}

export interface PaymentRelationItemDto {
  relationId: string;
  relationType: "REFUND" | "DISPUTE" | "RETRY";
  direction: "OUTGOING" | "INCOMING";
  amount: number | null;
  createdAt: string;
  payment: RelatedPaymentDto;
}

export interface PaymentRelationsSummaryDto {
  total: number;
  refundCount: number;
  disputeCount: number;
  retryCount: number;
  totalRefundedAmount: number;
}

export type ExpectedPaymentStatus = "OPEN" | "SETTLED" | "CANCELLED";

/** One `Payment` that has contributed toward an `ExpectedPayment`. */
export interface ExpectedPaymentContributionDto {
  paymentId: string;
  amount: MoneyDto;
  receiptNumber: string | null;
  paidAt: string;
}

/** Present on a payment's details only when it was automatically matched, at ingest time,
 *  against an `ExpectedPayment` the merchant pre-created. `paidAmount` sums every contributing
 *  payment, including this one. */
export interface PaymentExpectedPaymentDto {
  id: string;
  reference: string;
  description: string | null;
  status: ExpectedPaymentStatus;
  expectedAmount: MoneyDto;
  paidAmount: MoneyDto;
  remainingAmount: MoneyDto;
  contributions: ExpectedPaymentContributionDto[];
}

export interface CreateExpectedPaymentRequest {
  providerAccountId: string;
  reference: string;
  /** Major units — KES 5,000 is `5000`, matching `CreatePaymentLinkRequest.amount`. */
  amount: number;
  description?: string;
  customerName?: string;
  customerPhone?: string;
}

export interface UpdateExpectedPaymentRequest {
  /** Major units — KES 5,000 is `5000`, matching `CreateExpectedPaymentRequest.amount`.
   *  Rejected once any payment has been linked to the order. */
  amount: number;
}

export interface ExpectedPaymentSummaryDto {
  id: string;
  providerAccountId: string;
  reference: string;
  description: string | null;
  customerName: string | null;
  customerPhone: string | null;
  status: ExpectedPaymentStatus;
  expectedAmount: MoneyDto;
  paidAmount: MoneyDto;
  remainingAmount: MoneyDto;
  contributionsCount: number;
  createdAt: string;
  settledAt: string | null;
  cancelledAt: string | null;
}

export interface ExpectedPaymentDetailDto extends ExpectedPaymentSummaryDto {
  contributions: ExpectedPaymentContributionDto[];
}

export interface PaginatedExpectedPaymentsDto {
  data: ExpectedPaymentSummaryDto[];
  pagination: {
    total: number;
    currentPage: number;
    hasPrevious: boolean;
    hasNext: boolean;
    totalPages: number;
  };
}

export interface PaymentDetailsResponse {
  id: string;
  amount: number;
  money: MoneyDto;
  refundedAmount: number;
  refundedMoney: MoneyDto;
  /** The payer's MSISDN — empty when the rail identifies the payer by email instead. */
  phoneNumber: string;
  status: "PENDING" | "SUCCESS" | "FAILED" | "CANCELLED" | "INITIATED";
  paymentType: PaymentType;
  createdAt: string;
  accountNumber: string;
  description: string | null;
  providerAccountId: string;
  provider: PaymentProvider;
  environment: ProviderEnvironment;
  /** See `PaymentResponseDto.receiptNumber`. */
  receiptNumber: string | null;
  /** The payer's email — the only payer identity a hosted-checkout rail gives us. */
  payerEmail?: string | null;
  /** See `PaymentResponseDto.receiptLabel`. */
  receiptLabel?: string;
  /** See `PaymentResponseDto.paymentMethodLabel`. */
  paymentMethodLabel?: string;
  resultCode: number | null;
  resultDescription: string | null;
  completedAt: string | null;
  merchantRequestId: string | null;
  checkoutRequestId: string | null;
  idempotencyKey: string | null;
  billRefNumber: string | null;
  tillNumber: string | null;
  paybillNumber: string | null;
  reconciliationStatus: ReconciliationStatus | null;
  matchedReference: string | null;
  matchedAt: string | null;
  matchedByUserId: string | null;
  expectedPayment: PaymentExpectedPaymentDto | null;
  requestMetadata: Record<string, unknown> | null;
  callbackMetadata: Record<string, unknown> | null;
  webhookUrl?: string;
  webhookDelivered: boolean;
  updatedAt: Date;
  receivedAt: string | null;
  webhookLogs?: WebhookLogDto[];
  webhookSummary?: WebhookSummaryDto;
  customer?: PaymentCustomerInfoDto;
  customerMetrics?: PaymentCustomerMetricsDto;
  relatedPayments?: PaymentRelationItemDto[];
  relatedPaymentsSummary?: PaymentRelationsSummaryDto;
  /** Other recent payments from the same hashed M-Pesa payer (C2B fingerprint). */
  samePayerPayments?: RelatedPaymentDto[];
  customerHistory: CustomerHistoryItemDto[];
  /** Backend-driven allowed-actions contract — see `docs/plan/09-phase-6-design-system.md` §6.2. */
  actions: ResourceAction[];
}

export interface ReconciliationSummaryDto {
  totalC2BCount: number;
  totalC2BAmount: number;
  matchedCount: number;
  matchedAmount: number;
  unmatchedCount: number;
  unmatchedAmount: number;
  disputedCount: number;
  disputedAmount: number;
  refundedCount: number;
  refundedAmount: number;
  awaitingBalanceCount: number;
}

export interface MerchantReconciliationSummaryDto {
  paymentsInCount: number;
  paymentsInAmount: number;
  matchedCount: number;
  matchedAmount: number;
  unmatchedCount: number;
  unmatchedAmount: number;
  disputedCount: number;
  disputedAmount: number;
  refundedCount: number;
  refundedAmount: number;
  needsReviewCount: number;
  needsReviewAmount: number;
  awaitingBalanceCount: number;
}
export interface CustomerHistoryItemDto {
  id: string;
  amount: number;
  status: PublicPaymentStatus;
  paymentType: PaymentType;
  receiptNumber: string | null;
  accountReference: string;
  createdAt: Date;
}
export interface PaymentSummaryDto {
  todayTotal: number;
  todayCount: number;
  successRate: number;
  pendingCount: number;
  pendingAmount: number;
}

export type OutboxStatus = "PENDING" | "PUBLISHING" | "PUBLISHED" | "FAILED";

export interface ListEventLogQueryDto {
  page?: number;
  pageSize?: number;
  eventType?: string;
}

export interface EventLogItemDto {
  id: string;
  aggregateType: string;
  aggregateId: string;
  eventType: string;
  status: OutboxStatus;
  payload: Record<string, unknown>;
  attempts: number;
  lastError: string | null;
  createdAt: string;
  publishedAt: string | null;
}

export interface PaginatedEventLogDto {
  items: EventLogItemDto[];
  total: number;
  page: number;
  pageSize: number;
}

export interface PayoutSummaryDto {
  totalSentCount: number;
  totalSentAmount: number;
  windowSentCount: number;
  windowSentAmount: number;
  todaySentCount: number;
  todaySentAmount: number;
  monthSentCount: number;
  monthSentAmount: number;
  inFlightCount: number;
  inFlightAmount: number;
  failedCount: number;
  failedAmount: number;
  bulkQueuedCount: number;
  bulkQueuedAmount: number;
  heldScheduledCount: number;
  heldReservedAmount: number;
  todayCommittedAmount: number;
  todayReservedAmount: number;
  dailyLimit: number;
  remainingDailyCapacity: number;
  workingBalance: number | null;
  projectedAvailableBalance: number | null;
  lowBalanceThreshold: number;
  isLowBalance: boolean;
  successRate: number;
}

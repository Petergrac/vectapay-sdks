import type {
  CustomerSubscriptionMutationResult,
  CustomerSubscriptionRecord,
} from "./subscriptions";
import type { MoneyDto } from "./money";

export type CustomerPortalDeliveryChannel = "email";

export interface CustomerPortalBranding {
  businessId: string;
  businessName: string;
  logoUrl: string | null;
  supportEmail: string | null;
  supportPhone: string | null;
  receiptFooter: string | null;
  portalSlug: string;
}

export interface RequestCustomerPortalAccessInput {
  email: string;
}

export interface RequestCustomerPortalAccessResult {
  challengeId: string;
  deliveryChannel: CustomerPortalDeliveryChannel;
  maskedDestination: string;
  expiresAt: string;
  resendAvailableAt: string;
  message: string;
  previewCode?: string | null;
}

export interface VerifyCustomerPortalAccessInput {
  challengeId: string;
  code: string;
}

export interface VerifyCustomerPortalAccessResult {
  authenticated: boolean;
  customerId: string;
  customerDisplayName: string | null;
  sessionExpiresAt: string;
}

export interface CustomerPortalProfile {
  id: string;
  displayName: string | null;
  firstName: string | null;
  lastName: string | null;
  phoneNumber: string | null;
  email: string | null;
  preferredContactMethod: string;
}

export interface CustomerPortalChargeAttemptSummary {
  id: string;
  attemptStatus: string;
  amount: number;
  currency: string;
  scheduledFor: string;
  attemptedAt: string | null;
  completedAt: string | null;
  retryNumber: number;
  failureCode: string | null;
  failureReason: string | null;
  receiptNumber: string | null;
}

export interface CustomerPortalSubscriptionActions {
  canPause: boolean;
  canResume: boolean;
  canCancel: boolean;
  canRetryPayment: boolean;
}

export interface CustomerPortalSubscriptionRecord extends CustomerSubscriptionRecord {
  latestChargeAttempt: CustomerPortalChargeAttemptSummary | null;
  actions: CustomerPortalSubscriptionActions;
}

export interface CustomerPortalPaymentRecord {
  id: string;
  amount: number;
  money: MoneyDto;
  currency: string;
  status: string;
  paymentType: string;
  receiptNumber: string | null;
  referenceLabel: string;
  referenceValue: string;
  paidAt: string | null;
  createdAt: string;
  receiptAvailable: boolean;
}

export interface CustomerPortalOverview {
  business: CustomerPortalBranding;
  customer: CustomerPortalProfile;
  subscriptions: CustomerPortalSubscriptionRecord[];
  recentPayments: CustomerPortalPaymentRecord[];
}

export interface CustomerPortalRetryChargeResult {
  message: string;
  subscriptionId: string;
  chargeAttemptId: string;
  chargeAttemptStatus: string;
  scheduledFor: string;
  /** Deterministic period key this charge runs under — pass it to the charge-status endpoint. */
  checkoutRequestId: string | null;
  paymentId: string | null;
  provider: string | null;
  /** Set when the rail is a hosted checkout: send the customer here to complete payment. */
  checkoutRedirectUrl: string | null;
}

/** Live state of a queued card retry — poll until `checkoutRedirectUrl` appears or it settles. */
export interface CustomerPortalChargeStatus {
  subscriptionId: string;
  checkoutRequestId: string;
  paymentId: string | null;
  provider: string | null;
  status: string | null;
  isFinal: boolean;
  isSuccessful: boolean;
  failureMessage: string | null;
  receiptNumber: string | null;
  checkoutRedirectUrl: string | null;
  amount: number | null;
  currency: string | null;
  nextBillingAt: string | null;
}

export interface CustomerPortalPaymentPage {
  items: CustomerPortalPaymentRecord[];
  total: number;
  page: number;
  limit: number;
}

export interface CustomerPortalLogoutResult {
  message: string;
}

export type CustomerPortalSubscriptionMutationResult =
  CustomerSubscriptionMutationResult;

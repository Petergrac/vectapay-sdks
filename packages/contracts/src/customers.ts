export type CustomerStatus = "active" | "inactive" | "blocked" | "archived";

export type PreferredContactMethod = "sms" | "email" | "whatsapp" | "none";

export interface ListCustomersQuery {
  cursor?: string;
  limit?: number;
  search?: string;
  status?: CustomerStatus;
}

export interface CreateCustomerInput {
  externalReference?: string | null;
  firstName?: string | null;
  lastName?: string | null;
  displayName?: string | null;
  phoneNumber?: string | null;
  email: string;
  notes?: string | null;
  status?: CustomerStatus;
  preferredContactMethod?: PreferredContactMethod;
  tags?: string[];
  metadata?: Record<string, unknown> | null;
}

export interface UpdateCustomerInput {
  firstName?: string | null;
  lastName?: string | null;
  displayName?: string | null;
  phoneNumber?: string | null;
  email?: string | null;
  tags?: string[];
  notes?: string | null;
  status?: CustomerStatus;
}

export interface CustomerSummary {
  id: string;
  externalReference: string | null;
  firstName: string | null;
  lastName: string | null;
  displayName: string;
  avatarUrl: string;
  customerCode: string | null;
  phoneNumber: string | null;
  email: string | null;
  lastContactedAt: string | null;
  status: CustomerStatus;
  preferredContactMethod: PreferredContactMethod;
  tags: string[];
  successfulPaymentCount: number;
  pendingPaymentCount: number;
  totalSubscriptionCount: number;
  activeSubscriptionCount: number;
  successfulIncomingVolume: number;
  lastPaymentAt: string | null;
  createdAt: string;
  updatedAt: string;
}

export interface CustomerMetrics {
  totalPayments: number;
  successfulPayments: number;
  failedPayments: number;
  pendingPayments: number;
  successfulIncomingVolume: number;
  successfulPayoutVolume: number;
  lastPaymentAt: string | null;
}

export interface CustomerRecentPayment {
  id: string;
  status: string;
  paymentType: string;
  amount: number;
  currency: "KES";
  receiptNumber: string | null;
  accountReference: string | null;
  billRefNumber: string | null;
  createdAt: string;
}

export interface CustomerRecentSubscription {
  id: string;
  planId: string | null;
  planCode: string | null;
  planName: string | null;
  status: string;
  billingInterval: string;
  intervalCount: number;
  amount: number;
  currency: string;
  nextBillingAt: string | null;
  startAt: string;
  trialEndsAt: string | null;
  pausedAt: string | null;
  canceledAt: string | null;
  endedAt: string | null;
}

export interface CustomerSubscriptionSummary {
  totalSubscriptions: number;
  activeSubscriptions: number;
  pastDueSubscriptions: number;
  pausedSubscriptions: number;
  nextBillingAt: string | null;
}

export interface CustomerDetail extends CustomerSummary {
  metadata: Record<string, unknown> | null;
  notes: string | null;
  metrics: CustomerMetrics;
  subscriptionSummary: CustomerSubscriptionSummary;
  recentPayments: CustomerRecentPayment[];
  recentSubscriptions: CustomerRecentSubscription[];
}

export interface CustomersPage {
  items: CustomerSummary[];
  total: number;
  nextCursor: string | null;
  hasMore: boolean;
}

export interface CustomerPaymentsPage {
  items: CustomerRecentPayment[];
  nextCursor: string | null;
  hasMore: boolean;
}

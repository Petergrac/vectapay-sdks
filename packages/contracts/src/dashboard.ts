export interface AnalyticsSummaryDto {
  totalPayments: number;
  totalRevenue: number;
  refundedAmount: number;
  netRevenue: number;
  successRate: number;
  avgPaymentValue: number;
  activeCustomers: number;
  successfulPayments: number;
  failedPayments: number;
  pendingPayments: number;
  pendingAmount: number;
  previousPeriod: {
    totalPayments: number;
    totalRevenue: number;
    refundedAmount: number;
    netRevenue: number;
    successRate: number;
    avgPaymentValue: number;
    activeCustomers: number;
    successfulPayments: number;
    failedPayments: number;
    pendingPayments: number;
    pendingAmount: number;
  };
  periodComparison: {
    totalPaymentsChange: number;
    totalRevenueChange: number;
    refundedAmountChange: number;
    netRevenueChange: number;
    successRateChange: number;
    avgPaymentValueChange: number;
    activeCustomersChange: number;
    successfulPaymentsChange: number;
    failedPaymentsChange: number;
    pendingPaymentsChange: number;
    pendingAmountChange: number;
  };
}

export interface StatusDistributionDto {
  status: PublicPaymentStatus;
  count: number;
  percentage: number;
  totalAmount: number;
}

export interface RevenueByWeekdayDto {
  day: string;
  dayOrder: number;
  paymentCount: number;
  totalRevenue: number;
  successCount: number;
}

export interface RevenueByHourDto {
  hour: number;
  label: string;
  paymentCount: number;
  totalRevenue: number;
  successCount: number;
}

export interface RevenueByWeekdayHourDto {
  dayOrder: number;
  day: string;
  hour: number;
  label: string;
  paymentCount: number;
  totalRevenue: number;
  successCount: number;
}

export interface CustomerMetricsDto {
  phoneNumber: string;
  name: string | null;
  paymentCount: number;
  totalSpent: number;
  lastPaymentDate: string;
  successRate: number;
}

export enum PublicPaymentStatus {
  INITIATED = "INITIATED",
  SUCCESS = "SUCCESS",
  PENDING = "PENDING",
  FAILED = "FAILED",
  CANCELLED = "CANCELLED",
}

export interface VolumeOverTimeDto {
  period: string;
  paymentCount: number;
  totalAmount: number;
  successCount: number;
  failedCount: number;
  pendingCount: number;
}

export interface RecentPaymentTableItem {
  id: string;
  phoneNumber: string;
  amount: number;
  status: string;
  accountNumber: string;
  createdAt: string;
}

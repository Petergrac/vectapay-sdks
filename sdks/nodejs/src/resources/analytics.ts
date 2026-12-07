import type {
  AnalyticsSummaryDto,
  CustomerMetricsDto,
  RevenueByHourDto,
  RevenueByWeekdayDto,
  RevenueByWeekdayHourDto,
  StatusDistributionDto,
  VolumeOverTimeDto,
} from "@vectapay/contracts";
import { buildQueryString, type HttpClient } from "../core";

export interface AnalyticsQueryParams {
  providerAccountId?: string;
  startDate?: string;
  endDate?: string;
}

export class AnalyticsResource {
  constructor(private readonly http: HttpClient) {}

  summary(params: AnalyticsQueryParams = {}): Promise<AnalyticsSummaryDto> {
    return this.http.requestWithRetry(
      "GET",
      `/payments/analytics/summary${buildQueryString(params)}`,
    );
  }

  volumeOverTime(
    params: AnalyticsQueryParams & { groupBy?: "day" | "week" | "month" } = {},
  ): Promise<VolumeOverTimeDto[]> {
    return this.http.requestWithRetry(
      "GET",
      `/payments/analytics/volume-over-time${buildQueryString(params)}`,
    );
  }

  statusDistribution(
    params: AnalyticsQueryParams = {},
  ): Promise<StatusDistributionDto[]> {
    return this.http.requestWithRetry(
      "GET",
      `/payments/analytics/status-distribution${buildQueryString(params)}`,
    );
  }

  revenueByWeekday(
    params: AnalyticsQueryParams = {},
  ): Promise<RevenueByWeekdayDto[]> {
    return this.http.requestWithRetry(
      "GET",
      `/payments/analytics/revenue-by-weekday${buildQueryString(params)}`,
    );
  }

  revenueByHour(
    params: AnalyticsQueryParams & { weekday?: number } = {},
  ): Promise<RevenueByHourDto[]> {
    return this.http.requestWithRetry(
      "GET",
      `/payments/analytics/revenue-by-hour${buildQueryString(params)}`,
    );
  }

  revenueByWeekdayHour(
    params: AnalyticsQueryParams = {},
  ): Promise<RevenueByWeekdayHourDto[]> {
    return this.http.requestWithRetry(
      "GET",
      `/payments/analytics/revenue-by-weekday-hour${buildQueryString(params)}`,
    );
  }

  topCustomers(
    params: AnalyticsQueryParams = {},
  ): Promise<CustomerMetricsDto[]> {
    return this.http.requestWithRetry(
      "GET",
      `/payments/analytics/top-customers${buildQueryString(params)}`,
    );
  }
}

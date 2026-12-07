package ke.co.vectapay.sdk.resources;

import ke.co.vectapay.sdk.json.JsonArray;
import ke.co.vectapay.sdk.json.JsonModel;
import ke.co.vectapay.sdk.json.JsonObject;
import ke.co.vectapay.sdk.json.JsonValue;
import ke.co.vectapay.sdk.model.PublicPaymentStatus;
import ke.co.vectapay.sdk.transport.HttpTransport;
import ke.co.vectapay.sdk.transport.QueryStrings;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Revenue, volume, and status-distribution reporting. */
public final class AnalyticsResource {
    private final HttpTransport http;

    public AnalyticsResource(HttpTransport http) {
        this.http = http;
    }

    public AnalyticsSummaryDto summary(AnalyticsQueryParams params) {
        JsonValue result = http.requestWithRetry(
            "GET", "/payments/analytics/summary" + query(params), null);
        return new AnalyticsSummaryDto((JsonObject) result);
    }

    public AnalyticsSummaryDto summary() {
        return summary(null);
    }

    public List<VolumeOverTimeDto> volumeOverTime(VolumeOverTimeParams params) {
        JsonValue result = http.requestWithRetry(
            "GET", "/payments/analytics/volume-over-time" + queryWithGroupBy(params), null);
        return ((JsonArray) result).mapObjects(VolumeOverTimeDto::new);
    }

    public List<VolumeOverTimeDto> volumeOverTime() {
        return volumeOverTime(null);
    }

    public List<StatusDistributionDto> statusDistribution(AnalyticsQueryParams params) {
        JsonValue result = http.requestWithRetry(
            "GET", "/payments/analytics/status-distribution" + query(params), null);
        return ((JsonArray) result).mapObjects(StatusDistributionDto::new);
    }

    public List<StatusDistributionDto> statusDistribution() {
        return statusDistribution(null);
    }

    public List<RevenueByWeekdayDto> revenueByWeekday(AnalyticsQueryParams params) {
        JsonValue result = http.requestWithRetry(
            "GET", "/payments/analytics/revenue-by-weekday" + query(params), null);
        return ((JsonArray) result).mapObjects(RevenueByWeekdayDto::new);
    }

    public List<RevenueByWeekdayDto> revenueByWeekday() {
        return revenueByWeekday(null);
    }

    public List<RevenueByHourDto> revenueByHour(RevenueByHourParams params) {
        JsonValue result = http.requestWithRetry(
            "GET", "/payments/analytics/revenue-by-hour" + queryWithWeekday(params), null);
        return ((JsonArray) result).mapObjects(RevenueByHourDto::new);
    }

    public List<RevenueByHourDto> revenueByHour() {
        return revenueByHour(null);
    }

    public List<RevenueByWeekdayHourDto> revenueByWeekdayHour(AnalyticsQueryParams params) {
        JsonValue result = http.requestWithRetry(
            "GET", "/payments/analytics/revenue-by-weekday-hour" + query(params), null);
        return ((JsonArray) result).mapObjects(RevenueByWeekdayHourDto::new);
    }

    public List<RevenueByWeekdayHourDto> revenueByWeekdayHour() {
        return revenueByWeekdayHour(null);
    }

    public List<CustomerMetricsDto> topCustomers(AnalyticsQueryParams params) {
        JsonValue result = http.requestWithRetry(
            "GET", "/payments/analytics/top-customers" + query(params), null);
        return ((JsonArray) result).mapObjects(CustomerMetricsDto::new);
    }

    public List<CustomerMetricsDto> topCustomers() {
        return topCustomers(null);
    }

    private static String query(AnalyticsQueryParams params) {
        return QueryStrings.build(params == null ? Map.of() : params.toQueryMap());
    }

    private static String queryWithGroupBy(VolumeOverTimeParams params) {
        return QueryStrings.build(params == null ? Map.of() : params.toQueryMap());
    }

    private static String queryWithWeekday(RevenueByHourParams params) {
        return QueryStrings.build(params == null ? Map.of() : params.toQueryMap());
    }

    // ---------------------------------------------------------------------------------------
    // Request types
    // ---------------------------------------------------------------------------------------

    public static class AnalyticsQueryParams {
        protected String providerAccountId;
        protected String startDate;
        protected String endDate;

        public AnalyticsQueryParams providerAccountId(String providerAccountId) {
            this.providerAccountId = providerAccountId;
            return this;
        }

        public AnalyticsQueryParams startDate(String startDate) {
            this.startDate = startDate;
            return this;
        }

        public AnalyticsQueryParams endDate(String endDate) {
            this.endDate = endDate;
            return this;
        }

        Map<String, Object> toQueryMap() {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("providerAccountId", providerAccountId);
            map.put("startDate", startDate);
            map.put("endDate", endDate);
            return map;
        }
    }

    public static final class VolumeOverTimeParams extends AnalyticsQueryParams {
        private String groupBy;

        /** {@code "day"}, {@code "week"}, or {@code "month"}. */
        public VolumeOverTimeParams groupBy(String groupBy) {
            this.groupBy = groupBy;
            return this;
        }

        @Override
        Map<String, Object> toQueryMap() {
            Map<String, Object> map = super.toQueryMap();
            map.put("groupBy", groupBy);
            return map;
        }
    }

    public static final class RevenueByHourParams extends AnalyticsQueryParams {
        private Integer weekday;

        public RevenueByHourParams weekday(Integer weekday) {
            this.weekday = weekday;
            return this;
        }

        @Override
        Map<String, Object> toQueryMap() {
            Map<String, Object> map = super.toQueryMap();
            map.put("weekday", weekday);
            return map;
        }
    }

    // ---------------------------------------------------------------------------------------
    // Response types
    // ---------------------------------------------------------------------------------------

    public static final class AnalyticsSummaryDto extends JsonModel {
        public AnalyticsSummaryDto(JsonObject json) {
            super(json);
        }

        public double totalPayments() {
            return getDoubleValue("totalPayments");
        }

        public double totalRevenue() {
            return getDoubleValue("totalRevenue");
        }

        public double refundedAmount() {
            return getDoubleValue("refundedAmount");
        }

        public double netRevenue() {
            return getDoubleValue("netRevenue");
        }

        public double successRate() {
            return getDoubleValue("successRate");
        }

        public double avgPaymentValue() {
            return getDoubleValue("avgPaymentValue");
        }

        public double activeCustomers() {
            return getDoubleValue("activeCustomers");
        }

        public double successfulPayments() {
            return getDoubleValue("successfulPayments");
        }

        public double failedPayments() {
            return getDoubleValue("failedPayments");
        }

        public double pendingPayments() {
            return getDoubleValue("pendingPayments");
        }

        public double pendingAmount() {
            return getDoubleValue("pendingAmount");
        }

        /** Same eleven totals as the top level, for the immediately preceding period. */
        public PeriodMetrics previousPeriod() {
            JsonObject obj = getObject("previousPeriod");
            return obj == null ? null : new PeriodMetrics(obj);
        }

        /** One {@code *Change} field per top-level metric, e.g. {@code totalRevenueChange}. */
        public PeriodComparison periodComparison() {
            JsonObject obj = getObject("periodComparison");
            return obj == null ? null : new PeriodComparison(obj);
        }
    }

    public static final class PeriodMetrics extends JsonModel {
        public PeriodMetrics(JsonObject json) {
            super(json);
        }

        public double totalPayments() {
            return getDoubleValue("totalPayments");
        }

        public double totalRevenue() {
            return getDoubleValue("totalRevenue");
        }

        public double refundedAmount() {
            return getDoubleValue("refundedAmount");
        }

        public double netRevenue() {
            return getDoubleValue("netRevenue");
        }

        public double successRate() {
            return getDoubleValue("successRate");
        }

        public double avgPaymentValue() {
            return getDoubleValue("avgPaymentValue");
        }

        public double activeCustomers() {
            return getDoubleValue("activeCustomers");
        }

        public double successfulPayments() {
            return getDoubleValue("successfulPayments");
        }

        public double failedPayments() {
            return getDoubleValue("failedPayments");
        }

        public double pendingPayments() {
            return getDoubleValue("pendingPayments");
        }

        public double pendingAmount() {
            return getDoubleValue("pendingAmount");
        }
    }

    public static final class PeriodComparison extends JsonModel {
        public PeriodComparison(JsonObject json) {
            super(json);
        }

        public double totalPaymentsChange() {
            return getDoubleValue("totalPaymentsChange");
        }

        public double totalRevenueChange() {
            return getDoubleValue("totalRevenueChange");
        }

        public double refundedAmountChange() {
            return getDoubleValue("refundedAmountChange");
        }

        public double netRevenueChange() {
            return getDoubleValue("netRevenueChange");
        }

        public double successRateChange() {
            return getDoubleValue("successRateChange");
        }

        public double avgPaymentValueChange() {
            return getDoubleValue("avgPaymentValueChange");
        }

        public double activeCustomersChange() {
            return getDoubleValue("activeCustomersChange");
        }

        public double successfulPaymentsChange() {
            return getDoubleValue("successfulPaymentsChange");
        }

        public double failedPaymentsChange() {
            return getDoubleValue("failedPaymentsChange");
        }

        public double pendingPaymentsChange() {
            return getDoubleValue("pendingPaymentsChange");
        }

        public double pendingAmountChange() {
            return getDoubleValue("pendingAmountChange");
        }
    }

    public static final class VolumeOverTimeDto extends JsonModel {
        public VolumeOverTimeDto(JsonObject json) {
            super(json);
        }

        public String period() {
            return getString("period");
        }

        public int paymentCount() {
            return getIntValue("paymentCount");
        }

        public double totalAmount() {
            return getDoubleValue("totalAmount");
        }

        public int successCount() {
            return getIntValue("successCount");
        }

        public int failedCount() {
            return getIntValue("failedCount");
        }

        public int pendingCount() {
            return getIntValue("pendingCount");
        }
    }

    public static final class StatusDistributionDto extends JsonModel {
        public StatusDistributionDto(JsonObject json) {
            super(json);
        }

        public PublicPaymentStatus status() {
            return getEnum("status", PublicPaymentStatus::fromWire);
        }

        public int count() {
            return getIntValue("count");
        }

        public double percentage() {
            return getDoubleValue("percentage");
        }

        public double totalAmount() {
            return getDoubleValue("totalAmount");
        }
    }

    public static final class RevenueByWeekdayDto extends JsonModel {
        public RevenueByWeekdayDto(JsonObject json) {
            super(json);
        }

        public String day() {
            return getString("day");
        }

        public int dayOrder() {
            return getIntValue("dayOrder");
        }

        public int paymentCount() {
            return getIntValue("paymentCount");
        }

        public double totalRevenue() {
            return getDoubleValue("totalRevenue");
        }

        public int successCount() {
            return getIntValue("successCount");
        }
    }

    public static final class RevenueByHourDto extends JsonModel {
        public RevenueByHourDto(JsonObject json) {
            super(json);
        }

        public int hour() {
            return getIntValue("hour");
        }

        public String label() {
            return getString("label");
        }

        public int paymentCount() {
            return getIntValue("paymentCount");
        }

        public double totalRevenue() {
            return getDoubleValue("totalRevenue");
        }

        public int successCount() {
            return getIntValue("successCount");
        }
    }

    public static final class RevenueByWeekdayHourDto extends JsonModel {
        public RevenueByWeekdayHourDto(JsonObject json) {
            super(json);
        }

        public int dayOrder() {
            return getIntValue("dayOrder");
        }

        public String day() {
            return getString("day");
        }

        public int hour() {
            return getIntValue("hour");
        }

        public String label() {
            return getString("label");
        }

        public int paymentCount() {
            return getIntValue("paymentCount");
        }

        public double totalRevenue() {
            return getDoubleValue("totalRevenue");
        }

        public int successCount() {
            return getIntValue("successCount");
        }
    }

    public static final class CustomerMetricsDto extends JsonModel {
        public CustomerMetricsDto(JsonObject json) {
            super(json);
        }

        public String phoneNumber() {
            return getString("phoneNumber");
        }

        public String name() {
            return getString("name");
        }

        public int paymentCount() {
            return getIntValue("paymentCount");
        }

        public double totalSpent() {
            return getDoubleValue("totalSpent");
        }

        public String lastPaymentDate() {
            return getString("lastPaymentDate");
        }

        public double successRate() {
            return getDoubleValue("successRate");
        }
    }
}

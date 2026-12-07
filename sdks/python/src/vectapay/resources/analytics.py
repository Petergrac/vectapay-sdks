from __future__ import annotations

from typing import Any, Dict, List, Optional, TypedDict

from ..core import HttpClient, build_query_string

__all__ = [
    "AnalyticsQueryParams",
    "VolumeOverTimeParams",
    "RevenueByHourParams",
    "AnalyticsResource",
]


class AnalyticsQueryParams(TypedDict, total=False):
    providerAccountId: str
    startDate: str
    endDate: str


class VolumeOverTimeParams(AnalyticsQueryParams, total=False):
    groupBy: str  # "day" | "week" | "month"


class RevenueByHourParams(AnalyticsQueryParams, total=False):
    weekday: int


class AnalyticsResource:
    """Revenue, volume, and status-distribution reporting."""

    def __init__(self, http: HttpClient) -> None:
        self._http = http

    def summary(self, params: Optional[AnalyticsQueryParams] = None) -> Dict[str, Any]:
        return self._http.request_with_retry(
            "GET", f"/payments/analytics/summary{build_query_string(params)}"
        )

    def volume_over_time(self, params: Optional[VolumeOverTimeParams] = None) -> List[Dict[str, Any]]:
        return self._http.request_with_retry(
            "GET", f"/payments/analytics/volume-over-time{build_query_string(params)}"
        )

    def status_distribution(self, params: Optional[AnalyticsQueryParams] = None) -> List[Dict[str, Any]]:
        return self._http.request_with_retry(
            "GET", f"/payments/analytics/status-distribution{build_query_string(params)}"
        )

    def revenue_by_weekday(self, params: Optional[AnalyticsQueryParams] = None) -> List[Dict[str, Any]]:
        return self._http.request_with_retry(
            "GET", f"/payments/analytics/revenue-by-weekday{build_query_string(params)}"
        )

    def revenue_by_hour(self, params: Optional[RevenueByHourParams] = None) -> List[Dict[str, Any]]:
        return self._http.request_with_retry(
            "GET", f"/payments/analytics/revenue-by-hour{build_query_string(params)}"
        )

    def revenue_by_weekday_hour(
        self, params: Optional[AnalyticsQueryParams] = None
    ) -> List[Dict[str, Any]]:
        return self._http.request_with_retry(
            "GET", f"/payments/analytics/revenue-by-weekday-hour{build_query_string(params)}"
        )

    def top_customers(self, params: Optional[AnalyticsQueryParams] = None) -> List[Dict[str, Any]]:
        return self._http.request_with_retry(
            "GET", f"/payments/analytics/top-customers{build_query_string(params)}"
        )

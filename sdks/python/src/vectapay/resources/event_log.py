from __future__ import annotations

from typing import Any, Dict, Optional, TypedDict

from ..core import HttpClient, build_query_string

__all__ = ["ListEventLogParams", "EventLogResource"]


class ListEventLogParams(TypedDict, total=False):
    page: int
    pageSize: int
    eventType: str


class EventLogResource:
    """Read the outbox event log."""

    def __init__(self, http: HttpClient) -> None:
        self._http = http

    def list(self, params: Optional[ListEventLogParams] = None) -> Dict[str, Any]:
        return self._http.request_with_retry("GET", f"/events{build_query_string(params)}")

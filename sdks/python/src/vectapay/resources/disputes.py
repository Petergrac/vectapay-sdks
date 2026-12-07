from __future__ import annotations

from typing import Any, Dict, Optional, TypedDict

from ..core import HttpClient, build_query_string
from ..enums import DisputeStatus

__all__ = ["ListDisputesParams", "DisputesResource"]


class ListDisputesParams(TypedDict, total=False):
    page: int
    pageSize: int
    status: DisputeStatus


class DisputesResource:
    """Read payment disputes (Paystack)."""

    def __init__(self, http: HttpClient) -> None:
        self._http = http

    def list(self, params: Optional[ListDisputesParams] = None) -> Dict[str, Any]:
        return self._http.request_with_retry("GET", f"/disputes{build_query_string(params)}")

    def get(self, dispute_id: str) -> Dict[str, Any]:
        return self._http.request_with_retry("GET", f"/disputes/{dispute_id}")

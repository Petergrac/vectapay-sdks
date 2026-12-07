from __future__ import annotations

from typing import Any, Dict, Optional, TypedDict

from ..core import HttpClient

__all__ = ["ReconcilePaymentRequest", "ReconciliationResource"]


class ReconcilePaymentRequest(TypedDict, total=False):
    matchedToInvoiceId: str
    note: str


class ReconciliationResource:
    """Match or dispute unreconciled C2B payments."""

    def __init__(self, http: HttpClient) -> None:
        self._http = http

    def summary(self) -> Dict[str, Any]:
        return self._http.request_with_retry("GET", "/payments/reconciliation/summary")

    def merchant_summary(self) -> Dict[str, Any]:
        return self._http.request_with_retry("GET", "/payments/reconciliation/merchant-summary")

    def match(self, payment_id: str, request: Optional[ReconcilePaymentRequest] = None) -> Dict[str, Any]:
        return self._http.request_with_retry(
            "POST", f"/payments/{payment_id}/reconciliation/match", dict(request or {})
        )

    def dispute(self, payment_id: str, request: Optional[ReconcilePaymentRequest] = None) -> Dict[str, Any]:
        return self._http.request_with_retry(
            "POST", f"/payments/{payment_id}/reconciliation/dispute", dict(request or {})
        )

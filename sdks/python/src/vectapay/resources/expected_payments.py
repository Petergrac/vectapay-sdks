from __future__ import annotations

from typing import Any, Dict, Generator, Optional, TypedDict
from urllib.parse import quote

from ..core import HttpClient, build_query_string, compact
from ..enums import ExpectedPaymentStatus
from ..money import MoneyInput, to_major_unit_number
from ..pagination import iterate_offset_pages

__all__ = [
    "CreateExpectedPaymentRequest",
    "ListExpectedPaymentsParams",
    "UpdateExpectedPaymentRequest",
    "ExpectedPaymentsResource",
]


class _CreateExpectedPaymentRequestRequired(TypedDict):
    providerAccountId: str
    # What the customer types as the account number on the Paybill/Till prompt.
    reference: str
    amount: MoneyInput


class CreateExpectedPaymentRequest(_CreateExpectedPaymentRequestRequired, total=False):
    description: str
    customerName: str
    customerPhone: str


class UpdateExpectedPaymentRequest(TypedDict):
    amount: MoneyInput


class ListExpectedPaymentsParams(TypedDict, total=False):
    page: int
    limit: int
    status: ExpectedPaymentStatus


class ExpectedPaymentsResource:
    """Pre-declare orders and invoices so an incoming Paybill/Till payment matches automatically."""

    def __init__(self, http: HttpClient) -> None:
        self._http = http

    def create(self, request: CreateExpectedPaymentRequest) -> Dict[str, Any]:
        body = compact(
            {
                "providerAccountId": request["providerAccountId"],
                "reference": request["reference"],
                "amount": to_major_unit_number(request["amount"]),
                "description": request.get("description"),
                "customerName": request.get("customerName"),
                "customerPhone": request.get("customerPhone"),
            }
        )
        return self._http.request_with_retry("POST", "/expected-payments", body)

    def list(self, params: Optional[ListExpectedPaymentsParams] = None) -> Dict[str, Any]:
        return self._http.request_with_retry(
            "GET", f"/expected-payments{build_query_string(params)}"
        )

    def list_iterator(
        self, params: Optional[Dict[str, Any]] = None
    ) -> Generator[Dict[str, Any], None, None]:
        """Iterates every expected payment matching `params`, fetching pages as needed."""
        base_params: Dict[str, Any] = dict(params or {})
        base_params.pop("page", None)
        return iterate_offset_pages(
            lambda page: self.list({**base_params, "page": page})
        )

    def get(self, expected_payment_id: str) -> Dict[str, Any]:
        return self._http.request_with_retry(
            "GET", f"/expected-payments/{quote(expected_payment_id, safe='')}"
        )

    def update(
        self, expected_payment_id: str, request: UpdateExpectedPaymentRequest
    ) -> Dict[str, Any]:
        body = {"amount": to_major_unit_number(request["amount"])}
        return self._http.request_with_retry(
            "PATCH",
            f"/expected-payments/{quote(expected_payment_id, safe='')}",
            body,
        )

    def cancel(self, expected_payment_id: str) -> None:
        return self._http.request_with_retry(
            "POST", f"/expected-payments/{quote(expected_payment_id, safe='')}/cancel"
        )

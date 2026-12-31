from __future__ import annotations

from typing import Any, Dict, Generator, List, Optional, TypedDict
from urllib.parse import quote

from ..core import HttpClient, build_query_string, compact
from ..enums import PublicPaymentStatus
from ..money import MoneyInput, to_major_unit_number
from ..pagination import iterate_offset_pages

__all__ = [
    "PublicPaymentStatus",
    "CollectPaymentRequest",
    "CollectPaymentResult",
    "ListPaymentsParams",
    "PaymentStatusSnapshot",
    "RefundPaymentRequest",
    "PaymentsResource",
]


class _CollectPaymentCustomer(TypedDict, total=False):
    # Kenyan mobile number (254…) — mobile-money push (M-Pesa STK / Airtel USSD).
    phone: str
    # Customer email — Paystack hosted checkout (card / bank / M-Pesa without Daraja).
    email: str


class _CollectPaymentRequestRequired(TypedDict):
    # One of phone (mobile money) or email (Paystack checkout) is required.
    # When both are set, phone wins and the charge goes over mobile money.
    customer: _CollectPaymentCustomer
    amount: MoneyInput
    # Shown to the customer on the payment prompt and their statement — your order/invoice number.
    reference: str
    description: str


class CollectPaymentRequest(_CollectPaymentRequestRequired, total=False):
    providerAccountId: str
    # Where Paystack returns the customer's browser after a hosted checkout.
    # Only used for the email (card) path — ignored for mobile money.
    returnUrl: str
    idempotencyKey: str
    metadata: Dict[str, Any]


class CollectPaymentResult(TypedDict):
    success: bool
    message: str
    data: Dict[str, Any]


class ListPaymentsParams(TypedDict, total=False):
    status: PublicPaymentStatus
    phoneNumber: str
    accountNumber: str
    providerAccountId: str
    startDate: str
    endDate: str
    minAmount: float
    maxAmount: float
    page: int
    limit: int


class PaymentStatusSnapshot(TypedDict):
    status: PublicPaymentStatus
    receiptNumber: Optional[str]
    createdAt: str
    updatedAt: str


class RefundPaymentRequest(TypedDict, total=False):
    # Omit to refund the full remaining balance.
    amount: MoneyInput
    reason: str


class PaymentsResource:
    """Collect, list, refund, and check the status of payments."""

    def __init__(self, http: HttpClient) -> None:
        self._http = http

    def collect(self, request: CollectPaymentRequest) -> CollectPaymentResult:
        customer = request.get("customer", {}) or {}
        if not customer.get("phone") and not customer.get("email"):
            raise ValueError(
                "collect() requires customer.phone (mobile money)"
                " or customer.email (Paystack checkout)"
            )
        body = compact(
            {
                "phone": customer.get("phone"),
                "email": customer.get("email"),
                "amount": to_major_unit_number(request["amount"]),
                "accountNumber": request["reference"],
                "description": request["description"],
                "returnUrl": request.get("returnUrl"),
                "providerAccountId": request.get("providerAccountId"),
                "idempotencyKey": request.get("idempotencyKey"),
                "requestMetadata": request.get("metadata"),
            }
        )
        return self._http.request_with_retry("POST", "/payments/collect", body)

    def get(self, payment_id: str) -> Dict[str, Any]:
        return self._http.request_with_retry("GET", f"/payments/{payment_id}")

    def status(self, payment_id: str) -> PaymentStatusSnapshot:
        return self._http.request_with_retry("GET", f"/payments/{payment_id}/status")

    def status_by_checkout_request_id(self, checkout_request_id: str) -> Dict[str, Any]:
        """Live status query by provider payment reference (STK checkout id, Paystack reference, Airtel transaction id)."""
        return self._http.request_with_retry(
            "GET", f"/payments/status-query/{quote(checkout_request_id, safe='')}"
        )

    def list(self, params: Optional[ListPaymentsParams] = None) -> Dict[str, Any]:
        return self._http.request_with_retry("GET", f"/payments{build_query_string(params)}")

    def list_iterator(
        self, params: Optional[Dict[str, Any]] = None
    ) -> Generator[Dict[str, Any], None, None]:
        """Iterates every payment matching `params`, fetching pages as needed."""
        base_params: Dict[str, Any] = dict(params or {})
        base_params.pop("page", None)
        return iterate_offset_pages(lambda page: self.list({**base_params, "page": page}))

    def recent(self) -> List[Dict[str, Any]]:
        return self._http.request_with_retry("GET", "/payments/recent")

    def summary(self) -> Dict[str, Any]:
        return self._http.request_with_retry("GET", "/payments/summary")

    def refund(self, payment_id: str, request: Optional[RefundPaymentRequest] = None) -> Dict[str, Any]:
        request = request or {}
        amount = request.get("amount")
        body = compact(
            {
                "amount": to_major_unit_number(amount) if amount is not None else None,
                "reason": request.get("reason"),
            }
        )
        return self._http.request_with_retry("POST", f"/payments/{payment_id}/refund", body)

    def retry_webhook(self, payment_id: str) -> Dict[str, Any]:
        return self._http.request_with_retry("POST", f"/payments/{payment_id}/retry-webhook")

    def webhook_deliveries(self, payment_id: str) -> Any:
        return self._http.request_with_retry("GET", f"/payments/{payment_id}/webhooks")

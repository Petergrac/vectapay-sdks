from __future__ import annotations

import json
from typing import Any, Dict, Optional, TypedDict

from ..core import HttpClient, as_path_segment, build_query_string, compact
from ..enums import B2CCommandId, ProviderEnvironment, ScheduledPayoutBatchStatus
from ..money import MoneyInput, to_major_unit_number
from ..multipart import MultipartFormData

__all__ = [
    "ProviderEnvironment",
    "TemporaryB2CCredentialsInput",
    "SendPayoutRequest",
    "BulkPayoutRequest",
    "BalanceQueryParams",
    "ListBatchesParams",
    "ListScheduledBatchesParams",
    "PayoutsResource",
]


class TemporaryB2CCredentialsInput(TypedDict, total=False):
    initiatorName: str
    initiatorPassword: str
    shortCode: str


class _SendPayoutRequestRequired(TypedDict):
    phone: str
    amount: MoneyInput
    commandId: B2CCommandId


class SendPayoutRequest(_SendPayoutRequestRequired, total=False):
    remarks: str
    occasion: str
    providerAccountId: str
    idempotencyKey: str
    metadata: Dict[str, Any]
    temporaryCredentials: TemporaryB2CCredentialsInput


class _BulkPayoutRequestRequired(TypedDict):
    # Raw bytes of a CSV file with `phone_number`, `amount`, `remarks`, `occasion` columns.
    file: bytes
    commandId: B2CCommandId
    providerAccountId: str


class BulkPayoutRequest(_BulkPayoutRequestRequired, total=False):
    filename: str
    metadata: Dict[str, Any]
    temporaryCredentials: TemporaryB2CCredentialsInput


class BalanceQueryParams(TypedDict, total=False):
    providerAccountId: str
    temporaryCredentials: TemporaryB2CCredentialsInput


class ListBatchesParams(TypedDict, total=False):
    page: int
    limit: int
    providerAccountId: str


class ListScheduledBatchesParams(ListBatchesParams, total=False):
    search: str
    status: ScheduledPayoutBatchStatus


class PayoutsResource:
    """Send single or bulk payouts and track scheduled batches."""

    def __init__(self, http: HttpClient) -> None:
        self._http = http

    def send(self, environment: ProviderEnvironment, request: SendPayoutRequest) -> Dict[str, Any]:
        body = compact(
            {
                "phoneNumber": request["phone"],
                "amount": to_major_unit_number(request["amount"]),
                "commandId": request["commandId"],
                "remarks": request.get("remarks"),
                "occasion": request.get("occasion"),
                "providerAccountId": request.get("providerAccountId"),
                "idempotencyKey": request.get("idempotencyKey"),
                "requestMetadata": request.get("metadata"),
                "temporaryCredentials": request.get("temporaryCredentials"),
            }
        )
        return self._http.request_with_retry("POST", f"/b2c/{as_path_segment(environment)}", body)

    def bulk_preview(self, environment: ProviderEnvironment, request: BulkPayoutRequest) -> Dict[str, Any]:
        return self._http.request_with_retry(
            "POST", f"/b2c/bulk-preview/{as_path_segment(environment)}", self._build_bulk_form(request)
        )

    def bulk(self, environment: ProviderEnvironment, request: BulkPayoutRequest) -> Dict[str, Any]:
        return self._http.request_with_retry(
            "POST", f"/b2c/bulk/{as_path_segment(environment)}", self._build_bulk_form(request)
        )

    def _build_bulk_form(self, request: BulkPayoutRequest) -> MultipartFormData:
        form = MultipartFormData()
        form.add_file("file", request.get("filename") or "payouts.csv", request["file"])
        form.add_field("commandId", request["commandId"])
        form.add_field("providerAccountId", request["providerAccountId"])
        metadata = request.get("metadata")
        if metadata:
            form.add_field("requestMetadata", json.dumps(metadata))
        temporary_credentials = request.get("temporaryCredentials")
        if temporary_credentials:
            form.add_field("temporaryCredentials", json.dumps(temporary_credentials))
        return form

    def get_balance(
        self, environment: ProviderEnvironment, params: Optional[BalanceQueryParams] = None
    ) -> Dict[str, Any]:
        return self._http.request_with_retry(
            "POST", f"/b2c/balance/{as_path_segment(environment)}", dict(params or {})
        )

    def list_batches(self, params: Optional[ListBatchesParams] = None) -> Dict[str, Any]:
        return self._http.request_with_retry(
            "GET", f"/payments/payouts/batches{build_query_string(params)}"
        )

    def get_batch(self, batch_id: str, params: Optional[Dict[str, Any]] = None) -> Dict[str, Any]:
        return self._http.request_with_retry(
            "GET", f"/payments/payouts/batches/{batch_id}/payments{build_query_string(params)}"
        )

    def retry_failed_in_batch(self, batch_id: str) -> Dict[str, Any]:
        return self._http.request_with_retry("POST", f"/payments/payouts/batches/{batch_id}/retry-failed")

    def retry_payout(self, payment_id: str) -> Dict[str, Any]:
        return self._http.request_with_retry("POST", f"/payments/{payment_id}/retry-payout")

    def list_scheduled_batches(self, params: Optional[ListScheduledBatchesParams] = None) -> Dict[str, Any]:
        return self._http.request_with_retry(
            "GET", f"/payments/payouts/scheduled-batches{build_query_string(params)}"
        )

    def get_scheduled_batch(
        self, batch_id: str, params: Optional[Dict[str, Any]] = None
    ) -> Dict[str, Any]:
        return self._http.request_with_retry(
            "GET", f"/payments/payouts/scheduled-batches/{batch_id}{build_query_string(params)}"
        )

    def cancel_scheduled_batch(self, batch_id: str) -> Dict[str, Any]:
        return self._http.request_with_retry("POST", f"/b2c/scheduled-batches/{batch_id}/cancel")

    def resend_approval(self, batch_id: str) -> Dict[str, Any]:
        return self._http.request_with_retry("POST", f"/b2c/scheduled-batches/{batch_id}/resend-approval")

    def restore_scheduled_batch(self, batch_id: str) -> Dict[str, Any]:
        return self._http.request_with_retry("POST", f"/b2c/scheduled-batches/{batch_id}/restore")

    def refresh_release(self, batch_id: str) -> Dict[str, Any]:
        return self._http.request_with_retry("POST", f"/b2c/scheduled-batches/{batch_id}/refresh-release")

    def execute_scheduled_batch_now(self, batch_id: str, confirmation_text: str) -> Dict[str, Any]:
        return self._http.request_with_retry(
            "POST",
            f"/b2c/scheduled-batches/{batch_id}/execute-now",
            {"confirmationText": confirmation_text},
        )

    def summary(self) -> Dict[str, Any]:
        return self._http.request_with_retry("GET", "/payments/payouts/summary")

    def balance_history(self, params: Dict[str, Any]) -> Dict[str, Any]:
        return self._http.request_with_retry(
            "GET", f"/payments/payouts/balance-history{build_query_string(params)}"
        )

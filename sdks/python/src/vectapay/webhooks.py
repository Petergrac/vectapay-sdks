"""Verifies and parses webhook deliveries.

Always verify before trusting a payload — without it, anyone can POST a fake payment
confirmation to your endpoint.

Example::

    import os
    from vectapay import WebhookHandler

    webhooks = WebhookHandler(os.environ["VECTAPAY_WEBHOOK_SECRET"])

    @app.post("/webhooks/vectapay")
    def handle_webhook(request):
        signature = request.headers["X-Signature"]
        try:
            event = webhooks.parse_event(json.loads(request.body), signature)
        except ValueError:
            return Response(status=400, body={"error": "Invalid signature"})
        return Response(status=200, body={"received": True})  # ack fast, process async
"""

from __future__ import annotations

import hashlib
import hmac
import json
import re
from typing import Any, Dict, Optional, TypedDict

from .enums import FailureCode, PlatformEventType

__all__ = [
    "FailureCode",
    "PlatformEventType",
    "WebhookEventCustomer",
    "WebhookEventFailure",
    "WebhookEventData",
    "WebhookEvent",
    "WebhookHandler",
]

_SIGNATURE_VERSION = "v1"
_HEX_RE = re.compile(r"^[0-9a-fA-F]+$")


class WebhookEventCustomer(TypedDict):
    phone: Optional[str]
    email: Optional[str]


class WebhookEventFailure(TypedDict):
    code: str  # a `FailureCode` value
    message: Optional[str]


class WebhookEventData(TypedDict):
    paymentId: str
    status: str
    direction: str  # "inbound" | "outbound"
    amount: Dict[str, Any]  # a MoneyDto: {amount, currency, formatted}
    method: str
    provider: str
    reference: Optional[str]
    customer: WebhookEventCustomer
    completedAt: Optional[str]
    failure: Optional[WebhookEventFailure]
    metadata: Optional[Dict[str, Any]]
    providerDetails: Optional[Dict[str, Any]]


class WebhookEvent(TypedDict, total=False):
    """The payload delivered to your webhook URL. `type` is one of `PlatformEventType`'s
    `payment.*` or `subscription.*` members — the subscription variants carry a different `data`
    shape than `WebhookEventData`, so narrow on `type` before reading `data` fields."""

    id: str
    type: str  # a `PlatformEventType` value
    environment: str  # "test" | "live"
    createdAt: str
    data: WebhookEventData
    test: bool
    manualRetry: bool


class WebhookHandler:
    """Verifies and parses webhook deliveries. Always verify before trusting a payload."""

    def __init__(self, webhook_secret: str) -> None:
        self._webhook_secret = webhook_secret

    def verify_signature(self, payload: str, received_signature: str) -> bool:
        """Verifies the `X-Signature: v1=<hex>` header against the raw request body string."""
        if not received_signature or "=" not in received_signature:
            return False

        version, _, hex_sig = received_signature.partition("=")
        if version != _SIGNATURE_VERSION or not hex_sig:
            return False

        if len(hex_sig) % 2 != 0 or not _HEX_RE.match(hex_sig):
            return False

        try:
            received_sig_bytes = bytes.fromhex(hex_sig)
        except ValueError:
            return False

        expected_sig = hmac.new(
            self._webhook_secret.encode("utf-8"),
            payload.encode("utf-8"),
            hashlib.sha256,
        ).digest()

        return hmac.compare_digest(expected_sig, received_sig_bytes)

    def parse_event(self, body: Any, signature: str) -> WebhookEvent:
        """Verifies the signature and returns the typed event. Raises `ValueError` if the
        signature does not match.

        `body` should be the already-parsed JSON payload (e.g. the result of `json.loads` on the
        raw request body). It's re-serialized as compact JSON (no extra whitespace, matching
        `JSON.stringify`'s default output) to recompute the signature the backend signed."""
        payload = json.dumps(body, separators=(",", ":"))
        if not self.verify_signature(payload, signature):
            raise ValueError("Invalid webhook signature")
        return body

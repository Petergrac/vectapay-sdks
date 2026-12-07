"""Smoke test for the VectaPay Python SDK.

Pure logic, no network calls — exercises phone normalization, money round-tripping, and (most
importantly) webhook signature verification end to end: computes a real HMAC-SHA256 signature
over a sample JSON payload, formats it as `v1=<hex>`, and confirms `WebhookHandler` both accepts
the correctly-signed payload and rejects a tampered one / one signed with the wrong secret.

Run with either:
    cd sdks/python && PYTHONPATH=src python3 smoke_test.py
or, after an editable install:
    cd sdks/python && python3 -m pip install -e . && python3 smoke_test.py
"""

from __future__ import annotations

import hashlib
import hmac
import json
import sys

from vectapay import VectaPayClient, WebhookHandler, format_phone_number, money, to_major_unit_number

failures: list[str] = []


def check(label: str, condition: bool) -> None:
    print(f"[{'PASS' if condition else 'FAIL'}] {label}")
    if not condition:
        failures.append(label)


# --- 1. Client construction -------------------------------------------------------------------

client = VectaPayClient(api_key="pk_test_smoke")
check(
    "client exposes all eight resource namespaces",
    all(
        hasattr(client, name)
        for name in (
            "payments",
            "expected_payments",
            "payouts",
            "analytics",
            "reconciliation",
            "disputes",
            "event_log",
            "subscriptions",
        )
    ),
)

# --- 2. format_phone_number against all four input formats ------------------------------------

expected_msisdn = "254712345678"
for raw in ("0712345678", "+254712345678", "712345678", "254712345678"):
    check(f"format_phone_number({raw!r}) == {expected_msisdn!r}", format_phone_number(raw) == expected_msisdn)

try:
    format_phone_number("not-a-phone")
    check("format_phone_number raises ValueError on invalid input", False)
except ValueError:
    check("format_phone_number raises ValueError on invalid input", True)

# --- 3. money() / to_major_unit_number() round trip -----------------------------------------

m = money(50000)  # KES 500.00
check('money(50000) == {"amount": "50000", "currency": "KES"}', m == {"amount": "50000", "currency": "KES"})
check("to_major_unit_number(money(50000)) == 500.0", to_major_unit_number(m) == 500.0)
check("to_major_unit_number(money(150000)) == 1500.0", to_major_unit_number(money(150000)) == 1500.0)
check("to_major_unit_number(money(1000, 'KES')) == 10.0", to_major_unit_number(money(1000, "KES")) == 10.0)

try:
    to_major_unit_number({"amount": "12.50", "currency": "KES"})
    check("to_major_unit_number rejects a non-integer amount string", False)
except TypeError:
    check("to_major_unit_number rejects a non-integer amount string", True)

# --- 4. Webhook signature verification ---------------------------------------------------------

webhook_secret = "whsec_test_12345"
handler = WebhookHandler(webhook_secret)

sample_event = {
    "id": "evt_123",
    "type": "payment.succeeded",
    "createdAt": "2026-08-26T00:00:00.000Z",
    "data": {
        "paymentId": "pay_abc",
        "status": "SUCCESS",
        "direction": "inbound",
        "amount": {"amount": "50000", "currency": "KES", "formatted": "KES 500.00"},
        "method": "MPESA",
        "provider": "MPESA",
        "reference": "INV-001",
        "customer": {"phone": "254712345678", "email": None},
        "completedAt": "2026-08-26T00:00:01.000Z",
        "failure": None,
        "metadata": None,
        "providerDetails": None,
    },
}
payload = json.dumps(sample_event, separators=(",", ":"))

expected_sig_hex = hmac.new(webhook_secret.encode("utf-8"), payload.encode("utf-8"), hashlib.sha256).hexdigest()
signature_header = f"v1={expected_sig_hex}"

check(
    "verify_signature accepts a correctly-signed payload",
    handler.verify_signature(payload, signature_header),
)

tampered_payload = payload.replace("50000", "99999")
check(
    "verify_signature rejects a tampered payload under the original signature",
    not handler.verify_signature(tampered_payload, signature_header),
)

wrong_secret_handler = WebhookHandler("whsec_a_completely_different_secret")
check(
    "verify_signature rejects the right payload verified under the wrong secret",
    not wrong_secret_handler.verify_signature(payload, signature_header),
)

check(
    "verify_signature rejects a header missing the v1= version prefix",
    not handler.verify_signature(payload, expected_sig_hex),
)

check(
    "verify_signature rejects non-hex garbage after v1=",
    not handler.verify_signature(payload, "v1=not-hex-data"),
)

event = handler.parse_event(json.loads(payload), signature_header)
check("parse_event returns the event back on a valid signature", event["id"] == "evt_123")

try:
    wrong_secret_handler.parse_event(json.loads(payload), signature_header)
    check("parse_event raises ValueError on an invalid signature", False)
except ValueError:
    check("parse_event raises ValueError on an invalid signature", True)

# --- Summary -------------------------------------------------------------------------------

print()
if failures:
    print(f"{len(failures)} check(s) FAILED:")
    for label in failures:
        print(f"  - {label}")
    sys.exit(1)

print("All checks passed.")

# vectapay (Python SDK)

Official Python SDK for [VectaPay](https://vectapay.co.ke) — collect mobile money payments, send
payouts, and read analytics/reconciliation data across M-Pesa, Airtel Money, and Paystack.

Source and issues: <https://github.com/Petergrac/vectapay-sdks>.

Zero runtime dependencies — everything is built on the Python standard library
(`urllib.request`, `json`, `hmac`, `hashlib`). Requires Python 3.10+.

## Install

```bash
pip install vectapay
```

For local development from this directory:

```bash
pip install -e .
```

## Quickstart

```python
import os
from vectapay import VectaPayClient, money

vectapay = VectaPayClient(api_key=os.environ["VECTAPAY_API_KEY"])

payment = vectapay.payments.collect({
    "customer": {"phone": "254712345678"},
    "amount": money(50000),  # KES 500.00 — money() takes integer minor units (cents)
    "reference": "INV-001",
    "description": "Payment for invoice INV-001",
})

print(payment["data"]["status"])  # "PENDING" — a successful response means the prompt was sent,
                                   # not that the customer has paid. Listen for the
                                   # `payment.succeeded` webhook to confirm payment.
```

### Verifying a webhook

```python
import json
from vectapay import WebhookHandler

webhooks = WebhookHandler(os.environ["VECTAPAY_WEBHOOK_SECRET"])

# In your web framework's request handler, with the RAW request body available as a string:
def handle_webhook(raw_body: str, signature_header: str):
    if not webhooks.verify_signature(raw_body, signature_header):
        return 400, {"error": "Invalid signature"}

    event = json.loads(raw_body)
    if event["type"] == "payment.succeeded":
        ...  # mark the order paid

    return 200, {"received": True}  # ack fast, process async
```

`parse_event(body, signature)` is a convenience wrapper that re-serializes an already-parsed body
to recompute and check the signature, then returns it — prefer `verify_signature` directly on the
raw body string when your framework gives you one, since re-serialization only reproduces the
original bytes when nothing about key order or number formatting changed in the round trip.

## What's included

- `client.py` — `VectaPayClient`, the SDK entry point. One client per API key, composing eight
  resource namespaces: `payments`, `expected_payments`, `payouts`, `analytics`, `reconciliation`,
  `disputes`, `event_log`, `subscriptions`.
- `core.py` — the HTTP transport: auth header, timeout, and retry policy (retries network
  errors, HTTP 429, and 5xx with exponential backoff; honors `Retry-After` on 429).
- `errors.py` — `VectaPayError` and its subclasses, dispatched by HTTP status code
  (`ValidationError`, `AuthenticationError`, `PermissionError`, `NotFoundError`, `ConflictError`,
  `RateLimitError`, `ServerError`, `NetworkError`, `TimeoutError`).
- `money.py` — `money()` / `to_major_unit_number()`. Amounts are always integer minor-units
  strings (e.g. `"50000"` = KES 500.00) at the SDK's public boundary; the conversion to the
  wire's major-unit decimal happens invisibly inside each resource method.
- `pagination.py` — `iterate_offset_pages()` / `iterate_items_pages()` generator helpers over the
  two list-response shapes the API uses.
- `webhooks.py` — `WebhookHandler` for verifying and parsing webhook deliveries.
- `utils.py` — `format_phone_number()` (Kenyan MSISDN normalization) and `validate_amount()`
  (the current `payments.collect()` KES 10–150,000 range).
- `enums.py` — `PublicPaymentStatus`, `ProviderEnvironment`, `FailureCode`, `PlatformEventType`
  (real enums, matching the TypeScript SDK's runtime `enum` declarations) plus a handful of
  `Literal` type aliases for values that are string-literal unions on the TypeScript side too.
- `resources/` — one module per resource (`payments`, `expected_payments`, `payouts`, `analytics`,
  `reconciliation`, `disputes`, `event_log`, `subscriptions`), each method mapped 1:1 to the
  corresponding TypeScript SDK method.

Only these eight resources are exposed because they're the only surface reachable with an API key
on the real backend — customers, payment links, webhook config, provider accounts, billing, and
exports are dashboard-session-only and out of scope here, matching the TypeScript SDK.

## Configuration

```python
from vectapay import VectaPayClient, RetryConfig

vectapay = VectaPayClient(
    api_key="pk_test_...",
    base_url="https://api.vectapay.co.ke/api/v1",  # only needed when self-hosting
    timeout=30_000,  # milliseconds
    debug=False,  # logs every request/response to stderr
    retry_config=RetryConfig(max_retries=3, initial_delay=1000, max_delay=10_000, backoff_multiplier=2),
)
```

## Errors

```python
from vectapay import VectaPayError, ValidationError, RateLimitError

try:
    vectapay.payments.collect({...})
except ValidationError as e:
    print(e.message, e.details)  # field-level messages, when the backend sent an array
except RateLimitError as e:
    print(e.retry_after_seconds)
except VectaPayError as e:
    print(e.status_code, e.message)
```

Note: `PermissionError` and `TimeoutError` share their names with Python builtins (this matches
the TypeScript SDK's exception names 1:1). `except vectapay.PermissionError:` works fine; just be
aware that `from vectapay import PermissionError` shadows the builtin in that module's namespace.

## Sending a bulk payout

`payouts.bulk()` / `payouts.bulk_preview()` upload a CSV file as `multipart/form-data`:

```python
with open("payouts.csv", "rb") as f:
    csv_bytes = f.read()

result = vectapay.payouts.bulk("PRODUCTION", {
    "file": csv_bytes,
    "filename": "payouts.csv",
    "commandId": "BusinessPayment",
    "providerAccountId": "prov_123",
})
```

## Development

Run the smoke test (pure logic, no network access required):

```bash
cd sdks/python
PYTHONPATH=src python3 smoke_test.py
```

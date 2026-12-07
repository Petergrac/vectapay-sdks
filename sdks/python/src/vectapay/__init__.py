"""VectaPay SDK — collect payments over mobile money or Paystack checkout,
manage subscriptions, send payouts, and read analytics/reconciliation
data across VectaPay's providers.

Quickstart::

    import os
    from vectapay import VectaPayClient, money

    vectapay = VectaPayClient(api_key=os.environ["VECTAPAY_API_KEY"])

    # Mobile money (M-Pesa STK / Airtel USSD prompt)
    payment = vectapay.payments.collect({
        "customer": {"phone": "254712345678"},
        "amount": money(50000),  # KES 500.00
        "reference": "INV-001",
        "description": "Payment for invoice INV-001",
    })

    # Paystack hosted checkout (card / bank / M-Pesa without Daraja) —
    # redirect the customer's browser to data["checkoutRedirectUrl"].
    checkout = vectapay.payments.collect({
        "customer": {"email": "buyer@example.com"},
        "amount": money(50000),
        "reference": "INV-002",
        "description": "Payment for invoice INV-002",
        "returnUrl": "https://shop.example.com/payments/return",
    })
"""

from .client import VectaPayClient
from .core import HttpClient, RetryConfig, build_query_string
from .enums import (
    B2CCommandId,
    DisputeStatus,
    ExpectedPaymentStatus,
    FailureCode,
    PaymentType,
    PlatformEventType,
    ProviderEnvironment,
    PublicPaymentStatus,
    ReconciliationStatus,
    ScheduledPayoutBatchStatus,
)
from .errors import (
    AuthenticationError,
    ConflictError,
    NetworkError,
    NotFoundError,
    PermissionError,
    RateLimitError,
    ServerError,
    TimeoutError,
    ValidationError,
    VectaPayError,
)
from .money import MoneyInput, money, to_major_unit_number
from .pagination import iterate_items_pages, iterate_offset_pages
from .resources.analytics import AnalyticsQueryParams, AnalyticsResource
from .resources.disputes import DisputesResource, ListDisputesParams
from .resources.event_log import EventLogResource, ListEventLogParams
from .resources.expected_payments import (
    CreateExpectedPaymentRequest,
    ExpectedPaymentsResource,
    ListExpectedPaymentsParams,
    UpdateExpectedPaymentRequest,
)
from .resources.payments import (
    CollectPaymentRequest,
    CollectPaymentResult,
    ListPaymentsParams,
    PaymentsResource,
    PaymentStatusSnapshot,
    RefundPaymentRequest,
)
from .resources.payouts import (
    BalanceQueryParams,
    BulkPayoutRequest,
    ListBatchesParams,
    ListScheduledBatchesParams,
    PayoutsResource,
    SendPayoutRequest,
    TemporaryB2CCredentialsInput,
)
from .resources.reconciliation import ReconcilePaymentRequest, ReconciliationResource
from .resources.subscriptions import SubscriptionsResource
from .utils import format_phone_number, validate_amount
from .webhooks import WebhookEvent, WebhookHandler

__all__ = [
    "VectaPayClient",
    "HttpClient",
    "RetryConfig",
    "build_query_string",
    "B2CCommandId",
    "DisputeStatus",
    "ExpectedPaymentStatus",
    "FailureCode",
    "PaymentType",
    "PlatformEventType",
    "ProviderEnvironment",
    "PublicPaymentStatus",
    "ReconciliationStatus",
    "ScheduledPayoutBatchStatus",
    "AuthenticationError",
    "ConflictError",
    "NetworkError",
    "NotFoundError",
    "PermissionError",
    "RateLimitError",
    "ServerError",
    "TimeoutError",
    "ValidationError",
    "VectaPayError",
    "MoneyInput",
    "money",
    "to_major_unit_number",
    "iterate_items_pages",
    "iterate_offset_pages",
    "AnalyticsQueryParams",
    "AnalyticsResource",
    "DisputesResource",
    "ListDisputesParams",
    "EventLogResource",
    "ListEventLogParams",
    "CreateExpectedPaymentRequest",
    "ExpectedPaymentsResource",
    "ListExpectedPaymentsParams",
    "UpdateExpectedPaymentRequest",
    "CollectPaymentRequest",
    "CollectPaymentResult",
    "ListPaymentsParams",
    "PaymentsResource",
    "PaymentStatusSnapshot",
    "RefundPaymentRequest",
    "BalanceQueryParams",
    "BulkPayoutRequest",
    "ListBatchesParams",
    "ListScheduledBatchesParams",
    "PayoutsResource",
    "SendPayoutRequest",
    "TemporaryB2CCredentialsInput",
    "ReconcilePaymentRequest",
    "ReconciliationResource",
    "SubscriptionsResource",
    "format_phone_number",
    "validate_amount",
    "WebhookEvent",
    "WebhookHandler",
]

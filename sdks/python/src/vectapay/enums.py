"""Enums and string-literal types shared across resources.

`PublicPaymentStatus`, `ProviderEnvironment`, `FailureCode`, and `PlatformEventType` are runtime
`enum` declarations on the TypeScript side, so they're real Python `Enum` classes here too. The
rest (`B2CCommandId`, `ScheduledPayoutBatchStatus`, ...) are TypeScript string-literal union
*types* with no runtime representation there either — kept here as `Literal` type aliases so a
plain string remains a valid value, matching the wire format.
"""

from __future__ import annotations

from enum import Enum
from typing import Literal


class PublicPaymentStatus(str, Enum):
    INITIATED = "INITIATED"
    SUCCESS = "SUCCESS"
    PENDING = "PENDING"
    FAILED = "FAILED"
    CANCELLED = "CANCELLED"


class ProviderEnvironment(str, Enum):
    SANDBOX = "SANDBOX"
    PRODUCTION = "PRODUCTION"


class FailureCode(str, Enum):
    CUSTOMER_CANCELLED = "CUSTOMER_CANCELLED"
    CUSTOMER_TIMEOUT = "CUSTOMER_TIMEOUT"
    INSUFFICIENT_FUNDS = "INSUFFICIENT_FUNDS"
    INVALID_ACCOUNT = "INVALID_ACCOUNT"
    INVALID_AMOUNT = "INVALID_AMOUNT"
    LIMIT_EXCEEDED = "LIMIT_EXCEEDED"
    DUPLICATE_PAYMENT = "DUPLICATE_PAYMENT"
    PROVIDER_UNAVAILABLE = "PROVIDER_UNAVAILABLE"
    PROVIDER_REJECTED = "PROVIDER_REJECTED"
    AUTHENTICATION_FAILED = "AUTHENTICATION_FAILED"
    NETWORK_TIMEOUT = "NETWORK_TIMEOUT"
    UNKNOWN = "UNKNOWN"


class PlatformEventType(str, Enum):
    """The canonical outbox/webhook event catalogue. Past tense throughout: an event names
    something that already happened."""

    PAYMENT_INITIATED = "payment.initiated"
    PAYMENT_PENDING = "payment.pending"
    PAYMENT_SUCCEEDED = "payment.succeeded"
    PAYMENT_FAILED = "payment.failed"
    PAYMENT_CANCELLED = "payment.cancelled"
    PAYMENT_EXPIRED = "payment.expired"
    PAYMENT_REVERSED = "payment.reversed"
    PAYMENT_REFUNDED = "payment.refunded"
    PAYMENT_DISPUTED = "payment.disputed"
    PAYMENT_LATE_SUCCESS = "payment.late_success"

    EXPECTED_PAYMENT_SETTLED = "expected_payment.settled"

    PAYOUT_QUEUED = "payout.queued"
    PAYOUT_APPROVED = "payout.approved"
    PAYOUT_SENT = "payout.sent"
    PAYOUT_COMPLETED = "payout.completed"
    PAYOUT_FAILED = "payout.failed"

    SUBSCRIPTION_CREATED = "subscription.created"
    SUBSCRIPTION_ACTIVATED = "subscription.activated"
    SUBSCRIPTION_CHARGE_SUCCEEDED = "subscription.charge_succeeded"
    SUBSCRIPTION_CHARGE_FAILED = "subscription.charge_failed"
    SUBSCRIPTION_RETRY_SCHEDULED = "subscription.retry_scheduled"
    SUBSCRIPTION_DUNNING_STARTED = "subscription.dunning_started"
    SUBSCRIPTION_DUNNING_EXHAUSTED = "subscription.dunning_exhausted"
    SUBSCRIPTION_PAUSED = "subscription.paused"
    SUBSCRIPTION_RESUMED = "subscription.resumed"
    SUBSCRIPTION_CANCELED = "subscription.canceled"
    SUBSCRIPTION_EXPIRED = "subscription.expired"
    SUBSCRIPTION_INITIATED = "subscription.initiated"
    SUBSCRIPTION_PLAN_CHANGED = "subscription.plan_changed"
    SUBSCRIPTION_BILLING_DATE_CHANGED = "subscription.billing_date_changed"
    SUBSCRIPTION_END_SCHEDULED = "subscription.end_scheduled"
    SUBSCRIPTION_END_CLEARED = "subscription.end_cleared"
    SUBSCRIPTION_STANDING_ORDER_REJECTED = "subscription.standing_order_rejected"

    PROVIDER_ACCOUNT_CONNECTED = "provider_account.connected"
    PROVIDER_ACCOUNT_FAILING = "provider_account.failing"
    BALANCE_LOW = "balance.low"

    BILLING_RENEWAL_NOTICE = "billing.renewal_notice"
    BILLING_PAST_DUE_NOTICE = "billing.past_due_notice"
    BUSINESS_STATUS_CHANGED = "business.status_changed"


B2CCommandId = Literal["SalaryPayment", "BusinessPayment", "PromotionPayment"]
ScheduledPayoutBatchStatus = Literal["APPROVAL_PENDING", "SCHEDULED", "BLOCKED", "CANCELLED", "RELEASED"]
DisputeStatus = Literal["OPEN", "RESOLVED"]
PaymentType = Literal["STK_PUSH", "C2B_PAYBILL", "C2B_TILL", "B2C"]
ReconciliationStatus = Literal["MATCHED", "UNMATCHED", "DISPUTED", "REFUNDED"]
ExpectedPaymentStatus = Literal["OPEN", "SETTLED", "CANCELLED"]

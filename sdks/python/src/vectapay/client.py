from __future__ import annotations

from typing import Optional

from .core import DEFAULT_BASE_URL, DEFAULT_TIMEOUT_MS, HttpClient, RetryConfig
from .resources.analytics import AnalyticsResource
from .resources.disputes import DisputesResource
from .resources.event_log import EventLogResource
from .resources.expected_payments import ExpectedPaymentsResource
from .resources.payments import PaymentsResource
from .resources.payouts import PayoutsResource
from .resources.reconciliation import ReconciliationResource
from .resources.subscriptions import SubscriptionsResource

__all__ = ["VectaPayClient"]


class VectaPayClient:
    """The SDK's entry point — one client per API key."""

    def __init__(
        self,
        api_key: str,
        *,
        base_url: str = DEFAULT_BASE_URL,
        timeout: float = DEFAULT_TIMEOUT_MS,
        debug: bool = False,
        retry_config: Optional[RetryConfig] = None,
    ) -> None:
        http = HttpClient(
            api_key,
            base_url=base_url,
            timeout=timeout,
            debug=debug,
            retry_config=retry_config,
        )

        # Collect, list, refund, and check the status of payments.
        self.payments = PaymentsResource(http)
        # Pre-declare orders and invoices so incoming Paybill/Till payments match automatically.
        self.expected_payments = ExpectedPaymentsResource(http)
        # Send single or bulk payouts and track scheduled batches.
        self.payouts = PayoutsResource(http)
        # Revenue, volume, and status-distribution reporting.
        self.analytics = AnalyticsResource(http)
        # Match or dispute unreconciled C2B payments.
        self.reconciliation = ReconciliationResource(http)
        # Read payment disputes (Paystack).
        self.disputes = DisputesResource(http)
        # Read the outbox event log.
        self.event_log = EventLogResource(http)
        # Recurring billing — plans, customer subscriptions, per-period charges.
        self.subscriptions = SubscriptionsResource(http)

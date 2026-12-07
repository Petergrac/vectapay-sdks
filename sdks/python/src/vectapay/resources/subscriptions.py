"""Recurring billing — plans, customer subscriptions, and per-period charges.

Typical flow::

    plan = vectapay.subscriptions.create_plan({
        "code": "PRO-MONTHLY", "name": "Pro Monthly",
        "billingInterval": "monthly", "amount": 999.0,
    })
    sub = vectapay.subscriptions.create({"customerId": "...", "planId": plan["id"]})
    # Card (Paystack checkout — needs email, returns checkoutRedirectUrl)::
    charge = vectapay.subscriptions.initiate_charge(sub["subscription"]["id"], {
        "method": "card", "email": "buyer@example.com",
        "returnUrl": "https://shop.example.com/return",
    })
    # Mobile money (STK prompt — needs phone)::
    charge = vectapay.subscriptions.initiate_charge(sub["subscription"]["id"], {
        "method": "mobile_money", "phone": "254712345678",
    })

Settle from the ``subscription.charge_succeeded`` / ``subscription.charge_failed``
webhooks — ``charge_status()`` is a throttled manual lookup, not a poll target.
"""

from __future__ import annotations

from typing import Any, Dict, Optional, TypedDict

from ..core import HttpClient, build_query_string, compact

__all__ = ["SubscriptionsResource"]


class SubscriptionsResource:
    """Recurring billing — plans, customer subscriptions, per-period charges."""

    def __init__(self, http: HttpClient) -> None:
        self._http = http

    def overview(self) -> Dict[str, Any]:
        """Operations overview — counts, MRR, next due charge."""
        return self._http.request_with_retry("GET", "/subscriptions/overview")

    def list_attempts(self, params: Optional[Dict[str, Any]] = None) -> Dict[str, Any]:
        """Paginated charge attempts across subscriptions."""
        return self._http.request_with_retry(
            "GET", f"/subscriptions/attempts{build_query_string(params)}"
        )

    def analytics(self) -> Dict[str, Any]:
        """Revenue analytics — MRR, churn, retry recovery, failure reasons."""
        return self._http.request_with_retry("GET", "/subscriptions/analytics")

    def audit(self, params: Optional[Dict[str, Any]] = None) -> Dict[str, Any]:
        """Audit feed — every subscription action with actor + outcome."""
        return self._http.request_with_retry(
            "GET", f"/subscriptions/audit{build_query_string(params)}"
        )

    def list_plans(self, params: Optional[Dict[str, Any]] = None) -> Any:
        """Lists merchant plans, optionally filtered by draft/active/archived."""
        return self._http.request_with_retry(
            "GET", f"/subscriptions/plans{build_query_string(params)}"
        )

    def create_plan(self, request: Dict[str, Any]) -> Dict[str, Any]:
        """Creates a merchant plan — one offering customers can subscribe to."""
        return self._http.request_with_retry("POST", "/subscriptions/plans", dict(request))

    def update_plan(self, plan_id: str, request: Dict[str, Any]) -> Dict[str, Any]:
        """Updates a merchant plan (code, pricing, retry policy, flags)."""
        return self._http.request_with_retry(
            "PATCH", f"/subscriptions/plans/{plan_id}", dict(request)
        )

    def list(self, params: Optional[Dict[str, Any]] = None) -> Dict[str, Any]:
        """Lists customer subscriptions with cursor pagination + filters."""
        return self._http.request_with_retry(
            "GET", f"/subscriptions{build_query_string(params)}"
        )

    def activity(self, subscription_id: str) -> Dict[str, Any]:
        """Subscription timeline — record plus recent events + charge attempts."""
        return self._http.request_with_retry(
            "GET", f"/subscriptions/{subscription_id}/activity"
        )

    def get(self, subscription_id: str) -> Dict[str, Any]:
        """Reads one customer subscription."""
        return self._http.request_with_retry("GET", f"/subscriptions/{subscription_id}")

    def create(self, request: Dict[str, Any]) -> Dict[str, Any]:
        """Puts a customer on a plan (or on inline amount/interval pricing)."""
        return self._http.request_with_retry("POST", "/subscriptions", dict(request))

    def repair(self, request: Dict[str, Any]) -> Dict[str, Any]:
        """Runs an operator repair pass (queue due attempts, recover stuck ones)."""
        return self._http.request_with_retry("POST", "/subscriptions/repair", dict(request))

    def pause(
        self, subscription_id: str, request: Optional[Dict[str, Any]] = None
    ) -> Dict[str, Any]:
        """Pauses billing — nothing is charged while paused."""
        return self._http.request_with_retry(
            "POST", f"/subscriptions/{subscription_id}/pause", dict(request or {})
        )

    def resume(
        self, subscription_id: str, request: Optional[Dict[str, Any]] = None
    ) -> Dict[str, Any]:
        """Resumes a paused subscription."""
        return self._http.request_with_retry(
            "POST", f"/subscriptions/{subscription_id}/resume", dict(request or {})
        )

    def cancel(
        self, subscription_id: str, request: Optional[Dict[str, Any]] = None
    ) -> Dict[str, Any]:
        """Cancels now, or at period end with cancelAtPeriodEnd=True."""
        return self._http.request_with_retry(
            "POST", f"/subscriptions/{subscription_id}/cancel", dict(request or {})
        )

    def change_plan(self, subscription_id: str, request: Dict[str, Any]) -> Dict[str, Any]:
        """Moves a subscription to another plan.

        The change takes effect at the next billing boundary; there is no mid-period
        proration and no credit is issued.
        """
        return self._http.request_with_retry(
            "POST", f"/subscriptions/{subscription_id}/change-plan", dict(request)
        )

    def change_billing_date(
        self, subscription_id: str, request: Dict[str, Any]
    ) -> Dict[str, Any]:
        """Moves the next billing date (reschedules the pending charge attempt)."""
        return self._http.request_with_retry(
            "POST", f"/subscriptions/{subscription_id}/change-billing-date", dict(request)
        )

    def enable_standing_order(
        self, subscription_id: str, request: Dict[str, Any]
    ) -> Dict[str, Any]:
        """Registers an M-Pesa Ratiba standing order (M-Pesa accounts only)."""
        return self._http.request_with_retry(
            "POST", f"/subscriptions/{subscription_id}/standing-order", dict(request)
        )

    def schedule_end(
        self, subscription_id: str, request: Dict[str, Any]
    ) -> Dict[str, Any]:
        """Schedules a future end date (max 2 years out)."""
        return self._http.request_with_retry(
            "POST", f"/subscriptions/{subscription_id}/schedule-end", dict(request)
        )

    def clear_end(
        self, subscription_id: str, request: Optional[Dict[str, Any]] = None
    ) -> Dict[str, Any]:
        """Clears a previously scheduled end date."""
        return self._http.request_with_retry(
            "POST", f"/subscriptions/{subscription_id}/clear-end", dict(request or {})
        )

    def retry_charge(self, subscription_id: str, request: Dict[str, Any]) -> Dict[str, Any]:
        """Queues an operator retry for the current billing period."""
        return self._http.request_with_retry(
            "POST", f"/subscriptions/{subscription_id}/retry-charge", dict(request)
        )

    def initiate_charge(
        self, subscription_id: str, request: Dict[str, Any]
    ) -> Dict[str, Any]:
        """Charges one billing period — card (email, checkoutRedirectUrl) or
        mobile_money (phone, STK prompt). Settle from webhooks; do not poll."""
        return self._http.request_with_retry(
            "POST", f"/subscriptions/{subscription_id}/initiate-charge", dict(request)
        )

    def charge_status(self, subscription_id: str, checkout_request_id: str) -> Dict[str, Any]:
        """One-off throttled status lookup - a support tool, not a poll target."""
        query = build_query_string({"checkoutRequestId": checkout_request_id})
        return self._http.request_with_retry(
            "GET",
            "/subscriptions/" + subscription_id + "/charge-status" + query,
        )

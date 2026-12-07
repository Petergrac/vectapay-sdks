using System.Runtime.Serialization;

namespace VectaPay.Sdk.Models;

/// <summary>The canonical outbox/webhook event catalogue. Past tense throughout: an event names something that already happened.</summary>
public enum PlatformEventType
{
    [EnumMember(Value = "payment.initiated")] PaymentInitiated,
    [EnumMember(Value = "payment.pending")] PaymentPending,
    [EnumMember(Value = "payment.succeeded")] PaymentSucceeded,
    [EnumMember(Value = "payment.failed")] PaymentFailed,
    [EnumMember(Value = "payment.cancelled")] PaymentCancelled,
    [EnumMember(Value = "payment.expired")] PaymentExpired,
    [EnumMember(Value = "payment.reversed")] PaymentReversed,
    [EnumMember(Value = "payment.refunded")] PaymentRefunded,
    [EnumMember(Value = "payment.disputed")] PaymentDisputed,
    [EnumMember(Value = "payment.late_success")] PaymentLateSuccess,

    [EnumMember(Value = "expected_payment.settled")] ExpectedPaymentSettled,

    [EnumMember(Value = "payout.queued")] PayoutQueued,
    [EnumMember(Value = "payout.approved")] PayoutApproved,
    [EnumMember(Value = "payout.sent")] PayoutSent,
    [EnumMember(Value = "payout.completed")] PayoutCompleted,
    [EnumMember(Value = "payout.failed")] PayoutFailed,

    [EnumMember(Value = "subscription.created")] SubscriptionCreated,
    [EnumMember(Value = "subscription.activated")] SubscriptionActivated,
    [EnumMember(Value = "subscription.charge_succeeded")] SubscriptionChargeSucceeded,
    [EnumMember(Value = "subscription.charge_failed")] SubscriptionChargeFailed,
    [EnumMember(Value = "subscription.retry_scheduled")] SubscriptionRetryScheduled,
    [EnumMember(Value = "subscription.dunning_started")] SubscriptionDunningStarted,
    [EnumMember(Value = "subscription.dunning_exhausted")] SubscriptionDunningExhausted,
    [EnumMember(Value = "subscription.paused")] SubscriptionPaused,
    [EnumMember(Value = "subscription.resumed")] SubscriptionResumed,
    [EnumMember(Value = "subscription.canceled")] SubscriptionCanceled,
    [EnumMember(Value = "subscription.expired")] SubscriptionExpired,
    [EnumMember(Value = "subscription.initiated")] SubscriptionInitiated,
    [EnumMember(Value = "subscription.plan_changed")] SubscriptionPlanChanged,
    [EnumMember(Value = "subscription.billing_date_changed")] SubscriptionBillingDateChanged,
    [EnumMember(Value = "subscription.end_scheduled")] SubscriptionEndScheduled,
    [EnumMember(Value = "subscription.end_cleared")] SubscriptionEndCleared,
    [EnumMember(Value = "subscription.standing_order_rejected")] SubscriptionStandingOrderRejected,

    [EnumMember(Value = "provider_account.connected")] ProviderAccountConnected,
    [EnumMember(Value = "provider_account.failing")] ProviderAccountFailing,
    [EnumMember(Value = "balance.low")] BalanceLow,

    [EnumMember(Value = "billing.renewal_notice")] BillingRenewalNotice,
    [EnumMember(Value = "billing.past_due_notice")] BillingPastDueNotice,

    [EnumMember(Value = "business.status_changed")] BusinessStatusChanged,
}

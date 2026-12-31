using System.Runtime.Serialization;

namespace VectaPay.Sdk.Models;

public enum PublicPaymentStatus
{
    [EnumMember(Value = "INITIATED")] Initiated,
    [EnumMember(Value = "SUCCESS")] Success,
    [EnumMember(Value = "PENDING")] Pending,
    [EnumMember(Value = "FAILED")] Failed,
    [EnumMember(Value = "CANCELLED")] Cancelled,
}

public enum ProviderEnvironment
{
    [EnumMember(Value = "SANDBOX")] Sandbox,
    [EnumMember(Value = "PRODUCTION")] Production,
}

public enum PaymentType
{
    [EnumMember(Value = "STK_PUSH")] StkPush,
    [EnumMember(Value = "C2B_PAYBILL")] C2BPaybill,
    [EnumMember(Value = "C2B_TILL")] C2BTill,
    [EnumMember(Value = "B2C")] B2C,
}

public enum ReconciliationStatus
{
    [EnumMember(Value = "MATCHED")] Matched,
    [EnumMember(Value = "UNMATCHED")] Unmatched,
    [EnumMember(Value = "DISPUTED")] Disputed,
    [EnumMember(Value = "REFUNDED")] Refunded,
}

public enum DisputeStatus
{
    [EnumMember(Value = "OPEN")] Open,
    [EnumMember(Value = "RESOLVED")] Resolved,
}

public enum ExpectedPaymentStatus
{
    [EnumMember(Value = "OPEN")] Open,
    [EnumMember(Value = "SETTLED")] Settled,
    [EnumMember(Value = "CANCELLED")] Cancelled,
}

/// <summary>Daraja B2C command — which account the payout is drawn from and how it's reported.</summary>
public enum B2CCommandId
{
    [EnumMember(Value = "SalaryPayment")] SalaryPayment,
    [EnumMember(Value = "BusinessPayment")] BusinessPayment,
    [EnumMember(Value = "PromotionPayment")] PromotionPayment,
}

public enum ScheduledPayoutBatchSource
{
    [EnumMember(Value = "BULK_CSV")] BulkCsv,
    [EnumMember(Value = "SINGLE")] Single,
}

public enum ScheduledPayoutBatchStatus
{
    [EnumMember(Value = "APPROVAL_PENDING")] ApprovalPending,
    [EnumMember(Value = "SCHEDULED")] Scheduled,
    [EnumMember(Value = "BLOCKED")] Blocked,
    [EnumMember(Value = "CANCELLED")] Cancelled,
    [EnumMember(Value = "RELEASED")] Released,
}

public enum ScheduledPayoutItemStatus
{
    [EnumMember(Value = "SCHEDULED")] Scheduled,
    [EnumMember(Value = "CANCELLED")] Cancelled,
    [EnumMember(Value = "RELEASED")] Released,
}

public enum PayoutApprovalRequestStatus
{
    [EnumMember(Value = "PENDING")] Pending,
    [EnumMember(Value = "APPROVED")] Approved,
    [EnumMember(Value = "REJECTED")] Rejected,
    [EnumMember(Value = "EXPIRED")] Expired,
    [EnumMember(Value = "CANCELLED")] Cancelled,
}

public enum ScheduledPayoutBatchActionKind
{
    [EnumMember(Value = "CANCELLED")] Cancelled,
    [EnumMember(Value = "APPROVAL_RESENT")] ApprovalResent,
    [EnumMember(Value = "RESTORED")] Restored,
    [EnumMember(Value = "REFRESHED")] Refreshed,
    [EnumMember(Value = "EXECUTED_NOW")] ExecutedNow,
}

/// <summary>Where a cached-lookup response's data came from.</summary>
public enum BalanceSource
{
    [EnumMember(Value = "CACHE")] Cache,
    [EnumMember(Value = "DARAJA")] Daraja,
}

/// <summary>Where a status-query response's data came from.</summary>
public enum StatusQuerySource
{
    [EnumMember(Value = "DATABASE")] Database,
    [EnumMember(Value = "LIVE")] Live,
}

public enum WebhookDeliveryStatus
{
    [EnumMember(Value = "pending")] Pending,
    [EnumMember(Value = "delivered")] Delivered,
    [EnumMember(Value = "failed")] Failed,
}

public enum PaymentRelationType
{
    [EnumMember(Value = "REFUND")] Refund,
    [EnumMember(Value = "DISPUTE")] Dispute,
}

public enum PaymentRelationDirection
{
    [EnumMember(Value = "OUTGOING")] Outgoing,
    [EnumMember(Value = "INCOMING")] Incoming,
}

/// <summary>Direction of a webhook's underlying payment: <c>Inbound</c> = money in (collection), <c>Outbound</c> = money out (payout).</summary>
public enum PaymentDirection
{
    [EnumMember(Value = "inbound")] Inbound,
    [EnumMember(Value = "outbound")] Outbound,
}

/// <summary>A bulk-payout CSV row field, used to point at which column a validation issue belongs to.</summary>
public enum BulkB2CPreviewFieldKey
{
    [EnumMember(Value = "phone_number")] PhoneNumber,
    [EnumMember(Value = "amount")] Amount,
    [EnumMember(Value = "remarks")] Remarks,
    [EnumMember(Value = "occasion")] Occasion,
    [EnumMember(Value = "row")] Row,
    [EnumMember(Value = "header")] Header,
}

public enum ResourceActionVariant
{
    [EnumMember(Value = "default")] Default,
    [EnumMember(Value = "destructive")] Destructive,
}

public enum BalanceHistoryGranularity
{
    [EnumMember(Value = "snapshot")] Snapshot,
    [EnumMember(Value = "day")] Day,
}

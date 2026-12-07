using System.Runtime.Serialization;

namespace VectaPay.Sdk.Models;

/// <summary>One failure taxonomy across every provider — mirrors the backend's <c>FailureCode</c> enum.</summary>
public enum FailureCode
{
    [EnumMember(Value = "CUSTOMER_CANCELLED")] CustomerCancelled,
    [EnumMember(Value = "CUSTOMER_TIMEOUT")] CustomerTimeout,
    [EnumMember(Value = "INSUFFICIENT_FUNDS")] InsufficientFunds,
    [EnumMember(Value = "INVALID_ACCOUNT")] InvalidAccount,
    [EnumMember(Value = "INVALID_AMOUNT")] InvalidAmount,
    [EnumMember(Value = "LIMIT_EXCEEDED")] LimitExceeded,
    [EnumMember(Value = "DUPLICATE_PAYMENT")] DuplicatePayment,
    [EnumMember(Value = "PROVIDER_UNAVAILABLE")] ProviderUnavailable,
    [EnumMember(Value = "PROVIDER_REJECTED")] ProviderRejected,
    [EnumMember(Value = "AUTHENTICATION_FAILED")] AuthenticationFailed,
    [EnumMember(Value = "NETWORK_TIMEOUT")] NetworkTimeout,
    [EnumMember(Value = "UNKNOWN")] Unknown,
}

using System.Text.Json;
using VectaPay.Sdk.Models;

namespace VectaPay.Sdk.Resources;

public sealed record CollectPaymentCustomer
{
    /// <summary>Kenyan mobile number (254…) — mobile-money push.</summary>
    public string? Phone { get; init; }
    /// <summary>Customer email — Paystack hosted checkout.</summary>
    public string? Email { get; init; }

    public CollectPaymentCustomer() { }

    public CollectPaymentCustomer(string phone) => Phone = phone;

    public static CollectPaymentCustomer FromEmail(string email) =>
        new() { Email = email };
}

public sealed record CollectPaymentRequest
{
    /// <summary>One of Phone (mobile money) or Email (Paystack checkout).
    /// When both are set, Phone wins.</summary>
    public required CollectPaymentCustomer Customer { get; init; }
    public required MoneyInput Amount { get; init; }

    /// <summary>Shown to the customer on the payment prompt and their statement — your order/invoice number.</summary>
    public required string Reference { get; init; }
    public required string Description { get; init; }
    public string? ProviderAccountId { get; init; }
    /// <summary>Where Paystack returns the browser after a hosted checkout.</summary>
    public string? ReturnUrl { get; init; }
    public string? IdempotencyKey { get; init; }
    public Dictionary<string, object?>? Metadata { get; init; }
}

public sealed record ProviderAccountUsed
{
    public required string Id { get; init; }
    public required string Name { get; init; }
    public required string Environment { get; init; }
}

public sealed record CollectPaymentData
{
    public string? MerchantRequestId { get; init; }
    public string? CheckoutRequestId { get; init; }
    public required string PaymentId { get; init; }
    public required PublicPaymentStatus Status { get; init; }
    public required ProviderAccountUsed ProviderAccountUsed { get; init; }
    /// <summary>Set for the Paystack hosted-checkout path — send the browser here.</summary>
    public string? CheckoutRedirectUrl { get; init; }
}

public sealed record CollectPaymentResult
{
    public required bool Success { get; init; }
    public required string Message { get; init; }
    public required CollectPaymentData Data { get; init; }
}

public sealed record ListPaymentsParams
{
    public PublicPaymentStatus? Status { get; init; }
    public string? PhoneNumber { get; init; }
    public string? AccountNumber { get; init; }
    public string? ProviderAccountId { get; init; }
    public string? StartDate { get; init; }
    public string? EndDate { get; init; }
    public decimal? MinAmount { get; init; }
    public decimal? MaxAmount { get; init; }
    public int? Page { get; init; }
    public int? Limit { get; init; }
}

public sealed record PaymentStatusSnapshot
{
    public required PublicPaymentStatus Status { get; init; }
    public string? MpesaReceiptNumber { get; init; }
    public required string CreatedAt { get; init; }
    public required string UpdatedAt { get; init; }
}

public sealed record RefundPaymentRequest
{
    /// <summary>Omit to refund the full remaining balance.</summary>
    public MoneyInput? Amount { get; init; }
    public string? Reason { get; init; }
}

/// <summary>Collect, list, refund, and check the status of payments.</summary>
public sealed class PaymentsResource
{
    private readonly VectaPayHttpTransport _http;

    internal PaymentsResource(VectaPayHttpTransport http) => _http = http;

    /// <summary>Collects a payment on either rail — Customer.Phone sends a mobile-money prompt, Customer.Email (no phone) opens a Paystack hosted checkout returning CheckoutRedirectUrl. A successful response means the prompt was sent or the checkout was created — not that the customer has paid.</summary>
    public Task<CollectPaymentResult> CollectAsync(CollectPaymentRequest request, CancellationToken cancellationToken = default)
    {
        if (string.IsNullOrWhiteSpace(request.Customer.Phone)
            && string.IsNullOrWhiteSpace(request.Customer.Email))
            throw new ArgumentException(
                "collect() requires Customer.Phone (mobile money) or Customer.Email (Paystack checkout)",
                nameof(request));
        var body = new Dictionary<string, object?>
        {
            ["phone"] = request.Customer.Phone,
            ["email"] = request.Customer.Email,
            ["amount"] = Money.ToMajorUnitNumber(request.Amount),
            ["accountNumber"] = request.Reference,
            ["description"] = request.Description,
            ["returnUrl"] = request.ReturnUrl,
            ["providerAccountId"] = request.ProviderAccountId,
            ["idempotencyKey"] = request.IdempotencyKey,
            ["requestMetadata"] = request.Metadata,
        };
        return _http.RequestWithRetryAsync<CollectPaymentResult>(HttpMethod.Post, "/payments/collect", body, cancellationToken);
    }

    public Task<PaymentDetailsResponse> GetAsync(string paymentId, CancellationToken cancellationToken = default) =>
        _http.RequestWithRetryAsync<PaymentDetailsResponse>(HttpMethod.Get, $"/payments/{paymentId}", null, cancellationToken);

    public Task<PaymentStatusSnapshot> StatusAsync(string paymentId, CancellationToken cancellationToken = default) =>
        _http.RequestWithRetryAsync<PaymentStatusSnapshot>(HttpMethod.Get, $"/payments/{paymentId}/status", null, cancellationToken);

    /// <summary>Live status query by provider payment reference (STK checkout id, Paystack reference, Airtel transaction id).</summary>
    public Task<PaymentStatusQueryResponseDto> StatusByCheckoutRequestIdAsync(string checkoutRequestId, CancellationToken cancellationToken = default) =>
        _http.RequestWithRetryAsync<PaymentStatusQueryResponseDto>(
            HttpMethod.Get,
            $"/payments/status-query/{Uri.EscapeDataString(checkoutRequestId)}",
            null,
            cancellationToken);

    public Task<PaginatedPaymentsDto> ListAsync(ListPaymentsParams? parameters = null, CancellationToken cancellationToken = default) =>
        _http.RequestWithRetryAsync<PaginatedPaymentsDto>(HttpMethod.Get, $"/payments{QueryString.Build(parameters)}", null, cancellationToken);

    /// <summary>Iterates every payment matching <paramref name="parameters"/>, fetching pages as needed.</summary>
    public IAsyncEnumerable<PaymentResponseDto> ListIterator(ListPaymentsParams? parameters = null, CancellationToken cancellationToken = default)
    {
        var basis = parameters ?? new ListPaymentsParams();
        return Pagination.IterateOffsetPagesAsync<PaymentResponseDto>(
            async page =>
            {
                var result = await ListAsync(basis with { Page = page }, cancellationToken).ConfigureAwait(false);
                return new OffsetPage<PaymentResponseDto>(result.Data, result.Pagination);
            },
            startPage: 1,
            cancellationToken);
    }

    public Task<IReadOnlyList<PaymentResponseDto>> RecentAsync(CancellationToken cancellationToken = default) =>
        _http.RequestWithRetryAsync<IReadOnlyList<PaymentResponseDto>>(HttpMethod.Get, "/payments/recent", null, cancellationToken);

    public Task<PaymentSummaryDto> SummaryAsync(CancellationToken cancellationToken = default) =>
        _http.RequestWithRetryAsync<PaymentSummaryDto>(HttpMethod.Get, "/payments/summary", null, cancellationToken);

    public Task<PaymentResponseDto> RefundAsync(string paymentId, RefundPaymentRequest? request = null, CancellationToken cancellationToken = default)
    {
        request ??= new RefundPaymentRequest();
        var body = new Dictionary<string, object?>
        {
            ["amount"] = request.Amount is not null ? Money.ToMajorUnitNumber(request.Amount) : null,
            ["reason"] = request.Reason,
        };
        return _http.RequestWithRetryAsync<PaymentResponseDto>(HttpMethod.Post, $"/payments/{paymentId}/refund", body, cancellationToken);
    }

    public Task<SuccessResult> RetryWebhookAsync(string paymentId, CancellationToken cancellationToken = default) =>
        _http.RequestWithRetryAsync<SuccessResult>(HttpMethod.Post, $"/payments/{paymentId}/retry-webhook", null, cancellationToken);

    public Task<JsonElement> WebhookDeliveriesAsync(string paymentId, CancellationToken cancellationToken = default) =>
        _http.RequestWithRetryAsync<JsonElement>(HttpMethod.Get, $"/payments/{paymentId}/webhooks", null, cancellationToken);
}

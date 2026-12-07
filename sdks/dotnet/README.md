# VectaPay.Sdk (.NET SDK)

Official .NET SDK for [VectaPay](https://vectapay.co.ke) — collect mobile money payments, send
payouts, and read analytics/reconciliation data across M-Pesa, Airtel Money, and Paystack.

Zero external dependencies — built entirely on the .NET base class library
(`System.Net.Http.HttpClient`, `System.Text.Json`, `System.Security.Cryptography`). Targets
`net8.0`.

Source and issues: <https://github.com/Petergrac/vectapay-sdks>.

## Install

There is no NuGet package published yet — reference the project directly from a local checkout,
or add it as a Git submodule:

```bash
dotnet add reference path/to/sdks/dotnet/VectaPay.Sdk/VectaPay.Sdk.csproj
```

## Quickstart

```csharp
using VectaPay.Sdk;

var vectapay = new VectaPayClient(new VectaPayClientConfig
{
    ApiKey = Environment.GetEnvironmentVariable("VECTAPAY_API_KEY")!,
});

var payment = await vectapay.Payments.CollectAsync(new CollectPaymentRequest
{
    Customer = new CollectPaymentCustomer("254712345678"),
    Amount = Money.Of(50000), // KES 500.00 — Money.Of takes integer minor units (cents)
    Reference = "INV-001",
    Description = "Payment for invoice INV-001",
});

Console.WriteLine(payment.Data.Status);
// PublicPaymentStatus.Pending — a successful response means the prompt was sent, not that the
// customer has paid. Listen for the `payment.succeeded` webhook to confirm payment.
```

## Verifying webhooks

```csharp
var webhooks = new WebhookHandler(Environment.GetEnvironmentVariable("VECTAPAY_WEBHOOK_SECRET")!);

// rawBody must be the exact bytes/string VectaPay sent — don't re-serialize a parsed object.
var isValid = webhooks.VerifySignature(rawBody, request.Headers["X-Signature"]);

var evt = webhooks.ParseEvent(rawBody, request.Headers["X-Signature"]); // throws WebhookSignatureException if invalid
```

## What this SDK covers

`Payments`, `ExpectedPayments`, `Payouts`, `Analytics`, `Reconciliation`, `Disputes`, `EventLog`,
and `Subscriptions` — the eight resource namespaces reachable with an API key today. Customers,
Payment Links, webhook configuration, provider account management, billing, and exports are
dashboard-session-only on the backend right now and aren't wrapped here — see
`apps/backend/src/modules/payments/providers/` for the current per-provider
capability declarations.

## Development

```bash
dotnet build VectaPay.Sdk/VectaPay.Sdk.csproj
dotnet run --project VectaPay.Sdk.SmokeTest   # exercises phone formatting, money conversion,
                                                # and webhook signature verification end to end
```

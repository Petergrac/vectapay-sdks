// Smoke test for the VectaPay .NET SDK. Pure logic, no network calls — verifies phone-number
// normalization, the minor-unit <-> major-unit money conversion, and (most importantly) the webhook
// HMAC-SHA256 signature verification against an independently-computed signature.

using System.Security.Cryptography;
using System.Text;
using VectaPay.Sdk;
using VectaPay.Sdk.Models;

var failures = 0;

void Check(string name, Action body)
{
    try
    {
        body();
        Console.WriteLine($"  [PASS] {name}");
    }
    catch (Exception ex)
    {
        failures++;
        Console.WriteLine($"  [FAIL] {name}: {ex.Message}");
    }
}

void Assert(bool condition, string message)
{
    if (!condition) throw new InvalidOperationException($"assertion failed: {message}");
}

Console.WriteLine("== VectaPay .NET SDK smoke test ==");

// ---------------------------------------------------------------------------------------------
Console.WriteLine();
Console.WriteLine("-- Phone number formatting --");

Check("0712345678 -> 254712345678", () =>
    Assert(Utils.FormatPhoneNumber("0712345678") == "254712345678", "leading-zero form"));

Check("+254712345678 -> 254712345678", () =>
    Assert(Utils.FormatPhoneNumber("+254712345678") == "254712345678", "plus-prefixed form"));

Check("712345678 -> 254712345678", () =>
    Assert(Utils.FormatPhoneNumber("712345678") == "254712345678", "short form"));

Check("254712345678 -> 254712345678", () =>
    Assert(Utils.FormatPhoneNumber("254712345678") == "254712345678", "already-normalized form"));

Check("0112345678 (Airtel-range 01) -> 254112345678", () =>
    Assert(Utils.FormatPhoneNumber("0112345678") == "254112345678", "01-prefixed form"));

Check("invalid phone number throws", () =>
{
    var threw = false;
    try { Utils.FormatPhoneNumber("12345"); }
    catch (ArgumentException) { threw = true; }
    Assert(threw, "expected ArgumentException for an unrecognized number");
});

// ---------------------------------------------------------------------------------------------
Console.WriteLine();
Console.WriteLine("-- Money conversion round-trip --");

Check("Money.Of(50000) is 50000/KES", () =>
{
    var money = Money.Of(50000);
    Assert(money.Amount == "50000", "amount string");
    Assert(money.Currency == "KES", "currency default");
});

Check("Money.Of(50000) -> 500.00m major units", () =>
{
    var major = Money.ToMajorUnitNumber(Money.Of(50000));
    Assert(major == 500.00m, $"expected 500.00, got {major}");
    Assert(major.GetType() == typeof(decimal), "must be System.Decimal, never double/float");
});

Check("Money.Of(\"123450\") -> 1234.50m major units", () =>
{
    var major = Money.ToMajorUnitNumber(Money.Of("123450"));
    Assert(major == 1234.50m, $"expected 1234.50, got {major}");
});

Check("non-integer amount string throws", () =>
{
    var threw = false;
    try { Money.ToMajorUnitNumber(new MoneyInput("12.50", "KES")); }
    catch (ArgumentException) { threw = true; }
    Assert(threw, "expected ArgumentException for a non-integer minor-units string");
});

Check("ValidateAmount accepts the KES 10-150,000 boundary inclusive", () =>
{
    Utils.ValidateAmount(Money.Of(1000)); // KES 10.00 exactly
    Utils.ValidateAmount(Money.Of(15_000_000)); // KES 150,000.00 exactly
});

Check("ValidateAmount rejects below KES 10", () =>
{
    var threw = false;
    try { Utils.ValidateAmount(Money.Of(999)); } // KES 9.99
    catch (ArgumentException) { threw = true; }
    Assert(threw, "expected ArgumentException below the minimum");
});

Check("ValidateAmount rejects above KES 150,000", () =>
{
    var threw = false;
    try { Utils.ValidateAmount(Money.Of(15_000_001)); } // KES 150,000.01
    catch (ArgumentException) { threw = true; }
    Assert(threw, "expected ArgumentException above the maximum");
});

// ---------------------------------------------------------------------------------------------
Console.WriteLine();
Console.WriteLine("-- Enum wire-format round trip --");

Check("ProviderEnvironment.Sandbox <-> \"SANDBOX\"", () =>
{
    var json = System.Text.Json.JsonSerializer.Serialize(ProviderEnvironment.Sandbox, JsonDefaults.Options);
    Assert(json == "\"SANDBOX\"", $"expected \"SANDBOX\", got {json}");
    var roundTripped = System.Text.Json.JsonSerializer.Deserialize<ProviderEnvironment>(json, JsonDefaults.Options);
    Assert(roundTripped == ProviderEnvironment.Sandbox, "round trip must equal original value");
});

Check("FailureCode.InsufficientFunds <-> \"INSUFFICIENT_FUNDS\"", () =>
{
    var json = System.Text.Json.JsonSerializer.Serialize(FailureCode.InsufficientFunds, JsonDefaults.Options);
    Assert(json == "\"INSUFFICIENT_FUNDS\"", $"expected \"INSUFFICIENT_FUNDS\", got {json}");
});

Check("PlatformEventType.PaymentSucceeded <-> \"payment.succeeded\"", () =>
{
    var json = System.Text.Json.JsonSerializer.Serialize(PlatformEventType.PaymentSucceeded, JsonDefaults.Options);
    Assert(json == "\"payment.succeeded\"", $"expected \"payment.succeeded\", got {json}");
});

// ---------------------------------------------------------------------------------------------
Console.WriteLine();
Console.WriteLine("-- Webhook signature verification (the part most likely to have a subtle bug) --");

const string webhookSecret = "whsec_test_TOTALLYSECRET123";
const string wrongSecret = "whsec_test_WRONGSECRET456";

const string successPayload = """
{"id":"evt_test_success_1","type":"payment.succeeded","createdAt":"2026-08-26T10:00:00Z","data":{"paymentId":"pay_abc123","status":"SUCCESS","direction":"inbound","amount":{"amount":"50000","currency":"KES","formatted":"KES 500.00"},"method":"STK_PUSH","provider":"MPESA","reference":"INV-001","customer":{"phone":"254712345678","email":null},"completedAt":"2026-08-26T10:00:05Z","failure":null,"metadata":{"orderId":"ORD-1"},"providerDetails":{"receiptNumber":"QAB1234XYZ"}},"test":true,"manualRetry":false}
""";

const string failedPayload = """
{"id":"evt_test_failed_1","type":"payment.failed","createdAt":"2026-08-26T11:00:00Z","data":{"paymentId":"pay_def456","status":"FAILED","direction":"inbound","amount":{"amount":"20000","currency":"KES","formatted":"KES 200.00"},"method":"STK_PUSH","provider":"MPESA","reference":"INV-002","customer":{"phone":"254733445566","email":null},"completedAt":null,"failure":{"code":"INSUFFICIENT_FUNDS","message":"The customer does not have enough funds."},"metadata":null,"providerDetails":null},"test":true,"manualRetry":false}
""";

// Independently compute the signature the same way the backend would, using HMACSHA256 directly —
// this is deliberately NOT calling into WebhookHandler's own hashing code, so it actually validates
// the SDK's verifier against a signature it did not produce itself.
string ComputeSignature(string payload, string secret)
{
    using var hmac = new HMACSHA256(Encoding.UTF8.GetBytes(secret));
    var hash = hmac.ComputeHash(Encoding.UTF8.GetBytes(payload));
    return "v1=" + Convert.ToHexString(hash).ToLowerInvariant();
}

var successSignature = ComputeSignature(successPayload, webhookSecret);
var failedSignature = ComputeSignature(failedPayload, webhookSecret);
Console.WriteLine($"  computed signature: {successSignature}");

var handler = new WebhookHandler(webhookSecret);

Check("VerifySignature accepts a correctly-signed payload", () =>
    Assert(handler.VerifySignature(successPayload, successSignature), "expected true for a valid signature"));

Check("VerifySignature rejects a tampered payload", () =>
{
    var tampered = successPayload.Replace("\"50000\"", "\"99999\"");
    Assert(!handler.VerifySignature(tampered, successSignature), "expected false once the payload no longer matches the signature");
});

Check("VerifySignature rejects the right payload signed with the wrong secret", () =>
{
    var wrongHandler = new WebhookHandler(wrongSecret);
    Assert(!wrongHandler.VerifySignature(successPayload, successSignature), "expected false for a signature computed with a different secret");
});

Check("VerifySignature rejects a signature missing the v1= version prefix", () =>
{
    var bareHex = successSignature["v1=".Length..];
    Assert(!handler.VerifySignature(successPayload, bareHex), "expected false without the version prefix");
});

Check("VerifySignature rejects malformed hex", () =>
    Assert(!handler.VerifySignature(successPayload, "v1=not-valid-hex"), "expected false for non-hex signature content"));

Check("ParseEvent returns a fully-typed WebhookEvent for a payment.succeeded payload", () =>
{
    var evt = handler.ParseEvent(successPayload, successSignature);
    Assert(evt.Id == "evt_test_success_1", "id");
    Assert(evt.Type == PlatformEventType.PaymentSucceeded, "type");
    Assert(evt.Test == true, "test flag");
    Assert(evt.Data.PaymentId == "pay_abc123", "data.paymentId");
    Assert(evt.Data.Direction == PaymentDirection.Inbound, "data.direction");
    Assert(evt.Data.Amount.Amount == "50000", "data.amount.amount");
    Assert(evt.Data.Amount.Formatted == "KES 500.00", "data.amount.formatted");
    Assert(evt.Data.Customer.Phone == "254712345678", "data.customer.phone");
    Assert(evt.Data.Failure is null, "data.failure should be null on a success event");
});

Check("ParseEvent decodes a FailureCode enum member on a payment.failed payload", () =>
{
    var evt = handler.ParseEvent(failedPayload, failedSignature);
    Assert(evt.Type == PlatformEventType.PaymentFailed, "type");
    Assert(evt.Data.Failure is not null, "data.failure should be present on a failed event");
    Assert(evt.Data.Failure!.Code == FailureCode.InsufficientFunds, "data.failure.code");
    Assert(evt.Data.Failure!.Message == "The customer does not have enough funds.", "data.failure.message");
});

Check("ParseEvent throws WebhookSignatureException for an invalid signature", () =>
{
    var threw = false;
    try { handler.ParseEvent(successPayload, "v1=" + new string('0', 64)); }
    catch (WebhookSignatureException) { threw = true; }
    Assert(threw, "expected WebhookSignatureException");
});

// ---------------------------------------------------------------------------------------------
Console.WriteLine();
Console.WriteLine("-- Client construction --");

Check("VectaPayClient constructs and wires up all eight resources", () =>
{
    using var client = new VectaPayClient(new VectaPayClientConfig { ApiKey = "pk_test_smoketest" });
    Assert(client.Payments is not null, "Payments");
    Assert(client.ExpectedPayments is not null, "ExpectedPayments");
    Assert(client.Payouts is not null, "Payouts");
    Assert(client.Analytics is not null, "Analytics");
    Assert(client.Reconciliation is not null, "Reconciliation");
    Assert(client.Disputes is not null, "Disputes");
    Assert(client.EventLog is not null, "EventLog");
    Assert(client.Subscriptions is not null, "Subscriptions");
});

Check("VectaPayClient rejects an empty API key", () =>
{
    var threw = false;
    try { _ = new VectaPayClient(new VectaPayClientConfig { ApiKey = "" }); }
    catch (ArgumentException) { threw = true; }
    Assert(threw, "expected ArgumentException for an empty API key");
});

// ---------------------------------------------------------------------------------------------
Console.WriteLine();
if (failures > 0)
{
    Console.WriteLine($"{failures} check(s) FAILED.");
    return 1;
}

Console.WriteLine("All checks passed.");
return 0;

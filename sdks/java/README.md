# vectapay-sdk (Java SDK)

Official Java SDK for [VectaPay](https://vectapay.co.ke) — collect mobile money payments, send
payouts, and read analytics/reconciliation data across M-Pesa, Airtel Money, and Paystack.

Zero external dependencies — built entirely on the JDK (`java.net.http.HttpClient`,
`javax.crypto`, and a minimal hand-rolled JSON reader/writer scoped to exactly what this SDK
needs). Requires Java 17+; developed and verified against Java 21. Published on Maven Central as
`ke.co.vectapay:vectapay-sdk`.

Source and issues: <https://github.com/Petergrac/vectapay-sdks>.

## Install

Published on Maven Central:

```xml
<dependency>
  <groupId>ke.co.vectapay</groupId>
  <artifactId>vectapay-sdk</artifactId>
  <version>0.1.1</version>
</dependency>
```

For local development from this directory:

```bash
cd sdks/java
mvn install -Dgpg.skip   # installs ke.co.vectapay:vectapay-sdk:0.1.1 into your local ~/.m2 repository
```

## Quickstart

```java
import ke.co.vectapay.sdk.VectaPayClient;
import ke.co.vectapay.sdk.money.Money;
import ke.co.vectapay.sdk.resources.PaymentsResource.CollectPaymentRequest;
import ke.co.vectapay.sdk.transport.VectaPayClientConfig;

var vectapay = new VectaPayClient(VectaPayClientConfig.builder()
    .apiKey(System.getenv("VECTAPAY_API_KEY"))
    .build());

var payment = vectapay.payments.collect(CollectPaymentRequest.builder()
    .customerPhone("254712345678")
    .amount(Money.of(50000)) // KES 500.00 -- Money.of() takes integer minor units (cents)
    .reference("INV-001")
    .description("Payment for invoice INV-001")
    .build());

System.out.println(payment.data().status());
// PublicPaymentStatus.PENDING -- a successful response means the prompt was sent, not that the
// customer has paid. Listen for the `payment.succeeded` webhook to confirm payment.
```

## Verifying webhooks

```java
import ke.co.vectapay.sdk.webhooks.WebhookHandler;
import ke.co.vectapay.sdk.webhooks.WebhookEvent;

var webhooks = new WebhookHandler(System.getenv("VECTAPAY_WEBHOOK_SECRET"));

// rawBody must be the exact raw request body string VectaPay sent -- don't re-serialize a
// framework's already-parsed representation of it.
boolean isValid = webhooks.verifySignature(rawBody, signatureHeader);

WebhookEvent event = webhooks.parseEvent(rawBody, signatureHeader); // throws if invalid
```

## What this SDK covers

`payments`, `expectedPayments`, `payouts`, `analytics`, `reconciliation`, `disputes`, `eventLog`,
and `subscriptions` — the eight resource namespaces reachable with an API key today. Customers,
Payment Links, webhook configuration, provider account management, billing, and exports are
dashboard-session-only on the backend right now and aren't wrapped here — see
`apps/backend/src/modules/payments/providers/` for the current per-provider
capability declarations.

## Development

There is no Maven or Gradle available in every environment this was developed against, so it's
also verifiable with the JDK alone:

```bash
find src/main/java -name '*.java' > /tmp/sources.txt
javac -d out @/tmp/sources.txt

# Compile and run the smoke test (phone formatting, money conversion, and -- most importantly --
# an independently-computed webhook signature verified against the SDK's own verifier):
javac -cp out -d out smoketest/SmokeTest.java
java -cp out ke.co.vectapay.sdk.smoketest.SmokeTest
```

If you do have Maven installed, `mvn compile` / `mvn package` work the same way.

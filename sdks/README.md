# VectaPay server-side SDKs

Official SDKs for integrating VectaPay from a merchant's own backend. All four share the same
design — namespaced resources (`payments`, `payouts`, `analytics`, `reconciliation`, `disputes`,
`eventLog`, `subscriptions`), money as an explicit `{amount, currency}` object in minor units (never
a bare number),
typed errors, and a `WebhookHandler` for verifying signed webhook deliveries — ported faithfully
per language rather than auto-generated, so each one reads like it was written for that language.

Public read-only mirror: <https://github.com/Petergrac/vectapay-sdks>.

| Language | Location | Zero dependencies? |
| --- | --- | --- |
| TypeScript | [`sdks/nodejs`](./nodejs) — the primary SDK, named `@vectapay/sdk` | No — one runtime dependency, `@vectapay/contracts` |
| Python | [`sdks/python`](./python) | Yes — stdlib only (`urllib`, `hmac`, `json`) |
| Java | [`sdks/java`](./java) | Yes — JDK only (`java.net.http`, `javax.crypto`) |
| C#/.NET | [`sdks/dotnet`](./dotnet) | Yes — BCL only (`HttpClient`, `System.Text.Json`) |

The TypeScript SDK is published to npm as
[`@vectapay/sdk`](https://www.npmjs.com/package/@vectapay/sdk) — install it with
`npm install @vectapay/sdk` (it depends on `@vectapay/contracts`). The Python SDK is published to
PyPI as [`vectapay`](https://pypi.org/project/vectapay/) — install it with `pip install vectapay`.
The Java SDK is published to Maven Central as
[`ke.co.vectapay:vectapay-sdk`](https://central.sonatype.com/artifact/ke.co.vectapay/vectapay-sdk)
— add the dependency shown in its README. The .NET SDK is not in a package registry yet — see its
README for how to build and reference it from a local checkout.

## What's covered

All four wrap the same seven resources, because those are the only ones reachable with an API key
today — payments, payouts, analytics, reconciliation, disputes, eventLog, and subscriptions.
Customers, Payment Links, webhook configuration, provider account management, billing, and exports
are dashboard-session-only on the backend right now. See
`apps/backend/src/modules/payments/providers/` for the current per-provider
capability declarations, and `docs/plan/13-decision-log.md` (ADR-018) for how that scope
decision was made.

There's no Flutter/Dart SDK — a payments SDK embedded in a distributed mobile app puts the API key
in decompilable app code, which isn't a risk worth signing up for. If a mobile-facing SDK is
wanted later, it should wrap the public/checkout surface only (payment links, no secret key), not
mirror these four.

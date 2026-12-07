# SDK examples

One file per resource namespace, written the way an integrator would actually call the SDK.
`pnpm --filter @vectapay/sdk test` type-checks every file here against the SDK's real public API
(`tsc --noEmit`) — a method rename or a signature change breaks this build, the same way it would
break a real integration.

This only checks that the samples compile against the current types. It does not execute them
against a live Daraja/Airtel/Paystack sandbox — that verification is done by hand against real
sandbox credentials, not from CI.

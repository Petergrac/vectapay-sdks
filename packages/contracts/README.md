# @vectapay/contracts

Shared TypeScript API contracts and runtime enums used by the VectaPay web app, backend, and
[`@vectapay/sdk`](https://www.npmjs.com/package/@vectapay/sdk).

This package exists because the SDK depends on the same enums and DTO types the API uses. It is not
an integration surface of its own — use `@vectapay/sdk` to talk to VectaPay.

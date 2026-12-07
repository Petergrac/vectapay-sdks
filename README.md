# VectaPay SDKs

This repository is a generated, read-only mirror of the VectaPay SDK source. Changes are pushed
automatically from the private VectaPay monorepo; do not open pull requests here — any change is
overwritten on the next sync. Open an issue instead if something is wrong.

| SDK | Path | Package |
| --- | --- | --- |
| TypeScript | `sdks/nodejs` | `@vectapay/sdk` (npm) |
| Python | `sdks/python` | `vectapay` (PyPI) |
| Java | `sdks/java` | `ke.co.vectapay:vectapay-sdk` (Maven Central) |
| .NET | `sdks/dotnet` | `VectaPay.Sdk` (NuGet) |

`packages/contracts` is the shared TypeScript contracts package the Node SDK depends on.

## Building the TypeScript SDK

```bash
pnpm install
pnpm build
pnpm test
```

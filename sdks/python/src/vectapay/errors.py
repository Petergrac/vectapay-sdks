"""VectaPay SDK errors — one subclass per HTTP status family, dispatched by
`VectaPayError.from_response`.

`PermissionError` and `TimeoutError` intentionally share their names with Python builtins, to
match the TypeScript SDK's exception names 1:1. Importing them by name (`from vectapay.errors
import PermissionError`) shadows the builtin in that scope — import the module and reference
`errors.PermissionError`, or alias the import, if that matters to your code.
"""

from __future__ import annotations

import math
from typing import Any, List, Optional


class VectaPayError(Exception):
    """Base class for every error this SDK raises. `status_code` is `0` for errors where no HTTP
    response was received at all (see `NetworkError`)."""

    def __init__(self, message: str, status_code: int, response: Any = None) -> None:
        super().__init__(message)
        self.message = message
        self.status_code = status_code
        self.response = response

    @staticmethod
    def from_response(status_code: int, body: Any, retry_after: Optional[str] = None) -> "VectaPayError":
        message = body.get("message") if isinstance(body, dict) else None
        if not isinstance(message, str):
            message = f"Request failed with status {status_code}"

        if status_code in (400, 422):
            return ValidationError(message, status_code, body)
        if status_code == 401:
            return AuthenticationError(message, status_code, body)
        if status_code == 403:
            return PermissionError(message, status_code, body)
        if status_code == 404:
            return NotFoundError(message, status_code, body)
        if status_code == 409:
            return ConflictError(message, status_code, body)
        if status_code == 429:
            return RateLimitError(message, status_code, body, retry_after)
        if status_code >= 500:
            return ServerError(message, status_code, body)
        return VectaPayError(message, status_code, body)

    @staticmethod
    def timeout(timeout_ms: float) -> "TimeoutError":
        return TimeoutError(f"Request timed out after {int(timeout_ms)}ms")

    @staticmethod
    def network(message: str) -> "NetworkError":
        return NetworkError(message or "Network error — check your internet connection")


class ValidationError(VectaPayError):
    """400/422 — the request itself is invalid. `.details` holds field-level messages when the
    backend returns an array."""

    @property
    def details(self) -> Optional[List[str]]:
        raw = self.response.get("message") if isinstance(self.response, dict) else None
        return raw if isinstance(raw, list) else None


class AuthenticationError(VectaPayError):
    """401 — the API key is missing, malformed, or revoked."""


class PermissionError(VectaPayError):
    """403 — the API key is valid but not allowed to perform this action."""


class NotFoundError(VectaPayError):
    """404 — no resource exists at this id."""


class ConflictError(VectaPayError):
    """409 — most often a repeated `idempotencyKey`; the original result is on `.response`, not
    a new payment."""


class RateLimitError(VectaPayError):
    """429 — too many requests. `.retry_after_seconds` reflects the `Retry-After` response header
    when the backend sent one."""

    def __init__(
        self,
        message: str,
        status_code: int,
        response: Any = None,
        retry_after_header: Optional[str] = None,
    ) -> None:
        super().__init__(message, status_code, response)
        self._retry_after_header = retry_after_header

    @property
    def retry_after_seconds(self) -> Optional[float]:
        if not self._retry_after_header:
            return None
        try:
            parsed = float(self._retry_after_header)
        except (TypeError, ValueError):
            return None
        return parsed if math.isfinite(parsed) else None


class ServerError(VectaPayError):
    """5xx — the backend failed; retrying is reasonable."""


class NetworkError(VectaPayError):
    """statusCode 0 — no HTTP response was received at all (offline, DNS failure, connection
    reset)."""

    def __init__(self, message: str) -> None:
        super().__init__(message, 0)


class TimeoutError(NetworkError):
    """The request did not complete within the client's configured timeout."""

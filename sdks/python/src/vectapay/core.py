"""HTTP transport: auth header, retry policy, and timeout handling.

`VectaPayClient` composes one `HttpClient` and hands it to every resource namespace — most
callers use the resource methods (`client.payments.collect(...)`) rather than this directly.
"""

from __future__ import annotations

import json
import socket
import sys
import time
import urllib.error
import urllib.request
import warnings
from dataclasses import dataclass
from enum import Enum
from typing import Any, Dict, Mapping, Optional
from urllib.parse import urlencode

from .errors import RateLimitError, VectaPayError
from .multipart import MultipartFormData

DEFAULT_BASE_URL = "https://api.vectapay.co.ke/api/v1"
DEFAULT_TIMEOUT_MS = 30_000


@dataclass
class RetryConfig:
    """Tunables for `HttpClient.request_with_retry`. Delays are in milliseconds."""

    max_retries: int = 3
    initial_delay: float = 1000
    max_delay: float = 10_000
    backoff_multiplier: float = 2


def build_query_string(params: Optional[Mapping[str, Any]] = None) -> str:
    """Builds a `?a=1&b=2`-style query string, skipping keys whose value is `None`."""
    pairs: list[tuple[str, str]] = []
    for key, value in (params or {}).items():
        if value is None:
            continue
        if isinstance(value, bool):
            str_value = "true" if value else "false"
        elif isinstance(value, Enum):
            # `(str, Enum)` members ARE `str` instances, but `urlencode` below re-stringifies
            # every value with a bare `str(v)` call even when `v` is already a string — and from
            # Python 3.11 on, `str(SomeStrEnum.MEMBER)` renders as `"ClassName.MEMBER"`, not the
            # wire value. Unwrapping `.value` here (itself a plain `str`) sidesteps that entirely.
            str_value = str(value.value)
        elif isinstance(value, str):
            str_value = value
        else:
            str_value = str(value)
        pairs.append((key, str_value))
    query = urlencode(pairs)
    return f"?{query}" if query else ""


def as_path_segment(value: Any) -> str:
    """Renders a value for embedding directly in a URL path segment. `(str, Enum)` members need
    `.value` unwrapped explicitly: from Python 3.11 on, both `str()` and f-string/`.format()`
    formatting of a mixed-in string enum render as `"ClassName.MEMBER"`, not the wire value."""
    return str(value.value) if isinstance(value, Enum) else str(value)


def compact(mapping: Mapping[str, Any]) -> Dict[str, Any]:
    """Drops keys whose value is `None`. Mirrors how `JSON.stringify` drops `undefined`
    properties — used when building a request body so an omitted optional field is absent from
    the JSON payload rather than sent as an explicit `null`."""
    return {key: value for key, value in mapping.items() if value is not None}


class HttpClient:
    def __init__(
        self,
        api_key: str,
        *,
        base_url: str = DEFAULT_BASE_URL,
        timeout: float = DEFAULT_TIMEOUT_MS,
        debug: bool = False,
        retry_config: Optional[RetryConfig] = None,
    ) -> None:
        if not api_key:
            raise ValueError("API key is required")
        if not api_key.startswith("pk_test_") and not api_key.startswith("pk_live_"):
            warnings.warn(
                "[VectaPayClient] API key should start with pk_test_ or pk_live_. "
                "Get your key from the dashboard → API Keys.",
                stacklevel=2,
            )

        self.api_key = api_key
        self.base_url = base_url
        self.timeout_ms = timeout
        self.debug = debug
        self.retry_config = retry_config or RetryConfig()

    def request_with_retry(self, method: str, path: str, body: Any = None) -> Any:
        """Retries network errors, 429s, and 5xx responses — any other 4xx means the request
        itself is wrong, and retrying it changes nothing."""
        attempt = 0
        while True:
            try:
                return self.request(method, path, body)
            except VectaPayError as error:
                is_retryable = (
                    error.status_code == 0 or error.status_code == 429 or error.status_code >= 500
                )
                has_attempts_left = attempt < self.retry_config.max_retries
                if not (is_retryable and has_attempts_left):
                    raise

                retry_after_ms: Optional[float] = None
                if isinstance(error, RateLimitError) and error.retry_after_seconds is not None:
                    retry_after_ms = error.retry_after_seconds * 1000

                if retry_after_ms is not None:
                    delay = retry_after_ms
                else:
                    delay = min(
                        self.retry_config.initial_delay * (self.retry_config.backoff_multiplier**attempt),
                        self.retry_config.max_delay,
                    )

                self._log(
                    "debug",
                    f"Request failed with {error.status_code}, retrying "
                    f"({attempt + 1}/{self.retry_config.max_retries}) in {delay}ms",
                )
                time.sleep(delay / 1000)
                attempt += 1

    def request(self, method: str, path: str, body: Any = None) -> Any:
        url = f"{self.base_url}{path}"
        is_multipart = isinstance(body, MultipartFormData)
        self._log("debug", f"→ {method} {url}", "<multipart form>" if is_multipart else body)

        headers = {"Authorization": f"ApiKey {self.api_key}"}
        data: Optional[bytes] = None
        if is_multipart:
            data, content_type = body.build()
            headers["Content-Type"] = content_type
        else:
            headers["Content-Type"] = "application/json"
            if body is not None:
                data = json.dumps(body).encode("utf-8")

        http_request = urllib.request.Request(url, data=data, headers=headers, method=method)

        try:
            with urllib.request.urlopen(http_request, timeout=self.timeout_ms / 1000) as response:
                raw = response.read()
                status = response.status
                response_headers = response.headers
        except urllib.error.HTTPError as http_error:
            raw = http_error.read()
            status = http_error.code
            response_headers = http_error.headers
        except socket.timeout:
            raise VectaPayError.timeout(self.timeout_ms)
        except urllib.error.URLError as url_error:
            if isinstance(url_error.reason, socket.timeout):
                raise VectaPayError.timeout(self.timeout_ms)
            raise VectaPayError.network(str(url_error.reason))
        except VectaPayError:
            raise
        except Exception as error:  # noqa: BLE001 - anything else is a transport-level failure
            raise VectaPayError.network(str(error))

        parsed: Any = None
        if raw:
            try:
                parsed = json.loads(raw.decode("utf-8"))
            except (UnicodeDecodeError, json.JSONDecodeError):
                parsed = None

        self._log("debug", f"← {status} {url}", parsed)

        if not (200 <= status < 300):
            retry_after = response_headers.get("Retry-After") if response_headers is not None else None
            raise VectaPayError.from_response(status, parsed, retry_after=retry_after)

        return parsed

    def _log(self, level: str, message: str, data: Any = None) -> None:
        if self.debug or level == "error":
            suffix = f" {data!r}" if data not in (None, "") else ""
            print(f"[VectaPayClient] {message}{suffix}", file=sys.stderr)

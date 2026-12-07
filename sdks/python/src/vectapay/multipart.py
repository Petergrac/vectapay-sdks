"""Hand-built `multipart/form-data` body construction — stdlib only.

Used by `resources.payouts.PayoutsResource.bulk()` / `.bulk_preview()` to upload a CSV file
alongside form fields. `email.mime.multipart` is built for email messages (it adds headers like
`MIME-Version` and normalizes line endings in ways that don't suit a raw HTTP body), so this
builds the body directly instead.
"""

from __future__ import annotations

import uuid

_CRLF = "\r\n"


class MultipartFormData:
    """Accumulates form fields and files, then renders one `multipart/form-data` body."""

    def __init__(self) -> None:
        self.boundary = uuid.uuid4().hex
        self._parts: list[bytes] = []

    def add_field(self, name: str, value: str) -> None:
        header = f'--{self.boundary}{_CRLF}Content-Disposition: form-data; name="{name}"{_CRLF}{_CRLF}'
        self._parts.append(header.encode("utf-8") + value.encode("utf-8") + _CRLF.encode("utf-8"))

    def add_file(self, name: str, filename: str, content: bytes, content_type: str = "text/csv") -> None:
        header = (
            f'--{self.boundary}{_CRLF}'
            f'Content-Disposition: form-data; name="{name}"; filename="{filename}"{_CRLF}'
            f'Content-Type: {content_type}{_CRLF}{_CRLF}'
        )
        self._parts.append(header.encode("utf-8") + content + _CRLF.encode("utf-8"))

    def build(self) -> tuple[bytes, str]:
        """Returns `(body_bytes, content_type_header_value)`."""
        closing = f"--{self.boundary}--{_CRLF}".encode("utf-8")
        body = b"".join(self._parts) + closing
        content_type = f"multipart/form-data; boundary={self.boundary}"
        return body, content_type

"""Kenyan phone number normalization and `payments.collect()` amount validation."""

from __future__ import annotations

import re

from .money import MoneyInput, to_major_unit_number

_KENYAN_PHONE_RE = re.compile(r"^254[17]\d{8}$")
_LOCAL_WITH_LEADING_ZERO_RE = re.compile(r"^0[17]\d{8}$")
_LOCAL_NO_PREFIX_RE = re.compile(r"^[17]\d{8}$")
_STRIP_RE = re.compile(r"[\s\-()+]")


def _normalize_kenyan_phone_number(phone: str) -> str | None:
    cleaned = _STRIP_RE.sub("", phone).strip()
    if not cleaned:
        return None
    if _KENYAN_PHONE_RE.match(cleaned):
        return cleaned
    if _LOCAL_WITH_LEADING_ZERO_RE.match(cleaned):
        return f"254{cleaned[1:]}"
    if _LOCAL_NO_PREFIX_RE.match(cleaned):
        return f"254{cleaned}"
    return None


def format_phone_number(phone: str) -> str:
    """Normalizes a Kenyan phone number to `254XXXXXXXXX`. Accepts `0712345678`,
    `+254712345678`, `712345678`, or `254712345678`."""
    normalized = _normalize_kenyan_phone_number(phone)
    if normalized is None:
        raise ValueError(
            f'Invalid phone number: "{phone}". Expected a Kenyan number in any of these formats: '
            "0712345678, +254712345678, 254712345678."
        )
    return normalized


COLLECT_MIN_KES = 10
COLLECT_MAX_KES = 150_000


def validate_amount(amount: MoneyInput) -> None:
    """Validates against `payments.collect()`'s current KES range: 10-150,000. This describes
    the collect() endpoint's real, current behavior — not a generic or provider-specific claim.
    The backend is the final authority."""
    major = to_major_unit_number(amount)
    if major < COLLECT_MIN_KES:
        raise ValueError(f"Amount must be at least KES {COLLECT_MIN_KES}")
    if major > COLLECT_MAX_KES:
        raise ValueError(f"Amount must not exceed KES {COLLECT_MAX_KES:,}")

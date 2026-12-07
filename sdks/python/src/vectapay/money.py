"""Money representation used across every VectaPay SDK request — integer minor-units strings,
converted to the wire's major-unit decimal numbers only at the SDK boundary.
"""

from __future__ import annotations

import re
from typing import TypedDict, Union

_MINOR_UNIT_EXPONENT = {"KES": 2}
_INTEGER_STRING_RE = re.compile(r"^\d+$")


class MoneyInput(TypedDict):
    """Integer minor units as a string, e.g. `{"amount": "50000", "currency": "KES"}` is
    KES 500.00."""

    amount: str
    currency: str


def money(amount_minor: Union[int, str], currency: str = "KES") -> MoneyInput:
    """Builds a `MoneyInput` from a minor-unit integer (cents) — the shape every amount field
    takes."""
    return {"amount": str(amount_minor), "currency": currency}


def to_major_unit_number(value: MoneyInput) -> float:
    """Converts to the major-unit decimal number the backend's REST DTOs actually expect on the
    wire today (e.g. `500.0` for KES `"50000"`). Called at the SDK boundary — never exposed to
    the caller."""
    amount = value["amount"]
    if not _INTEGER_STRING_RE.match(amount):
        raise TypeError(f'Money.amount must be an integer minor-units string, got "{amount}"')
    exponent = _MINOR_UNIT_EXPONENT.get(value["currency"], 2)
    return int(amount) / 10**exponent

"""Iterator helpers over the two list-response shapes used across the API.

- `data` / `pagination` (`{total, currentPage, hasNext, hasPrevious, totalPages}`) — payments,
  payout batches.
- `items` / `total` / `page` / `pageSize` — disputes, event log.
"""

from __future__ import annotations

from typing import Any, Callable, Dict, Generator

FetchPage = Callable[[int], Dict[str, Any]]


def iterate_offset_pages(fetch_page: FetchPage, start_page: int = 1) -> Generator[Dict[str, Any], None, None]:
    """Drives any `data`/`pagination`-shaped list endpoint (payments, payout batches) page by
    page."""
    page = start_page
    while True:
        result = fetch_page(page)
        for item in result["data"]:
            yield item
        if not result["pagination"]["hasNext"]:
            return
        page += 1


def iterate_items_pages(fetch_page: FetchPage, start_page: int = 1) -> Generator[Dict[str, Any], None, None]:
    """Drives any `items`/`total`/`page`/`pageSize`-shaped list endpoint (disputes, event
    log)."""
    page = start_page
    while True:
        result = fetch_page(page)
        for item in result["items"]:
            yield item
        if page * result["pageSize"] >= result["total"]:
            return
        page += 1

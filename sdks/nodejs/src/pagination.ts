export interface OffsetPagination {
  total: number;
  currentPage: number;
  hasNext: boolean;
  hasPrevious: boolean;
  totalPages: number;
}

export interface OffsetPage<T> {
  data: T[];
  pagination: OffsetPagination;
}

export interface ItemsPage<T> {
  items: T[];
  total: number;
  page: number;
  pageSize: number;
}

/** Drives any `data`/`pagination`-shaped list endpoint (payments, payout batches) page by page. */
export async function* iterateOffsetPages<T>(
  fetchPage: (page: number) => Promise<OffsetPage<T>>,
  startPage = 1,
): AsyncGenerator<T, void, void> {
  let page = startPage;
  while (true) {
    const { data, pagination } = await fetchPage(page);
    for (const item of data) yield item;
    if (!pagination.hasNext) return;
    page++;
  }
}

/** Drives any `items`/`total`/`page`/`pageSize`-shaped list endpoint (disputes, event log). */
export async function* iterateItemsPages<T>(
  fetchPage: (page: number) => Promise<ItemsPage<T>>,
  startPage = 1,
): AsyncGenerator<T, void, void> {
  let page = startPage;
  while (true) {
    const result = await fetchPage(page);
    for (const item of result.items) yield item;
    if (page * result.pageSize >= result.total) return;
    page++;
  }
}

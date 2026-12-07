using System.Runtime.CompilerServices;

namespace VectaPay.Sdk;

public sealed record OffsetPagination(int Total, int CurrentPage, bool HasNext, bool HasPrevious, int TotalPages);

/// <summary>The `data`/`pagination`-shaped list response used by payments and payout batches.</summary>
public sealed record OffsetPage<T>(IReadOnlyList<T> Data, OffsetPagination Pagination);

/// <summary>The `items`/`total`/`page`/`pageSize`-shaped list response used by disputes and the event log.</summary>
public sealed record ItemsPage<T>(IReadOnlyList<T> Items, int Total, int Page, int PageSize);

/// <summary>Drives either list-response shape page by page as an <see cref="IAsyncEnumerable{T}"/>, so callers never hand-roll a pagination loop.</summary>
public static class Pagination
{
    public static async IAsyncEnumerable<T> IterateOffsetPagesAsync<T>(
        Func<int, Task<OffsetPage<T>>> fetchPage,
        int startPage = 1,
        [EnumeratorCancellation] CancellationToken cancellationToken = default)
    {
        var page = startPage;
        while (true)
        {
            cancellationToken.ThrowIfCancellationRequested();
            var result = await fetchPage(page).ConfigureAwait(false);
            foreach (var item in result.Data) yield return item;
            if (!result.Pagination.HasNext) yield break;
            page++;
        }
    }

    public static async IAsyncEnumerable<T> IterateItemsPagesAsync<T>(
        Func<int, Task<ItemsPage<T>>> fetchPage,
        int startPage = 1,
        [EnumeratorCancellation] CancellationToken cancellationToken = default)
    {
        var page = startPage;
        while (true)
        {
            cancellationToken.ThrowIfCancellationRequested();
            var result = await fetchPage(page).ConfigureAwait(false);
            foreach (var item in result.Items) yield return item;
            if (page * result.PageSize >= result.Total) yield break;
            page++;
        }
    }
}

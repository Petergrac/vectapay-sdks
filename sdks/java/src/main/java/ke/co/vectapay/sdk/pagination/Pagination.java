package ke.co.vectapay.sdk.pagination;

import java.util.Collections;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Spliterator;
import java.util.Spliterators;
import java.util.function.IntFunction;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

/**
 * Drives either list-response shape page by page, so callers don't hand-roll pagination loops.
 * Pages are fetched lazily, one at a time, as the returned {@link Iterator}/{@link Stream} is
 * consumed — the equivalent of the TS SDK's {@code iterateOffsetPages}/{@code iterateItemsPages}
 * async generators.
 */
public final class Pagination {
    private Pagination() {
    }

    public static <T> Iterator<T> iterateOffsetPages(IntFunction<OffsetPage<T>> fetchPage) {
        return iterateOffsetPages(fetchPage, 1);
    }

    public static <T> Iterator<T> iterateOffsetPages(IntFunction<OffsetPage<T>> fetchPage, int startPage) {
        return new OffsetPageIterator<>(fetchPage, startPage);
    }

    public static <T> Stream<T> streamOffsetPages(IntFunction<OffsetPage<T>> fetchPage) {
        return toStream(iterateOffsetPages(fetchPage));
    }

    public static <T> Iterator<T> iterateItemsPages(IntFunction<ItemsPage<T>> fetchPage) {
        return iterateItemsPages(fetchPage, 1);
    }

    public static <T> Iterator<T> iterateItemsPages(IntFunction<ItemsPage<T>> fetchPage, int startPage) {
        return new ItemsPageIterator<>(fetchPage, startPage);
    }

    public static <T> Stream<T> streamItemsPages(IntFunction<ItemsPage<T>> fetchPage) {
        return toStream(iterateItemsPages(fetchPage));
    }

    private static <T> Stream<T> toStream(Iterator<T> iterator) {
        return StreamSupport.stream(Spliterators.spliteratorUnknownSize(iterator, Spliterator.ORDERED), false);
    }

    private static final class OffsetPageIterator<T> implements Iterator<T> {
        private final IntFunction<OffsetPage<T>> fetchPage;
        private int page;
        private Iterator<T> currentPageItems = Collections.emptyIterator();
        private boolean morePagesAvailable = true;

        OffsetPageIterator(IntFunction<OffsetPage<T>> fetchPage, int startPage) {
            this.fetchPage = fetchPage;
            this.page = startPage;
        }

        @Override
        public boolean hasNext() {
            ensureLoaded();
            return currentPageItems.hasNext();
        }

        @Override
        public T next() {
            ensureLoaded();
            if (!currentPageItems.hasNext()) throw new NoSuchElementException();
            return currentPageItems.next();
        }

        private void ensureLoaded() {
            while (!currentPageItems.hasNext() && morePagesAvailable) {
                OffsetPage<T> result = fetchPage.apply(page);
                currentPageItems = result.data().iterator();
                morePagesAvailable = result.pagination().hasNext();
                page++;
            }
        }
    }

    private static final class ItemsPageIterator<T> implements Iterator<T> {
        private final IntFunction<ItemsPage<T>> fetchPage;
        private int page;
        private Iterator<T> currentPageItems = Collections.emptyIterator();
        private boolean morePagesAvailable = true;

        ItemsPageIterator(IntFunction<ItemsPage<T>> fetchPage, int startPage) {
            this.fetchPage = fetchPage;
            this.page = startPage;
        }

        @Override
        public boolean hasNext() {
            ensureLoaded();
            return currentPageItems.hasNext();
        }

        @Override
        public T next() {
            ensureLoaded();
            if (!currentPageItems.hasNext()) throw new NoSuchElementException();
            return currentPageItems.next();
        }

        private void ensureLoaded() {
            while (!currentPageItems.hasNext() && morePagesAvailable) {
                ItemsPage<T> result = fetchPage.apply(page);
                currentPageItems = result.items().iterator();
                morePagesAvailable = (long) page * result.pageSize() < result.total();
                page++;
            }
        }
    }
}

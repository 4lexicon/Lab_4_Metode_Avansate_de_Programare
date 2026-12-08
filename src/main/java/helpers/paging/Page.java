package helpers.paging;

import java.util.Collection;
/*
///
/// @param elementsOnPage the elements on the page
/// @param totalNumberOfElements the number of elements
/// @param <E> the type of elements*/
//public record Page<E>(Collection<E> elementsOnPage, long totalNumberOfElements){
//    public boolean hasMore() {
//        return offset + items.size() < totalSize;
//    }
//}
public record Page<T>(Collection<T> elementsOnPage, int totalNumberOfElements, Pageable pageable) {
    public int number() {
        return pageable.pageNumber();
    }

    public int totalPages() {
        return Math.max(1, (totalNumberOfElements + pageable.pageSize() - 1) / pageable.pageSize()) - 1;
    }

    public boolean hasMore() {
        return pageable.offset() + elementsOnPage.size() < totalNumberOfElements;
    }


    public boolean isFirst() {
        return number() == 0;
    }

    public boolean isLast() {
        return !hasMore();
    }
}
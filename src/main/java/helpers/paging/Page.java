package helpers.paging;

import java.util.Collection;

///
/// @param elementsOnPage the elements on the page
/// @param totalNumberOfElements the number of elements
/// @param <E> the type of elements
public record Page<E>(Collection<E> elementsOnPage, long totalNumberOfElements){
//    public boolean hasMore() {
//        return offset + items.size() < totalSize;
//    }
}
package util.paging;

///
/// @param pageNumber the number of the page
/// @param pageSize the size of the page
public record Pageable(int pageNumber, int pageSize) {
    ///
    /// @return the offset on the page
    public int offset() {
        return (pageNumber - 1) * pageSize;
    }

    ///
    /// @return the page number
    @Override
    public int pageNumber() {
        return pageNumber;
    }

    ///
    /// @return the size of the page
    @Override
    public int pageSize() {
        return pageSize;
    }

    ///
    /// @return the next page
    public Pageable next() {
        return new Pageable(pageNumber + 1, pageSize);
    }

    ///
    /// @return the previous page
    public Pageable prev() {
        return new Pageable(pageNumber - 1, pageSize);
    }
}
package utilitary.controllers.sorters;

public record Sort<F>(F field, SortDirection direction) {
    public Sort {
        if (field == null)
            throw new IllegalArgumentException("field must be not null");
        if (direction == null)
            throw new IllegalArgumentException("direction must be not null");
    }
}
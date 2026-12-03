package Repository;

import Domain.Entities.Entity;
import helpers.paging.Page;
import helpers.paging.Pageable;

public interface PagingRepositoryInterface<ID, E extends Entity<ID>> extends RepositoryInterface<ID, E> {
    Page<E> findAllOnPage(Pageable pageable);
}

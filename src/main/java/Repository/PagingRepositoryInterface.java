package Repository;

import Domain.Entities.Entity;
import util.paging.Page;
import util.paging.Pageable;

public interface PagingRepositoryInterface<ID, E extends Entity<ID>> extends RepositoryInterface<ID, E> {
    Page<E> findAllOnPage(Pageable pageable);
}

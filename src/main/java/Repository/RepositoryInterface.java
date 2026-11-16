package Repository;

import Domain.Entities.Entity;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

///
/// @param <ID> data type of the identifier of the objects to be stored in the repository
/// @param <E> data type of the objects to be stored in the repository
public interface RepositoryInterface<ID, E extends Entity<ID>> {
    ///
    /// @param id identifier of the object to be checked for existence
    /// @return True if the object exists, False otherwise
    boolean exists(ID id);

    ///
    /// Adds the entity, if possible
    /// @param e The entity to be added
    Optional<E> add(E e);

    ///
    /// Removes the object, if possible
    /// @param id Identifier of the object to be removed
    /// @return A container containing the object with the identifier id, empty otherwise
    Optional<E> remove(ID id);

    ///
    /// @param entity The entity to be updated
    /// @return A container containing the object with the identifier id, empty otherwise
    Optional<E> update(E entity);

    ///
    /// @return the number of elements in the repository
    int size();

    ///
    /// @return all the objects in the repository
    Iterable<E> getAll(); // better than List<>, it's  more abstract

    ///
    /// @return the getAll() as a Stream
    default Stream<E> stream(){
        return StreamSupport.stream(getAll().spliterator(), false);
    }

    ///
    /// @param filter The filter to apply to the search
    /// @return an iterable with all the items that correspond to the filter
    default Iterable<E> findAll(Predicate<E> filter) {
        return stream().filter(filter).collect(Collectors.toList());
    }

    ///
    /// @param id the id of the element to be found
    /// @return the element, if found, empty otherwise
    default Optional<E> findOne(ID id){
        return stream()
                .filter(entity -> Objects.equals(entity.getID(), id))
                .findFirst();
                // .orElse(null);

    }
}

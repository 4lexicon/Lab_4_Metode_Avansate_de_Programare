package Service;

import java.util.Optional;
import java.util.stream.Stream;

///
/// @param <ID> data type of the identifier of the objects to be worked with
/// @param <E> data type of the objects to be worked with in the service
public interface ServiceInterface<ID, E>{
    ///
    /// Removes the object with the identifier id, if possible
    /// @param id the identifier of the object to be removed
    Optional<E> remove(ID id);

    ///
    /// @return all the objects to be worked with (from repository etc.)
    Iterable<E> getAll();

    ///
    /// @return all the elements as stream
    Stream<E> stream();

    ///
    /// @return the element, if found, null otherwise
    Optional<E> findOne(ID id);
}

package Repository;

import Domain.Entities.Entity;
//import Repository.Exceptions.FriendshipPersistenceException;
import Domain.Validators.ValidatorInterface;
import Repository.Exceptions.PersistenceException;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;

///
/// @param <ID> data type of the identifier of the objects to be stored in the repository
/// @param <E>  data type of the objects to be stored in the repository
public class InMemoryRepository<ID, E extends Entity<ID>> implements RepositoryInterface<ID, E> {

    List<E> elements = new ArrayList<>();
    private ValidatorInterface<E> validator;

    ///
    /// @param validator Validator
    public InMemoryRepository(ValidatorInterface<E> validator) {
        this.validator = validator;
    }

    ///
    /// @return Returns the number of elements in the repository
    @Override
    public int size(){
        return elements.size();
    }

//    boolean isInTestingMode;

    ///
    /// @param id Identifier of the object to be checked for existence
    /// @return True if the object exists, False otherwise
    /// @throws IllegalArgumentException if the id or the entity is null
    @Override
    public boolean exists(ID id){
        if(id == null){
            throw new IllegalArgumentException("Illegal argument: " + id);
        }
        return findOne(id) != null ;
    }

    ///
    /// Adds the object to the repository, if possible
    /// @param e Object to be added to the repository
    /// @throws IllegalArgumentException if the id or the entity is null
    /// @throws PersistenceException if the user with the id already exists
    @Override
    public void add(E e) {
        if(e == null){
            throw new IllegalArgumentException("Illegal argument: " + e);
        }
        validator.validate(e);
        if(this.exists(e.getID())){
            throw new PersistenceException("Entity already exists\n", new IOException("Entity already exists"));
        }
            elements.add(e); // merge bine?
    }

    ///
    /// Removes the object from the repository, if possible
    /// @param id Identifier of the object to be removed from the repository
    /// @throws IllegalArgumentException if the id or the entity is null
    /// @throws PersistenceException if the object does not exist

    @Override
    public void remove(ID id) {

        if(id == null){
            throw new IllegalArgumentException("Illegal argument: " + id);
        }
        if(!this.exists(id)){
            throw new PersistenceException("User with this ID does not exist\n");
        }

         elements.removeIf(e -> Objects.equals(e.getID(), id));
    }

    ///
    /// @return all the elements of the repository
    @Override
    public Iterable<E> getAll(){
        return elements;
    }

}

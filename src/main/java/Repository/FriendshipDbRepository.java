package Repository;

import Domain.Entities.Friendship;
import Domain.Entities.FriendshipID;
import Domain.Entities.User;
import Domain.Validators.ValidatorInterface;

import java.util.List;
import java.util.function.Predicate;

public class FriendshipDbRepository implements RepositoryInterface<FriendshipID, Friendship>{

    ValidatorInterface<Friendship> validator;
    String url, username,  password;

    ///
    /// @param validator the validator to be used
    /// @param url the url to be used
    /// @param username the user to be used
    /// @param password the password used
    public FriendshipDbRepository(ValidatorInterface<Friendship> validator, String url, String username, String password) {
        this.validator = validator;
        this.url = url;
        this.username = username;
        this.password = password;
    }

    ///
    /// @param friendshipID identifier of the object to be checked for existence
    /// @return True if the friendship with the identifier frienshipID exists, False otherwise
    @Override
    public boolean exists(FriendshipID friendshipID) {
        throw new UnsupportedOperationException("Operatia nu este suportata. Nu exista baza de date inca.");
    }

    ///
    /// Adds the entity, if possible
    /// @param friendship The entity to be added
    @Override
    public void add(Friendship friendship) {
        throw new UnsupportedOperationException("Operatia nu este suportata. Nu exista baza de date inca.");
    }

    ///
    /// Removes the object, if possible
    /// @param friendshipID Identifier of the object to be removed
    @Override
    public void remove(FriendshipID friendshipID) {
        throw new UnsupportedOperationException("Operatia nu este suportata. Nu exista baza de date inca.");
    }

    ///
    /// @return number of objects in the repository
    @Override
    public int size() {
        throw new UnsupportedOperationException("Operatia nu este suportata. Nu exista baza de date inca.");
    }

    ///
    /// @return all the objects in the repository
    @Override
    public Iterable<Friendship> getAll() {
        throw new UnsupportedOperationException("Operatia nu este suportata. Nu exista baza de date inca.");
    }

    @Override
    public Iterable<Friendship> findAll(Predicate<Friendship> filter) {
        throw new UnsupportedOperationException("Operatia nu este suportata. Nu exista baza de date inca.");
    }
}

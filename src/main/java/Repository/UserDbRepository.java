package Repository;

import Domain.Entities.User;
import Domain.Validators.ValidatorInterface;

import java.util.List;
import java.util.function.Predicate;

public class UserDbRepository implements RepositoryInterface<String, User>{
    String url, username,  password;

    ///
    /// @param validator User validator
    /// @param url Database URL
    /// @param username User's username
    /// @param password User's password
    public UserDbRepository(ValidatorInterface<User> validator, String url, String username, String password) {

    }

    ///
    /// @param s identifier of the object to be checked for existence
    /// @return True if user exists, False otherwise
    @Override
    public boolean exists(String s) {
        throw new UnsupportedOperationException("Operatia nu este suportata. Nu exista baza de date inca.");
    }

    ///
    /// @param user The entity to be added
    ///          Adds the user, if possible
    @Override
    public void add(User user) {
        throw new UnsupportedOperationException("Operatia nu este suportata. Nu exista baza de date inca.");
    }

    ///
    /// @param s Identifier of the object to be removed
    ///           Removes the user, if possible
    @Override
    public void remove(String s) {
        throw new UnsupportedOperationException("Operatia nu este suportata. Nu exista baza de date inca.");
    }

    ///
    /// @return The number of users
    @Override
    public int size() {
        throw new UnsupportedOperationException("Operatia nu este suportata. Nu exista baza de date inca.");
    }

    ///
    /// @return All users
    @Override
    public Iterable<User> getAll() {
        throw new UnsupportedOperationException("Operatia nu este suportata. Nu exista baza de date inca.");
    }

    ///
    /// @param filter The filter to apply to the search
    /// @return all users that meet the criteria
    @Override
    public Iterable<User> findAll(Predicate<User> filter) {
        throw new UnsupportedOperationException("Operatia nu este suportata. Nu exista baza de date inca.");
    }
}

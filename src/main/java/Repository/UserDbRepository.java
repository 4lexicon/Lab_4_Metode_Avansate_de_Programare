package Repository;

import Domain.Entities.User;
import Domain.Validators.ValidatorInterface;
import Repository.Exceptions.RepositoryException;
import helpers.paging.Page;
import helpers.paging.Pageable;

import java.sql.*;
import java.util.*;
import java.util.function.Predicate;

public class UserDbRepository extends InMemoryRepository<String, User> implements PagingRepositoryInterface<String, User> {
    String url, username,  password;

    ///
    /// @param validator User validator
    /// @param url Database URL
    /// @param username User's username
    /// @param password User's password
    public UserDbRepository(ValidatorInterface<User> validator, String url, String username, String password) {
        super(validator);
        this.url = url;
        this.username = username;
        this.password = password;
    }

    ///
    /// @param s identifier of the object to be checked for existence
    /// @return True if user exists, False otherwise
    @Override
    public boolean exists(String s) {
//        throw new UnsupportedOperationException("Operatia nu este suportata. Nu exista baza de date inca.");
        return findOne(s).isPresent();
    }

    ///
    /// Adds the user, if possible
    /// @param user The entity to be added
    /// @throws RepositoryException if the save could not be performed
    /// @return A container holding the user, if found, an empty container otherwise
    @Override
    public Optional<User> add(User user) {
        if (user == null)
            throw new IllegalArgumentException("entity must be not null");
        validator.validate(user);
        if (findOne(user.getId()).isPresent())
            return Optional.of(user);
        String sql = "INSERT INTO users (first_name, last_name) VALUES (?, ?)";
        try (Connection connection = DriverManager.getConnection(url, username, password);
             PreparedStatement ps = connection.prepareStatement(sql)) {
//            ps.setLong(1, Long.parseLong(user.getID()));
            ps.setString(1, user.getFirstName());
            ps.setString(2, user.getLastName());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RepositoryException("Eroare la save: " + e.getMessage(), e);
        }
        return Optional.empty();
    }

    ///
    /// Updates the user
    /// @param user The entity to be updated
    /// @throws RepositoryException if the update could not be performed
    /// @return A container holding the user, if found, an empty container otherwise
    @Override
    public Optional<User> update(User user) {
        if (user == null)
            throw new IllegalArgumentException("entity must be not null!");
        validator.validate(user);
        String sql = "UPDATE users SET first_name = ?, last_name = ? WHERE id = ?";
        try (Connection connection = DriverManager.getConnection(url, username, password);
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, user.getFirstName());
            ps.setString(2, user.getLastName());
            ps.setLong(3, Long.parseLong(user.getId()));
            int randuri = ps.executeUpdate();
            return randuri == 0 ? Optional.of(user) : Optional.empty();
        } catch (SQLException e) {
            throw new RepositoryException("Eroare la update: " + e.getMessage(), e);
        }
    }


    ///
    /// Removes the user, if possible
    /// @param id Identifier of the object to be removed
    /// @throws RepositoryException if the remove could not be performed
    /// @return A container containing the user with the identifier id, an empty otherwise
    @Override
    public Optional<User> remove(String id) {
        if(id == null)
            throw new IllegalArgumentException("id must be not null!");
        Optional<User> gasit = findOne(id);
        if (gasit.isEmpty())
            return gasit;
        try (Connection connection = DriverManager.getConnection(url, username, password);
             PreparedStatement ps = connection.prepareStatement("DELETE FROM users WHERE id = ?")) {
            ps.setLong(1, Long.parseLong(id));
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RepositoryException("Eroare la delete: " + e.getMessage(), e);
        }
        return gasit;
    }

    ///
    /// @throws RepositoryException if the operation could not be performed
    /// @return The number of users
    @Override
    public int size() {
        //throw new UnsupportedOperationException("Operatia nu este suportata. Nu exista baza de date inca.");
        try (Connection connection = DriverManager.getConnection(url, username, password);
             PreparedStatement statement = connection.prepareStatement("SELECT COUNT(*) FROM users");
             ResultSet resultSet = statement.executeQuery()){
             return Integer.parseInt(resultSet.toString());

        } catch (SQLException e) {
            throw new RepositoryException("Eroare la size(): " + e.getMessage(), e);
        }
    }

    ///
    /// @throws RepositoryException if the operation could not be performed
    /// @return All users
    @Override
    public Iterable<User> getAll() {
        List<User> users = new ArrayList<>();
        try (Connection connection = DriverManager.getConnection(url, username, password);
             PreparedStatement statement = connection.prepareStatement("SELECT * FROM users ORDER BY id");
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                Long id = resultSet.getLong("id");
                String firstName = resultSet.getString("first_name");
                String lastName = resultSet.getString("last_name");
                User user = new User(id.toString(), firstName, lastName);
                users.add(user);
            }
        } catch (SQLException e) {
            throw new RepositoryException("Eroare la getAll: " + e.getMessage(), e);
        }
        return users;
    }

    

    ///
    /// @param filter The filter to apply to the search
    /// @return all users that meet the criteria
    @Override
    public Iterable<User> findAll(Predicate<User> filter) {
        throw new UnsupportedOperationException("Operatia nu este suportata. Nu a fost implementata in DATABASE.");
    }


    ///
    /// @param id the id of the element to be found
    /// @throws RepositoryException if the operation could not be performed
    /// @return A container holding the non-null User, if it exists, an empty container otherwise
    @Override
    public Optional<User> findOne(String id) {
        if (id == null)
            throw new IllegalArgumentException("id must be not null");
        try (Connection connection = DriverManager.getConnection(url, username, password);
             PreparedStatement statement = connection.prepareStatement("SELECT * FROM users WHERE id = ?")) {
            statement.setLong(1, Long.parseLong(id));
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    User user = new User(id, resultSet.getString("first_name"), resultSet.getString("last_name"));
                    return Optional.of(user);
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new RepositoryException("Eroare la findOne: " + e.getMessage(), e);
        }
    }

    ///
    /// @param pageable the pageable which dictates the rules
    /// @return a page with the necessary users
    @Override
    public Page<User> findAllOnPage(Pageable pageable) {
        if (pageable == null)
            throw new IllegalArgumentException("entity must be not null");

        String sql  = "SELECT * FROM users ORDER BY id LIMIT ? OFFSET ?";
        String sql2 = "SELECT count(*) FROM users";
        try (Connection connection = DriverManager.getConnection(url, username, password);
             PreparedStatement ps = connection.prepareStatement(sql);
             PreparedStatement ps2 = connection.prepareStatement(sql2)) {
            ps.setLong(1, pageable.pageSize());
            ps.setLong(2, pageable.offset());

            ResultSet selectedUsersResultSet = ps.executeQuery();
            ResultSet numberOfElementsResultSet = ps2.executeQuery();
//            long totalNumberOfElements = Long.parseLong(numberOfElementsResultSet.toString());
            int totalNumberOfElements = 0;
            if(numberOfElementsResultSet.next())
                totalNumberOfElements = numberOfElementsResultSet.getInt(1);
            Collection<User> selectedUsers = new ArrayList<>();
            while(selectedUsersResultSet.next()){
                Integer i = selectedUsersResultSet.getInt("id");
                String first_name = selectedUsersResultSet.getString("first_name");
                String last_name = selectedUsersResultSet.getString("last_name");
                User user = new User(i.toString(), first_name, last_name);
                selectedUsers.add(user);
            }
            return new Page<>(selectedUsers, totalNumberOfElements, pageable);
        } catch (SQLException e) {
            throw new RepositoryException("Eroare la findAllOnPage: " + e.getMessage(), e);
        }
    }
}
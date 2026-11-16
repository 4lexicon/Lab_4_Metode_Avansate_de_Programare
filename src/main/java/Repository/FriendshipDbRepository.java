package Repository;

import Domain.Entities.Friendship;
import Domain.Entities.FriendshipID;
import Domain.Validators.ValidatorInterface;
import Repository.Exceptions.RepositoryException;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

public class FriendshipDbRepository extends InMemoryRepository<FriendshipID, Friendship> implements RepositoryInterface<FriendshipID, Friendship>{
    String url, username,  password;

    ///
    /// @param validator the validator to be used
    /// @param url the url to be used
    /// @param username the username to be used
    /// @param password the password used
    public FriendshipDbRepository(ValidatorInterface<Friendship> validator, String url, String username, String password) {
        super(validator);
        this.url = url;
        this.username = username;
        this.password = password;
    }

    ///
    /// @param friendshipID identifier of the object to be checked for existence
    /// @return True if the friendship with the identifier frienshipID exists, False otherwise
    @Override
    public boolean exists(FriendshipID friendshipID) {
//        throw new UnsupportedOperationException("Operatia nu este suportata. Nu exista baza de date inca.");
        return findOne(friendshipID).isPresent();
    }

    ///
    /// Adds the entity, if possible
    /// @param friendship The entity to be added
    /// @throw RepositoryException if the save could not be performed
    /// @return A container containing the friendship, if found, an empty otherwise
    @Override
    public Optional<Friendship> add(Friendship friendship) {
        if (friendship == null)
            throw new IllegalArgumentException("entity must be not null");
        validator.validate(friendship);
        if (findOne(friendship.getID()).isPresent())
            return Optional.of(friendship);
        String sql = "INSERT INTO friendships (id1, id2, friends_from) VALUES (?, ?, ?)";
        try (Connection connection = DriverManager.getConnection(url, username, password);
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, Long.parseLong(friendship.getFirstUserID()));
            ps.setLong(2, Long.parseLong(friendship.getSecondUserID()));
            ps.setObject(3, LocalDateTime.now());

            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RepositoryException("Eroare la save: " + e.getMessage(), e);
        }
        return Optional.empty();
    }

    ///
    /// Removes the object, if possible
    /// @param friendshipID Identifier of the object to be removed
    /// @throw RepositoryException if the remove could not be performed
    /// @return A container containing the friendship, if found, an empty otherwise
    @Override
    public Optional<Friendship> remove(FriendshipID friendshipID) {
        if (friendshipID == null)
            throw new IllegalArgumentException("id must be not null!");
        Optional<Friendship> gasit = findOne(friendshipID);
        if (gasit.isEmpty())
            return gasit;
        try (Connection connection = DriverManager.getConnection(url, username, password);
             PreparedStatement ps = connection.prepareStatement("DELETE FROM friendships WHERE id1 = ? AND id2 = ?")) {
            ps.setLong(1, Long.parseLong(friendshipID.getFirst()));
            ps.setLong(2, Long.parseLong(friendshipID.getSecond()));
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RepositoryException("Eroare la delete: " + e.getMessage(), e);
        }
        return gasit;
    }

    ///
    /// @param friendship The entity to be updated
    /// @throw RepositoryException if the update could not be performed
    /// @return A container containing the friendship, if found, an empty otherwise
    @Override
    public Optional<Friendship> update(Friendship friendship) {
        if (friendship == null)
            throw new IllegalArgumentException("entity must be not null!");
        validator.validate(friendship);
        String sql = "UPDATE friendships SET id1 = ?, id2 = ? WHERE id1 = ? AND id2 = ?";
        try (Connection connection = DriverManager.getConnection(url, username, password);
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, Long.parseLong(friendship.getFirstUserID()));
            ps.setLong(2, Long.parseLong(friendship.getSecondUserID()));
            ps.setLong(3, Long.parseLong(friendship.getFirstUserID()));
            ps.setLong(4, Long.parseLong(friendship.getSecondUserID()));
            int randuri = ps.executeUpdate();
            return randuri == 0 ? Optional.of(friendship) : Optional.empty();
        } catch (SQLException e) {
            throw new RepositoryException("Eroare la update: " + e.getMessage(), e);
        }
    }

    ///
    /// @throw RepositoryException if the operation could not be performed
    /// @return number of objects in the repository
    @Override
    public int size() {
        //throw new UnsupportedOperationException("Operatia nu este suportata. Nu exista baza de date inca.");
        try (Connection connection = DriverManager.getConnection(url, username, password);
             PreparedStatement statement = connection.prepareStatement("SELECT COUNT(*) FROM friendships");
             ResultSet resultSet = statement.executeQuery()){
//            return Integer.parseInt(resultSet.toString());
            return resultSet.getInt(1);


        } catch (SQLException e) {
            throw new RepositoryException("Eroare la size(): " + e.getMessage(), e);
        }
    }

    ///
    /// @throw RepositoryException if the operation could not be performed
    /// @return all the objects in the repository
    @Override
    public Iterable<Friendship> getAll() {
        List<Friendship> friendships = new ArrayList<>();
        try (Connection connection = DriverManager.getConnection(url, username, password);
             PreparedStatement statement = connection.prepareStatement("SELECT * FROM friendships ORDER BY id1, id2");
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                String id1 = resultSet.getString("id1");
                String id2 = resultSet.getString("id2");
                Friendship friendship = new Friendship(id1, id2);
                friendships.add(friendship);
            }
        } catch (SQLException e) {
            throw new RepositoryException("Eroare la getAll: " + e.getMessage(), e);
        }
        return friendships;
    }

    ///
    /// @param filter The filter to apply to the search
    /// @return An iterable over all the friendships that adhere to the filter
    @Override
    public Iterable<Friendship> findAll(Predicate<Friendship> filter) {
        throw new UnsupportedOperationException("Operatia nu este suportata. Nu a fost implementata in DATABASE.");
    }

    ///
    /// @param friendshipID the id of the element to be found
    /// @throw RepositoryException if the operation could not be performed
    /// @return A container holding the Friendship found, an Empty otherwise
    @Override
    public Optional<Friendship> findOne(FriendshipID friendshipID) {
        if (friendshipID == null)
            throw new IllegalArgumentException("id must be not null");
        try (Connection connection = DriverManager.getConnection(url, username, password);
             PreparedStatement statement = connection.prepareStatement("SELECT * FROM friendships WHERE id1 = ? AND id2 = ?")) {
            statement.setLong(1, Long.parseLong(friendshipID.getFirst()));
            statement.setLong(2, Long.parseLong(friendshipID.getSecond()));
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    Friendship friendship = new Friendship(friendshipID);
                    return Optional.of(friendship);
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new RepositoryException("Eroare la findOne: " + e.getMessage(), e);
        }
    }

}

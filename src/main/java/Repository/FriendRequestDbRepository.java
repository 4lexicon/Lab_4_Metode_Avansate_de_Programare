package Repository;

import Domain.Criteria.FriendRequestStatusType;
import Domain.Entities.FriendRequest;
import Domain.Entities.Friendship;
import Domain.Entities.FriendshipID;
import Domain.Validators.ValidatorInterface;
import Repository.Exceptions.RepositoryException;
import helpers.paging.Page;
import helpers.paging.Pageable;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.*;

public class FriendRequestDbRepository extends InMemoryRepository<Long, FriendRequest> implements RepositoryInterface<Long, FriendRequest>{
    String url, username,  password;

//    ///
//    /// @param validator Validator
//    public FriendRequestDbRepository(ValidatorInterface<FriendRequest> validator) {
//        super(validator);
//    }

    public FriendRequestDbRepository(ValidatorInterface<FriendRequest> validator, String url, String username, String password) {
        super(validator);
        this.url = url;
        this.username = username;
        this.password = password;
    }

    ///
    /// @param from_id the id of the user who sent the friend request
    /// @param to_id the id of the user who received the friend request
    /// @return the element, if found, empty otherwise
//    @Override

    ///
    /// @param from_id id of from_user
    /// @param to_id id of to_user
    /// @return optional of friend request
    public Optional<FriendRequest> findOne(String from_id, String to_id){
        return stream()
                .filter(entity -> Objects.equals(entity.getFrom(), from_id) && Objects.equals(entity.getTo(), to_id)
                || Objects.equals(entity.getFrom(), to_id) && Objects.equals(entity.getTo(), from_id))
                .findFirst();
        // .orElse(null);

    }

//    @Override

    ///
    /// @param from_id id of from_user
    /// @param to_id id of to_user
    /// @return true if the friend request exists, false otherwise
    public boolean exists(String from_id, String to_id) {
        return findOne(from_id, to_id).isPresent();
    }

    ///
    /// @param friendRequest Object to be added to the repository
    /// @return empty if it was added, the friendRequest sent otherwise
    @Override
    public Optional<FriendRequest> add(FriendRequest friendRequest) {
        if (friendRequest == null)
            throw new IllegalArgumentException("entity must be not null");
        validator.validate(friendRequest);
        if (findOne(friendRequest.getFrom(), friendRequest.getTo()).isPresent())
            return Optional.of(friendRequest);
        String sql = "INSERT INTO friend_requests (from_id, to_id, status, date) VALUES (?, ?, ?, ?)";
        try (Connection connection = DriverManager.getConnection(url, username, password);
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, Long.parseLong(friendRequest.getFrom()));
            ps.setLong(2, Long.parseLong(friendRequest.getTo()));
            ps.setString(3, String.valueOf(friendRequest.getStatus()));
            ps.setObject(4, LocalDateTime.now());

            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RepositoryException("Eroare la save: " + e.getMessage(), e);
        }
        return Optional.empty();
    }

//    @Override

    ///
    /// @param from_id id of from_user
    /// @param to_id id of to_user
    /// @return  if the friend request exists, false otherwise
    public Optional<FriendRequest> remove(String from_id, String to_id) {
        if (from_id == null || to_id == null)
            throw new IllegalArgumentException("id must be not null!");
        Optional<FriendRequest> gasit = findOne(from_id, to_id);
        if (gasit.isEmpty())
            return gasit;
        try (Connection connection = DriverManager.getConnection(url, username, password);
             PreparedStatement ps = connection.prepareStatement("DELETE FROM friend_requests WHERE from_id = ? AND to_id = ?")) {
            ps.setLong(1, Long.parseLong(gasit.get().getFrom()));
            ps.setLong(2, Long.parseLong(gasit.get().getTo()));
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RepositoryException("Eroare la delete: " + e.getMessage(), e);
        }
        return gasit;
    }

    @Override
    public Optional<FriendRequest> update(FriendRequest friendRequest) {
        if (friendRequest == null)
            throw new IllegalArgumentException("entity must be not null!");
        validator.validate(friendRequest);
        String sql = "UPDATE friend_requests SET status = ? WHERE from_id = ? AND to_id = ?";
        try (Connection connection = DriverManager.getConnection(url, username, password);
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, String.valueOf(friendRequest.getStatus()));
            ps.setLong(2, Long.parseLong(friendRequest.getFrom()));
            ps.setLong(3, Long.parseLong(friendRequest.getTo()));
            int randuri = ps.executeUpdate();
            return randuri == 0 ? Optional.of(friendRequest) : Optional.empty();
        } catch (SQLException e) {
            throw new RepositoryException("Eroare la update: " + e.getMessage(), e);
        }
    }

    @Override
    public int size() {
        try (Connection connection = DriverManager.getConnection(url, username, password);
             PreparedStatement statement = connection.prepareStatement("SELECT COUNT(*) FROM friend_requests");
             ResultSet resultSet = statement.executeQuery()){
//            return Integer.parseInt(resultSet.toString());
            return resultSet.getInt(1);


        } catch (SQLException e) {
            throw new RepositoryException("Eroare la size(): " + e.getMessage(), e);
        }
    }

    @Override
    public Iterable<FriendRequest> getAll() {
        List<FriendRequest> FriendRequests = new ArrayList<>();
        try (Connection connection = DriverManager.getConnection(url, username, password);
             PreparedStatement statement = connection.prepareStatement("SELECT * FROM friend_requests ORDER BY from_id, to_id");
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                Long id = resultSet.getLong("id");
                String from_id = resultSet.getString("from_id");
                String to_id = resultSet.getString("to_id");
                String status = resultSet.getString("status");
                Timestamp timestamp = resultSet.getTimestamp("date");

                FriendRequestStatusType friendRequestStatusType =  FriendRequestStatusType.valueOf(status);
                FriendRequest FriendRequest = new FriendRequest(id, from_id, to_id, friendRequestStatusType, timestamp.toLocalDateTime());
                FriendRequests.add(FriendRequest);
            }
        } catch (SQLException e) {
            throw new RepositoryException("Eroare la getAll: " + e.getMessage(), e);
        }
        return FriendRequests;
    }

    ///
    /// @param userId the user whose received friend requests to be found
    /// @param pageable the pageable which gives the rules
    /// @return a Page containing all the searched friend requests
    public Page<FriendRequest> findReceivedFriendRequestsOnPage(Long userId, Pageable pageable){
        Collection<FriendRequest> friendRequests = new ArrayList<>();
        int noOfElements = 0;
        String sql = "SELECT DISTINCT friend_requests.id, from_id, status, date, COUNT(*) OVER() FROM friend_requests JOIN users ON users.id = ? AND (to_id = users.id) ORDER BY from_id LIMIT ? OFFSET ?";
        try (Connection connection = DriverManager.getConnection(url, username, password);
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, userId);
            ps.setLong(2, pageable.pageSize());
            ps.setLong(3, pageable.offset());
            ResultSet friendRequestResultSet = ps.executeQuery();

            while(friendRequestResultSet.next()){
                noOfElements = friendRequestResultSet.getInt("count");

                Long id = friendRequestResultSet.getLong("id");
                Long from_id = friendRequestResultSet.getLong("from_id");
                Long to_id = userId;

                String statusTypeString = friendRequestResultSet.getString("status");
                FriendRequestStatusType status = FriendRequestStatusType.valueOf(statusTypeString);

                Timestamp timestamp = friendRequestResultSet.getTimestamp("date");

                FriendRequest friendRequest = new FriendRequest(id, String.valueOf(from_id), String.valueOf(to_id), status, timestamp.toLocalDateTime());
                friendRequests.add(friendRequest);
//                System.out.println(friendship.getFirstUserID() + " " + friendship.getSecondUserID() + " ");

            }

//            System.out.println(noOfElements);
            return new Page<>(friendRequests, noOfElements, pageable);
        } catch (SQLException e) {
            throw new RepositoryException("Eroare la findReceivedFriendRequestsOnPage: " + e.getMessage(), e);
        }

    }

}

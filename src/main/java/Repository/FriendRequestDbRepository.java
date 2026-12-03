package Repository;

import Domain.Criteria.FriendRequestStatusType;
import Domain.Entities.FriendRequest;
import Repository.Exceptions.RepositoryException;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class FriendRequestDbRepository /*extends InMemoryRepository<Long, FriendRequest>*/ implements RepositoryInterface<Long, FriendRequest>{
    String url, username,  password;

//    ///
//    /// @param validator Validator
//    public FriendRequestDbRepository(ValidatorInterface<FriendRequest> validator) {
//        super(validator);
//    }

    ///
    /// @param friendRequestId the pseudo id of the element to be found
    /// @return the element, if found, empty otherwise
    @Override
    public Optional<FriendRequest> findOne(Long friendRequestId){
        return stream()
                .filter(entity -> Objects.equals(entity.getId(), friendRequestId))
                .findFirst();
        // .orElse(null);

    }

    @Override
    public boolean exists(Long FriendRequestId) {
        return findOne(FriendRequestId).isPresent();
    }


    @Override
    public Optional<FriendRequest> add(FriendRequest friendRequest) {
        if (friendRequest == null)
            throw new IllegalArgumentException("entity must be not null");
//        validator.validate(FriendRequest);
        if (findOne(friendRequest.getId()).isPresent())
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

    @Override
    public Optional<FriendRequest> remove(Long friendRequestId) {
        if (friendRequestId == null)
            throw new IllegalArgumentException("id must be not null!");
        Optional<FriendRequest> gasit = findOne(friendRequestId);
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
    public Optional<FriendRequest> update(FriendRequest FriendRequest) {
        if (FriendRequest == null)
            throw new IllegalArgumentException("entity must be not null!");
//        validator.validate(friendship);
        String sql = "UPDATE friend_requests SET status = ? WHERE from_id = ? AND to_id = ?";
        try (Connection connection = DriverManager.getConnection(url, username, password);
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, String.valueOf(FriendRequest.getStatus()));
            ps.setLong(2, Long.parseLong(FriendRequest.getFrom()));
            ps.setLong(3, Long.parseLong(FriendRequest.getTo()));
            int randuri = ps.executeUpdate();
            return randuri == 0 ? Optional.of(FriendRequest) : Optional.empty();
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
                Timestamp timestamp = resultSet.getTimestamp("friends_from");

                FriendRequestStatusType friendRequestStatusType =  FriendRequestStatusType.valueOf(status);
                FriendRequest FriendRequest = new FriendRequest(id, from_id, to_id, friendRequestStatusType, timestamp.toLocalDateTime());
                FriendRequests.add(FriendRequest);
            }
        } catch (SQLException e) {
            throw new RepositoryException("Eroare la getAll: " + e.getMessage(), e);
        }
        return FriendRequests;
    }
}

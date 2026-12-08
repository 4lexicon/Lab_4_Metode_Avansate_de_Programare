package Domain.Entities;

import Domain.Criteria.FriendRequestStatusType;
import java.time.LocalDateTime;


public class FriendRequest extends Entity<Long>{
    private Long id;
    private String from;
    private String to;
    private FriendRequestStatusType status;
    private LocalDateTime date;

    ///
    /// @param id id of fr
    /// @param from id of from_user
    /// @param to id of to_user
    /// @param status status of friendship
    /// @param date date of beginning
    public FriendRequest(Long id, String from, String to, FriendRequestStatusType status, LocalDateTime date) {
        super(id);
        this.id = id;
        this.from = from;
        this.to = to;
        this.status = status;
        this.date = (date != null ? date : LocalDateTime.now());
    }

    ///
    /// @return id of friendrequest
    public Long getId() {
        return id;
    }

    ///
    /// @param status status of friendship
    public void setStatus(FriendRequestStatusType status){
        this.status = status;
    }

    ///
    /// @return from_user id
    public String getFrom() {
        return from;

    }

    ///
    /// @return to_user id
    public String getTo() {
        return to;
    }

    ///
    /// @return status of friend request
    public FriendRequestStatusType getStatus() {
        return status;
    }

    ///
    /// @return date of friendship
    public LocalDateTime getDate() {
        return date;
    }
}

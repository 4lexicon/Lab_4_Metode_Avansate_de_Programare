package Domain.Entities;

import Domain.Criteria.FriendRequestStatusType;
import java.time.LocalDateTime;


public class FriendRequest extends Entity<Long>{
    private Long id;
    private String from;
    private String to;
    private FriendRequestStatusType status;
    private LocalDateTime date;

    public FriendRequest(Long id, String from, String to, FriendRequestStatusType status, LocalDateTime date) {
        super(id);
        this.id = id;
        this.from = from;
        this.to = to;
        this.status = status;
        this.date = (date != null ? date : LocalDateTime.now());
    }

    public Long getID() {
        return id;
    }

    public void setStatus(FriendRequestStatusType status){
        this.status = status;
    }

    public String getFrom() {
        return from;
    }

    public String getTo() {
        return to;
    }

    public FriendRequestStatusType getStatus() {
        return status;
    }

    public LocalDateTime getDate() {
        return date;
    }
}

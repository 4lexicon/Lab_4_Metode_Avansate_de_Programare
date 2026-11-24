package Domain.Entities;

import java.time.LocalDateTime;
import java.util.Objects;

public class Friendship extends Entity<FriendshipID>{
    private LocalDateTime dateTime;

    ///
    /// @param fID identifier of the entity
    public Friendship(FriendshipID fID) {
        super(fID);
        this.dateTime = LocalDateTime.now().withNano(0) ;
    }

    ///
    /// @param id1 identifier of the first user
    /// @param id2 identifier of the second user
    public Friendship(String id1, String id2) {
        FriendshipID fID = new FriendshipID(id1, id2);
        super(fID);
        this.dateTime = LocalDateTime.now().withNano(0) ;
    }

    ///
    /// @param id1 identifier of the first user
    /// @param id2 identifier of the second user
    /// @param dateTime the starting date of the friendship
    public Friendship(String id1, String id2, LocalDateTime dateTime) {
        FriendshipID fID = new FriendshipID(id1, id2);
        super(fID);
        this.dateTime = dateTime;
    }

    ///
    /// @param fID identifier of the entity
    /// @param dateTime time of creation of the entity
    public Friendship(FriendshipID fID, LocalDateTime dateTime) {
        super(fID);
        this.dateTime = dateTime;
    }

    ///
    /// @return The ID of the first user in the friendship
    public String getFirstUserID(){
        return this.getID().getFirst();
    }

    ///
    /// @return The ID of the second user in the friendship
    public String getSecondUserID(){
        return this.getID().getSecond();
    }

    ///
    /// @return The ID of the other user
    public String getOtherUserID(String userID){
        if(Objects.equals(this.getFirstUserID(), userID)){
            return this.getSecondUserID();
        }
        else if(Objects.equals(this.getSecondUserID(), userID)) {
            return this.getFirstUserID();
        }
        else{
            throw new IllegalArgumentException("Userul cu ID-ul " + userID + " nu exista in aceasta prietenie");
        }
    }
    ///
    /// @return The date and time at which the friendship was created
    public LocalDateTime getDateTime(){
        return this.dateTime;
    }

    ///
    /// @param obj the reference object with which to compare.
    /// @return True if the objects are equal, False otherwise
    @Override
    public boolean equals(Object obj) {

        if(obj == this){
            return true;
        }

        if(!(obj instanceof Friendship)) { // sau este null
            return false;
        }
        Friendship friendshipObj = (Friendship) obj;
        return (Objects.equals(this.getID().getFirst(), friendshipObj.getID().getFirst()) && Objects.equals(this.getID().getSecond(), friendshipObj.getID().getSecond())) ||
                (Objects.equals(this.getID().getFirst(), friendshipObj.getID().getSecond()) && Objects.equals(this.getID().getSecond(), friendshipObj.getID().getFirst()));
    }

    ///
    /// @return The object's hashcode
    @Override
    public int hashCode() {
        return super.hashCode();
    }

//    ///
//    /// @return The FriendshipID as a string
//    @Override
//    public String toString(){
//        return "(" + getFirstUserID() + ", " + getSecondUserID() + ")";
//    }
}

package Domain.Entities;
// could've used Tuple instead of FriendshipID pretty much everywhere
import java.util.Objects;

public class FriendshipID{
    private String first;
    private String second;

    ///
    /// @param first identitifier of the first friend
    /// @param second identitifier of the second friend
    public FriendshipID(String first, String second) {
        if(Long.parseLong(first) < (Long.parseLong(second))){
           this.first = first;
           this.second = second;
       }
       else{
           this.first = second;
           this.second = first;
       }
    }

    ///
    /// @param friendshipID identifier of the friendship
    public FriendshipID(FriendshipID friendshipID){
        this.first = friendshipID.first;
        this.second = friendshipID.second;
    }

    ///
    /// @return the identifier of the first person in the friendship
    public String getFirst() {
        return first;
    }

    ///
    /// @return the identifier of the second person in the friendship
    public String getSecond() {
        return second;
    }


    ///
    /// @param obj   the reference object with which to compare.
    /// @return True if the objects are equal, False otherwise
    @Override
    public boolean equals(Object obj) {

        if(obj == this){
            return true;
        }

        if(!(obj instanceof FriendshipID )) {
            return false;
        }
        FriendshipID friendshipIDobj = (FriendshipID) obj;
        return (Objects.equals(this.first, friendshipIDobj.first) && Objects.equals(this.second, friendshipIDobj.second)) ||
                (Objects.equals(this.first, friendshipIDobj.second) && Objects.equals(this.second, friendshipIDobj.first));
    }

    ///
    /// @return The object's hashcode
    @Override
    public int hashCode() {
        return Objects.hash(this.first, this.second);
    }

    ///
    /// @return The FriendshipID as a string
    @Override
    public String toString(){
        return "(" + getFirst() + ", " + getSecond() + ")";
    }
}

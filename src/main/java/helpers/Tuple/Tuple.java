package helpers.Tuple;
// could've used Tuple instead of FriendshipID pretty much everywhere
import java.util.Objects;

public class Tuple{
    private String first;
    private String second;

    ///
    /// @param first identitifier of the first entity
    /// @param second identitifier of the second entity
    public Tuple(String first, String second) {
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
    /// @param tuple identifier of the Tuple
    public Tuple(Tuple tuple){
        this.first = tuple.first;
        this.second = tuple.second;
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

        if(!(obj instanceof Tuple )) {
            return false;
        }
        Tuple tupleObj = (Tuple) obj;
        return (Objects.equals(this.first, tupleObj.first) && Objects.equals(this.second, tupleObj.second)) ||
                (Objects.equals(this.first, tupleObj.second) && Objects.equals(this.second, tupleObj.first));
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

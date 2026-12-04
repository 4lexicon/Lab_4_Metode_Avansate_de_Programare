package Domain.Entities;

import java.util.Objects;

public class User extends Entity<String>{
    private String firstName;
    private String lastName;

    ///
    /// @param ID user's identifier
    /// @param firstName user's first name
    /// @param lastName user's second name
    public User(String ID, String firstName, String lastName){
        super(ID);
        this.firstName = firstName;
        this.lastName = lastName;

    }

    ///
    /// @return The first name of the user
    public String getFirstName() {
        return firstName;
    }

    ///
    /// @return The last name of the user
    public String getLastName() { return lastName; }

    ///
    /// @param firstName The first name of the user whose first name is to be changed
    ///             Changes the first name of the User, if possible
    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    ///
    /// @param lastName The last name of the user whose last name is to be changed
    ///             Changes the last name of the User, if possible
    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    ///
    /// @param obj   the reference object with which to compare.
    /// @return True if the objects are equal, False otherwise
    @Override
    public boolean equals(Object obj) {
        if(obj == this){
            return true;
        }

        if(!(obj instanceof User )) { // sau este null
            return false;
        }
        User userObj = (User) obj;
        return Objects.equals(this.getId(), userObj.getId());
    }
}
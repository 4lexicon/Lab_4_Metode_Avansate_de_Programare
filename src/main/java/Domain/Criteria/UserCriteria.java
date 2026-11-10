package Domain.Criteria;

import Domain.Entities.User;

import java.util.Objects;
import java.util.function.Predicate;
/// Criteria for the users
public class UserCriteria {
    public static Predicate<User> firstName(String fN){
        return user -> Objects.equals(user.getFirstName(), fN);
    }

    public static Predicate<User> lastName(String lN){
        return user -> Objects.equals(user.getLastName(), lN);
    }
}

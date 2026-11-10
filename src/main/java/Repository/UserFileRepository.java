package Repository;

import Domain.Entities.User;
import Domain.Validators.UserValidator;
import Domain.Validators.ValidatorInterface;

public class UserFileRepository extends AbstractFileRepository<String, User>    {
    ///
    /// @param validator Validator for users
    /// @param fileName Path to the file to be read from
    public UserFileRepository(ValidatorInterface<User> validator, String fileName) {
        super(validator, fileName);
    }

    ///
    /// @param line The line to be parsed
    /// @return the User created from the parsed line
    @Override
    User extractEntity(String line) {
        String[] attributes = line.split(";", -1);
        return new User(attributes[0], attributes[1], attributes[2]);
    }

    ///
    /// @param user Entity to be parsed
    /// @return the string created from the parsed User
    @Override
    String createEntityAsString(User user) {
        return user.getID() + ";" + user.getFirstName() + ";" + user.getLastName();
    }

}

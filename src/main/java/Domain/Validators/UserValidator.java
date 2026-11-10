package Domain.Validators;

import Domain.Entities.User;
import Domain.Validators.Exceptions.InvalidUserException;
import Domain.Validators.Exceptions.ValidationException;

public class UserValidator extends AbstractValidator<User> {
//    public UserValidator() {
//
//    } // mai trebuie scris explicit?

    /// Validates the User
    /// @param u User to be validated
    /// @throws ValidationException if the User is not valid
    @Override
    public void validate(User u){
        super.validate();
        if(u.getID() == null){
            errors.append("ID-ul nu poate fi null.\n");
        }
        if(u.getFirstName().isEmpty()){
            errors.append("Numele nu poate fi gol.\n");
        }
        if(u.getFirstName().contains(" ")){
            errors.append("Numele nu poate contine spatii.\n");
        }
        if(!errors.isEmpty()){
            throw new ValidationException(errors.toString());
        }
    }
}

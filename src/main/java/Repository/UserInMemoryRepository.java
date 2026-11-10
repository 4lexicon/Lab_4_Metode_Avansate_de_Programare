package Repository;

import Domain.Entities.User;
import Domain.Validators.Exceptions.ValidationException;
import Domain.Validators.ValidatorInterface;

public class UserInMemoryRepository extends InMemoryRepository<String, User> {
    ///
    /// @param validator Validator for users
    public UserInMemoryRepository(ValidatorInterface<User> validator) {
        super(validator.andThen(t -> {
            if(t.getFirstName() != null &&
                    t.getLastName() != null &&
                    !t.getFirstName().isEmpty() &&
                    !t.getLastName().isEmpty()

            )
                if(!Character.isUpperCase(t.getFirstName().charAt(0)) || !Character.isUpperCase(t.getLastName().charAt(0))) {
                    throw new ValidationException("Numele si prenumele trebuie sa inceapa cu litera mare");
                }
        }));
    }
}

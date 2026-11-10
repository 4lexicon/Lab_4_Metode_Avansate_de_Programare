package Domain.Validators;

import Domain.Entities.Friendship;
import Domain.Entities.User;
import Domain.Validators.Exceptions.InvalidFriendshipException;
import Domain.Validators.Exceptions.ValidationException;
import Repository.RepositoryInterface;

import java.util.Objects;

public class FriendshipValidator extends AbstractValidator<Friendship> {
    /// Validates the Friendship
    /// @param friendship Friendship to be validated
    /// @throws ValidationException if the Friendship is not valid
    private RepositoryInterface<String, User> userRepo;

    ///
    /// @param userRepo the user repo to reference
    public FriendshipValidator(RepositoryInterface<String, User> userRepo) {
        this.userRepo = userRepo;
    }

    ///
    /// @param friendship the friendship to validate
    @Override
    public void validate(Friendship friendship){
        super.validate();
        if(friendship.getID().getFirst().isEmpty() || friendship.getID().getSecond().isEmpty()) {
            errors.append("Numele nu poate fi gol.\n");
        }
        if(friendship.getID().getFirst().contains(" ") || friendship.getID().getSecond().contains(" ")){
            errors.append("Numele nu poate contine spatii.\n");
        }
        if(Objects.equals(friendship.getID().getFirst(), friendship.getID().getSecond())) {
            errors.append("Nu se poate imprietenii cu el/ea insusi/insasi\n");
        }
        if(!userRepo.exists(friendship.getID().getFirst()) || !userRepo.exists(friendship.getID().getSecond())){
            errors.append("One of the users does not exist!\n");
        }
        if(!errors.isEmpty()){
            throw new ValidationException(errors.toString());
        }
    }
}

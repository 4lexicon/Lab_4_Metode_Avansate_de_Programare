package Domain.Validators;

import Domain.Entities.FriendRequest;
import Domain.Entities.Friendship;
import Domain.Entities.FriendshipID;
import Domain.Entities.User;
import Domain.Validators.Exceptions.ValidationException;
import Repository.RepositoryInterface;

import java.util.Objects;

public class FriendRequestValidator extends AbstractValidator<FriendRequest> {

    private RepositoryInterface<FriendshipID, Friendship> friendshipRepo;

    public FriendRequestValidator(RepositoryInterface<FriendshipID, Friendship> friendshipRepo) {
        this.friendshipRepo = friendshipRepo;
    }

    @Override
    public void validate(FriendRequest friendRequest) {
        if(Objects.equals(friendRequest.getFrom(), friendRequest.getTo())){
            errors.append("Cannot send friend request to oneself");
        }
        if(friendshipRepo.exists(new FriendshipID(friendRequest.getFrom(), friendRequest.getTo()))){
            errors.append("Cannot send friend request to already existing friend");
        }
        if(!errors.isEmpty()){
            throw new ValidationException(String.valueOf(errors));
        }

    }
}

package Repository;

import Domain.Entities.Friendship;
import Domain.Entities.FriendshipID;
import Domain.Validators.ValidatorInterface;

public class FriendshipInMemoryRepository extends InMemoryRepository<FriendshipID, Friendship> {
    ///
    /// @param validator Validator for friendships
    ///
    public FriendshipInMemoryRepository(ValidatorInterface<Friendship> validator) {
        super(validator);
    }
}

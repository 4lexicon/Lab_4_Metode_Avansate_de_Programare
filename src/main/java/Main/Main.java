import Domain.Entities.*;
import Domain.Entities.FriendshipID;
import Domain.Validators.Exceptions.ValidationException;
import Domain.Validators.FriendshipValidator;
import Domain.Validators.UserValidator;
import Domain.Validators.ValidatorInterface;
import Repository.*;
import Repository.Exceptions.PersistenceException;
import Repository.Exceptions.RepositoryException;
import Service.FriendshipService;
import Service.NetworkService;
import Service.UserService;
import UI.UI;

void main() {
//    Test t = new Test();
//    t.runAllTests();

try {
    RepositoryFactory repositoryFactory = new RepositoryFactory();
    ValidatorInterface<User> userValidator = new UserValidator();
    RepositoryInterface<String, User> userRepo = repositoryFactory.createUserRepository();
    ValidatorInterface<Friendship> friendshipValidator = new FriendshipValidator(userRepo);
    RepositoryInterface<FriendshipID, Friendship> friendshipRepo = repositoryFactory.createFriendshipRepository();
    UserService usrv = new UserService(userRepo, userValidator);
    FriendshipService fsrv = new FriendshipService(friendshipRepo, friendshipValidator);
    NetworkService nsrv = new NetworkService(usrv, fsrv);

    UI myUI = new UI(nsrv);
    myUI.run();
    }catch(PersistenceException | ValidationException | UnsupportedOperationException | RepositoryException e){
    System.out.println(e.getMessage());
    }
}

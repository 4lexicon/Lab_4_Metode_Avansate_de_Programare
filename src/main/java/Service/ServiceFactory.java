package Service;

import Domain.Entities.FriendRequest;
import Domain.Entities.Friendship;
import Domain.Entities.FriendshipID;
import Domain.Entities.User;
import Domain.Validators.FriendshipValidator;
import Domain.Validators.UserValidator;
import Repository.RepositoryInterface;
import Repository.RepositoryType;
import Repository.UserDbRepository;
import Repository.UserInMemoryRepository;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Supplier;

public class ServiceFactory {

    private Map<ServiceType, Supplier<RepositoryInterface<?, ?>>> serviceMap = new EnumMap<>(ServiceType.class);

    private ServiceInterface<String, User> userServiceInterface = null;
    private ServiceInterface<FriendshipID, Friendship> friendshipServiceInterface = null;
    private ServiceInterface<Long, FriendRequest> friendRequestServiceInterface = null;

    public ServiceFactory() {
//        serviceMap.put(ServiceType.USER, () -> new UserService(new UserDbRepository(), new UserValidator()));
//        serviceMap.put(ServiceType.FRIENDSHIP, () -> ;
//        serviceMap.put(ServiceType.FRIEND_REQUEST, () -> ;

    }

    public ServiceInterface<String, User> createUserService(RepositoryInterface<String, User> repositoryInterface){
        if(userServiceInterface == null){
            userServiceInterface = new UserService(repositoryInterface, new UserValidator());
        }
        return userServiceInterface;
    }

    public ServiceInterface<String, User> createFriendshipService(RepositoryInterface<FriendshipID, Friendship> repositoryInterface){
        if(friendshipServiceInterface == null){
            friendshipServiceInterface = new FriendshipService(repositoryInterface, new FriendshipValidator());
        }

    }
}

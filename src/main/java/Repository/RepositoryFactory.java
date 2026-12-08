package Repository;

import Domain.Entities.FriendRequest;
import Domain.Entities.Friendship;
import Domain.Entities.FriendshipID;
import Domain.Entities.User;
import Domain.Validators.FriendRequestValidator;
import Domain.Validators.FriendshipValidator;
import Domain.Validators.UserValidator;
import Repository.Exceptions.PersistenceException;
import java.io.IOException;
import java.io.InputStream;
import java.util.EnumMap;
import java.util.Map;
import java.util.Properties;
import java.util.function.Supplier;

public class RepositoryFactory {

    private RepositoryType repositoryType;
    private Properties properties = new Properties();
    private Map<RepositoryType, Supplier<RepositoryInterface<String, User>>> userMap = new EnumMap<>(RepositoryType.class);
    private Map<RepositoryType, Supplier<RepositoryInterface<FriendshipID, Friendship>>> friendshipMap = new EnumMap<>(RepositoryType.class);
    private Map<RepositoryType, Supplier<RepositoryInterface<Long, FriendRequest>>> friendRequestMap = new EnumMap<>(RepositoryType.class);
    private RepositoryInterface<String, User> userRepositoryInterface = null;
    private RepositoryInterface<FriendshipID, Friendship> friendshipRepositoryInterface = null;
    private RepositoryInterface<Long, FriendRequest> friendRequstRepositoryInterface = null;

    /// Constructor for the RepositoryFactory
    /// @throws PersistenceException if the creation of the repository was impossible
    public RepositoryFactory() {
        try(InputStream stream = getClass().getClassLoader().getResourceAsStream("config.properties")) {
            if(stream == null){
                throw new PersistenceException("Fisierul nu a fost gasit");
            }

            properties.load(stream);
            String repositoryTypeString = properties.getProperty("repository.type");

            if(repositoryTypeString == null){
                throw new PersistenceException("Tipul repository-ului este invalid!");
            }

            this.repositoryType = RepositoryType.valueOf(repositoryTypeString.trim().toUpperCase());
            userMap.put(RepositoryType.MEMORY, () -> new UserInMemoryRepository(new UserValidator()));
            userMap.put(RepositoryType.FILE, () -> new UserFileRepository(new UserValidator(), properties.getProperty("file.usersFilePath")));
            userMap.put(RepositoryType.DATABASE, () -> new UserDbRepository(new UserValidator(), properties.getProperty("db.url"), properties.getProperty("db.user"), properties.getProperty("db.password")));

            friendshipMap.put(RepositoryType.MEMORY, () -> new FriendshipInMemoryRepository(new FriendshipValidator(createUserRepository())));
            friendshipMap.put(RepositoryType.FILE, () -> new FriendshipFileRepository(new FriendshipValidator(createUserRepository()), properties.getProperty("file.friendshipsFilePath")));
            friendshipMap.put(RepositoryType.DATABASE, () -> new FriendshipDbRepository(new FriendshipValidator(createUserRepository()), properties.getProperty("db.url"), properties.getProperty("db.user"), properties.getProperty("db.password")));


            friendRequestMap.put(RepositoryType.DATABASE, () -> new FriendRequestDbRepository(new FriendRequestValidator(createFriendshipRepository()), properties.getProperty("db.url"), properties.getProperty("db.user"), properties.getProperty("db.password")));


        }
        catch(IllegalArgumentException iae){
            throw new PersistenceException("Argument invalid: " + iae.getMessage(), iae);
        }
        catch (IOException ioe) {
            throw new PersistenceException("Eroare de citire: " + ioe.getMessage() , ioe);
        }

    }

    ///
    /// @return Returns a repository of users
    /// @throws PersistenceException if the creation of the repository is impossible
    public RepositoryInterface<String, User> createUserRepository() {
        if(userRepositoryInterface == null){
            userRepositoryInterface = userMap.get(repositoryType).get();
        }
        return userRepositoryInterface;
    }

    ///
    /// @return Returns a repository of friendships
    /// @throws PersistenceException if the creation of the repository is impossible
    public RepositoryInterface<FriendshipID, Friendship> createFriendshipRepository(){
        if(friendshipRepositoryInterface == null){
            friendshipRepositoryInterface = friendshipMap.get(repositoryType).get();
        }
        return friendshipRepositoryInterface;
    }

    ///
    /// @return Returns a repository of friendships
    /// @throws PersistenceException if the creation of the repository is impossible
    public RepositoryInterface<Long, FriendRequest> createFriendRequestRepository(){
        if(friendRequstRepositoryInterface == null){
            friendRequstRepositoryInterface = friendRequestMap.get(repositoryType).get();
        }
        return friendRequstRepositoryInterface;
    }

}

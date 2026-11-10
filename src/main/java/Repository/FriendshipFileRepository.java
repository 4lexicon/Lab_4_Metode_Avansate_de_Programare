package Repository;

import Domain.Entities.Friendship;
import Domain.Entities.FriendshipID;
import Domain.Validators.ValidatorInterface;
import Repository.Exceptions.PersistenceException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class FriendshipFileRepository extends AbstractFileRepository<FriendshipID, Friendship>{

//    RepositoryInterface<String, User> userRepo;

    ///
    /// @param validator Validator of the friendships
    /// @param fileName Path of the file to be read from
    public FriendshipFileRepository(ValidatorInterface<Friendship> validator, String fileName){//, RepositoryInterface<String, User> repositoryInterface) {
        super(validator, fileName);
    }
    ///
    /// @param line The line to be parsed
    /// @return The Friendship with the identifier created from line
    /// @throws PersistenceException if the datetime is not compatible
    @Override
    Friendship extractEntity(String line) {
        String[] attributes = line.split(";", -1);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");
        try{
            LocalDateTime formattedDateTime = LocalDateTime.parse(attributes[2], formatter);
            return new Friendship(new FriendshipID(attributes[0], attributes[1]), formattedDateTime);
        }
        catch(DateTimeParseException e){
            throw new PersistenceException("Datetime not compatible: " + e.getMessage(), e);
        }
    }

    ///
    /// @param friendship Entity to be parsed
    /// @return the parsed Friendship
    @Override
    String createEntityAsString(Friendship friendship) {
        return friendship.getID().getFirst() + ";" + friendship.getID().getSecond() + ";" + friendship.getDateTime() ;
    }
}








package Service;

import Domain.Entities.Friendship;
import Domain.Entities.FriendshipID;
import Domain.Validators.ValidatorInterface;
import Repository.Exceptions.PersistenceException;
import Repository.FriendshipDbRepository;
import Repository.RepositoryInterface;
import Service.Exceptions.ServiceException;
import helpers.ObserverPattern.Observer;
import helpers.paging.Page;
import helpers.paging.Pageable;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class FriendshipService extends AbstractService<FriendshipID, Friendship> {
    ///
    /// @param foreignInterface Interface to be used in the service
    /*/// @param foreignValidator Validator to be used in the service*/
    public FriendshipService(RepositoryInterface<FriendshipID, Friendship> foreignInterface/*, ValidatorInterface<Friendship> foreignValidator*/) {
        super(foreignInterface/*, foreignValidator*/);
    }

    ///
    /// Adds a Friendship with the identifier fID, if possible
    /// @param fID Identifier of the Friendship to be added
    /// @throws ServiceException otherwise
    public Optional<Friendship> add(FriendshipID fID) {
        try {
            Friendship friendship = new Friendship(fID);
//            val.validate(friendship);
            return repo.add(friendship);
        } catch (PersistenceException fpe) {
            throw new ServiceException(fpe.getMessage());
        }

    }

    ///
    /// Removes all friendships of the user with the identifier userID
    /// @param userID Identifier of the user whose friendships are to be removed
    public void removeAllFriendshipsWith(String userID) {

        repo.stream().filter(f -> Objects.equals(f.getId().getFirst(), userID) ||
                Objects.equals(f.getId().getSecond(), userID))
                .map(Friendship::getId) // sau chiar Entity::ID
                .collect(Collectors.toList())
                .forEach(repo::remove);
    }

    ///
    /// Turns all the Friendships into a stream
    /// @return a stream with all the elements
    @Override
    public Stream<Friendship> stream(){
        return repo.stream();
    }

    ///
    /// Finds the first Friendship with the identifier id
    /// @param id id of the friendship to be searched for
    /// @return the friendship, if found, null otherwise
    @Override
    public Optional<Friendship> findOne(FriendshipID id){
//        return Optional.ofNullable(repo.findOne(id)).orElseThrow(() -> new PersistenceException("Friendship does not exist"));
        return repo.findOne(id);
    }

    ///
    /// @param userId the user whose friends to be searched for
    /// @param pageable the pageable that gives the rules
    /// @return the page with the searched friendships
    public Page<Friendship> findFriendsOnPage(Long userId, Pageable pageable){
        if(repo instanceof FriendshipDbRepository dbRepo){
            return dbRepo.findFriendsOnPage(userId, pageable);
        }
        else{
            throw new UnsupportedOperationException("Not an instance of database repository");
        }
    }


    @Override
    public void addObserver(Observer observer) {
        observerList.add(observer);
    }

    @Override
    public void removeObserver(Observer observer) {
        observerList.remove(observer);
    }

    @Override
    public void notifyObservers() {
        observerList.stream().forEach(Observer::update);
    }
}


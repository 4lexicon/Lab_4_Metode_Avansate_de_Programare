package Service;

import Domain.Entities.FriendRequest;
import Domain.Entities.Friendship;
import Domain.Entities.User;
import Domain.Validators.ValidatorInterface;
import Repository.Exceptions.PersistenceException;
import Repository.FriendRequestDbRepository;
import Repository.FriendshipDbRepository;
import Repository.RepositoryInterface;
import Service.Exceptions.ServiceException;
import helpers.ObserverPattern.Observer;
import helpers.paging.Page;
import helpers.paging.Pageable;

import java.util.Optional;
import java.util.stream.Stream;

public class FriendRequestService extends AbstractService<Long, FriendRequest> implements ServiceInterface<Long, FriendRequest>{
    ///
    /// @param foreignInterface The interface to be used in the service
    /*/// @param foreignValidator The validator to be used in the service*/
    public FriendRequestService(RepositoryInterface<Long, FriendRequest> foreignInterface/*, ValidatorInterface<FriendRequest> foreignValidator*/) {
        super(foreignInterface/*, foreignValidator*/);
    }


    ///
    /// Adds a Friendship with the identifier fID, if possible
    /// @param friendRequest the friend request to be added
    /// @throws ServiceException otherwise
    public Optional<FriendRequest> add(FriendRequest friendRequest) {
        try {
//            val.validate(friendRequest);
            return repo.add(friendRequest);

        } catch (PersistenceException fpe) {
            throw new ServiceException(fpe.getMessage());
        }

    }

    public Optional<FriendRequest> update(FriendRequest friendRequest){
//        User user = new User(id, firstName, lastName);
        Optional<FriendRequest> optionalFriendRequest = repo.update(friendRequest);
        if(optionalFriendRequest.isPresent()) return Optional.of(friendRequest);
        else return optionalFriendRequest;
    }

    ///
    /// @param userId the user whose received friend requests to be searched for
    /// @param pageable the pageable that gives the rules
    /// @return the page with the searched friend requests
    public Page<FriendRequest> findReceivedFriendRequestsOnPage(Long userId, Pageable pageable){
        if(repo instanceof FriendRequestDbRepository dbRepo){
            return dbRepo.findReceivedFriendRequestsOnPage(userId, pageable);
        }
        else{
            throw new UnsupportedOperationException("Not an instance of database repository");
        }
    }

    ///
    /// @return all the elements, as a stream
    @Override
    public Stream<FriendRequest> stream() {
        return repo.stream();
    }

    @Override
    public Optional<FriendRequest> findOne(Long id) {
        return repo.findOne(id);
    }

    @Override
    public void addObserver(Observer observer) {

    }

    @Override
    public void removeObserver(Observer observer) {

    }

    @Override
    public void notifyObservers() {

    }
}

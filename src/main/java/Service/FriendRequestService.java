package Service;

import Domain.Entities.FriendRequest;
import Domain.Validators.ValidatorInterface;
import Repository.Exceptions.PersistenceException;
import Repository.RepositoryInterface;
import Service.Exceptions.ServiceException;
import helpers.ObserverPattern.Observer;

import java.util.Optional;
import java.util.stream.Stream;

public class FriendRequestService extends AbstractService<Long, FriendRequest> implements ServiceInterface<Long, FriendRequest>{
    ///
    /// @param foreignInterface The interface to be used in the service
    /// @param foreignValidator The validator to be used in the service
    FriendRequestService(RepositoryInterface<Long, FriendRequest> foreignInterface, ValidatorInterface<FriendRequest> foreignValidator) {
        super(foreignInterface, foreignValidator);
    }


    ///
    /// Adds a Friendship with the identifier fID, if possible
    /// @param friendRequest the friend request to be added
    /// @throws ServiceException otherwise
    public Optional<FriendRequest> add(FriendRequest friendRequest) {
        try {
            val.validate(friendRequest);
            return repo.add(friendRequest);

        } catch (PersistenceException fpe) {
            throw new ServiceException(fpe.getMessage());
        }

    }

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

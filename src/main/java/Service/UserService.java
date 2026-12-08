package Service;

import Domain.Entities.User;
import Domain.Validators.Exceptions.ValidationException;
import Domain.Validators.ValidatorInterface;
import Repository.Exceptions.PersistenceException;
import Repository.PagingRepositoryInterface;
import Repository.RepositoryInterface;
import Service.Exceptions.ServiceException;
import helpers.ObserverPattern.Observer;
import helpers.paging.Page;
import helpers.paging.Pageable;
import java.util.Optional;
import java.util.Random;
import java.util.stream.Stream;

public class UserService extends AbstractService<String, User> implements ServiceInterface<String, User> {
    ///
    /// @param foreignInterface Interface to be used in the service
    /*/// @param foreignValidator Validator to be used in the service*/
    public UserService(RepositoryInterface<String, User> foreignInterface/*, ValidatorInterface<User> foreignValidator*/) {
        super(foreignInterface/*, foreignValidator.andThen(t -> {
            if(t.getFirstName() != null &&
                    t.getLastName() != null &&
                    !t.getFirstName().isEmpty() &&
               !t.getLastName().isEmpty()

            )
                if(!Character.isUpperCase(t.getFirstName().charAt(0)) || !Character.isUpperCase(t.getLastName().charAt(0))) {
                    throw new ValidationException("Numele si prenumele trebuie sa inceapa cu litera mare");
                }
        })*/);
    }

    ///
    /// Adds a user with the name firstName, if possible
    /// @param firstName First name of the User to be added
    /// @param lastName First name of the User to be added
    /// @throws ServiceException otherwise
    public User add(String firstName, String lastName){
        try{

//            String id = java.util.UUID.randomUUID().toString().substring(0, 4);
            Random r  = new Random();
            String id = Long.toString(r.nextLong(10000));
            User user = new User(id, firstName, lastName);
//            val.validate(user);

            Optional<User> userReturned = repo.add(user);
            if(userReturned.isPresent()) return userReturned.get();
            else return user;

        }catch (ValidationException iue){
            throw new ServiceException(iue.getMessage());
        }
    }

    public User update(String id, String firstName, String lastName){
        User user = new User(id, firstName, lastName);
        Optional<User> optionalUser = repo.update(user);
        if(optionalUser.isPresent()) return optionalUser.get();
        else return user;
    }

    ///
    /// @return a stream of all the elements
    @Override
    public Stream<User> stream(){
        return repo.stream();
    }

    ///
    /// @param id id of the user to be searched for
    /// @return the user, if found, null otherwise
    @Override
    public Optional<User> findOne(String id){
        return Optional.ofNullable(repo.findOne(id)).orElseThrow(() -> new PersistenceException("User does not exist"));
    }

    ///
    /// @param pageable the object which gives the
    /// @return the Page with the users
    public Page<User> findAllOnPage(Pageable pageable){
        if(repo instanceof PagingRepositoryInterface<String, User> pagingRepo){
            return pagingRepo.findAllOnPage(pageable);
        }
        else{
            throw new UnsupportedOperationException("Not a paging repository");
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

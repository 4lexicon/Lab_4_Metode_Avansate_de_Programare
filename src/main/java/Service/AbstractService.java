package Service;
import Domain.Entities.Entity;
import Domain.Validators.ValidatorInterface;
import Repository.*;
import Repository.Exceptions.PersistenceException;
import Repository.Exceptions.RepositoryException;
import Service.Exceptions.ServiceException;

import java.util.Optional;

///
/// @param <ID> data type of the identifier of the objects to be worked with in the service
/// @param <E> data type of the objects to be worked with in the service
public abstract class AbstractService<ID, E extends Entity<ID>> implements ServiceInterface<ID, E>{

    RepositoryInterface<ID, E> repo;
    ValidatorInterface<E> val;

    ///
    /// @param foreignInterface The interface to be used in the service
    /// @param foreignValidator The validator to be used in the service
    AbstractService(RepositoryInterface<ID, E> foreignInterface, ValidatorInterface<E> foreignValidator){
        this.repo = foreignInterface;
        this.val = foreignValidator;
    }

    ///
    /// Removes the object with the identifier equal to id, if possible
    /// @param id Identifier of the object to be removed
    /// @throws ServiceException otherwise
    public void remove(ID id){
//        try{
//            Optional<E> result = repo.remove(id);
//        } catch (PersistenceException | RepositoryException e) {
//            throw new ServiceException(e.getMessage());
//        }
        Optional<E> result = repo.remove(id);
        if(result.isEmpty()){
            throw new ServiceException("Nu exista obiect cu id-ul " + id);
        }
    }

    ///
    /// @return returns all the objects in the repository
    public Iterable<E> getAll(){
        return repo.getAll();
    }
}

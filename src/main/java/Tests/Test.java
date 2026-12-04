package Tests;

import Domain.Entities.Friendship;
import Domain.Entities.FriendshipID;
import Domain.Entities.User;
import Domain.Validators.Exceptions.InvalidFriendshipException;
import Domain.Validators.Exceptions.InvalidUserException;
import Domain.Validators.FriendshipValidator;
import Domain.Validators.UserValidator;
import Domain.Validators.ValidatorInterface;
import Repository.*;
//import Repository.Exceptions.FriendshipPersistenceException;
import Repository.Exceptions.PersistenceException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Test {

    private void runEntitiesTests(){
        User user = new User("1111", "Ana", "Anica");
        assert(Objects.equals(user.getId(), "1111"));
        assert(Objects.equals(user.getFirstName(), "Ana"));
        assert(Objects.equals(user.getLastName(), "Anica"));


        FriendshipID fID = new FriendshipID("1", "2");
        assert(Objects.equals(fID.getFirst(), "1"));
        assert(Objects.equals(fID.getSecond(), "2"));

        Friendship friendship = new Friendship(fID, LocalDateTime.now());

        assert(Objects.equals(friendship.getId(), fID));
        assert(Objects.equals(friendship.getId().getFirst(), fID.getFirst()));
        assert(Objects.equals(friendship.getId().getSecond(), fID.getSecond()));


    }

    private void runValidationTests(){
        User user1 = new User("", "Alice", "Yes");
        User user2 = new User(" ", "Bob", "TheBuilder");

        ValidatorInterface<User> userVal = new UserValidator();
        try {
            userVal.validate(user1);
            assert(false);
        }catch(InvalidUserException iue){
            assert(true);
        }

        try {
            userVal.validate(user2);
            assert(false);
        }catch(InvalidUserException iue){
            assert(true);
        }

//        ValidatorInterface<Friendship> friendshipVal = new FriendshipValidator();

        List<Friendship> friendships= new ArrayList<>();

        FriendshipID fID1 = new FriendshipID("", "123");
        Friendship friendship1 = new Friendship(fID1, LocalDateTime.now());
        friendships.add(friendship1);

        FriendshipID fID2 = new FriendshipID(" ", "123");
        Friendship friendship2 = new Friendship(fID2, LocalDateTime.now());
        friendships.add(friendship2);

        FriendshipID fID3 = new FriendshipID("123", "123");
        Friendship friendship3 = new Friendship(fID2, LocalDateTime.now());
        friendships.add(friendship3);

        FriendshipID fID4 = new FriendshipID("123", "");
        Friendship friendship4 = new Friendship(fID4, LocalDateTime.now());
        friendships.add(friendship4);

        FriendshipID fID5 = new FriendshipID("123", " ");
        Friendship friendship5 = new Friendship(fID5, LocalDateTime.now());
        friendships.add(friendship5);

        for(Friendship f : friendships){
            try {
//                friendshipVal.validate(f);
                assert (false);
            }catch(InvalidFriendshipException ife){
                assert(true);
            }
        }

    }

    private void runDomainTests(){
        runEntitiesTests();
        runValidationTests();
    }

    private void runInMemoryRepositoryTests() {
        InMemoryRepository<String, User> userRepo = new UserInMemoryRepository(new UserValidator());

        assert(userRepo.size() == 0);

        userRepo.add(new User("1", "Ana", "Anica"));

        assert(userRepo.size() == 1);
        try{
            userRepo.add(new User("1", "AltaAna", "AltaAnica"));
            assert(false);
        }catch(PersistenceException upe){
            assert(true);
        }

        assert(userRepo.size() == 1);
        for( var v : userRepo.getAll()){

            System.out.println(v.getId());
            System.out.println(v.getFirstName());
            System.out.println(v.getLastName());
        }
        userRepo.add(new User("2", "Bob", "AnotherBuilder"));
        assert(userRepo.size() == 2);

        if(userRepo.getAll() instanceof List<?>){
            assert(((List<?>)userRepo.getAll()).size() == 2);
        }

        userRepo.remove("2");
        assert(userRepo.size() == 1);

        try{
            userRepo.remove("3");
            assert(false);
        }catch(PersistenceException upe){
            assert(true);
        }

        assert(userRepo.size() == 1);

        // AICI PUTEM ABSTRACTIZA / GENERALIZA SI TESTELE CU O CLASA ABSTRACTA,
        // SE POATE IMPLEMETA ULTERIOR
//        RepositoryInterface<String, User> userRepo2;
        InMemoryRepository<FriendshipID, Friendship> friendshipRepo = new FriendshipInMemoryRepository(new FriendshipValidator(userRepo));

        assert(friendshipRepo.size() == 0);

        friendshipRepo.add(new Friendship(new FriendshipID("1", "2"), LocalDateTime.now()));

        assert(friendshipRepo.size() == 1);
        try{
            friendshipRepo.add(new Friendship(new FriendshipID("2", "1"), LocalDateTime.now()));
            assert(false);
        }catch(PersistenceException fpe){
            assert(true);
        }

        assert(friendshipRepo.size() == 1);
        FriendshipID f = new FriendshipID("2","3");
        friendshipRepo.add(new Friendship(f, LocalDateTime.now()));
        assert(userRepo.size() == 2);

        if(userRepo.getAll() instanceof List<?>){
            assert(((List<?>)userRepo.getAll()).size() == 2);
        }

        friendshipRepo.remove(f);
        assert(userRepo.size() == 1);

        try{
            friendshipRepo.remove(f);
            assert(false);
        }catch(PersistenceException upe){
            assert(true);
        }

        assert(userRepo.size() == 1);
    }

    private void runFileRepositoryTests(){

    }

    private void runRepositoryTests(){
        runInMemoryRepositoryTests();
        runFileRepositoryTests();
    }

    public void runAllTests() {
        runDomainTests();
        runRepositoryTests();
    }
}

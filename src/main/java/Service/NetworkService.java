package Service;

import Domain.Entities.Friendship;
import Domain.Entities.FriendshipID;
import Domain.Entities.User;
import Domain.Validators.FriendshipValidator;
import Domain.Validators.UserValidator;
import Repository.*;
import Repository.Exceptions.PersistenceException;
import util.paging.Page;
import util.paging.Pageable;

import java.io.IOException;
import java.io.InputStream;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

public class NetworkService {

    UserService usrv;
    FriendshipService fsrv;
    Properties properties = new Properties();
    int pageSize;

    ///
    /// @param usrv User service to be used in the network service
    /// @param fsrv Friendship service to be used in the network service
    public NetworkService(UserService usrv, FriendshipService fsrv) {
        this.usrv = usrv;
        this.fsrv = fsrv;
        try(InputStream stream = getClass().getClassLoader().getResourceAsStream("config.properties")) {
            if(stream == null){
                throw new PersistenceException("Fisierul nu a fost gasit");
            }

            properties.load(stream);
            String repositoryPageSizeString = properties.getProperty("db.pageSize");

            if(repositoryPageSizeString == null){
                throw new PersistenceException("Tipul repository-ului este invalid!");
            }

            this.pageSize = Integer.parseInt(repositoryPageSizeString);

        }
        catch(IllegalArgumentException iae){
            throw new PersistenceException("Argument invalid: " + iae.getMessage(), iae);
        }
        catch (IOException ioe) {
            throw new PersistenceException("Eroare de citire: " + ioe.getMessage() , ioe);
        }
    }

    ///
    /// Adds a user with the fist name firstName and last name lastName, if possible
    /// @param firstName First name of the User to be added
    /// @param lastName First name of the User to be added
    public void addUser(String firstName, String lastName){
        usrv.add(firstName, lastName);
    }

    ///
    /// Removes a user with the identifier id, if possible
    /// @param id Identifier of the User to be removed
    public void removeUser(String id){
        fsrv.removeAllFriendshipsWith(id);
        usrv.remove(id);
    }

    ///
    /// @return all users
    public Iterable<User> getAllUsers(){
        return usrv.getAll();
    }

    ///
    /// Adds a Friendship with the FriendshipID fID, if possible
    /// @param fID Identifier of the Friendship to be added
    public void addFriendship(FriendshipID fID){
        fsrv.add(fID);
    }

    ///
    /// Removes a Friendship with the FriendshipID fID, if possible
    /// @param fID Identifier of the Friendship to be removed
    public void removeFriendship(FriendshipID fID){
        fsrv.remove(fID);
    }

    ///
    /// @return all friendships
    public Iterable<Friendship> getAllFriendsihps(){
        return fsrv.getAll();
    }

    ///
    /// @return the adjacency list of the friendships
    private Map<String, List<String>> getAdjacencyList(){
        return usrv.stream()
                .collect(Collectors
                        .toMap(User::getID,
                                user -> fsrv.stream()
                                        .filter(f -> Objects.equals(f.getFirstUserID(), user.getID())
                                                || Objects.equals(f.getSecondUserID(), user.getID()))
                                        .map(f -> f.getOtherUserID(user.getID()))
                                        .collect(Collectors.toList())));
    }

    ///
    /// @return all the communities
    public List<Set<String>> getAllCommunities(){
        Map<String, List<String>> adjacencyList = this.getAdjacencyList();
        Set<String> visited = new HashSet<>();
        List<Set<String>> allCommunities = new ArrayList<>();

        adjacencyList.keySet()
                .stream()
                .filter(visited::add)
                .forEach(key -> {
                    Set<String> currentCommunity = new HashSet<>();
                    dfsRec(adjacencyList, visited, currentCommunity, key);
                    allCommunities.add(currentCommunity);
                });
        return allCommunities;
    }

    ///
    /// @return the number of communities
    public long getNoOfCommunities(){
//        Map<String, List<String>> adjacencyList = this.getAdjacencyList();
//        Set<String> visited = new HashSet<>();

//        return adjacencyList.keySet()
//                .stream()
//                .filter(key ->{
//            if(visited.add(key)) {                       // if it already exists, it just ignores it
//                dfsRec(adjacencyList, visited, key); // sau aici daca facem fara AtomicInteger
//                return true;
//            }
//            return false;
//        }).count();
        return getAllCommunities().size();
    }

    ///
    /// @return the most sociable community
    public Set<String> getMostSociableCommunity(){
        String startingPointPerson = null;

        Map<String, List<String>> adjacencyList = this.getAdjacencyList();
        Set<String> visited = new HashSet<>();
        Set<String> currentCommunity = new HashSet<>();

        Optional<String> keyMax =
        adjacencyList.keySet().stream()
                .max(Comparator
                        .comparingInt(key -> dfsLongestPath(adjacencyList, new HashSet<>(), key)));

        if(keyMax.isPresent()){
            startingPointPerson = keyMax.get();
        }

        if(startingPointPerson != null) {
            dfsRec(adjacencyList, visited, currentCommunity, startingPointPerson);
        }
        return visited;
    }

    ///
    /// @param adj the friends of the current person
    /// @param visited the visited friends of the current person
    /// @param current the current person
    private void dfsRec(Map<String, List<String>> adj, Set<String> visited, Set<String> currentCommunity, String current){
        visited.add(current);
        currentCommunity.add(current);
//        adj.getOrDefault(current, Collections.emptyList()) // in caz ca nu exista key, dar nu ar trebui sa se intample
        adj.get(current)
                .stream()
                .filter(v -> !visited.contains(v))
                .forEach(v -> dfsRec(adj, visited, currentCommunity, v));
    }

    ///
    /// @param adj the friends of the current person
    /// @param visited the visited friends of the current person
    /// @param current the current person
    /// @return the longest path between two people
    private int dfsLongestPath(Map<String, List<String>> adj, Set<String> visited, String current){
        int greatestLength = 0;
        visited.add(current);
        for(String neighbor : adj.get(current)){
            if(!visited.contains(neighbor)){
                int currentLength =  1 + dfsLongestPath(adj, visited, neighbor);
                if(currentLength > greatestLength){
                    greatestLength = currentLength;
                }
            }
        }
        visited.remove(current);
        return greatestLength;
    }

    ///
    /// @param id id of the user to be searched for
    /// @return A container holding the user, if found, an empty container otherwise
    public Optional<User> findOneUser(String id){
        return usrv.findOne(id);
    }

    ///
    /// @param id id of the friendship to be searched for
    /// @return A container holding the friendship, if found, an empty container otherwise
    public Optional<Friendship> findOneFriendship(FriendshipID id){
        return fsrv.findOne(id);
    }

    ///
    /// @param page the page number from which we extract the information
    /// @return the Page with the users
    public Page<User> findAllUsersOnPage(int page){
        Pageable pageable = new Pageable(page, this.pageSize);
        if(pageable.pageNumber() < 0 || pageable.pageSize() <= 0){
            throw new IllegalArgumentException("Page number is < 0 or pageSize is <= 0");
        }
        Page<User> pg = usrv.findAllOnPage(pageable);
        return pg.totalNumberOfElements() == 0 ? new Page<User>(Collections.emptyList(), 0) : usrv.findAllOnPage(pageable);
    }

    ///
    /// @param userId the user whose friends to be searched for
    /// @param page the page on which to find the friends
    /// @return the page with the searched friendships
    public Page<Friendship> findFriendsOnPage(Long userId, int page){
        Pageable pageable = new Pageable(page, this.pageSize);
        if(pageable.pageNumber() < 0 || pageable.pageSize() <= 0){
            throw new IllegalArgumentException("Page number is < 0 or pageSize is <= 0");
        }


        Page<Friendship> pg = fsrv.findFriendsOnPage(userId, pageable);
        return pg.totalNumberOfElements() == 0 ? new Page<Friendship>(Collections.emptyList(), 0) : fsrv.findFriendsOnPage(userId, pageable);
    }

}

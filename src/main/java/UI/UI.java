package UI;
import Domain.Entities.FriendshipID;
import Domain.Validators.Exceptions.ValidationException;
import Repository.Exceptions.PersistenceException;
import Repository.Exceptions.RepositoryException;
import Service.*;
import Service.Exceptions.ServiceException;
import java.util.Scanner;
import java.util.Set;
import java.util.stream.Collectors;

public class UI {
    public NetworkService nsrv;

    public UI(NetworkService nsrv){
        this.nsrv = nsrv;
    }

    /// The function that makes the UI run
    public void run() {
        Scanner myScanner = new Scanner(System.in);
        while (true) {
            System.out.println("1.User operations");
            System.out.println("2.Friendship operations");
            System.out.println("3.Get number of communities");
            System.out.println("4.Get biggest community (comm with the longest road)");
            System.out.println("a.GetAll Users and Friendships");
            System.out.println("0.Exit");
            String myOption = myScanner.nextLine();
            switch (myOption) {
                case "a":
                    System.out.print("ID's for all Users: ");
                    nsrv.getAllUsers().forEach(user ->
                        System.out.print( user.getID() + ", ")
                    );
                    System.out.println();
                    System.out.print("ID's for all friendships:\n");
                    nsrv.getAllFriendsihps().forEach( friendship ->
                        System.out.print("(" + friendship.getID().getFirst() + ", " + friendship.getID().getSecond() +")" + "\n")
                    );
                    System.out.println();
                    break;
                case "0":
                    return;
                case "1":
                    System.out.println("1.Add User");
                    System.out.println("2.Remove User");
                    String myOption2 = myScanner.nextLine();

                    switch (myOption2) {
                        case "1":
                            System.out.print("User's first name: ");
                            String myOption3 = myScanner.nextLine();
                            System.out.print("User's last name: ");
                            String myOption32 = myScanner.nextLine();
                            try {
                                nsrv.addUser(myOption3, myOption32);
                                System.out.println("Userul " + myOption3 + " a fost adaugat cu succes!");
                            } catch (ValidationException | PersistenceException | ServiceException | RepositoryException e) {
                                System.out.println(e.getMessage());
                            }
                            break;
                        case "2":
                            System.out.print("User ID: ");
                            String myOption4 = myScanner.nextLine();
                            try {
                                nsrv.removeUser(myOption4);
                                System.out.println("Userul " + myOption4 + " a fost sters cu succes!");

                            } catch (PersistenceException | ServiceException | RepositoryException e) {
                                System.out.println(e.getMessage());
                            }
                            break;
                    }
                    break;
                case "2":
                    System.out.println("1.Add Friendship");
                    System.out.println("2.Remove Friendship");
                    String myOption5 = myScanner.nextLine();
                    switch (myOption5) {
                        case "1":
                            System.out.print("First User's ID: ");
                            String myOption7 = myScanner.nextLine();

                            System.out.print("Second User's ID: ");
                            String myOption8 = myScanner.nextLine();
                            try {
                                nsrv.addFriendship(new FriendshipID(myOption7, myOption8));
                                System.out.println("Userul " + myOption7 + " este acum prieten cu Userul " + myOption8);
                            } catch (PersistenceException | RepositoryException | ValidationException | ServiceException fpe) {
                                System.out.println(fpe.getMessage());
                            }
                            break;
                        case "2":
                            System.out.print("First User's ID: ");
                            String myOption9 = myScanner.nextLine();

                            System.out.print("Second User's ID: ");
                            String myOption10 = myScanner.nextLine();
                            try {
                                nsrv.removeFriendship(new FriendshipID(myOption9, myOption10));
                                System.out.println("Userul " + myOption9 + " nu mai este prieten cu Userul " + myOption10);
                            } catch (PersistenceException | RepositoryException | ServiceException | ValidationException e) {
                                System.out.println(e.getMessage());
                            }
                            break;
                    }
                    break;
                case "3":
                    long numberOfCommunities = nsrv.getNoOfCommunities();
                    System.out.println("Exista " + numberOfCommunities + " comunitati\n");

                    break;
                case "4":
                    Set<String> mostSociableCommunity = nsrv.getMostSociableCommunity();
                    System.out.println("Cea mai sociabila comunitate este:");
                    mostSociableCommunity.forEach(s ->
                        System.out.print(s + " ")
                    );
                    System.out.println();
                    break;
                default:
                    System.out.println("Comanda necunoscuta");
            }
        }
    }

}

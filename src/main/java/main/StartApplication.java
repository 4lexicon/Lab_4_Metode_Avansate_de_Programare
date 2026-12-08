package main;

import Domain.Entities.*;
import Domain.Entities.FriendshipID;
import Domain.Validators.Exceptions.ValidationException;
import Repository.*;
import Repository.Exceptions.PersistenceException;
import Repository.Exceptions.RepositoryException;
import Service.FriendRequestService;
import Service.FriendshipService;
//import Service.NetworkService;
import Service.UserService;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import utilitary.controllers.MainWindowController;

import java.io.IOException;

public class StartApplication extends Application {
    static void main(String[] args) {
        //    Test t = new Test();
        //    t.runAllTests();
        launch(args);
//        try {
//            RepositoryFactory repositoryFactory = new RepositoryFactory();
//            ValidatorInterface<User> userValidator = new UserValidator();
//            RepositoryInterface<String, User> userRepo = repositoryFactory.createUserRepository();
//            ValidatorInterface<Friendship> friendshipValidator = new FriendshipValidator(userRepo);
//            RepositoryInterface<FriendshipID, Friendship> friendshipRepo = repositoryFactory.createFriendshipRepository();
//            UserService usrv = new UserService(userRepo);
//            FriendshipService fsrv = new FriendshipService(friendshipRepo);
//            NetworkService nsrv = new NetworkService(usrv, fsrv);
////            UI myUI = new UI(nsrv);
////            myUI.run();
//
//        } catch (PersistenceException | ValidationException | UnsupportedOperationException | RepositoryException e) {
//            System.out.println(e.getMessage());
//        }
    }
    @Override
    public void start(Stage primaryStage){
        try {
            FXMLLoader loader = new FXMLLoader(StartApplication.class.getResource("/gui/MainWindow.fxml"));
//            FXMLLoader loader = new FXMLLoader(Application.class.getResource("C:\\Users\\User\\IdeaProjects\\Lab_4_Gradle_Kotlin\\src\\main\\resources\\gui\\MainWindow.fxml"));
//            loader.setLocation(getClass().getResource("src/main/resources/gui/MainWindow.fxml")); // URL
            Scene scene = loader.load();
            MainWindowController controller = loader.getController();

            RepositoryFactory repositoryFactory = new RepositoryFactory();
            RepositoryInterface<String, User> userRepo = repositoryFactory.createUserRepository();
            RepositoryInterface<FriendshipID, Friendship> friendshipRepo = repositoryFactory.createFriendshipRepository();
            RepositoryInterface<Long, FriendRequest> friendRequestRepo = repositoryFactory.createFriendRequestRepository();
            UserService usrv = new UserService(userRepo);
            FriendshipService fsrv = new FriendshipService(friendshipRepo);
            FriendRequestService frsrv = new FriendRequestService(friendRequestRepo);
            controller.setUserService(usrv);
            controller.setFriendshipService(fsrv);
            controller.setFriendRequestService(frsrv);


            primaryStage.setScene(scene);
            primaryStage.show();

        } catch (IOException | PersistenceException | ValidationException | UnsupportedOperationException | RepositoryException e){
//        } catch (Exception e){
            System.out.println(e.getMessage());
        }
    }
}
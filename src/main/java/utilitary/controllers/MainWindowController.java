package utilitary.controllers;

import Domain.Entities.FriendRequest;
import Domain.Entities.Friendship;
import Domain.Entities.User;
import Repository.Exceptions.PersistenceException;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;

import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.Properties;

import javafx.scene.control.Button;

import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

public class MainWindowController {
    private Properties properties;
    long pageSize = 0;
    long totalPages = 0;
//    User

    @FXML private TableView<User> usersTable;
    @FXML private TableColumn<User, Long> idColumnUsers;
    @FXML private TableColumn<User, String> firstNameUsers;
    @FXML private TableColumn<User, String> lastNameUsers;
    @FXML private Button prevButtonUsers;
    @FXML private Button nextButtonUsers;
    @FXML private Label pageLabelUsers;
    @FXML private Button addButtonUsers;
    @FXML private Button editButtonUsers;
    @FXML private Button deleteButtonUsers;

    @FXML private TableView<Friendship> friendshipsTable;
    @FXML private TableColumn<User, Long> idColumnFriendships;
    @FXML private TableColumn<User, String> firstNameFriendships;
    @FXML private TableColumn<User, String> lastNameFriendships;
    @FXML private TableColumn<User, LocalDateTime> friendsSinceFriendships;
    @FXML private Button prevButtonFriendships;
    @FXML private Button nextButtonFriendships;
    @FXML private Label pageLabelFriendships;
    @FXML private Button deleteButtonFriendships;

    @FXML private TableView<FriendRequest> friendRequestsTable;
    @FXML private TableColumn<User, String> firstNameFriendRequests;
    @FXML private TableColumn<User, String> lastNameFriendRequests;
    @FXML private Button prevButtonFriendRequests;
    @FXML private Button nextButtonFriendRequests;
    @FXML private Label pageLabelFriendRequests;
    @FXML private Button addButtonFriendRequests;
    @FXML private Button editButtonFriendRequests;
    @FXML private Button deleteButtonFriendRequests;

    public ObservableList<User> usersModel = FXCollections.observableArrayList();

    public MainWindowController() {
        initialize();
    }
    public void initialize(){

        try(InputStream stream = getClass().getClassLoader().getResourceAsStream("config.properties")){
            this.properties = new Properties();
            properties.load(stream);
            pageSize = Long.parseLong(properties.getProperty("db.pageSize"));
//            totalPages =

        }catch(IOException e){
            throw new PersistenceException("Nothing in config files");
        }
    }



}

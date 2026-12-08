package utilitary.controllers;

import Domain.Criteria.FriendRequestStatusType;
import Domain.Entities.FriendRequest;
import Domain.Entities.Friendship;
import Domain.Entities.FriendshipID;
import Domain.Entities.User;
import Repository.Exceptions.PersistenceException;
import Service.FriendRequestService;
import Service.FriendshipService;
import Service.ServiceInterface;
import Service.UserService;
import helpers.Tuple.Tuple;
import helpers.paging.Page;
import helpers.paging.Pageable;
import javafx.beans.binding.Bindings;
import javafx.beans.binding.BooleanBinding;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;

import java.io.IOException;
import java.io.InputStream;
import java.security.Provider;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;

import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.KeyCode;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class MainWindowController {
    private Properties properties;
    int pageSize = 0;

    private Page<User> pageUser = null;
    private Pageable pageableUser = null;

    private Page<Tuple<User, LocalDateTime>> pageFriendship = null;
    private Pageable pageableFriendship = null;

    private Page<Tuple<User, FriendRequest>> pageFriendRequest = null;
    private Pageable pageableFriendRequest = null;


    private UserService userService = null;
    private FriendshipService friendshipService = null;
    private FriendRequestService friendRequestService = null;

    @FXML private TableView<User> usersTable;
    @FXML private TableColumn<User, Long> idColumnUsers;
    @FXML private TableColumn<User, String> firstNameColumnUsers;
    @FXML private TableColumn<User, String> lastNameColumnUsers;
    @FXML private Button prevButtonUsers;
    @FXML private Button nextButtonUsers;
    @FXML private Label pageLabelUsers;
    @FXML private Button addButtonUsers;
    @FXML private Button editButtonUsers;
    @FXML private Button deleteButtonUsers;

    @FXML private TableView<Tuple<User, LocalDateTime>> friendshipsTable;
    @FXML private TableColumn<Tuple<User, Long>, Long> idColumnFriendships;
    @FXML private TableColumn<Tuple<User, String>, String> firstNameColumnFriendships;
    @FXML private TableColumn<Tuple<User, String>, String> lastNameColumnFriendships;
    @FXML private TableColumn<Tuple<User, LocalDateTime>, LocalDateTime> friendsSinceColumnFriendships;
    @FXML private Button prevButtonFriendships;
    @FXML private Button nextButtonFriendships;
    @FXML private Label pageLabelFriendships;
    @FXML private Button deleteButtonFriendships;

    @FXML private TableView<Tuple<User, FriendRequest>> friendRequestsTable;
    @FXML private TableColumn<Tuple<User, FriendRequest>, Long> idColumnFriendRequests;
    @FXML private TableColumn<Tuple<User, FriendRequest>, String> firstNameColumnFriendRequests;
    @FXML private TableColumn<Tuple<User, FriendRequest>, String> lastNameColumnFriendRequests;
    @FXML private TableColumn<Tuple<User, FriendRequest>, FriendRequestStatusType> statusColumnFriendRequests;
    @FXML private TableColumn<Tuple<User, FriendRequest>, LocalDateTime> dateColumnFriendRequests;
    @FXML private Button prevButtonFriendRequests;
    @FXML private Button nextButtonFriendRequests;
    @FXML private Label pageLabelFriendRequests;
    @FXML private Button addButtonFriendRequests;
    @FXML private Button editButtonFriendRequests;
    @FXML private Button deleteButtonFriendRequests;

    public ObservableList<User> usersModel = FXCollections.observableArrayList();
    public ObservableList<Friendship> friendshipsModel = FXCollections.observableArrayList();
    public ObservableList<FriendRequest> friendRequestsModel = FXCollections.observableArrayList();

    User selectedUser = null; //usersTable.getSelectionModel().getSelectedItem();
    Tuple<User, LocalDateTime> selectedFriendship = null; //friendshipsTable.getSelectionModel().getSelectedItem();
    Tuple<User, FriendRequest> selectedFriendRequest = null; //friendRequestsTable.getSelectionModel().getSelectedItem();

//    public MainWindowController() {
//        initialize();
//    }

    /// initialize everything
    @FXML
    public void initialize(){

        try(InputStream stream = getClass().getClassLoader().getResourceAsStream("config.properties")){
            this.properties = new Properties();
            properties.load(stream);
            pageSize = Integer.parseInt(properties.getProperty("db.pageSize"));
            pageableUser = new Pageable(0, pageSize);
            pageableFriendship = new Pageable(0, pageSize);
            pageableFriendRequest = new Pageable(0, pageSize);

//            totalPages =
            initUserTable();
            initFriendshipTable();
            initFriendRequestTable();
        }catch(IOException | NullPointerException e){
            throw new PersistenceException("Nothing in config files");
//            e.printStackTrace();
        }
    }

    /// init user table
    void initUserTable(){

         idColumnUsers.setCellValueFactory(new PropertyValueFactory<>("id"));
//         idColumnUsers.setCellValueFactory(cellData -> new SimpleObjectProperty<>(Long.parseLong(cellData.getValue().getId())));
         firstNameColumnUsers.setCellValueFactory(new PropertyValueFactory<>("firstName"));
         lastNameColumnUsers.setCellValueFactory(new PropertyValueFactory<>("lastName"));

         usersTable.setItems(usersModel);

         var noSelection = usersTable.getSelectionModel().selectedItemProperty().isNull();
         deleteButtonUsers.disableProperty().bind(noSelection);
         editButtonUsers.disableProperty().bind(noSelection);
         usersTable.setOnKeyPressed(x -> {
            if(x.getCode()== KeyCode.ESCAPE) {
                usersTable.getSelectionModel().clearSelection();
            }
         });

        usersTable.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) ->{
            selectedUser = usersTable.getSelectionModel().getSelectedItem();
//            if(oldValue == null || newValue == null){
//                return;
//            }
            loadFriendshipPage();
            loadFriendRequestPage();
        });
    }
    /// init friendship table
    void initFriendshipTable(){
//        idColumnFriendships.setCellValueFactory(new PropertyValueFactory<>("id"));
//        firstNameColumnFriendships.setCellValueFactory(new PropertyValueFactory<>("firstName"));
//        lastNameColumnFriendships.setCellValueFactory(new PropertyValueFactory<>("lastName"));
//        friendsSinceColumnFriendships.setCellValueFactory(new PropertyValueFactory<>("dateTime"));

        idColumnFriendships.setCellValueFactory(cellData -> {
           Tuple<User, Long> tuple = cellData.getValue();
           if(tuple == null)
               return new SimpleObjectProperty<>(null);
           User user = tuple.getFirst();
           String id = (user == null) ? null : user.getId();
           if(id == null)
               return new SimpleObjectProperty<>(null);
           return new SimpleObjectProperty<>(Long.parseLong(id));
        });

        firstNameColumnFriendships.setCellValueFactory(cellData -> {
            Tuple<User, String> tuple = cellData.getValue();
            if(tuple == null)
                return new SimpleObjectProperty<>(null);
            User user = tuple.getFirst();
            String firstName = (user == null) ? "" : user.getFirstName();
            if(Objects.equals(firstName, ""))
                return new SimpleStringProperty("");
            return new SimpleStringProperty(firstName);
        });

        lastNameColumnFriendships.setCellValueFactory(cellData -> {
            Tuple<User, String> tuple = cellData.getValue();
            if(tuple == null)
                return new SimpleObjectProperty<>(null);
            User user = tuple.getFirst();
            String lastName = (user == null) ? "" : user.getLastName();
            if(Objects.equals(lastName, ""))
                return new SimpleStringProperty("");
            return new SimpleStringProperty(lastName);
        });

        friendsSinceColumnFriendships.setCellValueFactory(cellData -> {
            Tuple<User, LocalDateTime> tuple = cellData.getValue();
            if(tuple == null)
                return new SimpleObjectProperty<>(null);
            LocalDateTime localDateTime = (tuple.getSecond() == null) ? null : tuple.getSecond();
            if(Objects.equals(localDateTime, null))
                return new SimpleObjectProperty<>(null);
            return new SimpleObjectProperty<>(localDateTime);
        });

        var noSelection = friendshipsTable.getSelectionModel().selectedItemProperty().isNull();

        deleteButtonFriendships.disableProperty().bind(noSelection);
        friendshipsTable.setOnKeyPressed(x -> {
            if(x.getCode()== KeyCode.ESCAPE) {
                friendshipsTable.getSelectionModel().clearSelection();
            }
        });

        friendshipsTable.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) ->{
            selectedFriendship = friendshipsTable.getSelectionModel().getSelectedItem();
//            if(oldValue == null || newValue == null){
//                return;
//            }
        });


    }
    /// init friend request table
    void initFriendRequestTable(){
//        idColumnFriendRequests.setCellValueFactory(new PropertyValueFactory<>("id"));
//        firstNameColumnFriendRequests.setCellValueFactory(new PropertyValueFactory<>("firstName"));
//        lastNameColumnFriendRequests.setCellValueFactory(new PropertyValueFactory<>("lastName"));
//        statusColumnFriendRequests.setCellValueFactory(new PropertyValueFactory<>("status"));
//        dateColumnFriendRequests.setCellValueFactory(new PropertyValueFactory<>("date"));

        idColumnFriendRequests.setCellValueFactory(cellData -> {
            Tuple<User, FriendRequest> tuple = cellData.getValue();
            if(tuple == null)
                return new SimpleObjectProperty<>(null);
            User user = tuple.getFirst();
            String id = (user == null) ? null : user.getId();
            if(id == null)
                return new SimpleObjectProperty<>(null);
            return new SimpleObjectProperty<>(Long.parseLong(id));
        });

        firstNameColumnFriendRequests.setCellValueFactory(cellData -> {
            Tuple<User, FriendRequest> tuple = cellData.getValue();
            if(tuple == null)
                return new SimpleObjectProperty<>(null);
            User user = tuple.getFirst();
            String firstName = (user == null) ? "" : user.getFirstName();
            if(Objects.equals(firstName, ""))
                return new SimpleStringProperty("");
            return new SimpleStringProperty(firstName);
        });

        lastNameColumnFriendRequests.setCellValueFactory(cellData -> {
            Tuple<User, FriendRequest> tuple = cellData.getValue();
            if(tuple == null)
                return new SimpleObjectProperty<>(null);
            User user = tuple.getFirst();
            String lastName = (user == null) ? "" : user.getLastName();
            if(Objects.equals(lastName, ""))
                return new SimpleStringProperty("");
            return new SimpleStringProperty(lastName);
        });

        statusColumnFriendRequests.setCellValueFactory(cellData -> {
            Tuple<User, FriendRequest> tuple = cellData.getValue();
            if(tuple == null)
                return new SimpleObjectProperty<>(null);
            FriendRequestStatusType status = tuple.getSecond().getStatus();
            if(Objects.equals(status, null))
                return new SimpleObjectProperty<>(null);
            return new SimpleObjectProperty<>(status);
        });

        dateColumnFriendRequests.setCellValueFactory(cellData -> {
            Tuple<User, FriendRequest> tuple = cellData.getValue();
            if(tuple == null)
                return new SimpleObjectProperty<>(null);
            LocalDateTime localDateTime = tuple.getSecond().getDate();
            if(Objects.equals(localDateTime, null))
                return new SimpleObjectProperty<>(null);
            return new SimpleObjectProperty<>(localDateTime);
        });



        var noSelection = friendRequestsTable.getSelectionModel().selectedItemProperty().isNull();
        var noSelectionUser = usersTable.getSelectionModel().selectedItemProperty().isNull();
        BooleanProperty isNotPending  = new SimpleBooleanProperty(selectedFriendRequest == null || selectedFriendRequest.getSecond().getStatus() != FriendRequestStatusType.PENDING);
        BooleanBinding combined = noSelection.or(isNotPending);

        var myBinding = Bindings.createBooleanBinding(() -> friendRequestsTable.getSelectionModel().selectedItemProperty().get() == null ||
                        friendRequestsTable.getSelectionModel().selectedItemProperty().get().getSecond().getStatus() != FriendRequestStatusType.PENDING,
                        friendRequestsTable.getSelectionModel().selectedItemProperty());

        addButtonFriendRequests.disableProperty().bind(noSelectionUser);
//        deleteButtonFriendRequests.disableProperty().bind(noSelection);
//        editButtonFriendRequests.disableProperty().bind(combined);
        editButtonFriendRequests.disableProperty().bind(myBinding);
        friendRequestsTable.setOnKeyPressed(x -> {
            if(x.getCode()== KeyCode.ESCAPE) {
                friendRequestsTable.getSelectionModel().clearSelection();
            }
        });

        friendRequestsTable.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) ->{
            selectedFriendRequest = newValue;
//            if(selectedFriendRequest == null || selectedFriendRequest.getSecond().getStatus() != FriendRequestStatusType.PENDING){
//                editButtonFriendRequests.disableProperty().set(true);
//            }
        });

    }

    ///
    /// set the user service
    /// @param userService the user service to be used
    public void setUserService(UserService userService){
        this.userService = userService;
        loadUserPage();
    }

    ///
    /// set the friendship service
    /// @param friendshipService the friendship service to be used
    public void setFriendshipService(FriendshipService friendshipService){
        this.friendshipService = friendshipService;
//        loadFriendshipPage();
    }

    ///
    /// set the friend request service
    /// @param friendRequestService the user service to be used
    public void setFriendRequestService(FriendRequestService friendRequestService){
        this.friendRequestService = friendRequestService;
//        loadFriendRequestPage();
    }

    ///
    /// returns the user page
    /// @return the user page
    private Page<User> fetchPageUser(){
        return userService.findAllOnPage(pageableUser);
    }

    ///
    /// fetch the page of friends
    /// @return the friends page
    private Page<Tuple<User, LocalDateTime>> fetchPageFriendship(){
        Page<Friendship> pageOfFriendships = friendshipService.findFriendsOnPage(Long.parseLong(selectedUser.getId()), pageableFriendship);
        int totalNumberOfFriends = pageOfFriendships.totalNumberOfElements();
        Page<Tuple<User, LocalDateTime>> pageOfFriends = new Page<Tuple<User, LocalDateTime>>(new ArrayList<Tuple<User, LocalDateTime>>(), totalNumberOfFriends, pageableFriendship);
//        try {
            for (Friendship f : pageOfFriendships.elementsOnPage()) {
                if (userService.findOne(f.getOtherUserID(selectedUser.getId())).isPresent()) {
                    User friendOfUser = userService.findOne(f.getOtherUserID(selectedUser.getId())).get();
                    //                if(pageOfFriends.elementsOnPage() != null){
                    pageOfFriends.elementsOnPage().add(new Tuple<User, LocalDateTime>(friendOfUser, f.getDateTime()));
                    //                }
                }
            }
        return pageOfFriends;
    }

    ///
    /// Fetches the friend request page
    /// @return the page of friend requests
    private Page<Tuple<User, FriendRequest>> fetchPageFriendRequest(){
        Page<FriendRequest> pageOfReceivedFriendRequests = friendRequestService.findReceivedFriendRequestsOnPage(Long.parseLong(selectedUser.getId()), pageableFriendRequest);
        int totalNumberOfFriendRequests = pageOfReceivedFriendRequests.totalNumberOfElements();

        Page<Tuple<User, FriendRequest>> pageOfFriendRequestsForTable = new Page<Tuple<User, FriendRequest>>(new ArrayList<Tuple<User, FriendRequest>>(), totalNumberOfFriendRequests, pageableFriendRequest);
//        try {
        for (FriendRequest f : pageOfReceivedFriendRequests.elementsOnPage()) {
            if (userService.findOne(f.getFrom()).isPresent()) {
                User requester = userService.findOne(f.getFrom()).get();
                //                if(pageOfFriends.elementsOnPage() != null){
                pageOfFriendRequestsForTable.elementsOnPage().add(new Tuple<User, FriendRequest>(requester, f));
                //                }
            }
        }
//        }catch(NullPointerException e){
//            Alerts.error(usersTable, "Database error", "Error while loading users: " + e.getMessage());
//            return new Page<Tuple<User, LocalDateTime>>(new ArrayList<>(), 0,null );
//        }
        return pageOfFriendRequestsForTable;
    }
    ///
    /// Loads the user page
    void loadUserPage(){
        try {
            pageUser = fetchPageUser();
            if (pageUser.number() > pageUser.totalPages()) {   // e.g. the last user of the last page was deleted
                pageableUser = new Pageable(pageUser.totalPages(), pageSize);
                pageUser = fetchPageUser();
            }
            usersTable.setItems(FXCollections.observableArrayList(pageUser.elementsOnPage()));
        } catch (RuntimeException e) {
            Alerts.error(usersTable, "Database error", "Error while loading uses: " + e.getMessage());
        }
        pageLabelUsers.setText("Page " + pageUser.number() + "/" + pageUser.totalPages());

        prevButtonUsers.setDisable(pageUser.isFirst());
        nextButtonUsers.setDisable(pageUser.isLast());
    }
    /// handles the next page of users
    @FXML
    private void onNextUsers() {
        pageableUser = pageableUser.next();
        loadUserPage();
    }

    /// handles the previous page of users
    @FXML
    private void onPrevUsers(){
        pageableUser = pageableUser.prev();
        loadUserPage();
    }



    /// loads the friendship page
    void loadFriendshipPage(){
        try {
            if (selectedUser == null){
                friendshipsTable.getSelectionModel().clearSelection();
                return;
            }
            pageFriendship = fetchPageFriendship();
            if(pageFriendship == null){
                return;
            }
            if (pageFriendship.number() > pageFriendship.totalPages()) {   // e.g. the last friendship of the last page was deleted
                pageableFriendship = new Pageable(pageFriendship.totalPages(), pageSize);
                pageFriendship = fetchPageFriendship();
            }

            friendshipsTable.setItems(FXCollections.observableArrayList(pageFriendship.elementsOnPage()));

        } catch (RuntimeException e) {
            Alerts.error(friendshipsTable, "Database error", "Error while loading friendships: " + e.getMessage());
        }
        pageLabelFriendships.setText("Page " + pageFriendship.number() + "/" + pageFriendship.totalPages());

        prevButtonFriendships.setDisable(pageFriendship.isFirst());
        nextButtonFriendships.setDisable(pageFriendship.isLast());
    }

    ///
    /// opens the user form
    /// @param user the user to be added / edited
    /// @param title the title of the window to be opened
    private void openFormUser(User user, String title) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/gui/UserFormView.fxml"));
            Stage dialog = new Stage();
            dialog.setScene(new Scene(loader.load()));
            UserFormController controller = loader.getController();
            controller.setService(userService, user);
            Stage owner = (Stage) usersTable.getScene().getWindow();
            dialog.initOwner(owner);
            dialog.initModality(Modality.WINDOW_MODAL);
            dialog.getIcons().setAll(owner.getIcons());
            dialog.setTitle(title);
            dialog.setResizable(false);
            dialog.showAndWait();
            if (controller.isSaved()) {
                loadUserPage();
                usersTable.refresh();
            }
        } catch (IOException e) {
            Alerts.error(usersTable, "Error", "Cannot open the form: " + e.getMessage());
        }
    }

    /// handles the addition of a user
    @FXML
    private void onAddUser() {
        openFormUser(null, "Add user");
    }

    /// handles the editing of a user
    @FXML
    private void onUpdateUser() {
        User user = usersTable.getSelectionModel().getSelectedItem();
        openFormUser(user,"edituser");
    }

    /// handles the deletion of a user
    @FXML
    private void onDeleteUser() {
        if (selectedUser == null)
            return;
        if (!Alerts.confirm(usersTable, "Delete user",
                "Delete \"" + selectedUser.getFirstName() + " " + selectedUser.getLastName()+ "\" (id " + selectedUser.getId() + ")?"))
            return;
        try {
            userService.remove(selectedUser.getId());
        } catch (RuntimeException e) {
            Alerts.error(usersTable, "Delete failed", "Error while deleting: " + e.getMessage());
            return;
        }
        Alerts.info(usersTable, "User deleted", "\"" + selectedUser.getFirstName() + " " +  selectedUser.getLastName() + "\" (id " + selectedUser.getId() + ")?" + "\" was deleted.");
        loadUserPage();
    }

    /// handles the deletion of a friendship
    @FXML
    private void onDeleteFriendship() {
        if (selectedFriendship == null)
            return;
        if (!Alerts.confirm(friendshipsTable, "Delete friendship",
                "Delete \"" + selectedFriendship.getFirst().getFirstName() + " " + selectedFriendship.getFirst().getLastName() + "\" (id " + selectedFriendship.getFirst().getId() + ")?"))
            return;
        try {
            friendshipService.remove(new FriendshipID(selectedUser.getId(), selectedFriendship.getFirst().getId()));
        } catch (RuntimeException e) {
            Alerts.error(friendshipsTable, "Delete failed", "Error while deleting: " + e.getMessage());
            return;
        }
        Alerts.info(friendshipsTable, "Friendship deleted", "\"" + selectedFriendship.getFirst().getFirstName() + "\" (id " + selectedFriendship.getFirst().getLastName() + ")?" + "\" (id " + selectedFriendship.getFirst().getId() + ")?" + "\" was deleted.");
        loadFriendshipPage();
    }

    /// handles the request of the previous friendships
    @FXML
    private void onPrevFriendships() {
        pageableFriendship = pageableFriendship.prev();
        loadFriendshipPage();
    }

    /// handles the request of the previous friendships
    @FXML
    private void onNextFriendships(){
        pageableFriendship = pageableFriendship.next();
        loadFriendshipPage();
    }

    /// loads friendshiphip page
    void loadFriendRequestPage() {
        try {
            if (selectedUser == null){
                friendRequestsTable.getSelectionModel().clearSelection();
                return;
            }

            pageFriendRequest = fetchPageFriendRequest();
            if(pageFriendRequest == null){
                return;
            }
            if (pageFriendRequest.number() > pageFriendRequest.totalPages()) {   // e.g. the last friend request of the last page was deleted
                pageableFriendRequest = new Pageable(pageFriendRequest.totalPages(), pageSize);
                pageFriendRequest = fetchPageFriendRequest();
            }

            friendRequestsTable.setItems(FXCollections.observableArrayList(pageFriendRequest.elementsOnPage()));

        } catch (RuntimeException e) {
            Alerts.error(friendRequestsTable, "Database error", "Friend requests error: " + e.getMessage());
        }
        pageLabelFriendRequests.setText("Page " + pageFriendRequest.number() + "/" + pageFriendRequest.totalPages());

//        editButtonFriendRequests.setDisable(selectedFriendRequest.getSecond().getStatus() != FriendRequestStatusType.PENDING);
        prevButtonFriendRequests.setDisable(pageFriendRequest.isFirst());
        nextButtonFriendRequests.setDisable(pageFriendRequest.isLast());
    }
    /// handles the next page of friend requests
    @FXML
    private void onNextFriendRequests() {
        pageableFriendRequest = pageableFriendRequest.next();
        loadFriendRequestPage();
    }
    /// handles the previous page of friend requests
    @FXML
    private void onPrevFriendRequests() {
        pageableFriendship = pageableFriendRequest.prev();
        loadFriendRequestPage();
    }

    ///
    /// handles the sending of a friend request
    /// @param user the user from which the fr is sent
    /// @param title the title of the window
    private void openFormSentFriendRequest(User user, String title) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/gui/SentFriendRequestFormView.fxml"));
            Stage dialog = new Stage();
            dialog.setScene(new Scene(loader.load()));
            SentFriendRequestFormController controller = loader.getController();
            controller.setService(friendRequestService, user);
            Stage owner = (Stage) friendRequestsTable.getScene().getWindow();
            dialog.initOwner(owner);
            dialog.initModality(Modality.WINDOW_MODAL);
            dialog.getIcons().setAll(owner.getIcons());
            dialog.setTitle(title);
            dialog.setResizable(false);
            dialog.showAndWait();
            if (controller.isSaved()) {
                loadFriendRequestPage();
                friendRequestsTable.refresh();
            }
        } catch (IOException e) {
            Alerts.error(friendRequestsTable, "Error", "Cannot open the form: " + e.getMessage());
        }
    }

    ///
    /// handles the sending of a friend request
    /// @param friendRequest the friend request to be handled
    /// @param title the title of the window to be opened
    private void openFormReceivedFriendRequest(FriendRequest friendRequest, String title) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/gui/ReceivedFriendRequestFormView.fxml"));
            Stage dialog = new Stage();
            dialog.setScene(new Scene(loader.load()));
            ReceivedFriendRequestFormController controller = loader.getController();
            controller.setFriendshipService(friendshipService);
            controller.setFriendRequestService(friendRequestService, friendRequest);
            Stage owner = (Stage) friendRequestsTable.getScene().getWindow();
            dialog.initOwner(owner);
            dialog.initModality(Modality.WINDOW_MODAL);
            dialog.getIcons().setAll(owner.getIcons());
            dialog.setTitle(title);
            dialog.setResizable(false);
            dialog.showAndWait();
            if (controller.isSaved()) {
                loadFriendshipPage();
                loadFriendRequestPage();
                friendshipsTable.refresh();
                friendRequestsTable.refresh();
            }
        } catch (IOException e) {
            Alerts.error(friendRequestsTable, "Error", "Cannot open the form: " + e.getMessage());
        }
    }

    /// handles the addition of a friend request
    @FXML
    private void onAddFriendRequest() {
        openFormSentFriendRequest(selectedUser, "Add friend request");
    }

    /// handles the editing of a friend request
    @FXML
    private void onUpdateFriendRequest() {
        Tuple<User, FriendRequest> tuple = friendRequestsTable.getSelectionModel().getSelectedItem();
        openFormReceivedFriendRequest(tuple.getSecond(),"Edit friend request");
    }

    /// handles the deletion of a friend request
    @FXML
    private void onDeleteFriendRequest() {
        if (selectedUser == null)
            return;
        if (!Alerts.confirm(usersTable, "Delete user",
                "Delete \"" + selectedUser.getFirstName() + " " + selectedUser.getLastName()+ "\" (id " + selectedUser.getId() + ")?"))
            return;
        try {
            userService.remove(selectedUser.getId());
        } catch (RuntimeException e) {
            Alerts.error(usersTable, "Delete failed", "Error while deleting: " + e.getMessage());
            return;
        }
        Alerts.info(usersTable, "User deleted", "\"" + selectedUser.getFirstName() + " " +  selectedUser.getLastName() + "\" (id " + selectedUser.getId() + ")?" + "\" was deleted.");
        loadUserPage();
    }

}

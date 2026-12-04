//package utilitary.controllers;
//
////import course.lib.SortDirection;
////import course.service.UserService;
//import Domain.Entities.User;
//import Domain.Entities.UserSortField;
//import Service.UserService;
//import helpers.paging.Page;
//import helpers.paging.Pageable;
//import javafx.collections.FXCollections;
//import javafx.fxml.FXML;
//import javafx.fxml.FXMLLoader;
//import javafx.scene.Scene;
//import javafx.scene.control.*;
//import javafx.scene.control.cell.PropertyValueFactory;
//import javafx.scene.input.KeyCode;
//import javafx.stage.Modality;
//import javafx.stage.Stage;
//import utilitary.controllers.sorters.Sort;
//import utilitary.controllers.sorters.SortDirection;
//
//import java.io.IOException;
//import java.util.List;
//
//public class UserController {
//    private static final int PAGE_SIZE = 3;
//
//    @FXML private TableView<User> userTable;
//    @FXML private TableColumn<User, Long> idColumn;
//    @FXML private TableColumn<User, String> titleColumn;
//    @FXML private TableColumn<User, String> directorColumn;
//    @FXML private TableColumn<User, Integer> yearColumn;
//    @FXML private TableColumn<User, Integer> durationColumn;
//    @FXML private Button previousButton;
//    @FXML private Button nextButton;
//    @FXML private Label pageLabel;
//    @FXML private Button updateButton;
//    @FXML private Button deleteButton;
//    @FXML private ComboBox<UserSortField> sortFieldBox;
//    @FXML private ComboBox<SortDirection> sortDirectionBox;
//
//    private UserService service;
//
//    private Pageable pageable = new Pageable(1, PAGE_SIZE);
//    private Page<User> page = new Page<>(List.of(), PAGE_SIZE);
//
//    @FXML
//    private void initialize() {
//        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
//        titleColumn.setCellValueFactory(new PropertyValueFactory<>("title"));
//        directorColumn.setCellValueFactory(new PropertyValueFactory<>("director"));
//        yearColumn.setCellValueFactory(new PropertyValueFactory<>("year"));
//        durationColumn.setCellValueFactory(new PropertyValueFactory<>("durationMinutes"));
//        var noSelection = userTable.getSelectionModel().selectedItemProperty().isNull();
//        // TODO 5: legati (bind) disableProperty() a butoanelor updateButton si deleteButton de noSelection
//        //  (butoanele sunt inactive cat timp niciun film nu este selectat)
//        deleteButton.disableProperty().bind(noSelection);
//        updateButton.disableProperty().bind(noSelection);
//        userTable.setOnKeyPressed(x -> {
//            if(x.getCode()== KeyCode.ESCAPE) {
//                userTable.getSelectionModel().clearSelection();
//            }
//        });
//
////        sortFieldBox.getItems().setAll(UserSortField.values());
////        sortFieldBox.setValue(UserSortField.ID);
////        sortDirectionBox.getItems().setAll(SortDirection.values());
////        sortDirectionBox.setValue(SortDirection.ASC);
//    }
//
//    public void setService(UserService service) {
//        this.service = service;
//        loadPage();
//    }
//
//    @FXML
//    private void onSortChanged() {
//        if (service == null) return;   // fired while initializing the combo boxes
//        // TODO 4: sortarea s-a schimbat: reveniti la prima pagina si reincarcati tabelul
//        pageable = new Pageable(1, PAGE_SIZE);
//        loadPage();
//    }
//
//    @FXML
//    private void onPrevious() {
//        // TODO 1: treceti la pagina anterioara (actualizati pageNumber, apoi reincarcati tabelul cu loadPage())
//        pageable = pageable.prev();
//        loadPage();
//    }
//
//    @FXML
//    private void onNext() {
//        // TODO 2: treceti la pagina urmatoare (actualizati pageNumber, apoi reincarcati tabelul cu loadPage())
//        pageable = pageable.next();
//        loadPage();
//    }
//
//    @FXML
//    private void onAdd() {
//        openForm(null, "Add user");
//    }
//
//    @FXML
//    private void onUpdate() {
//        // TODO 6: luati filmul selectat din userTable si, daca exista, deschideti formularul cu el
//        //  (vezi onAdd() si openForm())
//        User user = userTable.getSelectionModel().getSelectedItem();
//        openForm(user,"edituser");
//    }
//
//    @FXML
//    private void onDelete() {
//        User selected = userTable.getSelectionModel().getSelectedItem();
//        if (selected == null)
//            return;
//        if (!Alerts.confirm(userTable, "Delete user",
//                "Delete \"" + selected.getFirstName() + " " + selected.getLastName() + "\" + (id " + selected.getId() + ")?"))
//            return;
//        try {
//            service.remove(selected.getId());
//        } catch (RuntimeException e) {
//            Alerts.error(userTable, "Delete failed", "Error while deleting: " + e.getMessage());
//            return;
//        }
//        Alerts.info(userTable, "User deleted", "\"" + selected.getFirstName() + " " + selected.getLastName() + "\" was deleted.");
//        loadPage();
//    }
//
//    private void openForm(User user, String title) {
//        try {
//            FXMLLoader loader = new FXMLLoader(getClass().getResource("/course/user-form-view.fxml"));
//            Stage dialog = new Stage();
//            dialog.setScene(new Scene(loader.load()));
//            UserFormController controller = loader.getController();
//            controller.setService(service, user);
//            Stage owner = (Stage) userTable.getScene().getWindow();
//            dialog.initOwner(owner);
//            dialog.initModality(Modality.WINDOW_MODAL);
//            dialog.getIcons().setAll(owner.getIcons());
//            dialog.setTitle(title);
//            dialog.setResizable(false);
//            dialog.showAndWait();
//            if (controller.isSaved()) {
//                loadPage();
//                userTable.refresh();
//            }
//        } catch (IOException e) {
//            Alerts.error(userTable, "Error", "Cannot open the form: " + e.getMessage());
//        }
//    }
//
//    private Page<User> fetchPage() {
//        return service.findAllOnPage(pageable);//, new Sort<>(sortFieldBox.getValue(), sortDirectionBox.getValue()));
//    }
//
//    private void loadPage() {
//        try {
//            page = fetchPage();
//            if (page.number() > page.totalPages()) {   // e.g. the last user of the last page was deleted
//                pageable = new Pageable(page.totalPages(), PAGE_SIZE);
//                page = fetchPage();
//            }
//            userTable.setItems(FXCollections.observableArrayList(page.items()));
//        } catch (RuntimeException e) {
//            Alerts.error(userTable, "Database error", "Error while loading users: " + e.getMessage());
//        }
//        // TODO 3: afisati "Page x / y" in pageLabel (pageNumber incepe de la 1, ca in Pageable),
//        //  dezactivati previousButton pe prima pagina si nextButton pe ultima pagina
//        pageLabel.setText("Page " + page.number() + "/" + page.totalPages());
//
//        previousButton.setDisable(page.isFirst());
//        nextButton.setDisable(page.isLast());
//    }
//}
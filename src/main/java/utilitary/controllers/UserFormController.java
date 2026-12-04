//package utilitary.controllers;
//
////import course.domain.User;
////import course.domain.validators.ValidationException;
////import course.service.UserService;
//import Domain.Entities.User;
//import Domain.Validators.Exceptions.ValidationException;
//import Service.UserService;
//import javafx.fxml.FXML;
//import javafx.scene.control.TextField;
//import javafx.stage.Stage;
//
///**
// * Form used both for adding (user == null) and updating a user.
// * The id is never editable: it is generated on add and kept on update.
// */
//public class UserFormController {
//    @FXML private TextField firstNameField;
//    @FXML private TextField lastNameField;
//
//    private UserService service;
//    private User user;          // null = add mode
//    private boolean saved = false;
//
//    public void setService(UserService service, User user) {
//        this.service = service;
//        this.user = user;
//        if (user != null) {
//            // TODO 7: modul de editare: completati firstNameField, lastNameField, yearField si durationField
//            //  cu datele filmului (indiciu: String.valueOf pentru numere)
//            firstNameField.setText(user.getFirstName());
//            lastNameField.setText(user.getLastName());
////            yearField.setText(String.valueOf(user.getYear()));
////            durationField.setText(String.valueOf(user.getDurationMinutes()));
//
//        }
//    }
//
//    public boolean isSaved() {
//        return saved;
//    }
//
//    @FXML
//    private void onSave() {
//        int year, duration;
////        try {
////            year = Integer.parseInt(yearField.getText().trim());
////            duration = Integer.parseInt(durationField.getText().trim());
////        } catch (NumberFormatException e) {
////            Alerts.error(firstNameField, "Invalid user", "Year and duration must be numbers.");
////            return;
////        }
//        String firstName = firstNameField.getText().trim();
//        String lastName = lastNameField.getText().trim();
//        User result;
//        try {
//            result = user == null
//                    ? service.add(firstName, lastName)
//                    : service.update(user.getId(), firstName, lastName);
//        } catch (ValidationException e) {
//            // UserValidator separa erorile cu "; ": fiecare eroare pe un rand
//            Alerts.error(firstNameField, "Invalid user", String.join("\n", e.getMessage().split(";\\s*")));
//            return;
//        } catch (RuntimeException e) {
//            Alerts.error(firstNameField, "Save failed", "Error while saving the user: " + e.getMessage());
//            return;
//        }
//        saved = true;
//        Alerts.info(firstNameField, user == null ? "User saved" : "User updated",
//                "\"" + result.getTitle() + "\" was " + (user == null ? "saved" : "updated")
//                        + " (id " + result.getId() + ").");
//        close();
//    }
//
//    @FXML
//    private void onCancel() {
//        close();
//    }
//
//    private void close() {
//        ((Stage) firstNameField.getScene().getWindow()).close();
//    }
//}
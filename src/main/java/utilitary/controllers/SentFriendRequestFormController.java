package utilitary.controllers;

import Domain.Criteria.FriendRequestStatusType;
import Domain.Entities.FriendRequest;
import Domain.Entities.User;
import Domain.Validators.Exceptions.ValidationException;
import Service.FriendRequestService;
import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Form used both for adding (friendRequest == null) and updating a friendRequest.
 * The id is never editable: it is generated on add and kept on update.
 */

public class SentFriendRequestFormController {
    @FXML private TextField idToField;

    private FriendRequestService service;
    private User user;          // null = add mode
    private boolean saved = false;

    ///
    /// sets the friend request service
    /// @param service the friend request service to be used
    /// @param user the user to be used
    public void setService(FriendRequestService service, User user) {
        this.service = service;
        this.user = user;
    }

    ///
    /// tells if the friend request is saved
    /// @return true if the friend request is saved, false otherwise
    public boolean isSaved() {
        return saved;
    }

    /// handles the sending of a friend request
    @FXML
    private void onSave() {
        String idTo = idToField.getText().trim();
        Optional<FriendRequest> result;

        try{
            result = service.add(new FriendRequest( Long.valueOf(0), user.getId(), idTo, FriendRequestStatusType.PENDING, LocalDateTime.now())); // 0 doar ca placeholder, ID-ul va fi adaugat oricum de baza de date
        } catch (ValidationException e) {
            // FriendRequestValidator separa erorile cu "; ": fiecare eroare pe un rand
            Alerts.error(idToField, "Invalid friendRequest", String.join("\n", e.getMessage().split(";\\s*")));
            return;
        } catch (RuntimeException e) {
            Alerts.error(idToField, "Save failed", "Error while saving the friendRequest: " + e.getMessage());
            return;
        }
        saved = true;

//        Alerts.info(idToField, user == null ? "FriendRequest saved" : "FriendRequest updated",
//                "\"" + result.getFirstName() + " " + result.getLastName() + "\" was " + (friendRequest == null ? "saved" : "updated")
//                        + " (id " + result.getId() + ").");
        if(result.isEmpty())
            Alerts.info(idToField, "Friend request sent!","The friend request was successfully sent to " + idToField.getText() + "!");
        else
            Alerts.error(idToField, "Cannot send friend request!","The friend request could not be sent to " + idToField.getText() + "!\n"
            + "Request already exists");
        close();
    }

    /// handles the cancelling of a friend request send
    @FXML
    private void onCancel() {
        close();
    }

    /// closes the window
    private void close() {
        ((Stage) idToField.getScene().getWindow()).close();
    }
}
package utilitary.controllers;

import Domain.Criteria.FriendRequestStatusType;
import Domain.Entities.FriendRequest;
import Domain.Entities.Friendship;
import Domain.Entities.FriendshipID;
import Domain.Validators.Exceptions.ValidationException;
import Service.FriendRequestService;
import Service.FriendshipService;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.stage.Stage;

import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Form used both for adding (friendRequest == null) and updating a friendRequest.
 * The id is never editable: it is generated on add and kept on update.
 */

public class ReceivedFriendRequestFormController {
    @FXML private Label msgLabel;

    private FriendshipService friendshipService;
    private FriendRequestService friendRequestService;

    private FriendRequest friendRequest;          // null = add mode
    private boolean saved = false;


    ///
    /// sets the friendship service
    /// @param friendshipService the friendshipservice to be set
    public void setFriendshipService(FriendshipService friendshipService) {
        this.friendshipService = friendshipService;
    }

    ///
    /// sets the friend request service
    /// @param friendRequestService the friendrequestservice to be set
    /// @param friendRequest the friendrequest to be used
    public void setFriendRequestService(FriendRequestService friendRequestService, FriendRequest friendRequest) {
        this.friendRequestService = friendRequestService;
        this.friendRequest = friendRequest;
        updateLabelMsg();
    }

    /// updates the label
    private void updateLabelMsg(){
        msgLabel.setText("Do you accept to be friends with " + friendRequest.getFrom() + "?");
    }


    ///
    /// tells if the friend request is saved
    /// @return true if the friend request is saved, false otherwise
    public boolean isSaved() {
        return saved;
    }

    /// handles the accepting of a friend request
    @FXML
    private void onAccept() {
        Optional<FriendRequest> resultFriendRequest;
        Optional<Friendship> resultFriendship;

        try{
            resultFriendRequest = friendRequestService.update(new FriendRequest( friendRequest.getId(), friendRequest.getFrom(), friendRequest.getTo(), FriendRequestStatusType.APPROVED, LocalDateTime.now()));
            resultFriendship = friendshipService.add(new FriendshipID(friendRequest.getFrom(), friendRequest.getTo()));
        } catch (ValidationException e) {
            // FriendRequestValidator separa erorile cu "; ": fiecare eroare pe un rand
            Alerts.error(msgLabel, "Invalid friendRequest", String.join("\n", e.getMessage().split(";\\s*")));
            return;
        } catch (RuntimeException e) {
            Alerts.error(msgLabel, "Save failed", "Error while saving the friendRequest: " + e.getMessage());
            return;
        }
        saved = true;

//        Alerts.info(idToField, user == null ? "FriendRequest saved" : "FriendRequest updated",
//                "\"" + resultFriendRequest.getFirstName() + " " + resultFriendRequest.getLastName() + "\" was " + (friendRequest == null ? "saved" : "updated")
//                        + " (id " + resultFriendRequest.getId() + ").");
        if(resultFriendRequest.isEmpty())
            Alerts.info(msgLabel, "Friend request sent!","The friend request was successfully sent to " + msgLabel.getText() + "!");
        close();
    }

    /// handles the rejecting of a friend request
    @FXML
    private void onReject(){
        Optional<FriendRequest> resultFriendRequest;
//        Optional<Friendship> resultFriendship;

        try{
//            resultFriendship = friendshipService.add(new FriendshipID(friendRequest.getFrom(), friendRequest.getTo()));
            resultFriendRequest = friendRequestService.update(new FriendRequest( friendRequest.getId(), friendRequest.getFrom(), friendRequest.getTo(), FriendRequestStatusType.REJECTED, LocalDateTime.now()));
        } catch (ValidationException e) {
            // FriendRequestValidator separa erorile cu "; ": fiecare eroare pe un rand
            Alerts.error(msgLabel, "Invalid friendRequest", String.join("\n", e.getMessage().split(";\\s*")));
            return;
        } catch (RuntimeException e) {
            Alerts.error(msgLabel, "Save failed", "Error while saving the friendRequest: " + e.getMessage());
            return;
        }
        saved = true;

//        Alerts.info(idToField, user == null ? "FriendRequest saved" : "FriendRequest updated",
//                "\"" + resultFriendRequest.getFirstName() + " " + resultFriendRequest.getLastName() + "\" was " + (friendRequest == null ? "saved" : "updated")
//                        + " (id " + resultFriendRequest.getId() + ").");
        if(resultFriendRequest.isEmpty())
            Alerts.info(msgLabel, "Friend request sent!","The friend request was successfully sent to " + msgLabel.getText() + "!");
        close();
    }

    /// handles the cancellation of a friend request response
    @FXML
    private void onCancel() {
        close();
    }

    /// closes the window
    private void close() {
        ((Stage) msgLabel.getScene().getWindow()).close();
    }
}
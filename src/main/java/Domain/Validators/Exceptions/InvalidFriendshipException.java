package Domain.Validators.Exceptions;
/// Exception for an invalid friendship
public class InvalidFriendshipException extends RuntimeException {
    public InvalidFriendshipException(String message) {
        super(message);
    }
}

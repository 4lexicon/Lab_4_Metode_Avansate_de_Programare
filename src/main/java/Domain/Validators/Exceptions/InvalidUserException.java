package Domain.Validators.Exceptions;
/// Exception for an invalid user
public class InvalidUserException extends RuntimeException{

    public InvalidUserException(String message) {
        super(message);
    }

}

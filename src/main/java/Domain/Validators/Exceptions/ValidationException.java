package Domain.Validators.Exceptions;
/// Exception for validation
public class ValidationException extends RuntimeException {
    public ValidationException(String message) {
        super(message);
    }
}

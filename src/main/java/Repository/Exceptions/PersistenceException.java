package Repository.Exceptions;
/// Exception for the persistence of objects
public class PersistenceException extends RuntimeException {
    ///
    /// @param message Exception's message
    public PersistenceException(String message) {
        super(message);
    }

    ///
    /// @param message Exception's message
    /// @param cause The exception to be chained
    public PersistenceException(String message, Throwable cause) {
        super(message, cause);
    }
}

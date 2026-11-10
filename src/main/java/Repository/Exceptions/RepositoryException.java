package Repository.Exceptions;
/// Exception for the objects in the repository
public class RepositoryException extends RuntimeException {
    ///
    /// @param message Exception's message
    public RepositoryException(String message) {
        super(message);
    }

    ///
    /// @param message Exception's message
    /// @param cause The exception to be chained
    public RepositoryException(String message, Throwable cause) {
        super(message, cause);
    }
}

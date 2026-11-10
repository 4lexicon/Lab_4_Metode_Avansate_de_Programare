package Repository.Exceptions;
/// Exception for writing to file
public class WriteToFileException extends RuntimeException {
    ///
    /// @param message Exception's message
    /// @param cause The exception to be chained
    public WriteToFileException(String message, Throwable cause) {
        super(message, cause);
    }

    ///
    /// @param message Exception's message
    public WriteToFileException(String message) {
        super(message);
    }
}

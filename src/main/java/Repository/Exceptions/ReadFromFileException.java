package Repository.Exceptions;
/// Exception for reading from file
public class ReadFromFileException extends RuntimeException {
    ///
    /// @param message Exception's message
    /// @param cause The exception to be chained
    public ReadFromFileException(String message, Throwable cause) {
        super(message, cause);
    }

    ///
    /// @param message Exception's message
    public ReadFromFileException(String message) {
        super(message);
    }
}

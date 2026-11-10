package Service.Exceptions;

public class ServiceException extends RuntimeException {
    ///
    /// @param message Exception message
    public ServiceException(String message) {
        super(message);
    }
}

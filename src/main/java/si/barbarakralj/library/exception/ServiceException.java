package si.barbarakralj.library.exception;

/**
 * Application-level exception carrying an HTTP status code.
 * Thrown by service methods when a business rule is violated
 * (e.g. duplicate ISBN, no copies available, not found).
 * Mapped to JSON by {@link ServiceExceptionMapper}.
 */
public class ServiceException extends RuntimeException {

    private final int status;

    public ServiceException(String message, int status) {
        super(message);
        this.status = status;
    }

    public int getStatus() {
        return status;
    }
}

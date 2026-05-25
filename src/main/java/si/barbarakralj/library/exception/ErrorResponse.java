package si.barbarakralj.library.exception;

/**
 * Standard JSON error response body used across all exception mappers.
 */
public class ErrorResponse {

    public String error;
    public int status;

    public ErrorResponse(String error, int status) {
        this.error = error;
        this.status = status;
    }
}

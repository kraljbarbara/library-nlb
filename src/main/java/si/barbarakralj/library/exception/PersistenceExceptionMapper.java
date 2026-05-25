package si.barbarakralj.library.exception;

import jakarta.persistence.PersistenceException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import org.hibernate.exception.ConstraintViolationException;

/**
 * Catches database constraint violations and returns appropriate HTTP responses.
 * Maps unique constraint violations (e.g. duplicate ISBN) to 409 Conflict.
 * Handles both direct PersistenceException and wrapped variants from
 * Narayana transaction synchronization.
 */
@Provider
public class PersistenceExceptionMapper implements ExceptionMapper<PersistenceException> {

    @Override
    public Response toResponse(PersistenceException e) {
        if (isConstraintViolation(e)) {
            return Response.status(Response.Status.CONFLICT)
                    .entity(new ErrorResponse("Duplicate value for unique field", 409))
                    .build();
        }
        return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .entity(new ErrorResponse("Database error", 500))
                .build();
    }

    private boolean isConstraintViolation(Throwable t) {
        if (t == null) return false;
        if (t instanceof ConstraintViolationException) return true;
        return isConstraintViolation(t.getCause());
    }
}

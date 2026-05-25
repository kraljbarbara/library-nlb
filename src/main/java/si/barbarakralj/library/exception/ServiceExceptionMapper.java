package si.barbarakralj.library.exception;

import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

/**
 * Maps {@link ServiceException} to a JSON error response
 * with the status code and message from the exception.
 */
@Provider
public class ServiceExceptionMapper implements ExceptionMapper<ServiceException> {

    @Override
    public Response toResponse(ServiceException e) {
        return Response.status(e.getStatus())
                .entity(new ErrorResponse(e.getMessage(), e.getStatus()))
                .build();
    }
}

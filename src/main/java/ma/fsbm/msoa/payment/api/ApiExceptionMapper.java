package ma.fsbm.msoa.payment.api;

import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import ma.fsbm.msoa.payment.dto.ErrorResponse;
import ma.fsbm.msoa.payment.service.PaymentException;

@Provider
public class ApiExceptionMapper implements ExceptionMapper<PaymentException> {
    @Override
    public Response toResponse(PaymentException exception) {
        int status = exception.getStatus();
        return Response.status(status)
                .type(MediaType.APPLICATION_JSON_TYPE)
                .entity(new ErrorResponse(exception.getMessage(), status))
                .build();
    }
}

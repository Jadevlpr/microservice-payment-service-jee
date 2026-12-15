package ma.fsbm.msoa.payment.api;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import jakarta.ws.rs.core.Context;
import ma.fsbm.msoa.payment.dto.PaymentRequest;
import ma.fsbm.msoa.payment.dto.PaymentResponse;
import ma.fsbm.msoa.payment.service.PaymentService;

import java.net.URI;
import java.util.List;

@Path("/api/payments")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class PaymentsResource {
    private final PaymentService paymentService = new PaymentService();

    @GET
    public List<PaymentResponse> listPayments() {
        return paymentService.listPayments();
    }

    @GET
    @Path("/order/{orderId}")
    public Response getPaymentForOrder(@PathParam("orderId") String orderId) {
        PaymentResponse payment = paymentService.getPaymentForOrder(orderId);
        return Response.ok(payment).build();
    }

    @POST
    public Response createPayment(PaymentRequest request, @Context UriInfo uriInfo) {
        PaymentResponse payment = paymentService.createPayment(request);
        URI location = uriInfo.getBaseUriBuilder()
                .path("api/payments/order/{orderId}")
                .build(payment.orderId);
        return Response.created(location).entity(payment).build();
    }
}

package ma.fsbm.msoa.payment.service;

import ma.fsbm.msoa.payment.client.OrdersClient;
import ma.fsbm.msoa.payment.dto.PaymentRequest;
import ma.fsbm.msoa.payment.dto.PaymentResponse;
import ma.fsbm.msoa.payment.model.Payment;
import ma.fsbm.msoa.payment.repository.PaymentRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;

public class PaymentService {
    private final PaymentRepository repository = new PaymentRepository();
    private final OrdersClient ordersClient = new OrdersClient();

    public List<PaymentResponse> listPayments() {
        return repository.findAll().stream().map(PaymentService::toResponse).toList();
    }

    public PaymentResponse getPaymentForOrder(String orderId) {
        String normalizedOrderId = requireText(orderId, "orderId");
        Payment payment = repository.findByOrderId(normalizedOrderId)
                .orElseThrow(() -> new PaymentException(404, "Aucun paiement trouvé pour cette commande."));
        return toResponse(payment);
    }

    public PaymentResponse createPayment(PaymentRequest request) {
        if (request == null) {
            throw new PaymentException(400, "Le corps JSON est obligatoire.");
        }
        String orderId = requireText(request.orderId, "orderId");
        String method = requireText(request.method, "method").toUpperCase(Locale.ROOT);

        if (repository.findByOrderId(orderId).isPresent()) {
            throw new PaymentException(409, "Un paiement existe déjà pour cette commande.");
        }

        var order = ordersClient.getOrder(orderId);
        if (!orderId.equals(order.id)) {
            throw new PaymentException(502, "Le service Orders a renvoyé une commande différente.");
        }
        if ("PAID".equalsIgnoreCase(order.status)) {
            throw new PaymentException(409, "Cette commande est déjà payée.");
        }
        BigDecimal amount = order.total;
        if (amount.signum() <= 0) {
            throw new PaymentException(400, "Le montant de la commande doit être supérieur à zéro.");
        }

        repository.createPending(orderId, amount, method);
        try {
            // LAB2 uses a simulated payment: confirm the order as PAID through Orders.
            ordersClient.markOrderPaid(orderId);
            return toResponse(repository.updateStatus(orderId, "SUCCESS"));
        } catch (PaymentException exception) {
            repository.updateStatus(orderId, "FAILED");
            throw exception;
        }
    }

    private static String requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new PaymentException(400, "Le champ " + field + " est obligatoire.");
        }
        return value.trim();
    }

    private static PaymentResponse toResponse(Payment payment) {
        return new PaymentResponse(payment.getId(), payment.getOrderId(), payment.getAmount(),
                payment.getMethod(), payment.getStatus(), payment.getCreatedAt());
    }
}

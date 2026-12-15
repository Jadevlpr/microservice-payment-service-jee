package ma.fsbm.msoa.payment.client;

import jakarta.json.bind.Jsonb;
import jakarta.json.bind.JsonbBuilder;
import ma.fsbm.msoa.payment.config.PaymentConfig;
import ma.fsbm.msoa.payment.dto.OrderDto;
import ma.fsbm.msoa.payment.dto.OrderStatusUpdate;
import ma.fsbm.msoa.payment.service.PaymentException;

import java.io.UnsupportedEncodingException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

public class OrdersClient {
    private static final HttpClient HTTP = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(3))
            .build();
    private static final Jsonb JSONB = JsonbBuilder.create();

    public OrderDto getOrder(String orderId) {
        HttpRequest request = HttpRequest.newBuilder(orderUri(orderId))
                .timeout(Duration.ofSeconds(5))
                .GET()
                .build();
        HttpResponse<String> response = send(request);
        if (response.statusCode() == 404) {
            throw new PaymentException(404, "La commande demandée n'existe pas.");
        }
        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new PaymentException(502, "Le service Orders a refusé la consultation de la commande.");
        }
        try {
            OrderDto order = JSONB.fromJson(response.body(), OrderDto.class);
            if (order == null || order.id == null || order.total == null) {
                throw new PaymentException(502, "La réponse du service Orders ne contient pas id et total.");
            }
            return order;
        } catch (RuntimeException exception) {
            if (exception instanceof PaymentException paymentException) {
                throw paymentException;
            }
            throw new PaymentException(502, "Réponse JSON invalide reçue du service Orders.");
        }
    }

    public void markOrderPaid(String orderId) {
        URI statusUri = URI.create(orderUri(orderId).toString() + "/status");
        HttpRequest request = HttpRequest.newBuilder(statusUri)
                .timeout(Duration.ofSeconds(5))
                .header("Content-Type", "application/json")
                .method("PATCH", HttpRequest.BodyPublishers.ofString(
                        JSONB.toJson(new OrderStatusUpdate("PAID"))))
                .build();
        HttpResponse<String> response = send(request);
        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new PaymentException(502, "Le paiement a été enregistré, mais Orders n'a pas confirmé le statut PAID.");
        }
    }

    private static URI orderUri(String orderId) {
        String encoded = URLEncoder.encode(orderId, StandardCharsets.UTF_8).replace("+", "%20");
        return URI.create(PaymentConfig.ordersUrl() + "/api/orders/" + encoded);
    }

    private static HttpResponse<String> send(HttpRequest request) {
        try {
            return HTTP.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new PaymentException(502, "Appel vers Orders interrompu.");
        } catch (Exception exception) {
            throw new PaymentException(502, "Le service Orders est indisponible.");
        }
    }
}

package ma.fsbm.msoa.payment.dto;

import java.math.BigDecimal;

public class PaymentResponse {
    public long id;
    public String orderId;
    public BigDecimal amount;
    public String method;
    public String status;
    public String createdAt;

    public PaymentResponse() {
    }

    public PaymentResponse(long id, String orderId, BigDecimal amount,
                           String method, String status, String createdAt) {
        this.id = id;
        this.orderId = orderId;
        this.amount = amount;
        this.method = method;
        this.status = status;
        this.createdAt = createdAt;
    }
}

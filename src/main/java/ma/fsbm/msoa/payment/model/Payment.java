package ma.fsbm.msoa.payment.model;

import java.math.BigDecimal;

public class Payment {
    private final long id;
    private final String orderId;
    private final BigDecimal amount;
    private final String method;
    private final String status;
    private final String createdAt;

    public Payment(long id, String orderId, BigDecimal amount,
                   String method, String status, String createdAt) {
        this.id = id;
        this.orderId = orderId;
        this.amount = amount;
        this.method = method;
        this.status = status;
        this.createdAt = createdAt;
    }

    public long getId() { return id; }
    public String getOrderId() { return orderId; }
    public BigDecimal getAmount() { return amount; }
    public String getMethod() { return method; }
    public String getStatus() { return status; }
    public String getCreatedAt() { return createdAt; }
}

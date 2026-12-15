package ma.fsbm.msoa.payment.dto;

import java.math.BigDecimal;

public class OrderDto {
    public String id;
    public BigDecimal total;
    public String status;

    public OrderDto() {
    }
}

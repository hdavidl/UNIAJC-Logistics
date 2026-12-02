package co.edu.uniajc.logistics.shipping;

import java.math.BigDecimal;
import java.util.List;
import co.edu.uniajc.logistics.domain.OrderItem;

public interface ShippingStrategy {
    BigDecimal calculate(List<OrderItem> items, BigDecimal weightKg, String destination);
    String name();
}

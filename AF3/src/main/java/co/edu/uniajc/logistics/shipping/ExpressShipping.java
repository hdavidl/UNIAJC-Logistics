package co.edu.uniajc.logistics.shipping;

import java.math.BigDecimal;
import java.util.List;
import co.edu.uniajc.logistics.domain.OrderItem;

public final class ExpressShipping implements ShippingStrategy {
    private final BigDecimal base;
    private final BigDecimal perKg;
    public ExpressShipping(BigDecimal base, BigDecimal perKg) { this.base = base; this.perKg = perKg; }
    public BigDecimal calculate(List<OrderItem> items, BigDecimal weightKg, String destination) {
        return base.add(perKg.multiply(weightKg)).multiply(new BigDecimal("1.8"));
    }
    public String name() { return "Express"; }
}

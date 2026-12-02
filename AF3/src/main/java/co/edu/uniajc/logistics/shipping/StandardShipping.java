package co.edu.uniajc.logistics.shipping;

import java.math.BigDecimal;
import java.util.List;
import co.edu.uniajc.logistics.domain.OrderItem;

public final class StandardShipping implements ShippingStrategy {
    private final BigDecimal base;
    private final BigDecimal perKg;
    public StandardShipping(BigDecimal base, BigDecimal perKg) { this.base = base; this.perKg = perKg; }
    public BigDecimal calculate(List<OrderItem> items, BigDecimal weightKg, String destination) {
        return base.add(perKg.multiply(weightKg));
    }
    public String name() { return "Estándar"; }
}

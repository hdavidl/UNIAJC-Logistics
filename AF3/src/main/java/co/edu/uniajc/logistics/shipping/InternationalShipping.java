package co.edu.uniajc.logistics.shipping;

import java.math.BigDecimal;
import java.util.List;
import co.edu.uniajc.logistics.domain.OrderItem;

public final class InternationalShipping implements ShippingStrategy {
    private final BigDecimal base;
    private final BigDecimal perKg;
    private final BigDecimal customsSurcharge;
    public InternationalShipping(BigDecimal base, BigDecimal perKg, BigDecimal customsSurcharge) {
        this.base = base; this.perKg = perKg; this.customsSurcharge = customsSurcharge;
    }
    public BigDecimal calculate(List<OrderItem> items, BigDecimal weightKg, String destination) {
        return base.add(perKg.multiply(weightKg)).add(customsSurcharge);
    }
    public String name() { return "Internacional"; }
}

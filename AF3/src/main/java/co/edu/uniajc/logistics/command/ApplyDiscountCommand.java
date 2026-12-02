package co.edu.uniajc.logistics.command;

import java.math.BigDecimal;
import co.edu.uniajc.logistics.domain.Order;

public final class ApplyDiscountCommand implements OrderCommand {
    private final Order order;
    private final BigDecimal discount;
    private BigDecimal previousDiscount;
    private boolean executed;
    public ApplyDiscountCommand(Order order, BigDecimal discount) {
        if (discount.signum() < 0) throw new IllegalArgumentException("El descuento no puede ser negativo");
        this.order = order; this.discount = discount;
    }
    public void execute() {
        if (executed) throw new IllegalStateException("El comando ya se ejecutó");
        previousDiscount = order.discount(); order.setDiscount(discount); executed = true;
    }
    public void undo() {
        if (!executed) throw new IllegalStateException("El comando no se ha ejecutado");
        order.setDiscount(previousDiscount); executed = false;
    }
}

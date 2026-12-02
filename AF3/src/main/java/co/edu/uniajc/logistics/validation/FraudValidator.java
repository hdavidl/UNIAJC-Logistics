package co.edu.uniajc.logistics.validation;

import java.math.BigDecimal;
import co.edu.uniajc.logistics.domain.Order;

public final class FraudValidator extends OrderValidator {
    private final BigDecimal threshold;
    public FraudValidator(BigDecimal threshold) { this.threshold = threshold; }
    protected ValidationResult check(Order order) {
        return order.subtotal().compareTo(threshold) > 0 && !order.hasCustomerHistory()
                ? ValidationResult.reject("Monto sospechoso para un cliente sin historial") : ValidationResult.accept();
    }
}

package co.edu.uniajc.logistics.service;

import java.util.Objects;
import co.edu.uniajc.logistics.domain.Order;
import co.edu.uniajc.logistics.validation.OrderValidator;
import co.edu.uniajc.logistics.validation.ValidationResult;

public final class OrderService {
    private final OrderValidator validationPipeline;
    public OrderService(OrderValidator validationPipeline) { this.validationPipeline = Objects.requireNonNull(validationPipeline); }
    public ValidationResult accept(Order order) {
        ValidationResult result = validationPipeline.validate(order);
        if (result.accepted()) order.pay();
        return result;
    }
}

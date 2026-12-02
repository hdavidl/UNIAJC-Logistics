package co.edu.uniajc.logistics.validation;

import co.edu.uniajc.logistics.domain.Order;

public abstract class OrderValidator {
    private OrderValidator next;
    public OrderValidator then(OrderValidator validator) {
        if (next != null) throw new IllegalStateException("Este validador ya tiene un sucesor");
        next = validator;
        return validator;
    }
    public final ValidationResult validate(Order order) {
        ValidationResult result = check(order);
        if (!result.accepted() || next == null) return result;
        return next.validate(order);
    }
    protected abstract ValidationResult check(Order order);
}

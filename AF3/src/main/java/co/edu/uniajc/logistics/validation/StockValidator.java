package co.edu.uniajc.logistics.validation;

import java.util.Map;
import co.edu.uniajc.logistics.domain.Order;

public final class StockValidator extends OrderValidator {
    private final Map<String, Integer> stock;
    public StockValidator(Map<String, Integer> stock) { this.stock = Map.copyOf(stock); }
    protected ValidationResult check(Order order) {
        return order.items().stream().allMatch(item -> stock.getOrDefault(item.sku(), 0) >= item.quantity())
                ? ValidationResult.accept() : ValidationResult.reject("Inventario insuficiente para uno o más productos");
    }
}

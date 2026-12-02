package co.edu.uniajc.logistics.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;
import co.edu.uniajc.logistics.shipping.ShippingStrategy;

public final class Order {
    private final String id;
    private final List<OrderItem> items;
    private final BigDecimal weightKg;
    private final boolean customerHasHistory;
    private final CopyOnWriteArrayList<OrderObserver> observers = new CopyOnWriteArrayList<>();
    private OrderState state = OrderStates.PENDING;
    private ShippingStrategy shippingStrategy;
    private String destination;
    private BigDecimal discount = BigDecimal.ZERO;

    public Order(String id, List<OrderItem> items, BigDecimal weightKg, String destination,
                 boolean customerHasHistory, ShippingStrategy shippingStrategy) {
        this.id = Objects.requireNonNull(id);
        this.items = List.copyOf(items);
        if (this.items.isEmpty()) throw new IllegalArgumentException("El pedido debe tener artículos");
        this.weightKg = Objects.requireNonNull(weightKg);
        if (weightKg.signum() <= 0) throw new IllegalArgumentException("El peso debe ser mayor que cero");
        this.destination = requireText(destination, "El destino es obligatorio");
        this.customerHasHistory = customerHasHistory;
        this.shippingStrategy = Objects.requireNonNull(shippingStrategy);
    }

    public String id() { return id; }
    public List<OrderItem> items() { return items; }
    public BigDecimal weightKg() { return weightKg; }
    public String destination() { return destination; }
    public boolean hasCustomerHistory() { return customerHasHistory; }
    public OrderStatus status() { return state.status(); }
    public BigDecimal discount() { return discount; }
    public BigDecimal subtotal() { return items.stream().map(OrderItem::subtotal).reduce(BigDecimal.ZERO, BigDecimal::add); }
    public BigDecimal shippingCost() { return shippingStrategy.calculate(items, weightKg, destination); }
    public BigDecimal total() { return subtotal().subtract(discount).add(shippingCost()); }
    public String shippingMethod() { return shippingStrategy.name(); }

    public void addObserver(OrderObserver observer) { observers.add(Objects.requireNonNull(observer)); }
    public void removeObserver(OrderObserver observer) { observers.remove(observer); }
    public void pay() { state.pay(this); }
    public void startPreparation() { state.startPreparation(this); }
    public void ship() { state.ship(this); }
    public void deliver() { state.deliver(this); }
    public void cancel() { state.cancel(this); }

    public void selectShipping(ShippingStrategy strategy) {
        state.ensureShippingChangeAllowed();
        shippingStrategy = Objects.requireNonNull(strategy);
    }

    public void changeDestination(String newDestination) {
        state.ensureEditable();
        destination = requireText(newDestination, "El destino es obligatorio");
    }

    public void setDiscount(BigDecimal newDiscount) {
        state.ensureEditable();
        Objects.requireNonNull(newDiscount);
        if (newDiscount.signum() < 0 || newDiscount.compareTo(subtotal()) > 0)
            throw new IllegalArgumentException("Descuento fuera del rango permitido");
        discount = newDiscount;
    }

    public void changeState(OrderState newState) {
        OrderStatus previous = state.status();
        state = Objects.requireNonNull(newState);
        OrderEvent event = new OrderEvent(id, previous, state.status(), Instant.now());
        state.publishEntry(event, observers);
    }

    private static String requireText(String value, String message) {
        Objects.requireNonNull(value, message);
        if (value.isBlank()) throw new IllegalArgumentException(message);
        return value;
    }
}

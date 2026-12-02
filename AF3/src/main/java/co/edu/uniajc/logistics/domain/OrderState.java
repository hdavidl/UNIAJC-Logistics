package co.edu.uniajc.logistics.domain;

import java.util.List;

public interface OrderState {
    OrderStatus status();
    default void pay(Order order) { throw invalid("pagar"); }
    default void startPreparation(Order order) { throw invalid("iniciar preparación"); }
    default void ship(Order order) { throw invalid("enviar"); }
    default void deliver(Order order) { throw invalid("entregar"); }
    default void cancel(Order order) { throw invalid("cancelar"); }
    default void ensureEditable() { }
    default void ensureShippingChangeAllowed() {
        throw new IllegalStateException("El envío solo puede cambiarse antes del pago");
    }
    default void publishEntry(OrderEvent event, List<OrderObserver> observers) {
        observers.forEach(observer -> observer.onOrderEvent(event));
    }

    private IllegalStateException invalid(String action) {
        return new IllegalStateException("No se puede " + action + " un pedido en estado " + status().label());
    }
}

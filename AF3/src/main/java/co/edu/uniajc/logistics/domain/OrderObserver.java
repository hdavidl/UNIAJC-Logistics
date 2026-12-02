package co.edu.uniajc.logistics.domain;

@FunctionalInterface
public interface OrderObserver {
    void onOrderEvent(OrderEvent event);
    default void onOrderPaid(OrderEvent event) { }
}

package co.edu.uniajc.logistics.domain;

import java.util.List;
import java.util.concurrent.CancellationException;

final class OrderStates {
    private OrderStates() { }
    static final OrderState PENDING = new Pending();
    static final OrderState PAID = new Paid();
    static final OrderState PREPARING = new Preparing();
    static final OrderState SHIPPED = new Shipped();
    static final OrderState DELIVERED = new Delivered();
    static final OrderState CANCELLED = new Cancelled();

    private static final class Pending implements OrderState {
        public OrderStatus status() { return OrderStatus.PENDIENTE; }
        public void ensureShippingChangeAllowed() { }
        public void pay(Order o) { o.changeState(PAID); }
        public void cancel(Order o) { o.changeState(CANCELLED); }
    }
    private static final class Paid implements OrderState {
        public OrderStatus status() { return OrderStatus.PAGADO; }
        public void startPreparation(Order o) { o.changeState(PREPARING); }
        public void cancel(Order o) { o.changeState(CANCELLED); }
        public void publishEntry(OrderEvent event, List<OrderObserver> observers) {
            observers.forEach(observer -> {
                observer.onOrderEvent(event);
                observer.onOrderPaid(event);
            });
        }
    }
    private static final class Preparing implements OrderState {
        public OrderStatus status() { return OrderStatus.EN_PREPARACION; }
        public void ship(Order o) { o.changeState(SHIPPED); }
        public void cancel(Order o) { o.changeState(CANCELLED); }
    }
    private static final class Shipped implements OrderState {
        public OrderStatus status() { return OrderStatus.ENVIADO; }
        public void deliver(Order o) { o.changeState(DELIVERED); }
        public void cancel(Order o) { throw new CancellationException("Un pedido enviado no se puede cancelar"); }
        public void ensureEditable() { throw new IllegalStateException("Un pedido enviado no admite modificaciones"); }
    }
    private static final class Delivered implements OrderState {
        public OrderStatus status() { return OrderStatus.ENTREGADO; }
        public void ensureEditable() { throw new IllegalStateException("Un pedido entregado no admite modificaciones"); }
    }
    private static final class Cancelled implements OrderState {
        public OrderStatus status() { return OrderStatus.CANCELADO; }
        public void ensureEditable() { throw new IllegalStateException("Un pedido cancelado no admite modificaciones"); }
    }
}

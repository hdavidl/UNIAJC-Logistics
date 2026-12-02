package co.edu.uniajc.logistics.notification;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import co.edu.uniajc.logistics.domain.OrderEvent;
import co.edu.uniajc.logistics.domain.OrderObserver;

public final class CustomerNotifier implements OrderObserver {
    private final CopyOnWriteArrayList<String> messages = new CopyOnWriteArrayList<>();
    public void onOrderEvent(OrderEvent event) { messages.add("Pedido " + event.orderId() + ": " + event.newStatus().label()); }
    public List<String> messages() { return List.copyOf(messages); }
}
